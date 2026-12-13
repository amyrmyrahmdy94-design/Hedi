package com.example.core

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

object PersianFormatters {
    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    private val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

    fun toPersianDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '0'..'9' -> sb.append(persianDigits[ch - '0'])
                in '٠'..'٩' -> sb.append(persianDigits[ch - '٠'])
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toEnglishDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            val pIdx = persianDigits.indexOf(ch)
            val aIdx = arabicDigits.indexOf(ch)
            when {
                pIdx >= 0 -> sb.append(('0'.code + pIdx).toChar())
                aIdx >= 0 -> sb.append(('0'.code + aIdx).toChar())
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatDigits(input: String, usePersianDigits: Boolean = false): String =
        if (usePersianDigits) toPersianDigits(input) else toEnglishDigits(input)

    fun parseTomanAmount(rawInput: String): Long? {
        val digitsOnly = toEnglishDigits(rawInput).filter { it.isDigit() }
        if (digitsOnly.isEmpty()) return null
        return digitsOnly.toLongOrNull()
    }

    fun formatNumber(value: Long, usePersianDigits: Boolean = false): String {
        val symbols = DecimalFormatSymbols(Locale.US).apply { groupingSeparator = '٬' }
        val formatter = DecimalFormat("#,###", symbols)
        val formatted = formatter.format(value)
        return if (usePersianDigits) toPersianDigits(formatted) else formatted.replace('٬', ',')
    }

    fun formatCurrency(
        amountToman: Long,
        showRial: Boolean = false,
        showSign: Boolean = false,
        hideAmount: Boolean = false,
        usePersianDigits: Boolean = false,
        includeUnit: Boolean = true
    ): String {
        if (hideAmount) return if (includeUnit) "•••••• ${if (showRial) "ریال" else "تومان"}" else "••••••"
        val displayValue = if (showRial) amountToman * 10L else amountToman
        val unit = if (showRial) "ریال" else "تومان"
        val absFormatted = formatNumber(abs(displayValue), usePersianDigits)
        val sign = when {
            displayValue < 0 -> "-"
            showSign && displayValue > 0 -> "+"
            else -> ""
        }
        return if (includeUnit) "$sign$absFormatted $unit" else "$sign$absFormatted"
    }

    fun formatCompactCurrency(
        amountToman: Long,
        showRial: Boolean = false,
        usePersianDigits: Boolean = false
    ): String {
        val v = (if (showRial) amountToman * 10L else amountToman).toDouble()
        val absV = abs(v)
        val sign = if (v < 0) "-" else ""
        val raw = when {
            absV >= 1_000_000_000.0 -> String.format(Locale.US, "%.1fم‌د", absV / 1_000_000_000.0)
            absV >= 1_000_000.0 -> {
                val m = absV / 1_000_000.0
                if (m >= 10) "${m.roundToInt()}م" else String.format(Locale.US, "%.1fم", m)
            }
            absV >= 1_000.0 -> "${(absV / 1_000.0).roundToInt()}ه"
            else -> absV.roundToInt().toString()
        }
        val cleaned = "$sign${raw.replace(".0", "")}"
        return if (usePersianDigits) toPersianDigits(cleaned) else cleaned
    }

    fun formatPercent(fraction: Float, usePersianDigits: Boolean = false): String {
        val pct = (fraction * 100f).roundToInt()
        val raw = "$pct٪"
        return if (usePersianDigits) toPersianDigits(raw) else "$pct%"
    }

    fun formatPriceRange(
        minToman: Long,
        maxToman: Long,
        showRial: Boolean = false,
        usePersianDigits: Boolean = false
    ): String {
        val unit = if (showRial) "ریال" else "تومان"
        val minVal = if (showRial) minToman * 10L else minToman
        val maxVal = if (showRial) maxToman * 10L else maxToman
        return if (minVal == maxVal) {
            "${formatNumber(minVal, usePersianDigits)} $unit"
        } else {
            "${formatNumber(minVal, usePersianDigits)} تا ${formatNumber(maxVal, usePersianDigits)} $unit"
        }
    }
}
