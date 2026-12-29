package com.example.ui.components

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Formatters {
    private val shortDate = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
    private val dayMonth = SimpleDateFormat("MMM d", Locale.getDefault())
    private val numberFormat = NumberFormat.getNumberInstance(Locale.getDefault()).apply {
        maximumFractionDigits = 0
    }

    fun date(millis: Long): String = shortDate.format(Date(millis))

    fun shortDate(millis: Long): String = dayMonth.format(Date(millis))

    /** Always formats with a space between currency symbol/code and amount (e.g. "MAD 14.09", "$ 1.37"). */
    fun currency(amount: Double, symbol: String): String =
        "$symbol ${String.format(Locale.getDefault(), "%.2f", amount)}"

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
        return "$symbol ${String.format(Locale.getDefault(), "%.${decimals}f", amount)}"
    }

    fun odometer(km: Double, unit: String): String =
        "${numberFormat.format(km)} $unit"

    fun volume(liters: Double, unit: String): String =
        "${String.format(Locale.getDefault(), "%.2f", liters)} $unit"

    fun consumption(per100: Double?, distanceUnit: String, volumeUnit: String): String {
        if (per100 == null || per100.isNaN() || per100.isInfinite()) return "—"
        return "${String.format(Locale.getDefault(), "%.1f", per100)} $volumeUnit/100$distanceUnit"
    }
}
