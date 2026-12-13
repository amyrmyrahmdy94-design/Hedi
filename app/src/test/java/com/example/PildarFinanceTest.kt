package com.example

import com.example.core.BudgetAlertLevel
import com.example.core.ChartTimeRange
import com.example.core.FinancialCalculator
import com.example.core.FunnyEvent
import com.example.core.FunnyMessages
import com.example.core.GpaCourseEntry
import com.example.core.JalaliDate
import com.example.core.PersianCalendar
import com.example.core.PersianFormatters
import com.example.core.ProCalculatorEngine
import com.example.core.QuadraticSolution
import com.example.core.ReportPeriod
import com.example.core.UnitCategory
import com.example.core.UnitConverterEngine
import com.example.data.backup.BackupManager
import com.example.data.backup.PildarBackupPayload
import com.example.data.local.BudgetEntity
import com.example.data.local.FinancialGoalEntity
import com.example.data.local.TransactionEntity
import com.example.data.model.PaymentMethod
import com.example.data.model.PriceReliability
import com.example.data.model.TransactionCategory
import com.example.data.model.TransactionType
import com.example.data.price.PriceDataService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PildarFinanceTest {

    @Test
    fun `persian calendar converts known gregorian dates accurately`() {
        // 2024-03-20 is Nowruz 1403/01/01
        val nowruz1403 = PersianCalendar.gregorianToJalali(2024, 3, 20)
        assertEquals(JalaliDate(1403, 1, 1), nowruz1403)

        val roundTrip = PersianCalendar.jalaliToGregorian(1403, 1, 1)
        assertEquals(Triple(2024, 3, 20), roundTrip)

        // 2025-03-21 is Nowruz 1404/01/01 (since 1403 is a leap year with 30 Esfand)
        assertTrue(PersianCalendar.isJalaliLeapYear(1403))
        assertEquals(30, PersianCalendar.jalaliMonthLength(1403, 12))
        assertEquals(JalaliDate(1404, 1, 1), PersianCalendar.gregorianToJalali(2025, 3, 21))
    }

    @Test
    fun `persian formatters convert digits and format toman and rial properly`() {
        assertEquals("۱۲٬۵۰۰٬۰۰۰ تومان", PersianFormatters.formatCurrency(12_500_000L, showRial = false, usePersianDigits = true))
        assertEquals("۱۲۵٬۰۰۰٬۰۰۰ ریال", PersianFormatters.formatCurrency(12_500_000L, showRial = true, usePersianDigits = true))
        assertEquals(250000L, PersianFormatters.parseTomanAmount("۲۵۰٬۰۰۰"))
    }

    @Test
    fun `income increases balance, expense decreases balance, transfer does not double count`() {
        val now = System.currentTimeMillis()
        val txs = listOf(
            TransactionEntity(1, TransactionType.INCOME.name, 20_000_000L, "حقوق", "", TransactionCategory.SALARY.key, now),
            TransactionEntity(2, TransactionType.EXPENSE.name, 3_500_000L, "خرید خوراک", "", TransactionCategory.FOOD.key, now),
            TransactionEntity(3, TransactionType.EXPENSE.name, 1_500_000L, "تاکسی", "", TransactionCategory.TRANSPORT.key, now),
            TransactionEntity(4, TransactionType.TRANSFER.name, 2_000_000L, "انتقال به پس‌انداز", "", TransactionCategory.TRANSFER_INTERNAL.key, now)
        )
        val summary = FinancialCalculator.calculateOverallSummary(txs)
        assertEquals(20_000_000L, summary.totalIncome)
        assertEquals(5_000_000L, summary.totalExpense)
        assertEquals(15_000_000L, summary.currentBalance)

        // Pie chart percentages & exact amounts
        val pie = FinancialCalculator.calculateExpenseBreakdown(txs)
        assertEquals(2, pie.size)
        assertEquals(TransactionCategory.FOOD, pie[0].category)
        assertEquals(3_500_000L, pie[0].amountToman)
        assertEquals(0.7f, pie[0].percentage, 0.001f)
        assertEquals(0.3f, pie[1].percentage, 0.001f)
    }

    @Test
    fun `line chart and monthly reports reflect actual transaction history`() {
        val now = PersianCalendar.toEpochMillis(JalaliDate(1405, 9, 20))
        val prevMonth = PersianCalendar.toEpochMillis(JalaliDate(1405, 8, 15))
        val txs = listOf(
            TransactionEntity(1, TransactionType.INCOME.name, 10_000_000L, "حقوق آبان", "", TransactionCategory.SALARY.key, prevMonth),
            TransactionEntity(2, TransactionType.EXPENSE.name, 4_000_000L, "اجاره آبان", "", TransactionCategory.HOUSING.key, prevMonth),
            TransactionEntity(3, TransactionType.INCOME.name, 12_000_000L, "حقوق آذر", "", TransactionCategory.SALARY.key, now),
            TransactionEntity(4, TransactionType.EXPENSE.name, 6_000_000L, "خوراک آذر", "", TransactionCategory.FOOD.key, now)
        )

        val series = FinancialCalculator.buildTimeSeries(txs, ChartTimeRange.MONTHLY, now)
        assertEquals(6, series.size)
        assertEquals(12_000_000L, series.last().incomeToman)
        assertEquals(6_000_000L, series.last().expenseToman)
        assertEquals(12_000_000L, series.last().balanceToman)

        val report = FinancialCalculator.generatePeriodReport(txs, ReportPeriod.MONTHLY, now)
        assertEquals(12_000_000L, report.totalIncome)
        assertEquals(6_000_000L, report.totalExpense)
        assertEquals(6_000_000L, report.remainingBalance)
        assertNotNull(report.incomeChangePercent)
        assertEquals(0.2f, report.incomeChangePercent!!, 0.01f)
    }

    @Test
    fun `budget warnings trigger at 80 percent and exceeded at 100 percent`() {
        val now = PersianCalendar.toEpochMillis(JalaliDate(1405, 9, 15))
        val budgets = listOf(
            BudgetEntity(1, null, 10_000_000L),
            BudgetEntity(2, TransactionCategory.FOOD.key, 2_000_000L),
            BudgetEntity(3, TransactionCategory.ENTERTAINMENT.key, 1_000_000L)
        )
        val txs = listOf(
            TransactionEntity(1, TransactionType.EXPENSE.name, 2_200_000L, "رستوران", "", TransactionCategory.FOOD.key, now),
            TransactionEntity(2, TransactionType.EXPENSE.name, 850_000L, "سینما", "", TransactionCategory.ENTERTAINMENT.key, now)
        )

        val statuses = FinancialCalculator.evaluateBudgets(budgets, txs, now)
        val overall = statuses.first { it.categoryKey == null }
        val food = statuses.first { it.categoryKey == TransactionCategory.FOOD.key }
        val ent = statuses.first { it.categoryKey == TransactionCategory.ENTERTAINMENT.key }

        assertEquals(BudgetAlertLevel.SAFE, overall.alertLevel)
        assertEquals(BudgetAlertLevel.EXCEEDED, food.alertLevel)
        assertEquals(BudgetAlertLevel.WARNING, ent.alertLevel)
    }

    @Test
    fun `financial goal calculates progress and remaining amount accurately`() {
        val now = System.currentTimeMillis()
        val goal = FinancialGoalEntity(
            id = 1,
            title = "خرید لپ‌تاپ",
            targetAmountToman = 40_000_000L,
            savedAmountToman = 10_000_000L,
            targetDateMillis = PersianCalendar.addDays(now, 90),
            createdAtMillis = PersianCalendar.addDays(now, -30)
        )
        val analytics = FinancialCalculator.analyzeGoal(goal, now, averageMonthlySavings = 5_000_000L)
        assertEquals(0.25f, analytics.progress, 0.001f)
        assertEquals(30_000_000L, analytics.remainingToman)
        assertNotNull(analytics.estimatedCompletionDate)
    }

    @Test
    fun `default product catalog labels every item transparently as estimated`() {
        val catalog = PriceDataService().defaultEstimatedCatalog()
        assertTrue(catalog.isNotEmpty())
        assertTrue(catalog.all { it.reliability == PriceReliability.ESTIMATED_LOCAL.name })
        assertTrue(catalog.all { it.maxPriceToman >= it.minPriceToman })
    }

    @Test
    fun `funny messages return non-blank Persian humor for all events`() {
        FunnyEvent.entries.forEach { event ->
            assertFalse(FunnyMessages.pick(event).isBlank())
        }
        assertFalse(FunnyMessages.pickForBalance(50_000_000L).isBlank())
        assertFalse(FunnyMessages.pickForBalance(100_000L).isBlank())
    }

    @Test
    fun `cashflow donut calculates all 6 financial buckets accurately`() {
        val now = System.currentTimeMillis()
        val txs = listOf(
            TransactionEntity(1, TransactionType.INCOME.name, 30_000_000L, "حقوق", "", TransactionCategory.SALARY.key, now, paymentMethod = PaymentMethod.BANK_CARD.name),
            TransactionEntity(2, TransactionType.INCOME.name, 2_000_000L, "فروش نقدی", "", TransactionCategory.SALES.key, now, paymentMethod = PaymentMethod.CASH.name),
            TransactionEntity(3, TransactionType.EXPENSE.name, 5_000_000L, "خرید خانه", "", TransactionCategory.FOOD.key, now, paymentMethod = PaymentMethod.BANK_CARD.name),
            TransactionEntity(4, TransactionType.EXPENSE.name, 500_000L, "کافه نقدی", "", TransactionCategory.FOOD.key, now, paymentMethod = PaymentMethod.CASH.name),
            TransactionEntity(5, TransactionType.TRANSFER.name, 3_000_000L, "پس‌انداز آزاد", "", TransactionCategory.TRANSFER_INTERNAL.key, now, paymentMethod = PaymentMethod.SAVINGS.name)
        )
        val budgets = listOf(
            BudgetEntity(1, null, 12_000_000L),
            BudgetEntity(2, TransactionCategory.FOOD.key, 4_000_000L)
        )
        val goals = listOf(
            FinancialGoalEntity(1, "سفر", 20_000_000L, 4_000_000L, PersianCalendar.addDays(now, 60))
        )

        val donut = FinancialCalculator.calculateCashflowDonut(
            transactions = txs,
            budgets = budgets,
            goals = goals,
            cashOffsetToman = 1_000_000L
        )

        assertEquals(6, donut.segments.size)
        assertEquals(32_000_000L, donut.receivedIncomeToman)
        assertEquals(5_500_000L, donut.spentToman)
        assertEquals(7_000_000L, donut.savedToman) // 4M goal + 3M savings transfer
        assertEquals(12_000_000L, donut.allocatedForExpensesToman)
        assertEquals(26_500_000L, donut.remainingToman) // 32M - 5.5M
        assertEquals(2_500_000L, donut.cashOnHandToman) // 1M offset + 2M cash in - 0.5M cash out
        assertEquals(1.0f, donut.segments.sumOf { it.share.toDouble() }.toFloat(), 0.001f)
    }

    @Test
    fun `pro calculator engine evaluates scientific expressions and financial tools accurately`() {
        // Precedence, parentheses, Persian digits
        assertEquals(14.0, ProCalculatorEngine.evaluate("2 + 3 × 4").getOrThrow(), 1e-9)
        assertEquals(20.0, ProCalculatorEngine.evaluate("(۲ + ۳) × ۴").getOrThrow(), 1e-9)
        assertEquals(25.0, ProCalculatorEngine.evaluate("5^2").getOrThrow(), 1e-9)
        assertEquals(3.0, ProCalculatorEngine.evaluate("√(9)").getOrThrow(), 1e-9)
        assertEquals(120.0, ProCalculatorEngine.evaluate("5!").getOrThrow(), 1e-9)
        assertEquals(0.5, ProCalculatorEngine.evaluate("sin(30)", useDegrees = true).getOrThrow(), 1e-9)
        assertEquals(2.0, ProCalculatorEngine.evaluate("log(100)").getOrThrow(), 1e-9)
        assertTrue(ProCalculatorEngine.evaluate("10 ÷ 0").isFailure)

        // Loan EMI (0% simple check and positive interest check)
        val zeroLoan = ProCalculatorEngine.calculateLoan(12_000_000L, 0.0, 12)
        assertEquals(1_000_000L, zeroLoan.monthlyPaymentToman)
        assertEquals(0L, zeroLoan.totalInterestToman)

        val bankLoan = ProCalculatorEngine.calculateLoan(50_000_000L, 24.0, 12)
        assertTrue(bankLoan.monthlyPaymentToman > 4_166_666L)
        assertTrue(bankLoan.totalInterestToman > 0L)

        // Discount & VAT
        val disc = ProCalculatorEngine.calculateDiscountAndTax(1_000_000L, discountPercent = 20.0, vatPercent = 10.0)
        assertEquals(200_000L, disc.discountAmountToman)
        assertEquals(800_000L, disc.priceAfterDiscountToman)
        assertEquals(80_000L, disc.taxAmountToman)
        assertEquals(880_000L, disc.finalPayableToman)

        // Bill split
        val split = ProCalculatorEngine.calculateBillSplit(1_000_000L, peopleCount = 4, tipPercent = 10.0)
        assertEquals(1_100_000L, split.totalWithTipToman)
        assertEquals(275_000L, split.perPersonToman)

        // Cube root
        assertEquals(3.0, ProCalculatorEngine.evaluate("∛(27)").getOrThrow(), 1e-9)
    }

    @Test
    fun `study unit converter and study math tools compute accurate results`() {
        // Length: 2.5 km = 2500 m
        val lengthUnits = UnitConverterEngine.unitsFor(UnitCategory.LENGTH)
        val km = lengthUnits.first { it.id == "km" }
        val m = lengthUnits.first { it.id == "m" }
        assertEquals(2500.0, UnitConverterEngine.convert(2.5, km, m), 1e-9)

        // Temperature: 0 C = 32 F = 273.15 K, and -40 C = -40 F
        val tempUnits = UnitConverterEngine.unitsFor(UnitCategory.TEMPERATURE)
        val c = tempUnits.first { it.id == "c" }
        val f = tempUnits.first { it.id == "f" }
        val k = tempUnits.first { it.id == "k" }
        assertEquals(32.0, UnitConverterEngine.convert(0.0, c, f), 1e-9)
        assertEquals(273.15, UnitConverterEngine.convert(0.0, c, k), 1e-9)
        assertEquals(-40.0, UnitConverterEngine.convert(-40.0, c, f), 1e-9)
        assertEquals(100.0, UnitConverterEngine.convert(212.0, f, c), 1e-9)

        // Speed: 36 km/h = 10 m/s
        val speedUnits = UnitConverterEngine.unitsFor(UnitCategory.SPEED)
        val kmh = speedUnits.first { it.id == "kmh" }
        val mps = speedUnits.first { it.id == "mps" }
        assertEquals(10.0, UnitConverterEngine.convert(36.0, kmh, mps), 1e-6)

        // Data: 2 GB = 2048 MB
        val dataUnits = UnitConverterEngine.unitsFor(UnitCategory.DATA)
        val gb = dataUnits.first { it.id == "gb" }
        val mb = dataUnits.first { it.id == "mb" }
        assertEquals(2048.0, UnitConverterEngine.convert(2.0, gb, mb), 1e-9)

        // Weighted GPA: (20*3 + 16*1) / 4 = 19.0
        val gpa = UnitConverterEngine.calculateWeightedGpa(
            listOf(
                GpaCourseEntry(1, "ریاضی", "20", "3"),
                GpaCourseEntry(2, "فیزیک", "16", "1")
            )
        )
        assertEquals(19.0, gpa.weightedAverage, 1e-9)
        assertEquals(4.0, gpa.totalWeight, 1e-9)

        // Quadratic: x^2 - 5x + 6 = 0 -> roots 3 and 2
        val quad = UnitConverterEngine.solveQuadratic(1.0, -5.0, 6.0)
        assertTrue(quad is QuadraticSolution.TwoRealRoots)
        val twoRoots = quad as QuadraticSolution.TwoRealRoots
        assertEquals(3.0, twoRoots.x1, 1e-9)
        assertEquals(2.0, twoRoots.x2, 1e-9)
    }
}
