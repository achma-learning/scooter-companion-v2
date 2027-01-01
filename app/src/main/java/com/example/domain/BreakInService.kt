package com.example.domain

import com.example.data.local.MaintenanceTask
import com.example.data.local.ServiceRecord

/**
 * The break-in service happens once in a scooter's life. Its "interval" (300–1,000 km) is a
 * deadline, not a period, so it must not come due again every 300 km.
 */
object BreakInService {
    /** Past this mileage a missed break-in service can no longer be caught up. */
    private const val TOO_LATE_KM = 3000.0

    fun isBreakIn(title: String): Boolean = title.startsWith("Break-in", ignoreCase = true)

    fun isOver(odometerKm: Double, records: List<ServiceRecord>): Boolean =
        odometerKm > TOO_LATE_KM || records.any { r -> r.tasks.any(::isBreakIn) }

    fun isSettled(task: MaintenanceTask, odometerKm: Double, records: List<ServiceRecord>): Boolean =
        isBreakIn(task.title) && isOver(odometerKm, records)
}
