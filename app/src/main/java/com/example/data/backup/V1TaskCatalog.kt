package com.example.data.backup

import com.example.data.catalog.MaintenanceGuideItem
import com.example.data.catalog.ScooterSpec
import com.example.data.local.MaintenanceCategory

/**
 * The maintenance jobs of Scooter Companion v1. Its save file stores ids ("engine-oil"); v2
 * tracks jobs by title, so each id is translated to the matching line of the scooter's own
 * guide when there is one, and to a job of its own (with v1's interval) when there isn't.
 */
internal data class V1Task(
    val id: String,
    val title: String,
    val category: MaintenanceCategory,
    val km: Int? = null,
    val months: Int? = null,
    /** v1's shorter Marrakech intervals for the Kymco Agility 50 4T. */
    val agilityKm: Int? = km,
    val agilityMonths: Int? = months,
    /** A guide title containing one of these is the same job. */
    val guide: List<String> = emptyList()
)

internal object V1TaskCatalog {
    private val tasks = listOf(
        V1Task("engine-oil", "Engine Oil Change", MaintenanceCategory.OIL_CHANGE, 3000, 6, 2000, 6, listOf("engine oil change")),
        V1Task("oil-screen", "Engine Oil Strainer", MaintenanceCategory.FILTER, 6000, null, 4000, null, listOf("strainer")),
        V1Task("oil-filter", "Oil Filter / Screen", MaintenanceCategory.FILTER, 6000, guide = listOf("strainer")),
        V1Task("gear-oil", "Transmission Gear Oil", MaintenanceCategory.OIL_CHANGE, 8000, null, 4000, null, listOf("gear oil")),
        // Cleaning a filter or a plug is not replacing it: only the replacement resets the guide's line.
        V1Task("air-filter-clean", "Air Filter Clean", MaintenanceCategory.FILTER, 3000, 3, 1000, 1),
        V1Task("air-filter-replace", "Air Filter Element", MaintenanceCategory.FILTER, 8000, null, 4000, null, listOf("air filter element", "air cleaner element", "air & cvt filters")),
        V1Task("cvt-foam", "CVT Intake Foam Filter", MaintenanceCategory.FILTER, 3000, null, 1000, null),
        V1Task("pilot-jet", "Carburetor Cleaning", MaintenanceCategory.GENERAL, 6000, guide = listOf("carburetor")),
        V1Task("carb-clean", "Carburetor Cleaning", MaintenanceCategory.GENERAL, 10000, guide = listOf("carburetor")),
        V1Task("throttle-body", "Throttle Body & Injector Clean", MaintenanceCategory.GENERAL, 12000),
        V1Task("fuel-filter", "Fuel Filter", MaintenanceCategory.FILTER, 6000, guide = listOf("fuel filter")),
        V1Task("plug-clean", "Spark Plug Read & Clean", MaintenanceCategory.SPARK_PLUG, 2000),
        V1Task("plug-replace", "Spark Plug", MaintenanceCategory.SPARK_PLUG, 8000, null, 5000, null, listOf("spark plug")),
        V1Task("valves", "Valve Clearance Check", MaintenanceCategory.GENERAL, 8000, null, 4000, null, listOf("valve clearance")),
        V1Task("coolant-level", "Coolant Level Check", MaintenanceCategory.GENERAL, null, 1),
        V1Task("coolant-replace", "Coolant Replacement", MaintenanceCategory.GENERAL, 20000, 24, guide = listOf("coolant")),
        V1Task("radiator-clean", "Radiator & Hoses Check", MaintenanceCategory.GENERAL, null, 6),
        V1Task("cvt-inspect", "CVT Belt & Roller Inspection", MaintenanceCategory.BELT, 6000, null, 5000, null, listOf("variator check")),
        V1Task("rollers", "Variator Rollers", MaintenanceCategory.BELT, 12000, null, 10000, null),
        V1Task("belt", "Drive Belt", MaintenanceCategory.BELT, 12000, null, 8000, null, listOf("drive belt")),
        V1Task("clutch", "Centrifugal Clutch Inspection", MaintenanceCategory.BELT, 12000, null, 10000, null),
        V1Task("throttle-cable", "Throttle Cable Lubrication", MaintenanceCategory.GENERAL, 6000, null, 5000, null),
        V1Task("brake-pads", "Brake Pads Inspection", MaintenanceCategory.BRAKES, 4000, null, 3000, null, listOf("brake pads", "brake system")),
        V1Task("brake-fluid", "Brake Fluid", MaintenanceCategory.BRAKES, 10000, 12, 8000, 12, listOf("brake fluid")),
        V1Task("caliper", "Brake Caliper Clean & Lube", MaintenanceCategory.BRAKES, 6000),
        V1Task("brake-system", "Full Brake System Inspection", MaintenanceCategory.BRAKES, 10000),
        V1Task("tyre-pressure", "Tire Pressure", MaintenanceCategory.TIRES, null, 1, guide = listOf("tire pressure", "tire tread")),
        V1Task("tyre-condition", "Tire Condition", MaintenanceCategory.TIRES, null, 1),
        V1Task("tyre-rear", "Rear Tire Replacement", MaintenanceCategory.TIRES, 12000, 60),
        V1Task("tyre-front", "Front Tire Replacement", MaintenanceCategory.TIRES, 18000, 60),
        V1Task("battery", "Battery Check", MaintenanceCategory.BATTERY, null, 3, 2000, null, listOf("battery")),
        V1Task("traction-battery", "Traction Battery & Charger Check", MaintenanceCategory.BATTERY, null, 6),
        V1Task("starter-brushes", "Starter Motor Brushes", MaintenanceCategory.GENERAL, 15000),
        V1Task("bolts", "Bolts & Fasteners", MaintenanceCategory.GENERAL, 8000, guide = listOf("bolts"))
    ).associateBy { it.id }

    /** An id from a newer v1 than this table still imports, named after the id itself. */
    fun find(id: String): V1Task = tasks[id] ?: V1Task(
        id = id,
        title = id.replace('-', ' ').replaceFirstChar { it.uppercase() },
        category = MaintenanceCategory.GENERAL
    )

    fun guideItem(task: V1Task, spec: ScooterSpec?): MaintenanceGuideItem? =
        spec?.maintenanceGuide?.firstOrNull { item -> task.guide.any { item.title.contains(it, ignoreCase = true) } }
}
