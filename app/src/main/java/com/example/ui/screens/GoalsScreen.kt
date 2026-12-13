package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.GoalAnalytics
import com.example.core.PersianCalendar
import com.example.core.PersianFormatters
import com.example.data.local.FinancialGoalEntity
import com.example.ui.components.BeautifulButterflyIcon
import com.example.ui.components.BlendedCatPawVectorIcon
import com.example.ui.components.CatPawWithPencilBadge
import com.example.ui.components.CatPawWithPencilIcon
import com.example.ui.components.CatPiggyBankWithButterflyCoin
import com.example.ui.components.HediBrandPageHeader
import com.example.ui.components.JalaliDatePickerDialog
import com.example.ui.components.PildarCard
import com.example.ui.components.SoftButterflyWatermark
import com.example.ui.theme.FeaturedCopperBorderDark
import com.example.ui.theme.LocalPildarColors
import com.example.viewmodel.PildarUiState

@Composable
fun GoalsScreen(
    state: PildarUiState,
    openCreateInitially: Boolean,
    onConsumedInitialCreate: () -> Unit,
    onOpenPriceExplorer: () -> Unit,
    onOpenTasks: () -> Unit,
    onSaveGoal: (
        existingId: Long,
        title: String,
        targetAmountToman: Long,
        savedAmountToman: Long,
        targetDateMillis: Long,
        description: String,
        reminderEnabled: Boolean,
        isCompleted: Boolean
    ) -> Unit,
    onAddMoneyToGoal: (FinancialGoalEntity, Long) -> Unit,
    onToggleGoalCompleted: (FinancialGoalEntity) -> Unit,
    onDeleteGoal: (FinancialGoalEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = state.settings
    var showCreateOrEditDialog by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<FinancialGoalEntity?>(null) }
    var contributingGoal by remember { mutableStateOf<FinancialGoalEntity?>(null) }

    if (openCreateInitially && !showCreateOrEditDialog) {
        editingGoal = null
        showCreateOrEditDialog = true
        onConsumedInitialCreate()
    }

    val totalSaved = remember(state.goals) { state.goals.sumOf { it.savedAmountToman } }
    val completedCount = remember(state.goals) { state.goals.count { it.isCompleted } }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("goals_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Unified Hedi Bank Top Brand Header with Cat Paw holding a Pencil!
            item {
                HediBrandPageHeader(
                    title = "اهداف مالی و پس‌انداز",
                    subtitle = "برنامه‌ریزی رویاها با قلک گربه‌ای Hedi Bank",
                    badgeContent = { CatPawWithPencilBadge(size = 46.dp) }
                )
            }

            // Custom Cat-Shaped Piggy Bank + Little Butterfly Dropping a Golden Coin Hero Card
            item {
                val isDark = LocalPildarColors.current.isDark
                val heroBrush = if (isDark) {
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF472318), Color(0xFF2B1C29), Color(0xFF172C2A))
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(Color(0xFFFFE5D0), Color(0xFFF6DCF0), Color(0xFFD9F3ED))
                    )
                }
                val titleColor = if (isDark) Color(0xFFFFF4EA) else Color(0xFF2B170E)
                val subColor = if (isDark) Color(0xFFDCC3B2) else Color(0xFF6B4C3D)

                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = Color.Transparent,
                    border = BorderStroke(
                        1.3.dp,
                        if (isDark) FeaturedCopperBorderDark else MaterialTheme.colorScheme.primary.copy(alpha = 0.52f)
                    ),
                    shadowElevation = if (isDark) 6.dp else 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(heroBrush)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        SoftButterflyWatermark(
                            size = 36.dp,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.14f else 0.12f),
                            rotationDeg = -20f,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(end = 14.dp, top = 10.dp)
                        )
                        BlendedCatPawVectorIcon(
                            size = 18.dp,
                            tint = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.22f),
                            rotationDeg = 15f,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 14.dp, bottom = 10.dp)
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Animated Cat Piggy Bank with Butterfly dropping a golden coin into its slot!
                            CatPiggyBankWithButterflyCoin(
                                width = 104.dp,
                                height = 100.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "قلک گربه‌ای پس‌انداز",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = subColor,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = PersianFormatters.formatCurrency(
                                        totalSaved,
                                        showRial = settings.showRialInsteadOfToman,
                                        hideAmount = settings.hideBalances,
                                        usePersianDigits = settings.usePersianDigits
                                    ),
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = titleColor
                                )
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = MaterialTheme.colorScheme.secondary.copy(alpha = if (isDark) 0.22f else 0.16f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f))
                                ) {
                                    Text(
                                        text = "${PersianFormatters.formatDigits(state.goals.size.toString(), settings.usePersianDigits)} هدف • ${PersianFormatters.formatDigits(completedCount.toString(), settings.usePersianDigits)} تکمیل‌شده",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Shortcuts to Price Explorer and Tasks Checklist
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onOpenPriceExplorer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("goals_open_price_explorer")
                    ) {
                        Icon(Icons.Rounded.ShoppingBag, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("با پولم چی می‌تونم بخرم؟ (کاوشگر قیمت کالا)")
                    }
                    OutlinedButton(
                        onClick = onOpenTasks,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("goals_open_tasks")
                    ) {
                        BeautifulButterflyIcon(size = 20.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("یادداشت‌ها و کارها (با موضوع دلخواه)")
                    }
                }
            }

            if (state.goalAnalytics.isEmpty()) {
                item {
                    PildarCard(
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.42f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CatPawWithPencilBadge(size = 66.dp)
                            Text(
                                text = "هنوز هدف مالی تعریف نکرده‌اید",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "مثلاً خرید گوشی جدید، سفر، صندوق اضطراری یا پس‌انداز طلا را بنویسید تا با قلک گربه‌ای پیشرفتتان را لحظه‌به‌لحظه ببینید.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = {
                                    editingGoal = null
                                    showCreateOrEditDialog = true
                                }
                            ) {
                                Text("ایجاد اولین هدف مالی")
                            }
                        }
                    }
                }
            } else {
                items(state.goalAnalytics, key = { it.goal.id }) { analytics ->
                    GoalItemCard(
                        analytics = analytics,
                        showRial = settings.showRialInsteadOfToman,
                        usePersianDigits = settings.usePersianDigits,
                        hideBalances = settings.hideBalances,
                        onAddMoney = { contributingGoal = analytics.goal },
                        onEdit = {
                            editingGoal = analytics.goal
                            showCreateOrEditDialog = true
                        },
                        onToggleComplete = { onToggleGoalCompleted(analytics.goal) },
                        onDelete = { onDeleteGoal(analytics.goal) }
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = {
                editingGoal = null
                showCreateOrEditDialog = true
            },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_goal_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "افزودن هدف مالی")
        }
    }

    if (showCreateOrEditDialog) {
        GoalEditorDialog(
            editingGoal = editingGoal,
            usePersianDigits = settings.usePersianDigits,
            onDismiss = { showCreateOrEditDialog = false },
            onSave = { id, title, target, saved, targetDate, desc, reminder, completed ->
                onSaveGoal(id, title, target, saved, targetDate, desc, reminder, completed)
                showCreateOrEditDialog = false
            }
        )
    }

    contributingGoal?.let { goal ->
        AddMoneyToGoalDialog(
            goal = goal,
            usePersianDigits = settings.usePersianDigits,
            onDismiss = { contributingGoal = null },
            onConfirm = { amount ->
                onAddMoneyToGoal(goal, amount)
                contributingGoal = null
            }
        )
    }
}

@Composable
private fun GoalItemCard(
    analytics: GoalAnalytics,
    showRial: Boolean,
    usePersianDigits: Boolean,
    hideBalances: Boolean,
    onAddMoney: () -> Unit,
    onEdit: () -> Unit,
    onToggleComplete: () -> Unit,
    onDelete: () -> Unit
) {
    val goal = analytics.goal
    val pildarColors = LocalPildarColors.current
    val accent = if (goal.isCompleted) pildarColors.income else MaterialTheme.colorScheme.primary

    PildarCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("goal_card_${goal.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (goal.isCompleted) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        CatPawWithPencilIcon(size = 26.dp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = goal.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (goal.description.isNotBlank()) {
                            Text(
                                text = goal.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = accent.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = if (goal.isCompleted) "تکمیل شد" else PersianFormatters.formatPercent(analytics.progress, usePersianDigits),
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { analytics.progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = accent,
                trackColor = MaterialTheme.colorScheme.outlineVariant,
                strokeCap = StrokeCap.Round
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("ذخیره‌شده", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        PersianFormatters.formatCurrency(goal.savedAmountToman, showRial, hideAmount = hideBalances, usePersianDigits = usePersianDigits),
                        style = MaterialTheme.typography.labelLarge,
                        color = pildarColors.income
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("مبلغ هدف", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        PersianFormatters.formatCurrency(goal.targetAmountToman, showRial, hideAmount = hideBalances, usePersianDigits = usePersianDigits),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "مبلغ باقی‌مانده: ${PersianFormatters.formatCurrency(analytics.remainingToman, showRial, hideAmount = hideBalances, usePersianDigits = usePersianDigits)}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "تاریخ هدف: ${PersianCalendar.toJalali(goal.targetDateMillis).formatFull(usePersianDigits)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                analytics.estimatedCompletionDate?.let { est ->
                    Text(
                        text = "برآورد زمان تکمیل: ${est.formatFull(usePersianDigits)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                if (goal.reminderEnabled && !goal.isCompleted) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("یادآور اعلان فعال است", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!goal.isCompleted) {
                    Button(
                        onClick = onAddMoney,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("add_money_goal_${goal.id}")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("افزودن پس‌انداز", style = MaterialTheme.typography.labelMedium)
                    }
                } else {
                    OutlinedButton(onClick = onToggleComplete) {
                        Text("بازگرداندن به فعال", style = MaterialTheme.typography.labelMedium)
                    }
                }
                Row {
                    if (!goal.isCompleted) {
                        IconButton(onClick = onToggleComplete) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = "علامت‌گذاری تکمیل‌شده", tint = pildarColors.income)
                        }
                    }
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Rounded.Edit, contentDescription = "ویرایش هدف")
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Rounded.Delete, contentDescription = "حذف هدف", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun GoalEditorDialog(
    editingGoal: FinancialGoalEntity?,
    usePersianDigits: Boolean,
    onDismiss: () -> Unit,
    onSave: (Long, String, Long, Long, Long, String, Boolean, Boolean) -> Unit
) {
    var title by remember { mutableStateOf(editingGoal?.title ?: "") }
    var targetText by remember { mutableStateOf(editingGoal?.targetAmountToman?.toString() ?: "") }
    var savedText by remember { mutableStateOf(editingGoal?.savedAmountToman?.toString() ?: "0") }
    var description by remember { mutableStateOf(editingGoal?.description ?: "") }
    var reminderEnabled by remember { mutableStateOf(editingGoal?.reminderEnabled ?: true) }
    var targetDate by remember {
        mutableStateOf(
            PersianCalendar.toJalali(editingGoal?.targetDateMillis ?: PersianCalendar.addDays(System.currentTimeMillis(), 60))
        )
    }
    var showDatePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (editingGoal != null) "ویرایش هدف مالی" else "افزودن هدف مالی جدید") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان هدف") },
                    placeholder = { Text("مثلاً خرید لپ‌تاپ یا سفر شمال") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("goal_title_input")
                )
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { targetText = PersianFormatters.toEnglishDigits(it).filter { c -> c.isDigit() } },
                    label = { Text("مبلغ هدف (تومان)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("goal_target_input")
                )
                OutlinedTextField(
                    value = savedText,
                    onValueChange = { savedText = PersianFormatters.toEnglishDigits(it).filter { c -> c.isDigit() } },
                    label = { Text("مبلغ پس‌انداز فعلی (تومان)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("تاریخ هدف: ${targetDate.formatFull(usePersianDigits)}")
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("توضیحات (اختیاری)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("یادآور اعلان پیش از سررسید", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = reminderEnabled, onCheckedChange = { reminderEnabled = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val target = PersianFormatters.parseTomanAmount(targetText) ?: 0L
                    val saved = PersianFormatters.parseTomanAmount(savedText) ?: 0L
                    if (title.isNotBlank() && target > 0L) {
                        onSave(
                            editingGoal?.id ?: 0L,
                            title,
                            target,
                            saved,
                            PersianCalendar.toEpochMillis(targetDate),
                            description,
                            reminderEnabled,
                            editingGoal?.isCompleted ?: false
                        )
                    }
                },
                modifier = Modifier.testTag("save_goal_confirm")
            ) {
                Text("ذخیره")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("انصراف") }
        }
    )

    if (showDatePicker) {
        JalaliDatePickerDialog(
            initialDate = targetDate,
            title = "انتخاب تاریخ هدف (شمسی)",
            usePersianDigits = usePersianDigits,
            onDismiss = { showDatePicker = false },
            onConfirm = {
                targetDate = it
                showDatePicker = false
            }
        )
    }
}

@Composable
private fun AddMoneyToGoalDialog(
    goal: FinancialGoalEntity,
    usePersianDigits: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("افزودن پس‌انداز به «${goal.title}»") },
        text = {
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = PersianFormatters.toEnglishDigits(it).filter { c -> c.isDigit() } },
                label = { Text("مبلغ واریزی (تومان)") },
                supportingText = {
                    val v = PersianFormatters.parseTomanAmount(amountText)
                    if (v != null && v > 0L) {
                        Text(PersianFormatters.formatCurrency(v, usePersianDigits = usePersianDigits))
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = {
                val amt = PersianFormatters.parseTomanAmount(amountText) ?: 0L
                if (amt > 0L) onConfirm(amt)
            }) {
                Text("افزودن")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("انصراف") }
        }
    )
}
