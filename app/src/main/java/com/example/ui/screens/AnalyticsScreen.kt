package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.ChartTimeRange
import com.example.core.FinancialCalculator
import com.example.core.PersianCalendar
import com.example.core.PersianFormatters
import com.example.core.ReportPeriod
import com.example.data.local.BudgetEntity
import com.example.data.local.FinancialGoalEntity
import com.example.data.model.TransactionCategory
import com.example.ui.components.BlendedCatPawBadge
import com.example.ui.components.BudgetProgressItem
import com.example.ui.components.CashflowDonutChartCard
import com.example.ui.components.EditCashOnHandDialog
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.HediBrandPageHeader
import com.example.ui.components.InteractiveExpensePieChart
import com.example.ui.components.InteractiveFinanceLineChart
import com.example.ui.components.JalaliDatePickerDialog
import com.example.ui.components.PildarCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SmartIncomeSplitterCard
import com.example.ui.theme.LocalPildarColors
import com.example.viewmodel.PildarUiState
import kotlin.math.abs

@Composable
fun AnalyticsScreen(
    state: PildarUiState,
    onSaveBudget: (categoryKey: String?, limitToman: Long) -> Unit,
    onDeleteBudget: (BudgetEntity) -> Unit,
    onUpdateCashOnHand: (Long) -> Unit,
    onOpenCalculator: () -> Unit,
    onApplySmartIncomeSplit: (spendingLimitToman: Long, needsPct: Int, wantsPct: Int, savingsPct: Int) -> Unit = { _, _, _, _ -> },
    onAllocateSavingsToGoal: (goal: FinancialGoalEntity, savingsToman: Long) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val settings = state.settings
    val pildarColors = LocalPildarColors.current

    var selectedChartRange by remember { mutableStateOf(ChartTimeRange.MONTHLY) }
    var customStartMillis by remember { mutableStateOf<Long?>(null) }
    var customEndMillis by remember { mutableStateOf<Long?>(null) }
    var pickingStart by remember { mutableStateOf(false) }
    var pickingEnd by remember { mutableStateOf(false) }
    var selectedReportPeriod by remember { mutableStateOf(ReportPeriod.MONTHLY) }
    var showBudgetDialog by remember { mutableStateOf(false) }
    var showCashDialog by remember { mutableStateOf(false) }

    val now = remember { System.currentTimeMillis() }
    val (rangeStart, rangeEnd) = remember(selectedChartRange, customStartMillis, customEndMillis, now) {
        FinancialCalculator.rangeBoundsForChart(selectedChartRange, now, customStartMillis, customEndMillis)
    }

    val cashflowDonut = remember(state.transactions, state.budgets, state.goals, settings.cashOffsetToman, rangeStart, rangeEnd) {
        FinancialCalculator.calculateCashflowDonut(
            transactions = state.transactions,
            budgets = state.budgets,
            goals = state.goals,
            cashOffsetToman = settings.cashOffsetToman,
            startMillis = rangeStart,
            endMillis = rangeEnd
        )
    }
    val pieItems = remember(state.transactions, rangeStart, rangeEnd) {
        FinancialCalculator.calculateExpenseBreakdown(state.transactions, rangeStart, rangeEnd)
    }
    val linePoints = remember(state.transactions, selectedChartRange, customStartMillis, customEndMillis, settings.usePersianDigits) {
        FinancialCalculator.buildTimeSeries(
            transactions = state.transactions,
            range = selectedChartRange,
            nowMillis = now,
            customStartMillis = customStartMillis,
            customEndMillis = customEndMillis,
            usePersianDigits = settings.usePersianDigits
        )
    }
    val periodReport = remember(state.transactions, selectedReportPeriod, settings.usePersianDigits) {
        FinancialCalculator.generatePeriodReport(
            transactions = state.transactions,
            period = selectedReportPeriod,
            nowMillis = now,
            usePersianDigits = settings.usePersianDigits
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("analytics_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            HediBrandPageHeader(
                title = "آمار و بودجه",
                subtitle = "نمودارهای زنده دخل‌وخرج و تحلیل مالی",
                badgeContent = { BlendedCatPawBadge(size = 44.dp, showCatEars = true) },
                trailingContent = {
                    OutlinedButton(
                        onClick = onOpenCalculator,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("analytics_open_calculator")
                    ) {
                        Icon(Icons.Rounded.Calculate, contentDescription = "ماشین حساب حرفه‌ای", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("ماشین حساب", style = MaterialTheme.typography.labelSmall)
                    }
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChartTimeRange.entries.forEach { range ->
                    FilterChip(
                        selected = selectedChartRange == range,
                        onClick = {
                            selectedChartRange = range
                            if (range == ChartTimeRange.CUSTOM && customStartMillis == null) {
                                pickingStart = true
                            }
                        },
                        label = { Text(range.labelFa) }
                    )
                }
            }
            if (selectedChartRange == ChartTimeRange.CUSTOM) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val sLbl = PersianCalendar.toJalali(rangeStart).formatShort(settings.usePersianDigits)
                    val eLbl = PersianCalendar.toJalali(rangeEnd).formatShort(settings.usePersianDigits)
                    OutlinedButton(onClick = { pickingStart = true }, modifier = Modifier.weight(1f)) {
                        Text("از: $sLbl", style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(onClick = { pickingEnd = true }, modifier = Modifier.weight(1f)) {
                        Text("تا: $eLbl", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // 6-Segment Cashflow Donut Chart Card
        item {
            CashflowDonutChartCard(
                overview = cashflowDonut,
                showRial = settings.showRialInsteadOfToman,
                usePersianDigits = settings.usePersianDigits,
                hideBalances = settings.hideBalances,
                subtitle = "بازه: ${selectedChartRange.labelFa} • تفکیک ۶ بخش مالی",
                onEditCashOnHand = { showCashDialog = true },
                onEditBudgetAllocation = { showBudgetDialog = true }
            )
        }

        // Smart Income Splitter Tool (50/30/20 & custom rules)
        item {
            SmartIncomeSplitterCard(
                monthlyIncomeToman = state.monthlySummary.totalIncome.takeIf { it > 0L }
                    ?: state.overallSummary.totalIncome,
                goals = state.goals,
                initialNeedsPct = settings.splitNeedsPercent,
                initialWantsPct = settings.splitWantsPercent,
                initialSavingsPct = settings.splitSavingsPercent,
                showRial = settings.showRialInsteadOfToman,
                usePersianDigits = settings.usePersianDigits,
                hideBalances = settings.hideBalances,
                onApplyBudget = onApplySmartIncomeSplit,
                onAllocateSavingsToGoal = onAllocateSavingsToGoal
            )
        }

        // Pie Chart Card
        item {
            PildarCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "توزیع هزینه‌ها بر اساس دسته‌بندی",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "بازه: ${selectedChartRange.labelFa} (نمایش درصد و مبلغ دقیق)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    InteractiveExpensePieChart(
                        items = pieItems,
                        showRial = settings.showRialInsteadOfToman,
                        usePersianDigits = settings.usePersianDigits,
                        hideBalances = settings.hideBalances
                    )
                }
            }
        }

        // Line Chart Card
        item {
            PildarCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "روند درآمد، هزینه و موجودی در زمان",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "برای مشاهده جزئیات هر دوره روی نمودار لمس کنید",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    InteractiveFinanceLineChart(
                        points = linePoints,
                        showRial = settings.showRialInsteadOfToman,
                        usePersianDigits = settings.usePersianDigits,
                        hideBalances = settings.hideBalances
                    )
                }
            }
        }

        // Weekly & Monthly Detailed Reports
        item {
            PildarCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("period_report_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "گزارش تحلیلی دوره",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = periodReport.periodLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ReportPeriod.entries.forEach { p ->
                                FilterChip(
                                    selected = selectedReportPeriod == p,
                                    onClick = { selectedReportPeriod = p },
                                    label = {
                                        Text(
                                            if (p == ReportPeriod.WEEKLY) "هفتگی" else "ماهانه",
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ReportMetricTile(
                            label = "کل درآمد",
                            value = PersianFormatters.formatCurrency(
                                periodReport.totalIncome,
                                settings.showRialInsteadOfToman,
                                hideAmount = settings.hideBalances,
                                usePersianDigits = settings.usePersianDigits
                            ),
                            delta = periodReport.incomeChangePercent,
                            positiveIsGood = true,
                            accent = pildarColors.income,
                            usePersianDigits = settings.usePersianDigits,
                            modifier = Modifier.weight(1f)
                        )
                        ReportMetricTile(
                            label = "کل هزینه",
                            value = PersianFormatters.formatCurrency(
                                periodReport.totalExpense,
                                settings.showRialInsteadOfToman,
                                hideAmount = settings.hideBalances,
                                usePersianDigits = settings.usePersianDigits
                            ),
                            delta = periodReport.expenseChangePercent,
                            positiveIsGood = false,
                            accent = pildarColors.expense,
                            usePersianDigits = settings.usePersianDigits,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    ReportRowItem(
                        label = "مانده خالص دوره",
                        value = PersianFormatters.formatCurrency(
                            periodReport.remainingBalance,
                            settings.showRialInsteadOfToman,
                            showSign = true,
                            hideAmount = settings.hideBalances,
                            usePersianDigits = settings.usePersianDigits
                        ),
                        valueColor = if (periodReport.remainingBalance >= 0L) pildarColors.income else pildarColors.expense
                    )
                    ReportRowItem(
                        label = "میانگین هزینه روزانه",
                        value = PersianFormatters.formatCurrency(
                            periodReport.averageDailySpending,
                            settings.showRialInsteadOfToman,
                            hideAmount = settings.hideBalances,
                            usePersianDigits = settings.usePersianDigits
                        )
                    )
                    ReportRowItem(
                        label = "بیشترین دسته‌بندی هزینه",
                        value = periodReport.highestCategory?.let {
                            "${it.category.titleFa} (${PersianFormatters.formatCurrency(it.amountToman, settings.showRialInsteadOfToman, hideAmount = settings.hideBalances, usePersianDigits = settings.usePersianDigits)})"
                        } ?: "ثبت نشده"
                    )
                    ReportRowItem(
                        label = "کمترین دسته‌بندی هزینه",
                        value = periodReport.lowestCategory?.let {
                            "${it.category.titleFa} (${PersianFormatters.formatCurrency(it.amountToman, settings.showRialInsteadOfToman, hideAmount = settings.hideBalances, usePersianDigits = settings.usePersianDigits)})"
                        } ?: "ثبت نشده"
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                    ) {
                        Text(
                            text = periodReport.trendSummaryFa,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        // Smart Budget Management Section
        item {
            SectionHeader(
                title = "مدیریت هوشمند بودجه",
                actionLabel = "+ افزودن / ویرایش",
                onActionClick = { showBudgetDialog = true }
            )
            Spacer(modifier = Modifier.height(8.dp))
            PildarCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (state.budgetStatuses.isEmpty()) {
                        EmptyStateBox(
                            title = "سقف بودجه‌ای تعریف نشده است",
                            subtitle = "بودجه کل ماهانه و سقف هزینه هر دسته‌بندی را تعیین کنید تا Hedi Bank هنگام نزدیک شدن به سقف هشدار دهد.",
                            actionLabel = "تعریف بودجه",
                            onActionClick = { showBudgetDialog = true }
                        )
                    } else {
                        state.budgetStatuses.forEach { status ->
                            val entity = state.budgets.firstOrNull { it.id == status.budgetId }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    BudgetProgressItem(
                                        status = status,
                                        showRial = settings.showRialInsteadOfToman,
                                        usePersianDigits = settings.usePersianDigits,
                                        hideBalances = settings.hideBalances
                                    )
                                }
                                if (entity != null) {
                                    IconButton(onClick = { onDeleteBudget(entity) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = "حذف بودجه",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = { showBudgetDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("add_budget_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("تنظیم بودجه کل یا دسته‌بندی جدید")
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    if (pickingStart) {
        JalaliDatePickerDialog(
            initialDate = PersianCalendar.toJalali(rangeStart),
            title = "شروع بازه گزارش",
            usePersianDigits = settings.usePersianDigits,
            onDismiss = { pickingStart = false },
            onConfirm = {
                customStartMillis = PersianCalendar.toEpochMillis(it, 0, 0)
                pickingStart = false
            }
        )
    }

    if (pickingEnd) {
        JalaliDatePickerDialog(
            initialDate = PersianCalendar.toJalali(rangeEnd),
            title = "پایان بازه گزارش",
            usePersianDigits = settings.usePersianDigits,
            onDismiss = { pickingEnd = false },
            onConfirm = {
                customEndMillis = PersianCalendar.toEpochMillis(it, 23, 59)
                pickingEnd = false
            }
        )
    }

    if (showBudgetDialog) {
        BudgetEditorDialog(
            existingBudgets = state.budgets,
            usePersianDigits = settings.usePersianDigits,
            onDismiss = { showBudgetDialog = false },
            onSave = { catKey, limit ->
                onSaveBudget(catKey, limit)
                showBudgetDialog = false
            }
        )
    }

    if (showCashDialog) {
        EditCashOnHandDialog(
            currentCashToman = cashflowDonut.cashOnHandToman,
            usePersianDigits = settings.usePersianDigits,
            showRial = settings.showRialInsteadOfToman,
            onDismiss = { showCashDialog = false },
            onSave = { newCash ->
                onUpdateCashOnHand(newCash)
                showCashDialog = false
            }
        )
    }
}

@Composable
private fun ReportMetricTile(
    label: String,
    value: String,
    delta: Float?,
    positiveIsGood: Boolean,
    accent: Color,
    usePersianDigits: Boolean,
    modifier: Modifier = Modifier
) {
    val pildarColors = LocalPildarColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(accent.copy(alpha = 0.09f))
            .padding(12.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
        if (delta != null) {
            Spacer(modifier = Modifier.height(4.dp))
            val isUp = delta >= 0f
            val isGood = if (positiveIsGood) isUp else !isUp
            val deltaColor = if (isGood) pildarColors.income else pildarColors.expense
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isUp) Icons.Rounded.TrendingUp else Icons.Rounded.TrendingDown,
                    contentDescription = null,
                    tint = deltaColor,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${if (isUp) "+" else "-"}${PersianFormatters.formatPercent(abs(delta), usePersianDigits)} نسبت به قبل",
                    style = MaterialTheme.typography.labelSmall,
                    color = deltaColor
                )
            }
        }
    }
}

@Composable
private fun ReportRowItem(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.labelMedium, color = valueColor, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun BudgetEditorDialog(
    existingBudgets: List<BudgetEntity>,
    usePersianDigits: Boolean,
    onDismiss: () -> Unit,
    onSave: (categoryKey: String?, limitToman: Long) -> Unit
) {
    var selectedCategoryKey by remember { mutableStateOf<String?>(null) } // null = overall monthly
    val existingForKey = existingBudgets.firstOrNull { it.categoryKey == selectedCategoryKey }
    var limitInput by remember(selectedCategoryKey) {
        mutableStateOf(existingForKey?.limitToman?.toString() ?: "")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تنظیم سقف بودجه ماهانه", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "انتخاب نوع بودجه:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCategoryKey == null,
                        onClick = { selectedCategoryKey = null },
                        label = { Text("بودجه کل ماهانه") }
                    )
                    TransactionCategory.expenseCategories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategoryKey == cat.key,
                            onClick = { selectedCategoryKey = cat.key },
                            label = { Text(cat.titleFa) }
                        )
                    }
                }

                OutlinedTextField(
                    value = limitInput,
                    onValueChange = { raw ->
                        limitInput = PersianFormatters.toEnglishDigits(raw).filter { it.isDigit() }
                    },
                    label = { Text("سقف مجاز (تومان)") },
                    placeholder = { Text("مثلاً 10000000") },
                    supportingText = {
                        val v = PersianFormatters.parseTomanAmount(limitInput)
                        if (v != null && v > 0L) {
                            Text(PersianFormatters.formatCurrency(v, usePersianDigits = usePersianDigits))
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("budget_limit_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val v = PersianFormatters.parseTomanAmount(limitInput) ?: 0L
                    if (v > 0L) onSave(selectedCategoryKey, v)
                },
                modifier = Modifier.testTag("save_budget_confirm")
            ) {
                Text("ذخیره بودجه")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("انصراف") }
        }
    )
}
