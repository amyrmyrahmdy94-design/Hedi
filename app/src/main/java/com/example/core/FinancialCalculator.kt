package com.example.core

import com.example.data.local.BudgetEntity
import com.example.data.local.FinancialGoalEntity
import com.example.data.local.TransactionEntity
import com.example.data.model.PaymentMethod
import com.example.data.model.TransactionCategory
import com.example.data.model.TransactionType
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToLong

enum class ChartTimeRange(val labelFa: String) {
    DAILY("روزانه"),
    WEEKLY("هفتگی"),
    MONTHLY("ماهانه"),
    YEARLY("سالانه"),
    CUSTOM("بازه دلخواه")
}

enum class ReportPeriod(val labelFa: String) {
    WEEKLY("گزارش هفتگی"),
    MONTHLY("گزارش ماهانه")
}

enum class BudgetAlertLevel {
    SAFE,
    WARNING,
    EXCEEDED
}

data class BalanceSummary(
    val totalIncome: Long,
    val totalExpense: Long,
    val currentBalance: Long,
    val netChange: Long
)

data class CategoryBreakdownItem(
    val category: TransactionCategory,
    val amountToman: Long,
    val percentage: Float // 0f..1f
)

data class TimeSeriesPoint(
    val label: String,
    val incomeToman: Long,
    val expenseToman: Long,
    val balanceToman: Long
)

data class PeriodReport(
    val period: ReportPeriod,
    val periodLabel: String,
    val totalIncome: Long,
    val totalExpense: Long,
    val remainingBalance: Long,
    val highestCategory: CategoryBreakdownItem?,
    val lowestCategory: CategoryBreakdownItem?,
    val averageDailySpending: Long,
    val previousPeriodIncome: Long,
    val previousPeriodExpense: Long,
    val incomeChangePercent: Float?,
    val expenseChangePercent: Float?,
    val trendSummaryFa: String
)

data class BudgetStatus(
    val budgetId: Long,
    val categoryKey: String?, // null = overall monthly budget
    val label: String,
    val limitToman: Long,
    val spentToman: Long,
    val remainingToman: Long,
    val progress: Float,
    val alertLevel: BudgetAlertLevel
)

data class GoalAnalytics(
    val goal: FinancialGoalEntity,
    val progress: Float,
    val remainingToman: Long,
    val estimatedCompletionDate: JalaliDate?
)

data class SavingsPlanResult(
    val remainingNeededToman: Long,
    val weeklyRequiredToman: Long,
    val monthlyRequiredToman: Long,
    val estimatedWeeks: Int,
    val estimatedTargetDate: JalaliDate
)

enum class CashflowMetricType(
    val titleFa: String,
    val shortLabelFa: String,
    val colorHex: Long
) {
    INCOME("مقدار پول دریافتی (درآمد)", "دریافتی (درآمد)", 0xFF98E2C6),           // Pastel Mint
    SPENT("مقدار پولی که خرج شده", "خرج‌شده", 0xFFFFADAD),                    // Pastel Coral Pink
    SAVED("مقدار پول پس‌اندازشده", "پس‌اندازشده", 0xFFFDE4A6),                  // Pastel Buttercream
    ALLOCATED_EXPENSE("مقدار پول اختصاص‌یافته به هزینه‌ها", "اختصاص به هزینه‌ها", 0xFFFFC9A9), // Pastel Peach
    REMAINING("مقدار پول باقی‌مانده", "باقی‌مانده", 0xFFA7D8F5),                 // Pastel Baby Sky
    CASH("مقدار پول نقد", "پول نقد", 0xFFCDB4DB)                              // Pastel Lavender
}

data class CashflowDonutSegment(
    val type: CashflowMetricType,
    val amountToman: Long,
    val share: Float // 0f..1f share of the sum of all 6 metrics
)

data class CashflowDonutOverview(
    val segments: List<CashflowDonutSegment>,
    val receivedIncomeToman: Long,
    val spentToman: Long,
    val savedToman: Long,
    val allocatedForExpensesToman: Long,
    val remainingToman: Long,
    val cashOnHandToman: Long,
    val totalVolumeToman: Long
) {
    val hasAnyValue: Boolean get() = totalVolumeToman > 0L
}

object FinancialCalculator {

    fun calculateOverallSummary(transactions: List<TransactionEntity>): BalanceSummary {
        var income = 0L
        var expense = 0L
        for (tx in transactions) {
            when (tx.type) {
                TransactionType.INCOME.name -> income += tx.amountToman
                TransactionType.EXPENSE.name -> expense += tx.amountToman
                // TRANSFER is an internal movement or allocation to savings, not double-counted as income/expense
            }
        }
        val balance = income - expense
        return BalanceSummary(
            totalIncome = income,
            totalExpense = expense,
            currentBalance = balance,
            netChange = balance
        )
    }

    fun calculateSummaryInRange(
        transactions: List<TransactionEntity>,
        startMillis: Long,
        endMillis: Long
    ): BalanceSummary {
        val filtered = transactions.filter { it.timestampMillis in startMillis..endMillis }
        return calculateOverallSummary(filtered)
    }

    /**
     * Computes the 6-bucket Cashflow Donut Overview:
     * 1) Received income, 2) Spent money, 3) Saved money,
     * 4) Allocated expense budget, 5) Remaining money, 6) Cash on hand.
     */
    fun calculateCashflowDonut(
        transactions: List<TransactionEntity>,
        budgets: List<BudgetEntity>,
        goals: List<FinancialGoalEntity>,
        cashOffsetToman: Long = 0L,
        startMillis: Long? = null,
        endMillis: Long? = null
    ): CashflowDonutOverview {
        val scopedTx = transactions.filter { tx ->
            (startMillis == null || tx.timestampMillis >= startMillis) &&
                (endMillis == null || tx.timestampMillis <= endMillis)
        }
        val summary = calculateOverallSummary(scopedTx)
        val income = summary.totalIncome.coerceAtLeast(0L)
        val spent = summary.totalExpense.coerceAtLeast(0L)
        val remaining = (income - spent).coerceAtLeast(0L)

        // Saved money: goal savings + non-goal transfers directed to SAVINGS account
        val goalSavings = goals.sumOf { it.savedAmountToman.coerceAtLeast(0L) }
        val extraSavingsTransfers = transactions
            .filter {
                it.type == TransactionType.TRANSFER.name &&
                    it.paymentMethod == PaymentMethod.SAVINGS.name &&
                    it.relatedGoalId == null
            }
            .sumOf { it.amountToman.coerceAtLeast(0L) }
        val saved = (goalSavings + extraSavingsTransfers).coerceAtLeast(0L)

        // Allocated to expenses: overall monthly budget or sum of category budgets (whichever is greater)
        val overallBudget = budgets.firstOrNull { it.categoryKey == null }?.limitToman?.coerceAtLeast(0L) ?: 0L
        val categoryBudgetsSum = budgets
            .filter { it.categoryKey != null }
            .sumOf { it.limitToman.coerceAtLeast(0L) }
        val allocated = max(overallBudget, categoryBudgetsSum)

        // Cash on hand: persistent cash offset + net cash transactions
        var cashNet = 0L
        for (tx in transactions) {
            if (tx.paymentMethod == PaymentMethod.CASH.name) {
                when (tx.type) {
                    TransactionType.INCOME.name -> cashNet += tx.amountToman
                    TransactionType.EXPENSE.name -> cashNet -= tx.amountToman
                }
            }
        }
        val cashOnHand = (cashOffsetToman + cashNet).coerceAtLeast(0L)

        val rawPairs = listOf(
            CashflowMetricType.INCOME to income,
            CashflowMetricType.SPENT to spent,
            CashflowMetricType.SAVED to saved,
            CashflowMetricType.ALLOCATED_EXPENSE to allocated,
            CashflowMetricType.REMAINING to remaining,
            CashflowMetricType.CASH to cashOnHand
        )
        val totalVolume = rawPairs.sumOf { it.second }
        val segments = rawPairs.map { (type, amount) ->
            CashflowDonutSegment(
                type = type,
                amountToman = amount,
                share = if (totalVolume > 0L) amount.toFloat() / totalVolume.toFloat() else 0f
            )
        }

        return CashflowDonutOverview(
            segments = segments,
            receivedIncomeToman = income,
            spentToman = spent,
            savedToman = saved,
            allocatedForExpensesToman = allocated,
            remainingToman = remaining,
            cashOnHandToman = cashOnHand,
            totalVolumeToman = totalVolume
        )
    }

    fun calculateNetCashTransactions(transactions: List<TransactionEntity>): Long {
        var cashNet = 0L
        for (tx in transactions) {
            if (tx.paymentMethod == PaymentMethod.CASH.name) {
                when (tx.type) {
                    TransactionType.INCOME.name -> cashNet += tx.amountToman
                    TransactionType.EXPENSE.name -> cashNet -= tx.amountToman
                }
            }
        }
        return cashNet
    }

    fun calculateExpenseBreakdown(
        transactions: List<TransactionEntity>,
        startMillis: Long? = null,
        endMillis: Long? = null
    ): List<CategoryBreakdownItem> {
        val expenses = transactions.filter { tx ->
            tx.type == TransactionType.EXPENSE.name &&
                (startMillis == null || tx.timestampMillis >= startMillis) &&
                (endMillis == null || tx.timestampMillis <= endMillis)
        }
        val totalExpense = expenses.sumOf { it.amountToman }
        if (totalExpense <= 0L) return emptyList()

        return expenses
            .groupBy { it.categoryKey }
            .map { (key, list) ->
                val sum = list.sumOf { it.amountToman }
                val cat = TransactionCategory.fromKey(key)
                CategoryBreakdownItem(
                    category = cat,
                    amountToman = sum,
                    percentage = sum.toFloat() / totalExpense.toFloat()
                )
            }
            .sortedByDescending { it.amountToman }
    }

    fun rangeBoundsForChart(
        range: ChartTimeRange,
        nowMillis: Long,
        customStartMillis: Long?,
        customEndMillis: Long?,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Pair<Long, Long> {
        val today = PersianCalendar.toJalali(nowMillis, timeZone)
        return when (range) {
            ChartTimeRange.DAILY -> {
                val start = PersianCalendar.startOfDayMillis(PersianCalendar.addDays(nowMillis, -13, timeZone), timeZone)
                val end = PersianCalendar.endOfDayMillis(nowMillis, timeZone)
                start to end
            }
            ChartTimeRange.WEEKLY -> {
                val thisWeekStart = PersianCalendar.startOfPersianWeekMillis(nowMillis, timeZone)
                val start = PersianCalendar.addDays(thisWeekStart, -7 * 7, timeZone)
                val end = PersianCalendar.endOfPersianWeekMillis(nowMillis, timeZone)
                start to end
            }
            ChartTimeRange.MONTHLY -> {
                var cursor = JalaliDate(today.year, today.month, 1)
                repeat(5) { cursor = PersianCalendar.previousJalaliMonth(cursor) }
                val start = PersianCalendar.startOfJalaliMonthMillis(cursor, timeZone)
                val end = PersianCalendar.endOfJalaliMonthMillis(today, timeZone)
                start to end
            }
            ChartTimeRange.YEARLY -> {
                val start = PersianCalendar.startOfJalaliYearMillis(today.year, timeZone)
                val end = PersianCalendar.endOfJalaliYearMillis(today.year, timeZone)
                start to end
            }
            ChartTimeRange.CUSTOM -> {
                val s = customStartMillis ?: PersianCalendar.startOfJalaliMonthMillis(today, timeZone)
                val e = customEndMillis ?: PersianCalendar.endOfDayMillis(nowMillis, timeZone)
                val start = PersianCalendar.startOfDayMillis(minOf(s, e), timeZone)
                val end = PersianCalendar.endOfDayMillis(maxOf(s, e), timeZone)
                start to end
            }
        }
    }

    fun buildTimeSeries(
        transactions: List<TransactionEntity>,
        range: ChartTimeRange,
        nowMillis: Long,
        customStartMillis: Long? = null,
        customEndMillis: Long? = null,
        usePersianDigits: Boolean = true,
        timeZone: TimeZone = TimeZone.getDefault()
    ): List<TimeSeriesPoint> {
        val buckets = mutableListOf<Triple<String, Long, Long>>()
        val today = PersianCalendar.toJalali(nowMillis, timeZone)

        when (range) {
            ChartTimeRange.DAILY -> {
                for (offset in -6..0) {
                    val dayMs = PersianCalendar.addDays(nowMillis, offset, timeZone)
                    val s = PersianCalendar.startOfDayMillis(dayMs, timeZone)
                    val e = PersianCalendar.endOfDayMillis(dayMs, timeZone)
                    val j = PersianCalendar.toJalali(dayMs, timeZone)
                    val lbl = "${j.day} ${PersianCalendar.monthName(j.month).take(3)}"
                    buckets.add(Triple(if (usePersianDigits) PersianFormatters.toPersianDigits(lbl) else lbl, s, e))
                }
            }
            ChartTimeRange.WEEKLY -> {
                val thisWeekStart = PersianCalendar.startOfPersianWeekMillis(nowMillis, timeZone)
                for (w in -5..0) {
                    val ws = PersianCalendar.addDays(thisWeekStart, w * 7, timeZone)
                    val we = PersianCalendar.endOfDayMillis(PersianCalendar.addDays(ws, 6, timeZone), timeZone)
                    val j = PersianCalendar.toJalali(ws, timeZone)
                    val lbl = "${j.day}/${j.month}"
                    buckets.add(Triple(if (usePersianDigits) PersianFormatters.toPersianDigits(lbl) else lbl, ws, we))
                }
            }
            ChartTimeRange.MONTHLY -> {
                val months = mutableListOf<JalaliDate>()
                var cursor = JalaliDate(today.year, today.month, 1)
                repeat(6) {
                    months.add(cursor)
                    cursor = PersianCalendar.previousJalaliMonth(cursor)
                }
                months.reversed().forEach { m ->
                    val s = PersianCalendar.startOfJalaliMonthMillis(m, timeZone)
                    val e = PersianCalendar.endOfJalaliMonthMillis(m, timeZone)
                    buckets.add(Triple(PersianCalendar.monthName(m.month).take(4), s, e))
                }
            }
            ChartTimeRange.YEARLY -> {
                for (m in 1..12) {
                    val d = JalaliDate(today.year, m, 1)
                    val s = PersianCalendar.startOfJalaliMonthMillis(d, timeZone)
                    val e = PersianCalendar.endOfJalaliMonthMillis(d, timeZone)
                    buckets.add(Triple(PersianCalendar.monthName(m).take(3), s, e))
                }
            }
            ChartTimeRange.CUSTOM -> {
                val (startMs, endMs) = rangeBoundsForChart(range, nowMillis, customStartMillis, customEndMillis, timeZone)
                val totalDays = max(1L, ((endMs - startMs) / 86_400_000L) + 1L)
                val bucketCount = minOf(7, totalDays.toInt())
                val stepMs = max(1L, (endMs - startMs + 1L) / bucketCount)
                for (i in 0 until bucketCount) {
                    val s = startMs + i * stepMs
                    val e = if (i == bucketCount - 1) endMs else (startMs + (i + 1) * stepMs - 1L)
                    val j = PersianCalendar.toJalali(s, timeZone)
                    val lbl = "${j.day}/${j.month}"
                    buckets.add(Triple(if (usePersianDigits) PersianFormatters.toPersianDigits(lbl) else lbl, s, e))
                }
            }
        }

        if (buckets.isEmpty()) return emptyList()
        val firstStart = buckets.first().second
        var runningBalance = calculateSummaryInRange(transactions, Long.MIN_VALUE, firstStart - 1L).currentBalance

        return buckets.map { (label, s, e) ->
            val summary = calculateSummaryInRange(transactions, s, e)
            runningBalance += summary.netChange
            TimeSeriesPoint(
                label = label,
                incomeToman = summary.totalIncome,
                expenseToman = summary.totalExpense,
                balanceToman = runningBalance
            )
        }
    }

    fun generatePeriodReport(
        transactions: List<TransactionEntity>,
        period: ReportPeriod,
        nowMillis: Long,
        usePersianDigits: Boolean = true,
        timeZone: TimeZone = TimeZone.getDefault()
    ): PeriodReport {
        val today = PersianCalendar.toJalali(nowMillis, timeZone)
        val (curStart, curEnd, prevStart, prevEnd, daysElapsed, label) = when (period) {
            ReportPeriod.WEEKLY -> {
                val cs = PersianCalendar.startOfPersianWeekMillis(nowMillis, timeZone)
                val ce = PersianCalendar.endOfPersianWeekMillis(nowMillis, timeZone)
                val ps = PersianCalendar.addDays(cs, -7, timeZone)
                val pe = PersianCalendar.endOfDayMillis(PersianCalendar.addDays(cs, -1, timeZone), timeZone)
                val elapsed = max(1, (((PersianCalendar.startOfDayMillis(nowMillis, timeZone) - cs) / 86_400_000L) + 1L).toInt())
                val startJ = PersianCalendar.toJalali(cs, timeZone)
                val endJ = PersianCalendar.toJalali(ce, timeZone)
                ReportBounds(
                    cs, ce, ps, pe, elapsed.coerceIn(1, 7),
                    "هفته ${startJ.formatMonthDay(usePersianDigits)} تا ${endJ.formatMonthDay(usePersianDigits)}"
                )
            }
            ReportPeriod.MONTHLY -> {
                val cs = PersianCalendar.startOfJalaliMonthMillis(today, timeZone)
                val ce = PersianCalendar.endOfJalaliMonthMillis(today, timeZone)
                val prevM = PersianCalendar.previousJalaliMonth(today)
                val ps = PersianCalendar.startOfJalaliMonthMillis(prevM, timeZone)
                val pe = PersianCalendar.endOfJalaliMonthMillis(prevM, timeZone)
                val elapsed = today.day.coerceAtLeast(1)
                ReportBounds(cs, ce, ps, pe, elapsed, today.formatMonthYear(usePersianDigits))
            }
        }

        val currentSummary = calculateSummaryInRange(transactions, curStart, curEnd)
        val previousSummary = calculateSummaryInRange(transactions, prevStart, prevEnd)
        val breakdown = calculateExpenseBreakdown(transactions, curStart, curEnd)

        val avgDaily = if (daysElapsed > 0) currentSummary.totalExpense / daysElapsed else 0L
        val incDelta = percentageDelta(previousSummary.totalIncome, currentSummary.totalIncome)
        val expDelta = percentageDelta(previousSummary.totalExpense, currentSummary.totalExpense)

        val trendText = when {
            currentSummary.totalIncome == 0L && currentSummary.totalExpense == 0L ->
                "هنوز تراکنشی در این بازه ثبت نشده است."
            currentSummary.netChange > 0L && (expDelta == null || expDelta <= 0f) ->
                "روند مالی عالی! درآمد از هزینه پیشی گرفته و مخارج تحت کنترل است."
            currentSummary.netChange >= 0L ->
                "تراز مالی مثبت است؛ همچنان مراقب رشد هزینه‌ها در دسته‌بندی اصلی باشید."
            else ->
                "هزینه‌ها از درآمد این دوره بیشتر شده است؛ بازنگری در بودجه پیشنهاد می‌شود."
        }

        return PeriodReport(
            period = period,
            periodLabel = label,
            totalIncome = currentSummary.totalIncome,
            totalExpense = currentSummary.totalExpense,
            remainingBalance = currentSummary.netChange,
            highestCategory = breakdown.firstOrNull(),
            lowestCategory = breakdown.lastOrNull(),
            averageDailySpending = avgDaily,
            previousPeriodIncome = previousSummary.totalIncome,
            previousPeriodExpense = previousSummary.totalExpense,
            incomeChangePercent = incDelta,
            expenseChangePercent = expDelta,
            trendSummaryFa = trendText
        )
    }

    private data class ReportBounds(
        val curStart: Long,
        val curEnd: Long,
        val prevStart: Long,
        val prevEnd: Long,
        val daysElapsed: Int,
        val label: String
    )

    private fun percentageDelta(previous: Long, current: Long): Float? {
        if (previous <= 0L) return null
        return ((current - previous).toFloat() / previous.toFloat())
    }

    fun evaluateBudgets(
        budgets: List<BudgetEntity>,
        transactions: List<TransactionEntity>,
        nowMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): List<BudgetStatus> {
        val today = PersianCalendar.toJalali(nowMillis, timeZone)
        val monthStart = PersianCalendar.startOfJalaliMonthMillis(today, timeZone)
        val monthEnd = PersianCalendar.endOfJalaliMonthMillis(today, timeZone)
        val monthExpenses = transactions.filter {
            it.type == TransactionType.EXPENSE.name && it.timestampMillis in monthStart..monthEnd
        }
        val totalMonthExpense = monthExpenses.sumOf { it.amountToman }

        return budgets
            .filter { it.limitToman > 0L }
            .map { b ->
                val spent = if (b.categoryKey == null) {
                    totalMonthExpense
                } else {
                    monthExpenses.filter { it.categoryKey == b.categoryKey }.sumOf { it.amountToman }
                }
                val progress = if (b.limitToman > 0L) spent.toFloat() / b.limitToman.toFloat() else 0f
                val level = when {
                    progress >= 1f -> BudgetAlertLevel.EXCEEDED
                    progress >= 0.8f -> BudgetAlertLevel.WARNING
                    else -> BudgetAlertLevel.SAFE
                }
                val label = if (b.categoryKey == null) "بودجه کل ماهانه" else TransactionCategory.fromKey(b.categoryKey).titleFa
                BudgetStatus(
                    budgetId = b.id,
                    categoryKey = b.categoryKey,
                    label = label,
                    limitToman = b.limitToman,
                    spentToman = spent,
                    remainingToman = b.limitToman - spent,
                    progress = progress,
                    alertLevel = level
                )
            }
            .sortedBy { it.categoryKey != null } // overall monthly budget first
    }

    fun analyzeGoal(
        goal: FinancialGoalEntity,
        nowMillis: Long,
        averageMonthlySavings: Long = 0L
    ): GoalAnalytics {
        val target = max(1L, goal.targetAmountToman)
        val progress = if (goal.isCompleted) 1f else (goal.savedAmountToman.toFloat() / target.toFloat()).coerceIn(0f, 1f)
        val remaining = max(0L, goal.targetAmountToman - goal.savedAmountToman)

        val estimatedDate = when {
            goal.isCompleted || remaining == 0L -> PersianCalendar.toJalali(nowMillis)
            averageMonthlySavings > 0L -> {
                val daysNeeded = ceil((remaining.toDouble() / averageMonthlySavings.toDouble()) * 30.0).toInt().coerceIn(1, 3650)
                PersianCalendar.toJalali(PersianCalendar.addDays(nowMillis, daysNeeded))
            }
            goal.savedAmountToman > 0L && nowMillis > goal.createdAtMillis -> {
                val elapsedDays = max(1L, (nowMillis - goal.createdAtMillis) / 86_400_000L)
                val dailyRate = goal.savedAmountToman.toDouble() / elapsedDays.toDouble()
                if (dailyRate > 0.0) {
                    val daysNeeded = ceil(remaining.toDouble() / dailyRate).toInt().coerceIn(1, 3650)
                    PersianCalendar.toJalali(PersianCalendar.addDays(nowMillis, daysNeeded))
                } else {
                    PersianCalendar.toJalali(goal.targetDateMillis)
                }
            }
            else -> PersianCalendar.toJalali(goal.targetDateMillis)
        }

        return GoalAnalytics(
            goal = goal,
            progress = progress,
            remainingToman = remaining,
            estimatedCompletionDate = estimatedDate
        )
    }

    fun calculateSavingsPlan(
        targetAmountToman: Long,
        currentBalanceToman: Long,
        plannedAmountPerPeriod: Long,
        isMonthly: Boolean,
        nowMillis: Long
    ): SavingsPlanResult {
        val needed = max(0L, targetAmountToman - max(0L, currentBalanceToman))
        val effectivePlan = max(1L, plannedAmountPerPeriod)
        val weekly = if (isMonthly) (effectivePlan / 4.33).roundToLong().coerceAtLeast(1L) else effectivePlan
        val monthly = if (isMonthly) effectivePlan else (effectivePlan * 4.33).roundToLong().coerceAtLeast(1L)
        val weeks = if (needed == 0L) 0 else ceil(needed.toDouble() / weekly.toDouble()).toInt().coerceAtMost(520)
        val estDate = PersianCalendar.toJalali(PersianCalendar.addDays(nowMillis, weeks * 7))

        return SavingsPlanResult(
            remainingNeededToman = needed,
            weeklyRequiredToman = weekly,
            monthlyRequiredToman = monthly,
            estimatedWeeks = weeks,
            estimatedTargetDate = estDate
        )
    }

    fun cityPriceMultiplier(city: String): Double {
        return when (city) {
            "تهران" -> 1.00
            "کرج" -> 0.96
            "اصفهان" -> 0.94
            "شیراز" -> 0.95
            "مشهد" -> 0.93
            "تبریز" -> 0.93
            "رشت" -> 0.95
            "اهواز" -> 0.94
            else -> 1.00
        }
    }

    fun adjustPriceForCity(basePriceToman: Long, city: String, isUserCustom: Boolean): Long {
        if (isUserCustom) return basePriceToman
        val raw = (basePriceToman * cityPriceMultiplier(city)).roundToLong()
        return when {
            raw >= 1_000_000L -> ((raw + 25_000L) / 50_000L) * 50_000L
            raw >= 100_000L -> ((raw + 5_000L) / 10_000L) * 10_000L
            else -> ((raw + 2_500L) / 5_000L) * 5_000L
        }.coerceAtLeast(1_000L)
    }

    fun absLong(value: Long): Long = abs(value)
}
