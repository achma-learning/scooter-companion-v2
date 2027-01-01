package com.example.ui.components

import com.example.ui.i18n.AppLanguage
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object Formatters {
    /** Dates and numbers follow the language chosen in the app, not the phone's. */
    var language: AppLanguage = AppLanguage.DEFAULT
        set(value) {
            if (field == value) return
            field = value
            build()
        }

    private lateinit var locale: Locale
    private lateinit var shortDate: SimpleDateFormat
    private lateinit var dayMonth: SimpleDateFormat
    private lateinit var month: SimpleDateFormat
    private lateinit var numberFormat: NumberFormat

    init {
        build()
    }

    private fun build() {
        // Moroccan Arabic keeps Western digits.
        locale = when (language) {
            AppLanguage.EN -> Locale.ENGLISH
            AppLanguage.FR -> Locale.FRANCE
            AppLanguage.AR -> Locale("ar", "MA")
        }
        val dayFirst = language != AppLanguage.EN
        shortDate = SimpleDateFormat(if (dayFirst) "d MMM yyyy" else "MMM d, yyyy", locale)
        dayMonth = SimpleDateFormat(if (dayFirst) "d MMM" else "MMM d", locale)
        month = SimpleDateFormat("MMM", locale)
        numberFormat = NumberFormat.getNumberInstance(locale).apply { maximumFractionDigits = 0 }
    }

    fun date(millis: Long): String = shortDate.format(Date(millis))

    fun shortDate(millis: Long): String = dayMonth.format(Date(millis))

    /** Short name of a month, 0 = January. */
    fun month(index: Int): String = month.format(Calendar.getInstance().apply { clear(); set(2026, index, 1) }.time)

    /** Always formats with a space between currency symbol/code and amount (e.g. "MAD 14.09", "$ 1.37"). */
    fun currency(amount: Double, symbol: String): String =
        "$symbol ${String.format(locale, "%.2f", amount)}"

    /**
     * Formats per-unit fuel/energy price matching DailyFuels precision rule:
     * >= 100 -> 0 decimals, >= 10 -> 2 decimals, < 10 -> 3 decimals, with a space after the symbol.
     */
    fun fuelUnitPrice(amount: Double, symbol: String): String {
        val decimals = when {
            amount >= 100.0 -> 0
            amount >= 10.0 -> 2
            else -> 3
        }
        return "$symbol ${String.format(locale, "%.${decimals}f", amount)}"
    }

    fun odometer(km: Double, unit: String): String =
        "${numberFormat.format(km)} $unit"

    fun volume(liters: Double, unit: String): String =
        "${String.format(locale, "%.2f", liters)} $unit"

    fun consumption(per100: Double?, distanceUnit: String, volumeUnit: String): String {
        if (per100 == null || per100.isNaN() || per100.isInfinite()) return "—"
        return "${String.format(locale, "%.1f", per100)} $volumeUnit/100$distanceUnit"
    }
}
