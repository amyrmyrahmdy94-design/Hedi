package com.example.core

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.PI
import kotlin.math.E
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

data class LoanCalculationResult(
    val monthlyPaymentToman: Long,
    val totalPaymentToman: Long,
    val totalInterestToman: Long,
    val interestRatio: Float
)

data class DiscountTaxResult(
    val originalToman: Long,
    val discountAmountToman: Long,
    val priceAfterDiscountToman: Long,
    val taxAmountToman: Long,
    val finalPayableToman: Long
)

data class CompoundSavingsResult(
    val totalDepositedToman: Long,
    val totalProfitToman: Long,
    val finalBalanceToman: Long,
    val estimatedMonthlyProfitToman: Long
)

data class BillSplitResult(
    val tipAmountToman: Long,
    val totalWithTipToman: Long,
    val perPersonToman: Long
)

/**
 * Pure Kotlin scientific & financial calculation engine for Hedi Bank's Professional Calculator.
 * Supports full operator precedence, parentheses, unary signs, percentages, factorials,
 * trigonometry (DEG/RAD), logarithms, roots, powers, constants (π, e), and financial tools.
 */
object ProCalculatorEngine {

    fun evaluate(expression: String, useDegrees: Boolean = true): Result<Double> {
        val cleaned = normalizeExpression(expression)
        if (cleaned.isEmpty()) return Result.success(0.0)
        return try {
            val parser = ExpressionParser(cleaned, useDegrees)
            val result = parser.parseExpression()
            parser.expectEnd()
            if (result.isNaN() || result.isInfinite()) {
                Result.failure(ArithmeticException("خطای ریاضی (تقسیم بر صفر یا مقدار نامعتبر)"))
            } else {
                // Clean floating-point near-zero noise (e.g. sin(180°) ≈ 1e-16)
                val polished = if (abs(result) < 1e-12) 0.0 else result
                Result.success(polished)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun formatResult(value: Double, usePersianDigits: Boolean = true): String {
        if (value.isNaN() || value.isInfinite()) return "خطا"
        val clean = if (abs(value) < 1e-12) 0.0 else value
        val raw = if (abs(clean) >= 1e13 || (abs(clean) > 0.0 && abs(clean) < 1e-7)) {
            "%.6E".format(java.util.Locale.US, clean)
        } else {
            val bd = BigDecimal.valueOf(clean)
                .setScale(8, RoundingMode.HALF_UP)
                .stripTrailingZeros()
            val plain = bd.toPlainString()
            val parts = plain.split(".")
            val intPart = parts[0]
            val neg = intPart.startsWith("-")
            val digits = if (neg) intPart.substring(1) else intPart
            val grouped = digits.reversed().chunked(3).joinToString(",").reversed()
            val signed = if (neg) "-$grouped" else grouped
            if (parts.size == 2 && parts[1].isNotEmpty()) "$signed.${parts[1]}" else signed
        }
        return if (usePersianDigits) PersianFormatters.toPersianDigits(raw) else raw
    }

    fun normalizeExpression(raw: String): String {
        val eng = PersianFormatters.toEnglishDigits(raw)
        return eng
            .replace(" ", "")
            .replace("٬", "")
            .replace(",", "")
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("–", "-")
            .replace("∛", "cbrt")
            .replace("√", "sqrt")
            .replace("π", "pi")
    }

    // --- Financial Calculators ---

    fun calculateLoan(
        principalToman: Long,
        annualRatePercent: Double,
        months: Int
    ): LoanCalculationResult {
        val p = principalToman.coerceAtLeast(0L).toDouble()
        val n = months.coerceAtLeast(1)
        val r = (annualRatePercent.coerceAtLeast(0.0) / 100.0) / 12.0
        val monthly = if (r == 0.0) {
            p / n.toDouble()
        } else {
            val factor = (1.0 + r).pow(n.toDouble())
            p * (r * factor) / (factor - 1.0)
        }
        val monthlyRounded = monthly.roundToLong()
        val totalPayment = (monthly * n).roundToLong()
        val totalInterest = (totalPayment - principalToman).coerceAtLeast(0L)
        val ratio = if (totalPayment > 0L) (totalInterest.toFloat() / totalPayment.toFloat()).coerceIn(0f, 1f) else 0f
        return LoanCalculationResult(
            monthlyPaymentToman = monthlyRounded,
            totalPaymentToman = totalPayment,
            totalInterestToman = totalInterest,
            interestRatio = ratio
        )
    }

    fun calculateDiscountAndTax(
        originalPriceToman: Long,
        discountPercent: Double,
        vatPercent: Double
    ): DiscountTaxResult {
        val orig = originalPriceToman.coerceAtLeast(0L)
        val discPct = discountPercent.coerceIn(0.0, 100.0)
        val vatPct = vatPercent.coerceIn(0.0, 100.0)
        val discountAmt = (orig * (discPct / 100.0)).roundToLong()
        val afterDiscount = (orig - discountAmt).coerceAtLeast(0L)
        val taxAmt = (afterDiscount * (vatPct / 100.0)).roundToLong()
        val finalPayable = afterDiscount + taxAmt
        return DiscountTaxResult(
            originalToman = orig,
            discountAmountToman = discountAmt,
            priceAfterDiscountToman = afterDiscount,
            taxAmountToman = taxAmt,
            finalPayableToman = finalPayable
        )
    }

    fun calculateCompoundSavings(
        initialToman: Long,
        monthlyDepositToman: Long,
        annualRatePercent: Double,
        months: Int
    ): CompoundSavingsResult {
        val initAmt = initialToman.coerceAtLeast(0L).toDouble()
        val monthlyAdd = monthlyDepositToman.coerceAtLeast(0L).toDouble()
        val n = months.coerceAtLeast(1)
        val r = (annualRatePercent.coerceAtLeast(0.0) / 100.0) / 12.0

        var balance = initAmt
        for (i in 1..n) {
            balance = balance * (1.0 + r) + monthlyAdd
        }
        val totalDeposited = initialToman.coerceAtLeast(0L) + monthlyDepositToman.coerceAtLeast(0L) * n
        val finalRounded = balance.roundToLong()
        val totalProfit = (finalRounded - totalDeposited).coerceAtLeast(0L)
        val avgMonthlyProfit = if (n > 0) totalProfit / n else 0L
        return CompoundSavingsResult(
            totalDepositedToman = totalDeposited,
            totalProfitToman = totalProfit,
            finalBalanceToman = finalRounded,
            estimatedMonthlyProfitToman = avgMonthlyProfit
        )
    }

    fun calculateBillSplit(
        totalAmountToman: Long,
        peopleCount: Int,
        tipPercent: Double
    ): BillSplitResult {
        val base = totalAmountToman.coerceAtLeast(0L)
        val people = peopleCount.coerceAtLeast(1)
        val tip = (base * (tipPercent.coerceIn(0.0, 100.0) / 100.0)).roundToLong()
        val total = base + tip
        val perPerson = (total.toDouble() / people.toDouble()).roundToLong()
        return BillSplitResult(
            tipAmountToman = tip,
            totalWithTipToman = total,
            perPersonToman = perPerson
        )
    }

    // --- Recursive Descent Parser ---

    private class ExpressionParser(
        private val input: String,
        private val useDegrees: Boolean
    ) {
        private var pos = 0

        private fun peek(): Char? = if (pos < input.length) input[pos] else null

        private fun consume(expected: Char): Boolean {
            if (peek() == expected) {
                pos++
                return true
            }
            return false
        }

        fun expectEnd() {
            if (pos < input.length) {
                throw IllegalArgumentException("کاراکتر غیرمنتظره: ${input[pos]}")
            }
        }

        // expression = term ( ('+' | '-') term )*
        fun parseExpression(): Double {
            var left = parseTerm()
            while (true) {
                when (peek()) {
                    '+' -> {
                        pos++
                        left += parseTerm()
                    }
                    '-' -> {
                        pos++
                        left -= parseTerm()
                    }
                    else -> return left
                }
            }
        }

        // term = power ( ('*' | '/' | implicit-mult) power )*
        private fun parseTerm(): Double {
            var left = parsePower()
            while (true) {
                val c = peek()
                when {
                    c == '*' -> {
                        pos++
                        left *= parsePower()
                    }
                    c == '/' -> {
                        pos++
                        val right = parsePower()
                        if (right == 0.0) throw ArithmeticException("تقسیم بر صفر مجاز نیست")
                        left /= right
                    }
                    // Implicit multiplication: e.g., 2(3+4), 2pi, (2)(3), 3sqrt(9)
                    c == '(' || (c != null && c.isLetter()) -> {
                        left *= parsePower()
                    }
                    else -> return left
                }
            }
        }

        // power = unary ( '^' power )?  (right-associative)
        private fun parsePower(): Double {
            val base = parseUnary()
            return if (consume('^')) {
                val exponent = parsePower()
                base.pow(exponent)
            } else {
                base
            }
        }

        // unary = ('+' | '-') unary | postfix
        private fun parseUnary(): Double {
            return when (peek()) {
                '+' -> {
                    pos++
                    parseUnary()
                }
                '-' -> {
                    pos++
                    -parseUnary()
                }
                else -> parsePostfix()
            }
        }

        // postfix = primary ( '%' | '!' )*
        private fun parsePostfix(): Double {
            var value = parsePrimary()
            while (true) {
                when (peek()) {
                    '%' -> {
                        pos++
                        value /= 100.0
                    }
                    '!' -> {
                        pos++
                        value = factorial(value)
                    }
                    else -> return value
                }
            }
        }

        // primary = number | '(' expression ')' | constant | func '(' expression ')' | func primary
        private fun parsePrimary(): Double {
            val c = peek() ?: throw IllegalArgumentException("عبارت ناقص است")

            if (c == '(') {
                pos++
                val v = parseExpression()
                if (!consume(')')) {
                    // Gracefully allow auto-closing unclosed parentheses for live preview
                }
                return v
            }

            if (c.isDigit() || c == '.') {
                return parseNumber()
            }

            if (c.isLetter()) {
                val start = pos
                while (peek()?.isLetter() == true) pos++
                val ident = input.substring(start, pos).lowercase()
                return when (ident) {
                    "pi" -> PI
                    "e" -> E
                    "sin", "cos", "tan", "asin", "acos", "atan", "log", "ln", "sqrt", "cbrt", "abs", "exp" -> {
                        val arg = if (consume('(')) {
                            val inner = parseExpression()
                            consume(')')
                            inner
                        } else {
                            parseUnary()
                        }
                        applyFunction(ident, arg)
                    }
                    else -> throw IllegalArgumentException("تابع ناشناخته: $ident")
                }
            }

            throw IllegalArgumentException("عبارت نامعتبر در موقعیت $pos")
        }

        private fun parseNumber(): Double {
            val start = pos
            var hasDot = false
            while (true) {
                val c = peek() ?: break
                if (c.isDigit()) {
                    pos++
                } else if (c == '.' && !hasDot) {
                    hasDot = true
                    pos++
                } else {
                    break
                }
            }
            val token = input.substring(start, pos)
            return token.toDoubleOrNull() ?: throw IllegalArgumentException("عدد نامعتبر: $token")
        }

        private fun applyFunction(name: String, arg: Double): Double {
            val rad = if (useDegrees) Math.toRadians(arg) else arg
            return when (name) {
                "sin" -> sin(rad)
                "cos" -> cos(rad)
                "tan" -> {
                    val c = cos(rad)
                    if (abs(c) < 1e-12) throw ArithmeticException("تانژانت تعریف نشده است")
                    tan(rad)
                }
                "asin" -> {
                    if (arg < -1.0 || arg > 1.0) throw ArithmeticException("دامنه خارج از بازه")
                    val r = asin(arg)
                    if (useDegrees) Math.toDegrees(r) else r
                }
                "acos" -> {
                    if (arg < -1.0 || arg > 1.0) throw ArithmeticException("دامنه خارج از بازه")
                    val r = acos(arg)
                    if (useDegrees) Math.toDegrees(r) else r
                }
                "atan" -> {
                    val r = atan(arg)
                    if (useDegrees) Math.toDegrees(r) else r
                }
                "log" -> {
                    if (arg <= 0.0) throw ArithmeticException("لگاریتم عدد غیرمثبت نامعتبر است")
                    log10(arg)
                }
                "ln" -> {
                    if (arg <= 0.0) throw ArithmeticException("لگاریتم طبیعی نامعتبر است")
                    ln(arg)
                }
                "sqrt" -> {
                    if (arg < 0.0) throw ArithmeticException("جذر عدد منفی نامعتبر است")
                    sqrt(arg)
                }
                "cbrt" -> cbrt(arg)
                "abs" -> abs(arg)
                "exp" -> exp(arg)
                else -> throw IllegalArgumentException("تابع نامعتبر: $name")
            }
        }

        private fun factorial(v: Double): Double {
            if (v < 0.0 || v > 20.0 || floor(v) != v) {
                throw ArithmeticException("فاکتوریل فقط برای اعداد صحیح ۰ تا ۲۰ مجاز است")
            }
            var acc = 1.0
            for (i in 2..v.toInt()) acc *= i.toDouble()
            return acc
        }
    }
}
