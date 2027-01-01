package com.example.domain

import java.util.Calendar
import java.util.TimeZone

/** Whole calendar days and months in the phone's time zone (minSdk 24, so no java.time). */
object CalendarDays {
    private const val DAY_MS = 24L * 60 * 60 * 1000
    private val UTC: TimeZone = TimeZone.getTimeZone("UTC")

    private fun local(millis: Long): Calendar = Calendar.getInstance().apply { timeInMillis = millis }

    /** The local calendar date as a day count, so clock changes never add or drop a day. */
    fun dayNumber(millis: Long): Long {
        val c = local(millis)
        val utc = Calendar.getInstance(UTC).apply {
            clear()
            set(c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH))
        }
        return Math.floorDiv(utc.timeInMillis, DAY_MS)
    }

    /** Days from [from] to [to]: 0 = same day, negative = [to] is in the past. */
    fun between(from: Long, to: Long): Int = (dayNumber(to) - dayNumber(from)).toInt()

    /** A calendar month as one comparable number: year × 12 + month (0-based). */
    fun monthKey(millis: Long): Int = local(millis).let { it.get(Calendar.YEAR) * 12 + it.get(Calendar.MONTH) }

    fun dayOfMonth(millis: Long): Int = local(millis).get(Calendar.DAY_OF_MONTH)

    fun daysInMonth(millis: Long): Int = local(millis).getActualMaximum(Calendar.DAY_OF_MONTH)

    fun addDays(millis: Long, days: Int): Long = local(millis).apply { add(Calendar.DAY_OF_MONTH, days) }.timeInMillis

    fun addMonths(millis: Long, months: Int): Long = local(millis).apply { add(Calendar.MONTH, months) }.timeInMillis

    /** Material's date picker speaks UTC midnight; keep the day it shows, at local noon. */
    fun fromPicker(utcMidnight: Long): Long {
        val day = Calendar.getInstance(UTC).apply { timeInMillis = utcMidnight }
        return Calendar.getInstance().apply {
            clear()
            set(day.get(Calendar.YEAR), day.get(Calendar.MONTH), day.get(Calendar.DAY_OF_MONTH), 12, 0, 0)
        }.timeInMillis
    }

    fun toPicker(millis: Long): Long = dayNumber(millis) * DAY_MS

    /** ISO "yyyy-MM-dd" → that day at local noon, far from both midnights; null if malformed. */
    fun fromIso(iso: String?): Long? {
        val m = Regex("""^(\d{4})-(\d{2})-(\d{2})""").find(iso ?: return null) ?: return null
        val (y, mo, d) = m.destructured
        return runCatching {
            Calendar.getInstance().apply {
                clear()
                isLenient = false
                set(y.toInt(), mo.toInt() - 1, d.toInt(), 12, 0, 0)
            }.timeInMillis
        }.getOrNull()
    }
}
