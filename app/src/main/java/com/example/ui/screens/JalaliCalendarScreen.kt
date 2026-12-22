package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.JalaliDate
import com.example.core.PersianCalendar
import com.example.core.PersianFormatters
import com.example.data.local.FinancialGoalEntity
import com.example.data.local.RecurringTransactionEntity
import com.example.data.local.TransactionEntity
import com.example.data.model.TaskColorTag
import com.example.data.model.TransactionCategory
import com.example.data.model.TransactionType
import com.example.data.repository.TaskWithSubtasks
import com.example.ui.components.BlendedCatPawBadge
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.HediBrandPageHeader
import com.example.ui.components.PildarCard
import com.example.ui.theme.LocalPildarColors
import com.example.viewmodel.PildarUiState

private data class DayEventSummary(
    val hasIncome: Boolean = false,
    val hasExpense: Boolean = false,
    val hasReminder: Boolean = false,
    val hasClass: Boolean = false
)

@Composable
fun JalaliCalendarScreen(
    state: PildarUiState,
    onBack: () -> Unit,
    onAddTransactionForDate: (Long) -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onOpenTasks: () -> Unit,
    onOpenStudyHub: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = state.settings
    val usePersianDigits = settings.usePersianDigits
    val showRial = settings.showRialInsteadOfToman
    val hideBalances = settings.hideBalances
    val today = remember { PersianCalendar.today() }

    var displayedMonth by remember { mutableStateOf(JalaliDate(today.year, today.month, 1)) }
    var selectedDate by remember { mutableStateOf(today) }

    val selectedEpochMillis = remember(selectedDate) {
        PersianCalendar.toEpochMillis(selectedDate, hour = 12, minute = 0)
    }
    val selectedDayOfWeek = remember(selectedEpochMillis) {
        PersianCalendar.persianDayOfWeekIndex(selectedEpochMillis)
    }

    // Index all events in the displayed month by Jalali day-of-month
    val monthEventMap = remember(
        displayedMonth,
        state.transactions,
        state.tasks,
        state.goals,
        state.recurringItems,
        state.studyClasses
    ) {
        val map = mutableMapOf<Int, DayEventSummary>()
        val monthLen = PersianCalendar.jalaliMonthLength(displayedMonth.year, displayedMonth.month)

        fun mark(day: Int, transform: (DayEventSummary) -> DayEventSummary) {
            if (day in 1..monthLen) {
                map[day] = transform(map[day] ?: DayEventSummary())
            }
        }

        state.transactions.forEach { tx ->
            val d = PersianCalendar.toJalali(tx.timestampMillis)
            if (d.year == displayedMonth.year && d.month == displayedMonth.month) {
                when (TransactionType.fromName(tx.type)) {
                    TransactionType.INCOME -> mark(d.day) { it.copy(hasIncome = true) }
                    TransactionType.EXPENSE -> mark(d.day) { it.copy(hasExpense = true) }
                    TransactionType.TRANSFER -> mark(d.day) { it.copy(hasReminder = true) }
                }
            }
        }
        state.tasks.forEach { item ->
            val rem = item.task.reminderAtMillis ?: return@forEach
            val d = PersianCalendar.toJalali(rem)
            if (d.year == displayedMonth.year && d.month == displayedMonth.month) {
                mark(d.day) { it.copy(hasReminder = true) }
            }
        }
        state.goals.forEach { goal ->
            val d = PersianCalendar.toJalali(goal.targetDateMillis)
            if (d.year == displayedMonth.year && d.month == displayedMonth.month) {
                mark(d.day) { it.copy(hasReminder = true) }
            }
        }
        state.recurringItems.filter { it.isActive }.forEach { rec ->
            val d = PersianCalendar.toJalali(rec.nextDueMillis)
            if (d.year == displayedMonth.year && d.month == displayedMonth.month) {
                mark(d.day) { it.copy(hasReminder = true) }
            }
        }

        // Mark weekdays that have study classes
        if (state.studyClasses.isNotEmpty()) {
            val classDays = state.studyClasses.map { it.dayOfWeek }.toSet()
            for (day in 1..monthLen) {
                val dow = PersianCalendar.persianDayOfWeekIndex(
                    PersianCalendar.toEpochMillis(JalaliDate(displayedMonth.year, displayedMonth.month, day))
                )
                if (dow in classDays) {
                    mark(day) { it.copy(hasClass = true) }
                }
            }
        }
        map
    }

    // Selected day filtered agenda items
    val dayTransactions = remember(state.transactions, selectedDate) {
        state.transactions.filter { PersianCalendar.toJalali(it.timestampMillis) == selectedDate }
    }
    val dayTasks = remember(state.tasks, selectedDate) {
        state.tasks.filter { item ->
            item.task.reminderAtMillis?.let { PersianCalendar.toJalali(it) == selectedDate } == true
        }
    }
    val dayGoals = remember(state.goals, selectedDate) {
        state.goals.filter { PersianCalendar.toJalali(it.targetDateMillis) == selectedDate }
    }
    val dayRecurring = remember(state.recurringItems, selectedDate) {
        state.recurringItems.filter { it.isActive && PersianCalendar.toJalali(it.nextDueMillis) == selectedDate }
    }
    val dayClasses = remember(state.studyClasses, selectedDayOfWeek) {
        state.studyClasses.filter { it.dayOfWeek == selectedDayOfWeek }.sortedBy { it.startTime }
    }

    val dayIncome = remember(dayTransactions) {
        dayTransactions.filter { it.type == TransactionType.INCOME.name }.sumOf { it.amountToman }
    }
    val dayExpense = remember(dayTransactions) {
        dayTransactions.filter { it.type == TransactionType.EXPENSE.name }.sumOf { it.amountToman }
    }
    val totalRemindersCount = dayTasks.size + dayGoals.size + dayRecurring.size

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("jalali_calendar_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HediBrandPageHeader(
                title = "تقویم شمسی Hedi Bank",
                subtitle = "نمایش یکجای تراکنش‌ها، یادآورها و کلاس‌ها",
                onBack = onBack,
                backTestTag = "jalali_calendar_back_button",
                badgeContent = { BlendedCatPawBadge(size = 44.dp, showCatEars = true) },
                trailingContent = {
                    OutlinedButton(
                        onClick = {
                            displayedMonth = JalaliDate(today.year, today.month, 1)
                            selectedDate = today
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("calendar_jump_today")
                    ) {
                        Text("امروز", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        // Interactive Monthly Jalali Calendar Card
        item {
            JalaliMonthGridCard(
                displayedMonth = displayedMonth,
                selectedDate = selectedDate,
                today = today,
                eventMap = monthEventMap,
                usePersianDigits = usePersianDigits,
                onPreviousMonth = {
                    displayedMonth = PersianCalendar.previousJalaliMonth(displayedMonth)
                },
                onNextMonth = {
                    displayedMonth = PersianCalendar.nextJalaliMonth(displayedMonth)
                },
                onSelectDay = { day ->
                    selectedDate = JalaliDate(displayedMonth.year, displayedMonth.month, day)
                }
            )
        }

        // Selected Day Summary Header + Add Transaction Button
        item {
            PildarCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.38f)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = PersianCalendar.formatFullWithWeekday(selectedEpochMillis, usePersianDigits),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${PersianFormatters.formatDigits(dayTransactions.size.toString(), usePersianDigits)} تراکنش • ${PersianFormatters.formatDigits(totalRemindersCount.toString(), usePersianDigits)} یادآور • ${PersianFormatters.formatDigits(dayClasses.size.toString(), usePersianDigits)} کلاس",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = { onAddTransactionForDate(selectedEpochMillis) },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("calendar_add_tx_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "ثبت تراکنش", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("ثبت در این روز", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DayStatMiniTile(
                            label = "درآمد روز",
                            value = PersianFormatters.formatCurrency(dayIncome, showRial = showRial, hideAmount = hideBalances, usePersianDigits = usePersianDigits),
                            accent = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f)
                        )
                        DayStatMiniTile(
                            label = "هزینه روز",
                            value = PersianFormatters.formatCurrency(dayExpense, showRial = showRial, hideAmount = hideBalances, usePersianDigits = usePersianDigits),
                            accent = MaterialTheme.colorScheme.error,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Empty Day Notice
        if (dayTransactions.isEmpty() && dayTasks.isEmpty() && dayGoals.isEmpty() && dayRecurring.isEmpty() && dayClasses.isEmpty()) {
            item {
                EmptyStateBox(
                    icon = Icons.Rounded.CalendarMonth,
                    title = "رویدادی در این روز ثبت نشده",
                    subtitle = "می‌توانید همین حالا تراکنش جدیدی برای این تاریخ ثبت کنید یا روز دیگری را از تقویم انتخاب کنید."
                )
            }
        }

        // Day Transactions
        if (dayTransactions.isNotEmpty()) {
            item {
                Text(
                    text = "تراکنش‌های این روز",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            items(dayTransactions, key = { "cal_tx_${it.id}" }) { tx ->
                CalendarTransactionRow(
                    tx = tx,
                    showRial = showRial,
                    usePersianDigits = usePersianDigits,
                    hideBalances = hideBalances,
                    onClick = { onEditTransaction(tx) }
                )
            }
        }

        // Day Reminders (Tasks, Goals, Recurring)
        if (dayTasks.isNotEmpty() || dayGoals.isNotEmpty() || dayRecurring.isNotEmpty()) {
            item {
                Text(
                    text = "یادآورها و سررسیدها",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            items(dayTasks, key = { "cal_task_${it.task.id}" }) { item ->
                CalendarTaskReminderRow(item = item, onClick = onOpenTasks)
            }
            items(dayGoals, key = { "cal_goal_${it.id}" }) { goal ->
                CalendarGoalRow(goal = goal, showRial = showRial, usePersianDigits = usePersianDigits)
            }
            items(dayRecurring, key = { "cal_rec_${it.id}" }) { rec ->
                CalendarRecurringRow(item = rec, showRial = showRial, usePersianDigits = usePersianDigits)
            }
        }

        // Day Study Classes
        if (dayClasses.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "برنامه کلاسی ${PersianCalendar.fullWeekdayLabels[selectedDayOfWeek]}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "مشاهده برنامه",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenStudyHub)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }
            items(dayClasses, key = { "cal_class_${it.id}" }) { sc ->
                val tag = TaskColorTag.fromKey(sc.colorTag)
                PildarCard(
                    onClick = onOpenStudyHub,
                    borderColor = tag.color.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(tag.color.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MenuBook,
                                    contentDescription = sc.title,
                                    tint = tag.color,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = sc.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (sc.location.isNotBlank()) {
                                    Text(
                                        text = sc.location,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = tag.color.copy(alpha = 0.14f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = tag.color, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${PersianFormatters.formatDigits(sc.startTime, usePersianDigits)} - ${PersianFormatters.formatDigits(sc.endTime, usePersianDigits)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tag.color,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun JalaliMonthGridCard(
    displayedMonth: JalaliDate,
    selectedDate: JalaliDate,
    today: JalaliDate,
    eventMap: Map<Int, DayEventSummary>,
    usePersianDigits: Boolean,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDay: (Int) -> Unit
) {
    val isDark = LocalPildarColors.current.isDark
    val monthLength = PersianCalendar.jalaliMonthLength(displayedMonth.year, displayedMonth.month)
    val startWeekdayOffset = PersianCalendar.persianDayOfWeekIndex(
        PersianCalendar.toEpochMillis(JalaliDate(displayedMonth.year, displayedMonth.month, 1))
    )
    val totalCells = startWeekdayOffset + monthLength
    val rows = (totalCells + 6) / 7

    PildarCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Month Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onPreviousMonth,
                    modifier = Modifier.testTag("calendar_prev_month")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "ماه قبل",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = displayedMonth.formatMonthYear(usePersianDigits),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = onNextMonth,
                    modifier = Modifier.testTag("calendar_next_month")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronLeft,
                        contentDescription = "ماه بعد",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Weekday Header (Saturday first)
            Row(modifier = Modifier.fillMaxWidth()) {
                PersianCalendar.shortWeekdayLabels.forEachIndexed { idx, label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = if (idx == 6) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Day Cells Grid
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (row in 0 until rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        for (col in 0 until 7) {
                            val cellIndex = row * 7 + col
                            val dayNum = cellIndex - startWeekdayOffset + 1
                            if (dayNum !in 1..monthLength) {
                                Spacer(modifier = Modifier.weight(1f))
                            } else {
                                val cellDate = JalaliDate(displayedMonth.year, displayedMonth.month, dayNum)
                                val isSelected = cellDate == selectedDate
                                val isToday = cellDate == today
                                val summary = eventMap[dayNum]

                                val bgColor by animateColorAsState(
                                    targetValue = when {
                                        isSelected -> MaterialTheme.colorScheme.primary
                                        isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.55f else 0.72f)
                                        else -> Color.Transparent
                                    },
                                    animationSpec = tween(180),
                                    label = "calDayBg"
                                )

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = bgColor,
                                    border = if (isToday && !isSelected) {
                                        BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f))
                                    } else null,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onSelectDay(dayNum) }
                                        .testTag("calendar_day_$dayNum")
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = PersianFormatters.formatDigits(dayNum.toString(), usePersianDigits),
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                            fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                                            color = when {
                                                isSelected -> MaterialTheme.colorScheme.onPrimary
                                                col == 6 -> MaterialTheme.colorScheme.error
                                                else -> MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                            if (summary?.hasIncome == true) {
                                                EventDot(if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.secondary)
                                            }
                                            if (summary?.hasExpense == true) {
                                                EventDot(if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f) else MaterialTheme.colorScheme.error)
                                            }
                                            if (summary?.hasReminder == true) {
                                                EventDot(if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.75f) else MaterialTheme.colorScheme.tertiary)
                                            }
                                            if (summary?.hasClass == true && !(summary.hasIncome && summary.hasExpense && summary.hasReminder)) {
                                                EventDot(if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.65f) else TaskColorTag.STUDY.color)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Compact Legend
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendChip("درآمد", MaterialTheme.colorScheme.secondary)
                LegendChip("هزینه", MaterialTheme.colorScheme.error)
                LegendChip("یادآور", MaterialTheme.colorScheme.tertiary)
                LegendChip("کلاس", TaskColorTag.STUDY.color)
            }
        }
    }
}

@Composable
private fun EventDot(color: Color) {
    Box(
        modifier = Modifier
            .size(5.dp)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
private fun LegendChip(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DayStatMiniTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = accent,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CalendarTransactionRow(
    tx: TransactionEntity,
    showRial: Boolean,
    usePersianDigits: Boolean,
    hideBalances: Boolean,
    onClick: () -> Unit
) {
    val type = TransactionType.fromName(tx.type)
    val cat = TransactionCategory.fromKey(tx.categoryKey)
    val accent = when (type) {
        TransactionType.INCOME -> MaterialTheme.colorScheme.secondary
        TransactionType.EXPENSE -> MaterialTheme.colorScheme.error
        TransactionType.TRANSFER -> MaterialTheme.colorScheme.tertiary
    }
    PildarCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ReceiptLong,
                        contentDescription = type.titleFa,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = tx.title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${cat.titleFa} • ${if (tx.timeText.isNotBlank()) PersianFormatters.formatDigits(tx.timeText, usePersianDigits) else type.titleFa}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = if (hideBalances) "•••" else "${if (type == TransactionType.EXPENSE) "-" else "+"}${PersianFormatters.formatCurrency(tx.amountToman, showRial = showRial, hideAmount = false, usePersianDigits = usePersianDigits)}",
                style = MaterialTheme.typography.labelLarge,
                color = accent,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun CalendarTaskReminderRow(item: TaskWithSubtasks, onClick: () -> Unit) {
    val tag = TaskColorTag.fromKey(item.task.colorTag)
    PildarCard(
        onClick = onClick,
        borderColor = tag.color.copy(alpha = 0.4f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.NotificationsActive,
                contentDescription = "یادآور یادداشت",
                tint = tag.color,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.task.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = if (item.task.isCompleted) "انجام شده" else "یادآور یادداشت • ${tag.labelFa}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CalendarGoalRow(
    goal: FinancialGoalEntity,
    showRial: Boolean,
    usePersianDigits: Boolean
) {
    PildarCard(
        borderColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Flag,
                    contentDescription = "سررسید هدف",
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "هدف: ${goal.title}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (goal.isCompleted) "تکمیل‌شده" else "سررسید هدف مالی",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = PersianFormatters.formatCurrency(goal.targetAmountToman, showRial = showRial, hideAmount = false, usePersianDigits = usePersianDigits),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.tertiary
            )
        }
    }
}

@Composable
private fun CalendarRecurringRow(
    item: RecurringTransactionEntity,
    showRial: Boolean,
    usePersianDigits: Boolean
) {
    PildarCard(
        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = "تراکنش دوره‌ای",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "دوره‌ای: ${item.title}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = TransactionType.fromName(item.type).titleFa,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = PersianFormatters.formatCurrency(item.amountToman, showRial = showRial, hideAmount = false, usePersianDigits = usePersianDigits),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
