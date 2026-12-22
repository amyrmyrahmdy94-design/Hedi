package com.example.core

import java.util.Calendar
import java.util.TimeZone

data class JalaliDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..31
) : Comparable<JalaliDate> {
    override fun compareTo(other: JalaliDate): Int {
        if (year != other.year) return year.compareTo(other.year)
        if (month != other.month) return month.compareTo(other.month)
        return day.compareTo(other.day)
    }

    val yearMonthKey: String
        get() = "%04d-%02d".format(year, month)

    fun formatShort(persianDigits: Boolean = true): String {
        val raw = "%04d/%02d/%02d".format(year, month, day)
        return if (persianDigits) PersianFormatters.toPersianDigits(raw) else raw
    }

    fun formatMonthDay(persianDigits: Boolean = true): String {
        val monthName = PersianCalendar.monthName(month)
        val raw = "$day $monthName"
        return if (persianDigits) PersianFormatters.toPersianDigits(raw) else raw
    }

    fun formatFull(persianDigits: Boolean = true): String {
        val monthName = PersianCalendar.monthName(month)
        val raw = "$day $monthName $year"
        return if (persianDigits) PersianFormatters.toPersianDigits(raw) else raw
    }

    fun formatMonthYear(persianDigits: Boolean = true): String {
        val monthName = PersianCalendar.monthName(month)
        val raw = "$monthName $year"
        return if (persianDigits) PersianFormatters.toPersianDigits(raw) else raw
    }
}

object PersianCalendar {
    val monthNames = listOf(
        "فروردین", "اردیبهشت", "خرداد",
        "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر",
        "دی", "بهمن", "اسفند"
    )

    // Calendar.SUNDAY = 1 ... Calendar.SATURDAY = 7
    private val weekdayNamesByCalendarDay = mapOf(
        Calendar.SATURDAY to "شنبه",
        Calendar.SUNDAY to "یک‌شنبه",
        Calendar.MONDAY to "دوشنبه",
        Calendar.TUESDAY to "سه‌شنبه",
        Calendar.WEDNESDAY to "چهارشنبه",
        Calendar.THURSDAY to "پنج‌شنبه",
        Calendar.FRIDAY to "جمعه"
    )

    fun monthName(month: Int): String = monthNames.getOrElse(month - 1) { monthNames.first() }

    fun weekdayName(epochMillis: Long, timeZone: TimeZone = TimeZone.getDefault()): String {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = epochMillis }
        return weekdayNamesByCalendarDay[cal.get(Calendar.DAY_OF_WEEK)] ?: "شنبه"
    }

    fun formatFullWithWeekday(epochMillis: Long, persianDigits: Boolean = true): String {
        val jalali = toJalali(epochMillis)
        val weekday = weekdayName(epochMillis)
        val text = "$weekday، ${jalali.formatFull(persianDigits)}"
        return if (persianDigits) PersianFormatters.toPersianDigits(text) else text
    }

    fun today(nowMillis: Long = System.currentTimeMillis()): JalaliDate = toJalali(nowMillis)

    fun toJalali(epochMillis: Long, timeZone: TimeZone = TimeZone.getDefault()): JalaliDate {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = epochMillis }
        return gregorianToJalali(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun toEpochMillis(
        date: JalaliDate,
        hour: Int = 12,
        minute: Int = 0,
        second: Int = 0,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val (gy, gm, gd) = jalaliToGregorian(date.year, date.month, date.day)
        val cal = Calendar.getInstance(timeZone).apply {
            set(Calendar.YEAR, gy)
            set(Calendar.MONTH, gm - 1)
            set(Calendar.DAY_OF_MONTH, gd)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, second)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun startOfDayMillis(epochMillis: Long, timeZone: TimeZone = TimeZone.getDefault()): Long {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = epochMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun endOfDayMillis(epochMillis: Long, timeZone: TimeZone = TimeZone.getDefault()): Long {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = epochMillis
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }
        return cal.timeInMillis
    }

    /**
     * Persian week starts on Saturday (شنبه) and ends on Friday (جمعه).
     */
    fun startOfPersianWeekMillis(epochMillis: Long, timeZone: TimeZone = TimeZone.getDefault()): Long {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = startOfDayMillis(epochMillis, timeZone) }
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        // Saturday=7 -> 0 days back; Sunday=1 -> 1 day back; ... Friday=6 -> 6 days back
        val daysBack = if (dayOfWeek == Calendar.SATURDAY) 0 else dayOfWeek
        cal.add(Calendar.DAY_OF_MONTH, -daysBack)
        return cal.timeInMillis
    }

    fun endOfPersianWeekMillis(epochMillis: Long, timeZone: TimeZone = TimeZone.getDefault()): Long {
        val start = startOfPersianWeekMillis(epochMillis, timeZone)
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = start
            add(Calendar.DAY_OF_MONTH, 6)
        }
        return endOfDayMillis(cal.timeInMillis, timeZone)
    }

    fun startOfJalaliMonthMillis(date: JalaliDate, timeZone: TimeZone = TimeZone.getDefault()): Long {
        return toEpochMillis(JalaliDate(date.year, date.month, 1), 0, 0, 0, timeZone)
    }

    fun endOfJalaliMonthMillis(date: JalaliDate, timeZone: TimeZone = TimeZone.getDefault()): Long {
        val len = jalaliMonthLength(date.year, date.month)
        return endOfDayMillis(toEpochMillis(JalaliDate(date.year, date.month, len), 12, 0, 0, timeZone), timeZone)
    }

    fun startOfJalaliYearMillis(year: Int, timeZone: TimeZone = TimeZone.getDefault()): Long {
        return toEpochMillis(JalaliDate(year, 1, 1), 0, 0, 0, timeZone)
    }

    fun endOfJalaliYearMillis(year: Int, timeZone: TimeZone = TimeZone.getDefault()): Long {
        val lastDay = jalaliMonthLength(year, 12)
        return endOfDayMillis(toEpochMillis(JalaliDate(year, 12, lastDay), 12, 0, 0, timeZone), timeZone)
    }

    val shortWeekdayLabels = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")
    val fullWeekdayLabels = listOf("شنبه", "یک‌شنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنج‌شنبه", "جمعه")

    /**
     * Returns 0 for شنبه (Saturday), 1 for یک‌شنبه (Sunday), ..., 6 for جمعه (Friday).
     */
    fun persianDayOfWeekIndex(epochMillis: Long, timeZone: TimeZone = TimeZone.getDefault()): Int {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = epochMillis }
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SATURDAY -> 0
            Calendar.SUNDAY -> 1
            Calendar.MONDAY -> 2
            Calendar.TUESDAY -> 3
            Calendar.WEDNESDAY -> 4
            Calendar.THURSDAY -> 5
            Calendar.FRIDAY -> 6
            else -> 0
        }
    }

    fun previousJalaliMonth(date: JalaliDate): JalaliDate {
        return if (date.month == 1) JalaliDate(date.year - 1, 12, 1)
        else JalaliDate(date.year, date.month - 1, 1)
    }

    fun nextJalaliMonth(date: JalaliDate): JalaliDate {
        return if (date.month == 12) JalaliDate(date.year + 1, 1, 1)
        else JalaliDate(date.year, date.month + 1, 1)
    }

    fun addDays(epochMillis: Long, days: Int, timeZone: TimeZone = TimeZone.getDefault()): Long {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = epochMillis
            add(Calendar.DAY_OF_MONTH, days)
        }
        return cal.timeInMillis
    }

    fun isJalaliLeapYear(jy: Int): Boolean {
        val (gy, gm, gd) = jalaliToGregorian(jy, 12, 30)
        return gregorianToJalali(gy, gm, gd) == JalaliDate(jy, 12, 30)
    }

    fun jalaliMonthLength(jy: Int, jm: Int): Int {
        return when {
            jm in 1..6 -> 31
            jm in 7..11 -> 30
            jm == 12 -> if (isJalaliLeapYear(jy)) 30 else 29
            else -> 30
        }
    }

    /**
     * Standard Kazimierz M. Borkowski / JDF Gregorian -> Jalali conversion algorithm.
     */
    fun gregorianToJalali(gyInput: Int, gm: Int, gd: Int): JalaliDate {
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gyInput + 1 else gyInput
        var days = 355666 + (365 * gyInput) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) +
            ((gy2 + 399) / 400) + gd + gdm[gm - 1]
        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + (days / 31)
            jd = 1 + (days % 31)
        } else {
            jm = 7 + ((days - 186) / 30)
            jd = 1 + ((days - 186) % 30)
        }
        return JalaliDate(jy, jm, jd)
    }

    /**
     * Standard Jalali -> Gregorian conversion algorithm.
     */
    fun jalaliToGregorian(jyInput: Int, jm: Int, jd: Int): Triple<Int, Int, Int> {
        val jy = jyInput + 1595
        var days = -355668 + (365 * jy) + ((jy / 33) * 8) + (((jy % 33) + 3) / 4) + jd +
            if (jm < 7) (jm - 1) * 31 else ((jm - 7) * 30) + 186
        var gy = 400 * (days / 146097)
        days %= 146097
        if (days > 36524) {
            gy += 100 * (--days / 36524)
            days %= 36524
            if (days >= 365) days++
        }
        gy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            gy += (days - 1) / 365
            days = (days - 1) % 365
        }
        var gd = days + 1
        val isGregLeap = (gy % 4 == 0 && gy % 100 != 0) || (gy % 400 == 0)
        val salA = intArrayOf(0, 31, if (isGregLeap) 29 else 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        var gm = 1
        while (gm <= 12 && gd > salA[gm]) {
            gd -= salA[gm]
            gm++
        }
        return Triple(gy, gm, gd)
    }
}
