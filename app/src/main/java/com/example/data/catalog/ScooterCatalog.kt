package com.example.data.catalog

import androidx.annotation.DrawableRes
import com.example.R
import com.example.data.local.MaintenanceCategory

enum class PowertrainType {
    THERMAL,
    ELECTRIC
}

enum class ScooterBrand(
    val displayName: String,
    val country: String,
    val monogram: String,
    @DrawableRes val logoRes: Int? = null
) {
    KYMCO("Kymco", "Taiwan", "K", R.drawable.logo_kymco),
    SYM("SYM", "Taiwan", "SYM", R.drawable.logo_sym),
    HONDA("Honda", "Japan", "H", R.drawable.logo_honda),
    YAMAHA("Yamaha", "Japan", "Y", R.drawable.logo_yamaha),
    CFMOTO("CFMOTO", "China", "CF", R.drawable.logo_cfmoto),
    ZONTES("Zontes", "China", "Z", R.drawable.logo_zontes),
    YADEA("Yadea", "China", "Y", R.drawable.logo_brand_yadea),
    TAILG("TAILG", "China", "TG", null)
}

data class MaintenanceGuideItem(
    val title: String,
    val category: MaintenanceCategory,
    val intervalKm: Double?,
    val intervalDays: Int?,
    val action: String,
    val details: String
)

data class GearOilRecommendation(
    val productName: String,
    val brandName: String,
    val viscosity: String,
    val bottleVolumeMl: Int,
    val changeVolumeMl: Int,
    val fullVolumeMl: Int,
    val standardNote: String,
    val approxPriceMad: Double,
    val retailerName: String,
    val productUrl: String,
    val sku: String,
    val compatibilityNote: String
)

data class EngineOilRecommendation(
    val productName: String,
    val brandName: String,
    val oilType: String,
    val viscosity: String,
    val bottleVolumeMl: Int,
    val changeVolumeMl: Int,
    val maxVolumeMl: Int,
    val standardNote: String,
    val approxPriceMad: Double,
    val retailerName: String,
    val productUrl: String,
    val breakInNote: String,
    val compatibilityNote: String
)

data class ScooterSpec(
    val id: String,
    val brand: ScooterBrand,
    val model: String,
    val yearFrom: Int,
    val yearTo: Int,
    val engineCc: Int,
    val cooling: String,
    val tankCapacityLiters: Double,
    val engineOilCapacity: String,
    val engineOilSpec: String,
    val gearOilSpec: String,
    val sparkPlug: String,
    val frontTireSize: String,
    val rearTireSize: String,
    val tirePressureNote: String,
    val brakeFluidSpec: String = "DOT 4",
    val batterySpec: String = "",
    val fuseSpec: String = "",
    val powerTorque: String = "",
    val dimensionsWeight: String = "",
    val fuelRecommendation: String = "",
    val sourceLabel: String = "",
    val passportScheduleNote: String = "",
    val notes: String = "",
    val recommendedEngineOilProduct: EngineOilRecommendation? = null,
    val recommendedGearOilProduct: GearOilRecommendation? = null,
    @DrawableRes val blueprintRes: Int = R.drawable.img_scooter_specs_moto_1798487209440,
    @DrawableRes val heroImageRes: Int? = null,
    val powertrain: PowertrainType = PowertrainType.THERMAL,
    val motorPowerKw: Double? = null,
    val batteryVoltageV: Int? = null,
    val batteryCapacityAh: Int? = null,
    val batteryChemistry: String = "",
    val estimatedRangeKm: Int? = null,
    val chargeTimeHours: String = "",
    val maxSpeedKmh: Int? = null,
    val hasEfi: Boolean = false,
    val hasDualDiscAbs: Boolean = false,
    val hasTcs: Boolean = false,
    val hasHstc: Boolean = false,
    val maintenanceGuide: List<MaintenanceGuideItem>
) {
    val years: List<Int>
        get() = (yearTo downTo yearFrom).toList()

    val fullName: String
        get() = "${brand.displayName} $model"

    val isElectric: Boolean
        get() = powertrain == PowertrainType.ELECTRIC

    /** True when the scooter uses Electronic Fuel Injection (EFI). */
    val isEfi: Boolean
        get() = !isElectric && (
            hasEfi ||
                cooling.contains("EFI", ignoreCase = true) ||
                cooling.contains("injection", ignoreCase = true) ||
                notes.contains("EFI", ignoreCase = true)
            )

    /** True when the thermal engine uses liquid cooling. */
    val isLiquidCooled: Boolean
        get() = !isElectric && cooling.contains("liquid", ignoreCase = true)

    /** True when the scooter is equipped with front & rear disc brakes with ABS. */
    val isDualDiscAbs: Boolean
        get() = hasDualDiscAbs || (
            brakeFluidSpec.contains("ABS", ignoreCase = true) &&
                !brakeFluidSpec.contains("drum", ignoreCase = true)
            )

    /** True when the scooter includes Honda Selectable Torque Control (HSTC). */
    val isHstc: Boolean
        get() = hasHstc ||
            brakeFluidSpec.contains("HSTC", ignoreCase = true) ||
            notes.contains("HSTC", ignoreCase = true)

    /** True when the scooter includes Traction Control System (TCS). */
    val isTcs: Boolean
        get() = hasTcs ||
            brakeFluidSpec.contains("TCS", ignoreCase = true) ||
            notes.contains("TCS", ignoreCase = true)

    /** Morocco Cyclomoteur legal category: ≤ 50cc thermal OR ≤ 4 kW electric (≤ 45 km/h). */
    val isCyclomoteurCategory: Boolean
        get() = if (isElectric) {
            (motorPowerKw ?: 0.0) in 0.01..4.0
        } else {
            engineCc in 1..50
        }

    /** Nominal battery pack energy in kWh (V × Ah / 1000). */
    val batteryEnergyKwh: Double?
        get() {
            val v = batteryVoltageV ?: return null
            val ah = batteryCapacityAh ?: return null
            return if (v > 0 && ah > 0) (v * ah) / 1000.0 else null
        }

    /** Estimated Moroccan ONEE home charging cost per 100 km (at ~1.40 MAD/kWh). */
    val estimatedOneeCostPer100KmMad: Double?
        get() {
            val kwh = batteryEnergyKwh ?: return null
            val range = estimatedRangeKm?.takeIf { it > 0 } ?: return null
            return (kwh * 1.40 / range) * 100.0
        }

    /** Concise badge label for displacement or EV motor rating (e.g. "49cc" or "2.0 kW"). */
    val shortPowerLabel: String
        get() = if (isElectric) {
            val kw = motorPowerKw
            if (kw != null) String.format(java.util.Locale.US, "%.1f kW", kw) else "EV"
        } else {
            "${engineCc}cc"
        }

    /** Concise battery pack summary for EV models (e.g. "72V 38Ah (2.74 kWh) • Graphene"). */
    val batteryPackSummary: String
        get() = buildString {
            if (batteryVoltageV != null && batteryCapacityAh != null) {
                append("${batteryVoltageV}V ${batteryCapacityAh}Ah")
            }
            batteryEnergyKwh?.let { kwh ->
                if (isNotEmpty()) append(" ")
                append(String.format(java.util.Locale.US, "(%.2f kWh)", kwh))
            }
            if (batteryChemistry.isNotBlank()) {
                if (isNotEmpty()) append(" • ")
                append(batteryChemistry)
            }
        }

    /** Concise manufacturer oil viscosity & transmission drive note for thermal models without a product card. */
    val oilAndTransmissionSummary: String
        get() = if (isElectric) {
            "Electric hub-motor drivetrain — no engine oil, transmission oil, spark plug, air filter, or CVT drive belt required."
        } else {
            buildString {
                append("Oil spec: $engineOilSpec ($engineOilCapacity). ")
                append("Transmission: $gearOilSpec. ")
                append("General rule: 10W-40 is the default viscosity unless the manufacturer specifies otherwise (e.g. Honda uses 10W-30). Always verify against your owner's manual.")
            }
        }
}

object ScooterCatalog {

    private const val IPONE_R4000_SCOOT_10W40_URL = "https://culturemoto.ma/product/r4000-scoot-10w40-1l-15/"
    private const val IPONE_R4000_RS_10W40_URL = "https://culturemoto.ma/product/r4000-rs-10w40-1l-15/"
    private const val IPONE_R4000_RS_10W30_URL = "https://culturemoto.ma/product/r4000-rs-10w30-1l-15/"
    private const val IPONE_TRANSCOOT_125ML_URL = "https://culturemoto.ma/product/transcoot-125ml-25/"
    private const val IPONE_TRANS4_80W90_URL = "https://culturemoto.ma/product/trans-4-80-90-1l-15/"
    private const val IPONE_TRANS4_80W140_URL = "https://culturemoto.ma/product/trans-4-80-140-1l-15/"

    private fun iponeR4000Scoot10w40(
        changeVolumeMl: Int,
        maxVolumeMl: Int,
        breakInNote: String,
        compatibilityNote: String
    ) = EngineOilRecommendation(
        productName = "IPONE R4000 Scoot 10W-40 (1 L)",
        brandName = "IPONE",
        oilType = "Semi-synthetic 4T scooter oil",
        viscosity = "SAE 10W-40",
        bottleVolumeMl = 1000,
        changeVolumeMl = changeVolumeMl,
        maxVolumeMl = maxVolumeMl,
        standardNote = "JASO MB • API SL / SP (dry-clutch CVT)",
        approxPriceMad = 91.0,
        retailerName = "Culture Moto Maroc",
        productUrl = IPONE_R4000_SCOOT_10W40_URL,
        breakInNote = breakInNote,
        compatibilityNote = compatibilityNote
    )

    private fun iponeR4000Rs10w40(
        changeVolumeMl: Int,
        maxVolumeMl: Int,
        breakInNote: String,
        compatibilityNote: String
    ) = EngineOilRecommendation(
        productName = "IPONE R4000 RS 10W-40 (1 L)",
        brandName = "IPONE",
        oilType = "Ester semi-synthetic 4T oil",
        viscosity = "SAE 10W-40",
        bottleVolumeMl = 1000,
        changeVolumeMl = changeVolumeMl,
        maxVolumeMl = maxVolumeMl,
        standardNote = "API SM / JASO MA2 • High-temp urban & touring protection",
        approxPriceMad = 100.0,
        retailerName = "Culture Moto Maroc",
        productUrl = IPONE_R4000_RS_10W40_URL,
        breakInNote = breakInNote,
        compatibilityNote = compatibilityNote
    )

    private fun iponeR4000Rs10w30(
        changeVolumeMl: Int,
        maxVolumeMl: Int,
        breakInNote: String,
        compatibilityNote: String
    ) = EngineOilRecommendation(
        productName = "IPONE R4000 RS 10W-30 (1 L)",
        brandName = "IPONE",
        oilType = "Ester semi-synthetic 4T oil (Honda 10W-30 spec)",
        viscosity = "SAE 10W-30",
        bottleVolumeMl = 1000,
        changeVolumeMl = changeVolumeMl,
        maxVolumeMl = maxVolumeMl,
        standardNote = "SAE 10W-30 • Matches Honda factory viscosity",
        approxPriceMad = 100.0,
        retailerName = "Culture Moto Maroc",
        productUrl = IPONE_R4000_RS_10W30_URL,
        breakInNote = breakInNote,
        compatibilityNote = compatibilityNote
    )

    private fun iponeTranscoot125ml(
        changeVolumeMl: Int,
        fullVolumeMl: Int,
        compatibilityNote: String
    ) = GearOilRecommendation(
        productName = "IPONE Transcoot 80W-90 (125 ml)",
        brandName = "IPONE",
        viscosity = "SAE 80W-90",
        bottleVolumeMl = 125,
        changeVolumeMl = changeVolumeMl,
        fullVolumeMl = fullVolumeMl,
        standardNote = if (changeVolumeMl > 125) "API GL-5 (buy 2 tubes — $changeVolumeMl ml needed)" else "API GL-5 (single-dose scooter gear oil)",
        approxPriceMad = 47.0,
        retailerName = "Culture Moto Maroc",
        productUrl = IPONE_TRANSCOOT_125ML_URL,
        sku = "800200",
        compatibilityNote = compatibilityNote
    )

    private fun iponeTrans4_80w140(
        changeVolumeMl: Int,
        fullVolumeMl: Int,
        compatibilityNote: String
    ) = GearOilRecommendation(
        productName = "IPONE Trans 4 80W-140 (1 L)",
        brandName = "IPONE",
        viscosity = "SAE 80W-140",
        bottleVolumeMl = 1000,
        changeVolumeMl = changeVolumeMl,
        fullVolumeMl = fullVolumeMl,
        standardNote = "API GL-5 • Heavy-duty hypoid gear oil (covers ~6–8 changes)",
        approxPriceMad = 140.0,
        retailerName = "Culture Moto Maroc",
        productUrl = IPONE_TRANS4_80W140_URL,
        sku = "800238",
        compatibilityNote = compatibilityNote
    )

    private fun iponeTrans4_80w90(
        changeVolumeMl: Int,
        fullVolumeMl: Int,
        compatibilityNote: String
    ) = GearOilRecommendation(
        productName = "IPONE Trans 4 80W-90 (1 L)",
        brandName = "IPONE",
        viscosity = "SAE 80W-90",
        bottleVolumeMl = 1000,
        changeVolumeMl = changeVolumeMl,
        fullVolumeMl = fullVolumeMl,
        standardNote = "API GL-5 • Workshop 1 L bottle (multi-change value)",
        approxPriceMad = 111.0,
        retailerName = "Culture Moto Maroc",
        productUrl = IPONE_TRANS4_80W90_URL,
        sku = "800235",
        compatibilityNote = compatibilityNote
    )

    private fun kymcoStandardGuide(
        oilIntervalKm: Double,
        isLiquidCooled: Boolean,
        sparkSpec: String,
        oilNote: String,
        gearNote: String
    ): List<MaintenanceGuideItem> = buildList {
        add(MaintenanceGuideItem("Break-in Service", MaintenanceCategory.GENERAL, 500.0, 30, "First Service", "Initial engine & gear oil change, check fasteners & idle"))
        add(MaintenanceGuideItem("Engine Oil Change", MaintenanceCategory.OIL_CHANGE, oilIntervalKm, 180, "Replace", oilNote))
        add(MaintenanceGuideItem("Transmission Gear Oil", MaintenanceCategory.OIL_CHANGE, 5000.0, 365, "Replace", gearNote))
        add(MaintenanceGuideItem("Air Filter Element", MaintenanceCategory.FILTER, 6000.0, 365, "Clean / Replace", "Clean every 2,000 km; replace sooner in dusty cities"))
        add(MaintenanceGuideItem("Spark Plug", MaintenanceCategory.SPARK_PLUG, 8000.0, 365, "Replace", sparkSpec))
        add(MaintenanceGuideItem("Valve Clearance Check", MaintenanceCategory.GENERAL, 6000.0, 365, "Inspect", "Check and adjust intake/exhaust valve clearance"))
        add(MaintenanceGuideItem("Drive Belt & Rollers", MaintenanceCategory.BELT, 15000.0, 730, "Replace", "Inspect wear every 5,000 km; replace belt & rollers together"))
        add(MaintenanceGuideItem("Brake Pads & Discs", MaintenanceCategory.BRAKES, 5000.0, 180, "Inspect", "Check pad thickness and disc wear; replace DOT 4 fluid every 2 years"))
        add(MaintenanceGuideItem("Tire Tread & Pressure", MaintenanceCategory.TIRES, 4000.0, 90, "Inspect", "Verify cold pressure weekly and check tread depth"))
        if (isLiquidCooled) {
            add(MaintenanceGuideItem("Coolant Flush", MaintenanceCategory.GENERAL, 15000.0, 730, "Replace", "Check reservoir level monthly; flush radiator coolant every 2 years"))
        }
    }

    private fun sym50ccDetailedGuide(
        oilNote: String,
        gearNote: String,
        brakeNote: String,
        tireNote: String
    ): List<MaintenanceGuideItem> = listOf(
        MaintenanceGuideItem(
            "Break-in Service (300 km)",
            MaintenanceCategory.GENERAL,
            300.0,
            30,
            "First Service",
            "Mandatory 300 km break-in: drain engine oil & gear oil, clean oil mesh strainer, inspect fasteners & idle speed. Keep below 35–40 km/h during first 1,000 km."
        ),
        MaintenanceGuideItem(
            "1,000 km Break-in Check",
            MaintenanceCategory.GENERAL,
            1000.0,
            60,
            "Inspect",
            "Follow-up break-in check at 1,000 km: verify engine oil level, brake lever free play, steering play, and valve noise."
        ),
        MaintenanceGuideItem(
            "Engine Oil Change",
            MaintenanceCategory.OIL_CHANGE,
            2500.0,
            180,
            "Replace",
            "$oilNote Every 2,000–3,000 km (use 2,000 km in hot Moroccan city traffic); always clean the mesh oil strainer."
        ),
        MaintenanceGuideItem(
            "Transmission Gear Oil",
            MaintenanceCategory.OIL_CHANGE,
            5000.0,
            365,
            "Replace",
            "$gearNote First change at 300 km, then every 5,000 km on level ground using center stand."
        ),
        MaintenanceGuideItem(
            "Air Filter Element",
            MaintenanceCategory.FILTER,
            3000.0,
            180,
            "Clean / Replace",
            "Clean filter element every 3,000 km and replace every 6,000 km (sooner on dusty Moroccan boulevards)."
        ),
        MaintenanceGuideItem(
            "Spark Plug",
            MaintenanceCategory.SPARK_PLUG,
            8000.0,
            365,
            "Replace",
            "NGK CR7HSA (0.6–0.7 mm electrode gap). Inspect & clean every 4,000 km; replace at 8,000 km."
        ),
        MaintenanceGuideItem(
            "Valve Clearance Check",
            MaintenanceCategory.GENERAL,
            6000.0,
            365,
            "Inspect / Adjust",
            "Intake & exhaust valve clearance: 0.08–0.12 mm (cold engine). Essential for smooth idle, easy cold starts, and low fuel use."
        ),
        MaintenanceGuideItem(
            "Drive Belt & Rollers",
            MaintenanceCategory.BELT,
            12000.0,
            730,
            "Replace",
            "Inspect CVT drive belt width, variator rollers, and clutch shoes at 6,000 km; replace belt & rollers together at 12,000 km."
        ),
        MaintenanceGuideItem(
            "Brake Pads & DOT 4 Fluid",
            MaintenanceCategory.BRAKES,
            5000.0,
            180,
            "Inspect / Flush",
            "$brakeNote Replace DOT 4 hydraulic brake fluid every 2 years."
        ),
        MaintenanceGuideItem(
            "Tire Pressure & Tread",
            MaintenanceCategory.TIRES,
            3000.0,
            90,
            "Inspect",
            "$tireNote Check cold tire pressure weekly and inspect tread wear & valve stems."
        )
    )

    private fun electricScooterGuide(
        chemistry: String,
        tireNote: String,
        brakeNote: String
    ): List<MaintenanceGuideItem> = listOf(
        MaintenanceGuideItem(
            "Battery Health & Cell Balancing",
            MaintenanceCategory.BATTERY,
            3000.0,
            90,
            "Inspect / Balance",
            "$chemistry pack: keep daily charge between 20–80% for maximum cycle life, perform one full 100% balance charge monthly, and never charge a hot battery right after a summer ride."
        ),
        MaintenanceGuideItem(
            "Tire Pressure & Tread",
            MaintenanceCategory.TIRES,
            2000.0,
            60,
            "Inspect",
            "$tireNote Under-inflated tires cut EV range by 10–15% and increase hub-motor heat; verify cold pressure weekly."
        ),
        MaintenanceGuideItem(
            "Brake Pads & DOT 4 Fluid",
            MaintenanceCategory.BRAKES,
            4000.0,
            180,
            "Inspect / Flush",
            "$brakeNote Inspect pad thickness & rotors regularly; flush DOT 4 hydraulic brake fluid every 2 years."
        ),
        MaintenanceGuideItem(
            "Charger, Port & Controller Check",
            MaintenanceCategory.BATTERY,
            5000.0,
            180,
            "Inspect",
            "Inspect charging socket pins, charger cable & cooling fan, main circuit breaker, and waterproof controller connectors for dust, heat discoloration, or moisture."
        ),
        MaintenanceGuideItem(
            "Steering Bearings, Forks & Shocks",
            MaintenanceCategory.GENERAL,
            6000.0,
            365,
            "Inspect / Tighten",
            "Check steering head bearing play, front fork seals, rear shock mounts, kickstand switch, and hub-motor axle nut torque."
        )
    )

    private fun symStandardGuide(
        oilIntervalKm: Double,
        isLiquidCooled: Boolean,
        oilNote: String,
        gearNote: String
    ): List<MaintenanceGuideItem> = buildList {
        add(MaintenanceGuideItem("Break-in Service", MaintenanceCategory.GENERAL, 300.0, 30, "First Service", "Initial oil change, bolt torque check & idle tune"))
        add(MaintenanceGuideItem("Engine Oil Change", MaintenanceCategory.OIL_CHANGE, oilIntervalKm, 180, "Replace", oilNote))
        add(MaintenanceGuideItem("Transmission Gear Oil", MaintenanceCategory.OIL_CHANGE, 5000.0, 365, "Replace", gearNote))
        add(MaintenanceGuideItem("Air Filter Element", MaintenanceCategory.FILTER, 4000.0, 365, "Clean / Replace", "Inspect every 1,000 km; replace sooner in dusty urban rides"))
        add(MaintenanceGuideItem("Spark Plug", MaintenanceCategory.SPARK_PLUG, 8000.0, 365, "Replace", "Inspect every 3,000 km; check electrode gap"))
        add(MaintenanceGuideItem("Drive Belt & Rollers", MaintenanceCategory.BELT, 12000.0, 730, "Replace", "Inspect every 5,000–6,000 km; replace belt & variator rollers"))
        add(MaintenanceGuideItem("Brake Pads & Fluid", MaintenanceCategory.BRAKES, 6000.0, 365, "Inspect", "Replace DOT 4 brake fluid every 2 years"))
        if (isLiquidCooled) {
            add(MaintenanceGuideItem("Radiator Coolant", MaintenanceCategory.GENERAL, 15000.0, 730, "Replace", "Inspect level regularly; flush every 2 years"))
        }
    }

    private fun hondaScooterGuide(
        oilIntervalKm: Double,
        beltIntervalKm: Double,
        sparkIntervalKm: Double,
        airFilterKm: Double,
        oilNote: String,
        isChainDrive: Boolean = false
    ): List<MaintenanceGuideItem> = buildList {
        add(MaintenanceGuideItem("Break-in Service", MaintenanceCategory.GENERAL, 1000.0, 60, "First Service", "Initial oil & inspection of fasteners and brakes"))
        add(MaintenanceGuideItem("Engine Oil Change", MaintenanceCategory.OIL_CHANGE, oilIntervalKm, 365, "Replace", oilNote))
        if (isChainDrive) {
            add(MaintenanceGuideItem("Drive Chain Lube & Slack", MaintenanceCategory.BELT, 1000.0, 60, "Clean / Lube", "Clean, lubricate, and check chain tension regularly"))
        } else {
            add(MaintenanceGuideItem("V-Belt / Drive Belt", MaintenanceCategory.BELT, beltIntervalKm, 1095, "Replace", "Inspect at half interval; replace belt & rollers on schedule"))
        }
        add(MaintenanceGuideItem("Air Cleaner Element", MaintenanceCategory.FILTER, airFilterKm, 730, "Replace", "Replace viscous paper filter; do not blow with compressed air"))
        add(MaintenanceGuideItem("Spark Plug", MaintenanceCategory.SPARK_PLUG, sparkIntervalKm, 730, "Replace", "Inspect electrode wear and gap"))
        add(MaintenanceGuideItem("Brake Fluid", MaintenanceCategory.BRAKES, null, 730, "Replace", "Flush DOT 4 brake fluid every 2 years"))
        add(MaintenanceGuideItem("Radiator Coolant", MaintenanceCategory.GENERAL, 36000.0, 1095, "Replace", "Replace ethylene-glycol coolant every 3 years"))
    }

    private fun yamahaScooterGuide(
        oilIntervalKm: Double,
        beltIntervalKm: Double,
        airFilterKm: Double,
        oilNote: String
    ): List<MaintenanceGuideItem> = listOf(
        MaintenanceGuideItem("Break-in Service", MaintenanceCategory.GENERAL, 1000.0, 60, "First Service", "Change initial engine & gear oil; check bolts"),
        MaintenanceGuideItem("Engine Oil Change", MaintenanceCategory.OIL_CHANGE, oilIntervalKm, 365, "Replace", oilNote),
        MaintenanceGuideItem("Final Gear Oil", MaintenanceCategory.OIL_CHANGE, 20000.0, 730, "Replace", "Initial change at 1,000 km, then every 20,000 km"),
        MaintenanceGuideItem("Air & CVT Filters", MaintenanceCategory.FILTER, airFilterKm, 730, "Clean / Replace", "Clean every 5,000 km; replace elements on schedule"),
        MaintenanceGuideItem("Spark Plug", MaintenanceCategory.SPARK_PLUG, 12000.0, 730, "Replace", "Inspect and clean every 4,000–6,000 km"),
        MaintenanceGuideItem("Drive Belt & Rollers", MaintenanceCategory.BELT, beltIntervalKm, 1095, "Replace", "Inspect every 10,000 km for cracks or glazing"),
        MaintenanceGuideItem("Brake Fluid", MaintenanceCategory.BRAKES, null, 730, "Replace", "Flush DOT 4 brake fluid every 2 years")
    )

    private fun zontesScooterGuide(
        oilIntervalKm: Double,
        oilNote: String
    ): List<MaintenanceGuideItem> = listOf(
        MaintenanceGuideItem("Break-in Service", MaintenanceCategory.GENERAL, 1000.0, 30, "First Service", "Initial oil change, filter screen clean & fastener check"),
        MaintenanceGuideItem("Engine Oil Change", MaintenanceCategory.OIL_CHANGE, oilIntervalKm, 365, "Replace", oilNote),
        MaintenanceGuideItem("Air Filter Element", MaintenanceCategory.FILTER, 8000.0, 365, "Clean / Replace", "Inspect at every 4,000 km service"),
        MaintenanceGuideItem("Valve Clearance Check", MaintenanceCategory.GENERAL, 10000.0, 730, "Inspect", "Check intake/exhaust clearances around 10,000 km"),
        MaintenanceGuideItem("Drive Belt & CVT", MaintenanceCategory.BELT, 16000.0, 730, "Replace", "Inspect belt wear & clean CVT dust regularly"),
        MaintenanceGuideItem("Brake Fluid", MaintenanceCategory.BRAKES, 20000.0, 730, "Replace", "Replace DOT 4 brake fluid every 2 years")
    )

    val allModels: List<ScooterSpec> = listOf(
        // ==================== KYMCO (8) ====================
        ScooterSpec(
            id = "kymco_agility_50",
            brand = ScooterBrand.KYMCO,
            model = "Agility 50 4T (12\")",
            yearFrom = 2006,
            yearTo = 2026,
            engineCc = 49,
            blueprintRes = R.drawable.img_blueprint_kymco_agility_50_1798643054977,
            heroImageRes = R.drawable.img_hero_kymco_agility_50_1798745818520,
            cooling = "Air-cooled 4T (OHC)",
            tankCapacityLiters = 5.0,
            engineOilCapacity = "0.7 L change (0.85 L full • Passport max 0.9 L)",
            engineOilSpec = "SAE 15W-40 API SF/SG (Passport: 15W-50 early → 10W-40 JASO from 5,000 km)",
            gearOilSpec = "0.10 L change / 0.11 L full • SAE 90 (Passport: 80W-90 JASO)",
            sparkPlug = "CHAMPION P-RZ9HC (0.6–0.7 mm) • Passport 4T: NGK CR7HS",
            frontTireSize = "120/70-12",
            rearTireSize = "130/70-12",
            tirePressureNote = "Front 1.75 kg/cm² • Rear 2.0 / 2.25 kg/cm² (max 2.50 kg/cm²)",
            brakeFluidSpec = "DOT 4 (Front Disc / Rear Drum)",
            batterySpec = "12V 4Ah (closed maintenance-free)",
            fuseSpec = "7A main (specs table p.40) • 10A ignition switch (p.31)",
            powerTorque = "2.6 kW @ 7,500 rpm • 0.35 kg·m @ 7,000 rpm • Idle 1,700 rpm",
            dimensionsWeight = "1830 × 690 × 1130 mm • Wheelbase 1325 mm • 92.5 kg dry (max 150 kg)",
            fuelRecommendation = "Unleaded #92 or #95 (no additives) • Rated < 2 L / 100 km",
            sourceLabel = "Seller's Kymco Agility 50 Driver's Manual (OCR) & Kymco Maroc Passport",
            passportScheduleNote = "Kymco Maroc 4-year unlimited-km warranty requires service at 300, 1,000, then every 2,000 km (stamps to 43,000 km). Keep under 30 km/h during first 1,000 km break-in. Max rear carrier 5 kg / under-seat 5 kg.",
            notes = "49.5 cc (39 × 41.4 mm, 11:1 compression), CDI ignition, electric (max 5s crank) + kick start, warm up 2–3 min, dry multi-mass CVT clutch, AICV catalytic exhaust. Don't pressure-wash rubber wire covers.",
            recommendedEngineOilProduct = EngineOilRecommendation(
                productName = "IPONE R4000 Scoot 10W-40 (1 L)",
                brandName = "IPONE",
                oilType = "Semi-synthetic 4T scooter oil",
                viscosity = "SAE 10W-40",
                bottleVolumeMl = 1000,
                changeVolumeMl = 700,
                maxVolumeMl = 850,
                standardNote = "JASO MB • API SL / SP (dry-clutch CVT)",
                approxPriceMad = 91.0,
                retailerName = "Culture Moto (Kymco Maroc)",
                productUrl = "https://culturemoto.ma/product/r4000-scoot-10w40-1l-15/",
                breakInNote = "Seller's Driver's Manual specifies SAE 15W-40 API SF/SG (700 ml exchange / 850 ml full). Kymco Maroc warranty passport lists 15W-50 during early break-in, then 10W-40 JASO from 5,000 km (max 900 ml).",
                compatibilityNote = "Kymco Maroc's passport prints \"KYMCO Préconise IPONE\" and specifies 10W-40 JASO from 5,000 km. R4000 Scoot is semi-synthetic, JASO MB (for dry-clutch automatic scooters), and API SL/SP (exceeds SF/SG)."
            ),
            recommendedGearOilProduct = GearOilRecommendation(
                productName = "IPONE Transcoot 80W-90 (125 ml)",
                brandName = "IPONE",
                viscosity = "SAE 80W-90",
                bottleVolumeMl = 125,
                changeVolumeMl = 100,
                fullVolumeMl = 110,
                standardNote = "API GL-5 (mineral scooter gear oil)",
                approxPriceMad = 47.0,
                retailerName = "Culture Moto (Kymco Maroc)",
                productUrl = "https://culturemoto.ma/product/transcoot-125ml-25/",
                sku = "800200",
                compatibilityNote = "Kymco Maroc's passport prints \"KYMCO Préconise IPONE\" and 80W-90 gear oil (JASO listed in passport; Transcoot is API GL-5), matching your owner's manual SAE 90 / 0.10 L spec."
            ),
            maintenanceGuide = listOf(
                MaintenanceGuideItem("Break-in Service", MaintenanceCategory.GENERAL, 300.0, 30, "First Service", "Initial engine & gear oil change, clean oil strainer, tighten bolts & nuts. Keep speed below 30 km/h for first 1,000 km."),
                MaintenanceGuideItem("Engine Oil Change", MaintenanceCategory.OIL_CHANGE, 2000.0, 180, "Replace", "At 300, 1,000, then every 2,000 km (p.38 emission tip: every 1,000 km). Check dipstick every 1,000 km (warm engine off 20–30 s, insert without screwing in). 0.7 L change / 0.85 L full SAE 15W-40 API SF/SG (Passport: 15W-50 early → 10W-40 JASO from 5,000 km). Recommended: IPONE R4000 Scoot 10W-40 (1 L, ~91 MAD — fill 700 ml only)."),
                MaintenanceGuideItem("Engine Oil Strainer", MaintenanceCategory.FILTER, 4000.0, 365, "Clean", "Clean oil strainer screen at 300, 3,000, 7,000, and 11,000 km (every 4,000 km)."),
                MaintenanceGuideItem("Transmission Gear Oil", MaintenanceCategory.OIL_CHANGE, 5000.0, 365, "Replace", "0.10 L exchange / 0.11 L full SAE 90 at 300, 1,000, then every 5,000 km (p.33: wait 2–3 min on main stand on level ground, fill to lower edge of check-bolt hole). Maroc Passport: every 2,000 km (80W-90). Recommended: IPONE Transcoot 80W-90 (125 ml, ~47 MAD — fill 100 ml only)."),
                MaintenanceGuideItem("Air Cleaner Element", MaintenanceCategory.FILTER, 2000.0, 180, "Clean / Replace", "Clean every 1,000 km, replace every 2,000 km (more often in dusty areas). Never wash wet paper element with oil or solvent."),
                MaintenanceGuideItem("Spark Plug", MaintenanceCategory.SPARK_PLUG, 5000.0, 365, "Clean / Replace", "CHAMPION P-RZ9HC (Passport 4T: NGK CR7HS), gap 0.6–0.7 mm. Clean every 2,000 km; replace every 5,000 km."),
                MaintenanceGuideItem("Valve Clearance Check", MaintenanceCategory.GENERAL, 4000.0, 365, "Adjust", "Manual: adjust every 4,000 km. Maroc Passport: check compression & valves starting 5,000 km."),
                MaintenanceGuideItem("Carburetor Inspection", MaintenanceCategory.GENERAL, 4000.0, 365, "Inspect / Adjust", "Inspect & adjust idle (1,700 rpm) at 3,000, 7,000, 11,000 km (every 4,000 km)."),
                MaintenanceGuideItem("Fuel Filter Screen", MaintenanceCategory.FILTER, 8000.0, 730, "Replace", "Manual: replace every 8,000 km. Maroc Passport: inspect at 5,000/7,000/11,000 km, replace at 9,000 km."),
                MaintenanceGuideItem("Brake System & Free Play", MaintenanceCategory.BRAKES, 4000.0, 180, "Inspect / Adjust", "Inspect front disc & rear drum pads/shoes at 300, 3,000, 7,000, 11,000 km. Rear brake lever free play: 1–2 cm."),
                MaintenanceGuideItem("Brake Fluid Flush", MaintenanceCategory.BRAKES, 10000.0, 365, "Replace", "Seller's manual p.35: replace DOT 4 at 10,000 km or every year (Maroc Passport: every 2 years). Protect painted surfaces with towels; never mix brands."),
                MaintenanceGuideItem("Battery Charge & Terminals", MaintenanceCategory.BATTERY, 2000.0, 180, "Inspect", "12V 4Ah sealed maintenance-free battery (never open cap or add water); inspect every 2,000 km, disconnect (−) first / connect (+) first, and apply thin grease to clean terminals."),
                MaintenanceGuideItem("Tire Pressure & Tread", MaintenanceCategory.TIRES, 4000.0, 90, "Inspect", "Front 1.75 kg/cm² • Rear 2.0 kg/cm² (1 rider) / 2.25 kg/cm² (2 riders). Never exceed 2.50 kg/cm²."),
                MaintenanceGuideItem("Clutch & Variator Check", MaintenanceCategory.BELT, 3000.0, 365, "Inspect", "Seller's manual p.39: check/adjust clutch at 300, 3,000, 7,000, and 11,000 km. Maroc Passport: inspect clutch & variator every service starting 3,000 km."),
                MaintenanceGuideItem("Bolts, Nuts & Steering", MaintenanceCategory.GENERAL, 8000.0, 365, "Tighten / Grease", "Tighten at 300 km; inspect bolts/nuts every 8,000 km. Passport: check & grease steering bearings every service.")
            )
        ),
        ScooterSpec(
            id = "kymco_agility_city_125",
            brand = ScooterBrand.KYMCO,
            model = "Agility City 125",
            yearFrom = 2014,
            yearTo = 2026,
            engineCc = 125,
            cooling = "Air-cooled",
            tankCapacityLiters = 7.0,
            engineOilCapacity = "0.8 L (change) / 0.9 L (max per Passport)",
            engineOilSpec = "SAE 15W-50 early → 10W-40 JASO from 5,000 km",
            gearOilSpec = "0.18–0.19 L • SAE 80W-90 JASO",
            sparkPlug = "NGK CR7HS / CR7HSA (0.6–0.7 mm)",
            frontTireSize = "100/80-16",
            rearTireSize = "120/80-14",
            tirePressureNote = "Front ~2.0 bar • Rear ~2.25 bar",
            sourceLabel = "Updated with Kymco Maroc Service Passport 4T table",
            passportScheduleNote = "Kymco Maroc Passport (City 125 4T): oil & gear oil every 2,000 km (after 300 & 1,000 km), air filter clean/replace at 3,000/5,000/9,000 km, spark plug CR7HS check 5,000 & replace 7,000 km, valves every 5,000 km, DOT 4 every 2 years.",
            notes = "High-wheel city commuter; verify rear tire 14\" vs 16\" by year.",
            recommendedEngineOilProduct = EngineOilRecommendation(
                productName = "IPONE R4000 Scoot 10W-40 (1 L)",
                brandName = "IPONE",
                oilType = "Semi-synthetic 4T scooter oil",
                viscosity = "SAE 10W-40",
                bottleVolumeMl = 1000,
                changeVolumeMl = 800,
                maxVolumeMl = 900,
                standardNote = "JASO MB • API SL / SP (dry-clutch CVT)",
                approxPriceMad = 91.0,
                retailerName = "Culture Moto (Kymco Maroc)",
                productUrl = "https://culturemoto.ma/product/r4000-scoot-10w40-1l-15/",
                breakInNote = "Use 10W-40 JASO from 5,000 km onward (15W-50 listed for early revisions before 5,000 km).",
                compatibilityNote = "Listed on Kymco Maroc's 4T passport header (\"KYMCO Préconise IPONE\" — 10W-40 JASO). Fill 800 ml (max 900 ml) and check the dipstick."
            ),
            recommendedGearOilProduct = GearOilRecommendation(
                productName = "IPONE Transcoot 80W-90 (125 ml)",
                brandName = "IPONE",
                viscosity = "SAE 80W-90",
                bottleVolumeMl = 125,
                changeVolumeMl = 180,
                fullVolumeMl = 190,
                standardNote = "API GL-5 (buy 2 tubes — 180 ml needed)",
                approxPriceMad = 47.0,
                retailerName = "Culture Moto (Kymco Maroc)",
                productUrl = "https://culturemoto.ma/product/transcoot-125ml-25/",
                sku = "800200",
                compatibilityNote = "City 125 requires ~180 ml gear oil (2× 125 ml tubes needed). Verify exact capacity stamped on your gearbox case."
            ),
            maintenanceGuide = kymcoStandardGuide(
                oilIntervalKm = 2000.0,
                isLiquidCooled = false,
                sparkSpec = "NGK CR7HS / CR7HSA • gap 0.6–0.7 mm",
                oilNote = "0.8 L (max 0.9 L) SAE 15W-50 early → 10W-40 JASO from 5,000 km; clean mesh strainer screen",
                gearNote = "0.18–0.19 L SAE 80W-90 JASO gear oil (Passport: every 2,000 km)"
            )
        ),
        ScooterSpec(
            id = "kymco_agility_125",
            brand = ScooterBrand.KYMCO,
            model = "Agility 125",
            yearFrom = 2010,
            yearTo = 2025,
            engineCc = 125,
            blueprintRes = R.drawable.img_blueprint_kymco_agility_50_1798643054977,
            cooling = "Air-cooled",
            tankCapacityLiters = 6.0,
            engineOilCapacity = "0.8 L (change) / 0.9 L (full)",
            engineOilSpec = "SAE 10W-40 / 15W-40",
            gearOilSpec = "0.18 L • SAE 90",
            sparkPlug = "NGK CR7HSA (0.6–0.7 mm)",
            frontTireSize = "120/70-12",
            rearTireSize = "130/70-12",
            tirePressureNote = "Front ~2.0 bar • Rear ~2.25 bar",
            notes = "Classic 12-inch wheel frame; check oil level frequently.",
            maintenanceGuide = kymcoStandardGuide(
                oilIntervalKm = 2000.0,
                isLiquidCooled = false,
                sparkSpec = "NGK CR7HSA • gap 0.6–0.7 mm",
                oilNote = "0.8 L SAE 10W-40",
                gearNote = "0.18 L SAE 90 gear oil"
            )
        ),
        ScooterSpec(
            id = "kymco_like_125",
            brand = ScooterBrand.KYMCO,
            model = "Like 125",
            yearFrom = 2016,
            yearTo = 2026,
            engineCc = 125,
            cooling = "Air-cooled",
            tankCapacityLiters = 6.5,
            engineOilCapacity = "0.8 L (change) / 0.9 L (max per Passport)",
            engineOilSpec = "SAE 15W-50 early → 10W-40 JASO from 5,000 km",
            gearOilSpec = "0.12–0.18 L • SAE 80W-90 JASO",
            sparkPlug = "NGK CR7HS / CR7HSA (0.6–0.7 mm)",
            frontTireSize = "110/70-12",
            rearTireSize = "130/70-12",
            tirePressureNote = "Front ~2.0 bar • Rear ~2.25 bar",
            sourceLabel = "Updated with Kymco Maroc Service Passport 4T table",
            passportScheduleNote = "Kymco Maroc Passport (Like 125 4T): oil & gear oil every 2,000 km (after 300 & 1,000 km), spark plug CR7HS check 5,000 / replace 7,000 km, valve check every 5,000 km.",
            notes = "Retro styling; confirm exact gear oil capacity on your engine case.",
            recommendedEngineOilProduct = EngineOilRecommendation(
                productName = "IPONE R4000 Scoot 10W-40 (1 L)",
                brandName = "IPONE",
                oilType = "Semi-synthetic 4T scooter oil",
                viscosity = "SAE 10W-40",
                bottleVolumeMl = 1000,
                changeVolumeMl = 800,
                maxVolumeMl = 900,
                standardNote = "JASO MB • API SL / SP (dry-clutch CVT)",
                approxPriceMad = 91.0,
                retailerName = "Culture Moto (Kymco Maroc)",
                productUrl = "https://culturemoto.ma/product/r4000-scoot-10w40-1l-15/",
                breakInNote = "Use 10W-40 JASO from 5,000 km onward (15W-50 listed for early revisions before 5,000 km).",
                compatibilityNote = "Listed on Kymco Maroc's 4T passport header (\"KYMCO Préconise IPONE\" — 10W-40 JASO). Fill 800 ml (max 900 ml) and check the dipstick."
            ),
            recommendedGearOilProduct = GearOilRecommendation(
                productName = "IPONE Transcoot 80W-90 (125 ml)",
                brandName = "IPONE",
                viscosity = "SAE 80W-90",
                bottleVolumeMl = 125,
                changeVolumeMl = 120,
                fullVolumeMl = 180,
                standardNote = "API GL-5 (confirm 120 vs 180 ml on case)",
                approxPriceMad = 47.0,
                retailerName = "Culture Moto (Kymco Maroc)",
                productUrl = "https://culturemoto.ma/product/transcoot-125ml-25/",
                sku = "800200",
                compatibilityNote = "Confirm exact gear oil capacity stamped on your Like 125 case — buy 2 tubes if your engine requires 180 ml."
            ),
            maintenanceGuide = kymcoStandardGuide(
                oilIntervalKm = 2000.0,
                isLiquidCooled = false,
                sparkSpec = "NGK CR7HS / CR7HSA • gap 0.6–0.7 mm",
                oilNote = "0.8 L (max 0.9 L) SAE 15W-50 early → 10W-40 JASO",
                gearNote = "0.12–0.18 L SAE 80W-90 JASO gear oil"
            )
        ),
        ScooterSpec(
            id = "kymco_sky_town_125_abs",
            brand = ScooterBrand.KYMCO,
            model = "Sky Town 125 ABS",
            yearFrom = 2024,
            yearTo = 2026,
            engineCc = 125,
            cooling = "Air-cooled 4T (Euro 5+ EFI)",
            tankCapacityLiters = 7.0,
            engineOilCapacity = "0.8 L (change) / 0.9 L (full)",
            engineOilSpec = "SAE 10W-40 • API SL / JASO MB",
            gearOilSpec = "0.18 L • SAE 80W-90",
            sparkPlug = "NGK CR7HSA (0.6–0.7 mm)",
            frontTireSize = "110/70-14",
            rearTireSize = "130/70-13",
            tirePressureNote = "Front ~2.0 bar • Rear ~2.25 bar",
            brakeFluidSpec = "DOT 4 (Front Disc 220 mm + Rear Disc 200 mm ABS)",
            batterySpec = "12V 6Ah maintenance-free",
            powerTorque = "11 CV (8.1 kW) • 10.6 Nm • CVT automatic",
            dimensionsWeight = "Seat 770 mm • 126 kg • Full LED lighting",
            fuelRecommendation = "Unleaded #95 • ~2.1 L / 100 km (~330 km range)",
            sourceLabel = "Culture Moto Morocco (34 900 DH) — Euro 5+ EFI ABS",
            passportScheduleNote = "Kymco Maroc official 125cc urban commuter (34 900 DH; also presented under Sky Town 150 showroom alias in select Morocco trims). Break-in at 500 km, then oil every 3,000 km.",
            notes = "Ultra-frugal 125cc Euro 5+ EFI city scooter (2.1 L/100 km) with dual-channel ABS (220 mm front / 200 mm rear discs), full LED lighting, low 770 mm seat, 14\"/13\" wheels, and agile 126 kg chassis.",
            hasEfi = true,
            hasDualDiscAbs = true,
            recommendedEngineOilProduct = iponeR4000Scoot10w40(
                changeVolumeMl = 800,
                maxVolumeMl = 900,
                breakInNote = "Change at 500–1,000 km break-in, then every 3,000 km (SAE 10W-40 JASO MB).",
                compatibilityNote = "Culture Moto / Kymco Maroc recommends IPONE 10W-40. Fill 800 ml and check dipstick."
            ),
            recommendedGearOilProduct = iponeTranscoot125ml(
                changeVolumeMl = 180,
                fullVolumeMl = 190,
                compatibilityNote = "Requires ~180 ml SAE 80W-90 gear oil (2× 125 ml IPONE Transcoot tubes or 1 L Trans 4 80W-90)."
            ),
            maintenanceGuide = kymcoStandardGuide(
                oilIntervalKm = 3000.0,
                isLiquidCooled = false,
                sparkSpec = "NGK CR7HSA • gap 0.6–0.7 mm",
                oilNote = "0.8 L SAE 10W-40 JASO MB (IPONE R4000 Scoot 10W-40 — 91 MAD)",
                gearNote = "0.18 L SAE 80W-90 gear oil"
            )
        ),
        ScooterSpec(
            id = "kymco_people_s_125",
            brand = ScooterBrand.KYMCO,
            model = "People S 125 ABS",
            yearFrom = 2018,
            yearTo = 2026,
            engineCc = 125,
            cooling = "Air-cooled 4T (Euro 5+ EFI)",
            tankCapacityLiters = 6.2,
            engineOilCapacity = "0.8 L (with filter)",
            engineOilSpec = "SAE 10W-40 / 5W-40 • API SL / JASO MB",
            gearOilSpec = "0.18 L • SAE 80W-90",
            sparkPlug = "NGK CR7HSA (0.6 mm)",
            frontTireSize = "100/80-16",
            rearTireSize = "120/80-14",
            tirePressureNote = "Front ~2.0 bar • Rear ~2.25 bar",
            brakeFluidSpec = "DOT 4 (Front & Rear Disc ABS)",
            powerTorque = "10.6 CV @ 8,000 rpm • CVT automatic",
            fuelRecommendation = "Unleaded #95 • ~2.7 L / 100 km",
            sourceLabel = "Culture Moto Morocco (38 500 DH) — Euro 5+ EFI ABS",
            passportScheduleNote = "Kymco Maroc urban premium high-wheel commuter (38 500 DH). Service every 3,000 km with SAE 10W-40 JASO MB.",
            notes = "Urban premium flat-floor high-wheel scooter (16\" front / 14\" rear) with Euro 5+ EFI (10.6 CV @ 8,000 rpm, 2.7 L/100 km), dual-disc front & rear ABS, full LED lighting, and generous under-seat storage.",
            hasEfi = true,
            hasDualDiscAbs = true,
            recommendedEngineOilProduct = iponeR4000Scoot10w40(
                changeVolumeMl = 800,
                maxVolumeMl = 900,
                breakInNote = "Initial change at 500–1,000 km, then every 3,000 km with SAE 10W-40 JASO MB.",
                compatibilityNote = "KYMCO Maroc recommends IPONE R4000 Scoot 10W-40 (91 MAD) for People S 125 ABS."
            ),
            recommendedGearOilProduct = iponeTranscoot125ml(
                changeVolumeMl = 180,
                fullVolumeMl = 190,
                compatibilityNote = "Final drive takes ~180 ml SAE 80W-90 (2× 125 ml tubes or 1 L IPONE Trans 4 80W-90)."
            ),
            maintenanceGuide = kymcoStandardGuide(
                oilIntervalKm = 3000.0,
                isLiquidCooled = false,
                sparkSpec = "NGK CR7HSA (or CR7HIX) • gap 0.6 mm",
                oilNote = "0.8 L SAE 10W-40 / 5W-40 (IPONE R4000 Scoot 10W-40)",
                gearNote = "0.18 L SAE 80W-90 gear oil"
            )
        ),
        ScooterSpec(
            id = "kymco_xtown_125",
            brand = ScooterBrand.KYMCO,
            model = "X-Town 125",
            yearFrom = 2016,
            yearTo = 2026,
            engineCc = 125,
            cooling = "Liquid-cooled 4T (EFI)",
            tankCapacityLiters = 13.0,
            engineOilCapacity = "0.9–1.0 L (change)",
            engineOilSpec = "SAE 10W-40 / 5W-40 • API SJ+",
            gearOilSpec = "0.18 L (change) / 0.23 L (full)",
            sparkPlug = "NGK CPR7EA-9 (0.8–0.9 mm)",
            frontTireSize = "120/80-14",
            rearTireSize = "150/70-13",
            tirePressureNote = "Front ~2.0 bar • Rear ~2.25–2.5 bar",
            brakeFluidSpec = "DOT 4 (Front & Rear Disc ABS / CBS)",
            notes = "GT maxi-scooter with EFI & liquid cooling (X-Town City version uses 10.5 L tank & 120/70-13 front).",
            hasEfi = true,
            hasDualDiscAbs = true,
            recommendedEngineOilProduct = iponeR4000Scoot10w40(
                changeVolumeMl = 950,
                maxVolumeMl = 1000,
                breakInNote = "Initial change at 500–1,000 km, then every 4,000 km.",
                compatibilityNote = "1 L bottle of IPONE R4000 Scoot 10W-40 covers a standard oil change."
            ),
            recommendedGearOilProduct = iponeTranscoot125ml(
                changeVolumeMl = 180,
                fullVolumeMl = 230,
                compatibilityNote = "X-Town 125 final drive uses ~180 ml SAE 80W-90 (2× 125 ml tubes)."
            ),
            maintenanceGuide = kymcoStandardGuide(
                oilIntervalKm = 4000.0,
                isLiquidCooled = true,
                sparkSpec = "NGK CPR7EA-9 • gap 0.8–0.9 mm",
                oilNote = "0.9–1.0 L SAE 10W-40 synthetic",
                gearNote = "0.18 L SAE 80W-90 gear oil"
            )
        ),
        ScooterSpec(
            id = "kymco_xtown_300",
            brand = ScooterBrand.KYMCO,
            model = "X-Town 300i ABS",
            yearFrom = 2016,
            yearTo = 2026,
            engineCc = 276,
            cooling = "Liquid-cooled 4T (SOHC, EFI)",
            tankCapacityLiters = 12.5,
            engineOilCapacity = "1.2–1.4 L (change)",
            engineOilSpec = "SAE 10W-40 / 5W-40 • API SJ+",
            gearOilSpec = "0.18 L (change) / 0.23 L (full) • SAE 80W-90",
            sparkPlug = "NGK DPR6EA-9",
            frontTireSize = "120/80-14",
            rearTireSize = "150/70-13",
            tirePressureNote = "Front ~2.0 bar • Rear ~2.5 bar",
            brakeFluidSpec = "DOT 4 (Front 260 mm + Rear 240 mm Disc Bosch ABS)",
            powerTorque = "24 CV @ 7,250 rpm • 25 Nm @ 6,250 rpm",
            sourceLabel = "Culture Moto Morocco (~58 900–64 990 DH) — GT Touring ABS",
            passportScheduleNote = "GT touring maxi-scooter (~58 900–64 990 DH in Morocco). Replace oil filter at each 5,000 km service; check coolant & Bosch ABS sensors regularly.",
            notes = "Comfortable GT touring maxi-scooter with 276 cc liquid-cooled EFI engine (24 CV / 25 Nm), 12.5 L fuel tank, twin-helmet under-seat storage, and 260/240 mm disc brakes with Bosch ABS.",
            hasEfi = true,
            hasDualDiscAbs = true,
            recommendedEngineOilProduct = iponeR4000Rs10w40(
                changeVolumeMl = 1300,
                maxVolumeMl = 1400,
                breakInNote = "Requires 1.2–1.4 L (buy 2× 1 L bottles); always replace the oil filter at each 5,000 km change.",
                compatibilityNote = "IPONE R4000 RS 10W-40 ester semi-synthetic handles sustained Moroccan highway touring heat."
            ),
            recommendedGearOilProduct = iponeTrans4_80w90(
                changeVolumeMl = 180,
                fullVolumeMl = 230,
                compatibilityNote = "IPONE Trans 4 80W-90 (1 L, 111 MAD) covers 5+ gearbox changes on the X-Town 300i."
            ),
            maintenanceGuide = kymcoStandardGuide(
                oilIntervalKm = 5000.0,
                isLiquidCooled = true,
                sparkSpec = "NGK DPR6EA-9",
                oilNote = "1.2–1.4 L SAE 10W-40 with oil filter (IPONE R4000 RS 10W-40)",
                gearNote = "0.18 L SAE 80W-90 gear oil"
            )
        ),
        ScooterSpec(
            id = "kymco_xtown_ct_300",
            brand = ScooterBrand.KYMCO,
            model = "X-Town CT 300",
            yearFrom = 2020,
            yearTo = 2026,
            engineCc = 276,
            cooling = "Liquid-cooled 4T (SOHC, EFI)",
            tankCapacityLiters = 10.5,
            engineOilCapacity = "0.9 L (change) / 1.1 L (with filter)",
            engineOilSpec = "SAE 10W-40 • API SL / JASO",
            gearOilSpec = "0.18 L • SAE 80W-90 / SAE 90",
            sparkPlug = "NGK DPR6EA-9 (0.8–0.9 mm)",
            frontTireSize = "120/70-13",
            rearTireSize = "150/70-13",
            tirePressureNote = "Front ~2.0 bar (29 psi) • Rear ~2.25–2.3 bar (32–33 psi)",
            brakeFluidSpec = "DOT 4 (Front & Rear Disc ABS)",
            powerTorque = "~22.9 HP (17 kW) @ 7,250–7,500 rpm • 22.4–24 Nm @ 6,500 rpm",
            sourceLabel = "Culture Moto Morocco (58,900 MAD)",
            notes = "Flat-floor urban GT maxi-scooter with 13-inch wheels & dual-disc ABS. Culture Moto ref: culturemoto.ma/product/scooter-kymco-agility-city-50-2t/ (slug recycled on store).",
            hasEfi = true,
            hasDualDiscAbs = true,
            recommendedEngineOilProduct = iponeR4000Scoot10w40(
                changeVolumeMl = 900,
                maxVolumeMl = 1100,
                breakInNote = "Use 10W-40 on schedule (change at 1,000 km break-in, then every 3,000–5,000 km per manual). Verify API/JASO spec in your owner's manual.",
                compatibilityNote = "0.9 L refill without filter (1 L bottle covers it) or 1.1 L with filter change (keep a second bottle on hand). Verify level via dipstick/sight glass."
            ),
            recommendedGearOilProduct = iponeTranscoot125ml(
                changeVolumeMl = 180,
                fullVolumeMl = 200,
                compatibilityNote = "X-Town CT 300 final drive requires ~180 ml gear oil (2× 125 ml tubes needed). Verify exact capacity stamped on your gearbox case."
            ),
            maintenanceGuide = kymcoStandardGuide(
                oilIntervalKm = 3000.0,
                isLiquidCooled = true,
                sparkSpec = "NGK DPR6EA-9 • gap 0.8–0.9 mm",
                oilNote = "0.9 L (change) / 1.1 L (with filter) SAE 10W-40; replace oil filter & clean strainer",
                gearNote = "0.18 L SAE 80W-90 / SAE 90 gear oil (buy 2× 125 ml tubes)"
            )
        ),
        ScooterSpec(
            id = "kymco_dtx_300",
            brand = ScooterBrand.KYMCO,
            model = "DTX 300",
            yearFrom = 2021,
            yearTo = 2026,
            engineCc = 321,
            cooling = "Liquid-cooled 4T (SOHC, EFI)",
            tankCapacityLiters = 12.5,
            engineOilCapacity = "1.3 L (change) / 1.5 L (full disassembly)",
            engineOilSpec = "SAE 10W-40 • API SJ+ / SL / JASO",
            gearOilSpec = "0.20 L (change) / 0.23 L (full) • SAE 80W-90",
            sparkPlug = "NGK CPR7E / CPR7EA-9 (0.7–0.8 mm)",
            frontTireSize = "120/80-14",
            rearTireSize = "150/70-13",
            tirePressureNote = "Front ~2.0 bar (29 psi) • Rear ~2.25 bar (32 psi)",
            brakeFluidSpec = "DOT 4 (Front & Rear Disc ABS + TCS)",
            powerTorque = "28.2 CH @ 7,500 rpm • ~29.3 Nm @ 5,750 rpm",
            fuelRecommendation = "Unleaded #95 • ~3.7 L / 100 km",
            sourceLabel = "Culture Moto Morocco (67 900 DH) — 321 cc LC EFI ABS+TCS",
            passportScheduleNote = "Adventure-crossover maxi-scooter at Culture Moto (67 900 DH). 321 cc liquid-cooled EFI engine, 28.2 CH, 3.7 L/100 km, front & rear disc ABS + TCS. Check coolant & oil filter every 5,000 km.",
            notes = "Adventure-crossover maxi-scooter with 321 cc liquid-cooled EFI engine (28.2 CH, 3.7 L/100 km), dual-purpose tires, wide handlebars, keyless ignition, and front & rear disc brakes with ABS + TCS (1.7 L coolant total).",
            hasEfi = true,
            hasDualDiscAbs = true,
            recommendedEngineOilProduct = iponeR4000Rs10w40(
                changeVolumeMl = 1300,
                maxVolumeMl = 1500,
                breakInNote = "Requires ~1.3 L per oil change (buy 2× 1 L bottles; ~0.7 L left over for top-ups). Change oil & filter every 5,000 km.",
                compatibilityNote = "Kymco Maroc recommends IPONE 10W-40. IPONE R4000 RS 10W-40 (100 MAD) provides extra thermal stability for adventure & highway riding."
            ),
            recommendedGearOilProduct = iponeTrans4_80w90(
                changeVolumeMl = 200,
                fullVolumeMl = 230,
                compatibilityNote = "DTX 300 gearbox requires ~200 ml SAE 80W-90 (IPONE Trans 4 80W-90 1 L bottle covers ~5 changes, or 2× 125 ml Transcoot tubes)."
            ),
            maintenanceGuide = kymcoStandardGuide(
                oilIntervalKm = 5000.0,
                isLiquidCooled = true,
                sparkSpec = "NGK CPR7E / CPR7EA-9 • gap 0.7–0.8 mm",
                oilNote = "1.3 L (change) / 1.5 L (full) SAE 10W-40 with oil filter (buy 2× 1 L bottles)",
                gearNote = "0.20 L SAE 80W-90 gear oil"
            )
        ),
        ScooterSpec(
            id = "kymco_ak_550",
            brand = ScooterBrand.KYMCO,
            model = "AK 550 / Premium",
            yearFrom = 2017,
            yearTo = 2026,
            engineCc = 550,
            cooling = "Liquid-cooled 4T Twin (EFI)",
            tankCapacityLiters = 15.0,
            engineOilCapacity = "2.9–3.2 L (with filter)",
            engineOilSpec = "SAE 10W-40 / 5W-40 synthetic",
            gearOilSpec = "Belt final drive (check tension)",
            sparkPlug = "NGK CR7E (pair)",
            frontTireSize = "120/70R15",
            rearTireSize = "160/60R15",
            tirePressureNote = "Front ~2.25 bar • Rear ~2.5 bar",
            brakeFluidSpec = "DOT 4 (Brembo Dual Front + Rear Disc ABS)",
            notes = "Twin-cylinder maxi-scooter with EFI, liquid cooling, Brembo ABS brakes; inspect final drive belt tension regularly.",
            hasEfi = true,
            hasDualDiscAbs = true,
            recommendedEngineOilProduct = iponeR4000Rs10w40(
                changeVolumeMl = 3000,
                maxVolumeMl = 3200,
                breakInNote = "Twin-cylinder 550 cc engine uses ~3.0 L with oil filter (buy 3–4× 1 L bottles).",
                compatibilityNote = "IPONE R4000 RS 10W-40 (100 MAD/L) suits wet-clutch twin-cylinder maxi-scooters."
            ),
            maintenanceGuide = kymcoStandardGuide(
                oilIntervalKm = 5000.0,
                isLiquidCooled = true,
                sparkSpec = "Twin NGK CR7E spark plugs",
                oilNote = "3.0 L SAE 10W-40 synthetic + oil filter",
                gearNote = "Inspect final drive belt tension & wear"
            )
        ),

        // ==================== SYM (22 — Complete SYM Maroc Lineup) ====================
        ScooterSpec(
            id = "sym_orbit_2_50",
            brand = ScooterBrand.SYM,
            model = "Orbit II 50",
            yearFrom = 2012,
            yearTo = 2026,
            engineCc = 49,
            blueprintRes = R.drawable.img_blueprint_sym_orbit_2_1798815735949,
            heroImageRes = R.drawable.img_hero_sym_orbit_2_1798815667102,
            cooling = "Air-cooled 4T (OHC)",
            tankCapacityLiters = 5.2,
            engineOilCapacity = "0.7 L (change) / 0.8 L (full)",
            engineOilSpec = "SAE 10W-40 • API SJ / JASO MB (scooter 4T)",
            gearOilSpec = "0.11 L • SAE 85W-140 / 80W-90 hypoid",
            sparkPlug = "NGK CR7HSA (0.6–0.7 mm)",
            frontTireSize = "120/70-12",
            rearTireSize = "130/70-12",
            tirePressureNote = "Front 1.75–2.0 bar • Rear 2.0–2.25 bar (cold)",
            brakeFluidSpec = "DOT 4 (Front Disc 226 mm / Rear Drum 110–130 mm)",
            batterySpec = "12V 6Ah (YTX7A-BS maintenance-free)",
            fuseSpec = "15A main / 10A lighting",
            powerTorque = "2.35 kW (~3.2 ch) @ 7,500 rpm • 3.0–3.3 Nm",
            dimensionsWeight = "1905 × 690 × 1125 mm • Seat 765 mm • Wheelbase 1327 mm • 99 kg",
            fuelRecommendation = "Unleaded #95 (Sans Plomb) • ~2.2–2.6 L / 100 km",
            sourceLabel = "SYM Maroc (symaroc.com) & Owner Manual — 4 ans / 30 000 km",
            passportScheduleNote = "SYM Maroc warranty: 4 years or 30,000 km (whichever comes first). Break-in at 300 km (engine & gear oil) + 1,000 km check; keep under 35–40 km/h during break-in. Oil every 2,000–3,000 km (0.7–0.8 L SAE 10W-40 JASO MB), gear oil 0.11 L SAE 85W-140 / 80W-90 every 5,000 km, valve clearance 0.08–0.12 mm cold.",
            notes = "49.5 cc air-cooled 4-stroke Moroccan city favorite (99 kg) with 12-inch wheels, 226 mm front disc / rear drum brakes, flush teardrop front apron headlight, flat floorboard, rear luggage carrier, and electric + kick start. Valve clearance: 0.08–0.12 mm (cold).",
            recommendedEngineOilProduct = iponeR4000Scoot10w40(
                changeVolumeMl = 750,
                maxVolumeMl = 800,
                breakInNote = "SYM 50cc break-in oil change at 300 km, check at 1,000 km, then every 2,000–3,000 km.",
                compatibilityNote = "IPONE R4000 Scoot 10W-40 (91 MAD) meets JASO MB / API SL for SYM dry-clutch 4T scooters."
            ),
            recommendedGearOilProduct = iponeTranscoot125ml(
                changeVolumeMl = 110,
                fullVolumeMl = 120,
                compatibilityNote = "Single 125 ml IPONE Transcoot tube (47 MAD) covers the 110 ml SYM 50cc gearbox perfectly (or IPONE Trans 4 80W-140 1 L for multi-change hypoid protection)."
            ),
            maintenanceGuide = sym50ccDetailedGuide(
                oilNote = "0.7–0.8 L SAE 10W-40 API SJ / JASO MB (IPONE R4000 Scoot 10W-40).",
                gearNote = "0.11 L SAE 85W-140 or 80W-90 hypoid gear oil.",
                brakeNote = "Front 226 mm hydraulic disc pads & rear mechanical drum shoes (check 1–2 cm lever free play).",
                tireNote = "12\" tires — Front 120/70-12 (1.75–2.0 bar) / Rear 130/70-12 (2.0–2.25 bar)."
            )
        ),
        ScooterSpec(
            id = "sym_symphony_s_50",
            brand = ScooterBrand.SYM,
            model = "Symphony S 50",
            yearFrom = 2012,
            yearTo = 2026,
            engineCc = 49,
            blueprintRes = R.drawable.img_blueprint_sym_symphony_s_50_1798815736818,
            heroImageRes = R.drawable.img_hero_sym_symphony_s_50_1798815670286,
            cooling = "Air-cooled 4T (OHC)",
            tankCapacityLiters = 5.4,
            engineOilCapacity = "0.7–0.8 L (change) / 0.85 L (full)",
            engineOilSpec = "SAE 10W-40 • API SJ / JASO MB (scooter 4T)",
            gearOilSpec = "0.11 L • SAE 85W-140 / 80W-90 hypoid",
            sparkPlug = "NGK CR7HSA (0.6–0.7 mm)",
            frontTireSize = "110/70-16",
            rearTireSize = "110/70-16",
            tirePressureNote = "Front 2.0 bar • Rear 2.25 bar (cold)",
            brakeFluidSpec = "DOT 4 (Front Disc 260 mm / Rear Disc 240 mm or Drum)",
            batterySpec = "12V 6Ah (YTX7A-BS maintenance-free)",
            fuseSpec = "15A main / 10A lighting",
            powerTorque = "2.3 kW (~3.1 ch) @ 7,500 rpm • 3.0–3.3 Nm",
            dimensionsWeight = "2000 × 690 × 1125 mm • Seat 800 mm • Wheelbase 1330 mm • 100 kg",
            fuelRecommendation = "Unleaded #95 (Sans Plomb) • 4.8–5.4 L tank (~2.2–2.5 L / 100 km)",
            sourceLabel = "SYM Maroc (symaroc.com) & Owner Manual — 4 ans / 30 000 km",
            passportScheduleNote = "SYM Maroc warranty: 4 years or 30,000 km (whichever comes first). Break-in at 300 km (engine & gear oil) + 1,000 km check. Oil every 2,000–3,000 km (0.7–0.8 L SAE 10W-40 JASO MB), gear oil 0.11 L SAE 85W-140 / 80W-90 every 5,000 km, valve clearance 0.08–0.12 mm cold.",
            notes = "49.5 cc high-wheel 16-inch Moroccan commuter (AY05W8-EU, 100 kg) built for rough urban asphalt: 260 mm front disc / 240 mm rear disc (4.8 L spec on newest SYM Maroc sheet / 5.4 L on earlier batches), handlebar headlight, flat floorboard. Valve clearance: 0.08–0.12 mm (cold).",
            recommendedEngineOilProduct = iponeR4000Scoot10w40(
                changeVolumeMl = 750,
                maxVolumeMl = 850,
                breakInNote = "SYM 50cc break-in oil change at 300 km, check at 1,000 km, then every 2,000–3,000 km.",
                compatibilityNote = "IPONE R4000 Scoot 10W-40 (91 MAD) meets JASO MB / API SL for SYM dry-clutch 4T scooters."
            ),
            recommendedGearOilProduct = iponeTranscoot125ml(
                changeVolumeMl = 110,
                fullVolumeMl = 120,
                compatibilityNote = "Single 125 ml IPONE Transcoot tube (47 MAD) covers one 110 ml gear oil change."
            ),
            maintenanceGuide = sym50ccDetailedGuide(
                oilNote = "0.7–0.8 L SAE 10W-40 API SJ / JASO MB (IPONE R4000 Scoot 10W-40).",
                gearNote = "0.11 L SAE 85W-140 or 80W-90 hypoid gear oil.",
                brakeNote = "Front 260 mm disc pads & rear 240 mm disc pads (or drum shoes on older batches).",
                tireNote = "16\" high wheels — Front 110/70-16 (2.0 bar) / Rear 110/70-16 (2.25 bar)."
            )
        ),
        ScooterSpec(
            id = "sym_symphony_st_50",
            brand = ScooterBrand.SYM,
            model = "Symphony ST 50",
            yearFrom = 2016,
            yearTo = 2026,
            engineCc = 49,
            blueprintRes = R.drawable.img_blueprint_sym_symphony_st_50_1798815736941,
            heroImageRes = R.drawable.img_hero_sym_symphony_st_50_1798815670918,
            cooling = "Air-cooled 4T (OHC)",
            tankCapacityLiters = 7.0,
            engineOilCapacity = "0.7–0.8 L (change) / 0.85 L (full)",
            engineOilSpec = "SAE 10W-40 • API SJ / JASO MB (scooter 4T)",
            gearOilSpec = "0.11 L • SAE 85W-140 / 80W-90 hypoid",
            sparkPlug = "NGK CR7HSA (0.6–0.7 mm)",
            frontTireSize = "110/70-16",
            rearTireSize = "110/70-16",
            tirePressureNote = "Front 2.0 bar • Rear 2.25 bar (cold)",
            brakeFluidSpec = "DOT 4 (Front Disc 260 mm / Rear Disc 240 mm)",
            batterySpec = "12V 6Ah (YTX7A-BS maintenance-free)",
            fuseSpec = "15A main / 10A lighting",
            powerTorque = "2.6 kW (~3.5 ch) @ 7,500 rpm • 3.4 Nm @ 6,500 rpm",
            dimensionsWeight = "1985–2070 × 725–735 × 1190–1195 mm • Seat 785–792 mm • 117 kg",
            fuelRecommendation = "Unleaded #95 (Sans Plomb) • 7.0 L tank (~250+ km range)",
            sourceLabel = "SYM Maroc (symaroc.com) & Owner Manual — 4 ans / 30 000 km",
            passportScheduleNote = "SYM Maroc warranty: 4 years or 30,000 km (whichever comes first). Break-in at 300 km (engine & gear oil) + 1,000 km check. Oil every 2,000–3,000 km (0.7–0.8 L SAE 10W-40 JASO MB), gear oil 0.11 L SAE 85W-140 / 80W-90 every 5,000 km, valve clearance 0.08–0.12 mm cold.",
            notes = "49.5 cc high-wheel 16-inch touring scooter (classic & ST 50 New) with dual hydraulic discs (260 mm front / 240 mm rear), 7.0 L fuel tank, tubeless tires, and stepped two-level seat. Valve clearance: 0.08–0.12 mm (cold).",
            recommendedEngineOilProduct = iponeR4000Scoot10w40(
                changeVolumeMl = 750,
                maxVolumeMl = 850,
                breakInNote = "SYM 50cc break-in oil change at 300 km, check at 1,000 km, then every 2,000–3,000 km.",
                compatibilityNote = "IPONE R4000 Scoot 10W-40 (91 MAD) meets JASO MB / API SL for SYM dry-clutch 4T scooters."
            ),
            recommendedGearOilProduct = iponeTranscoot125ml(
                changeVolumeMl = 110,
                fullVolumeMl = 120,
                compatibilityNote = "Single 125 ml IPONE Transcoot tube (47 MAD) covers one 110 ml gear oil change."
            ),
            maintenanceGuide = sym50ccDetailedGuide(
                oilNote = "0.7–0.8 L SAE 10W-40 API SJ / JASO MB (IPONE R4000 Scoot 10W-40).",
                gearNote = "0.11 L SAE 85W-140 or 80W-90 hypoid gear oil.",
                brakeNote = "Dual hydraulic disc brakes — inspect front 260 mm & rear 240 mm pads and caliper slides.",
                tireNote = "16\" high wheels — Front 110/70-16 (2.0 bar) / Rear 110/70-16 (2.25 bar)."
            )
        ),
        ScooterSpec(
            id = "sym_dx_50",
            brand = ScooterBrand.SYM,
            model = "DX 50",
            yearFrom = 2022,
            yearTo = 2026,
            engineCc = 49,
            cooling = "Air-cooled 4T",
            tankCapacityLiters = 5.3,
            engineOilCapacity = "0.7–0.8 L (change)",
            engineOilSpec = "SAE 10W-40 • API SJ / JASO MB",
            gearOilSpec = "0.11 L • SAE 85W-140 / 80W-90 hypoid",
            sparkPlug = "NGK CR7HSA (0.6–0.7 mm)",
            frontTireSize = "120/70-12",
            rearTireSize = "130/70-12",
            tirePressureNote = "Front 1.75–2.0 bar • Rear 2.0–2.25 bar (cold)",
            brakeFluidSpec = "DOT 4 (Front Disc / Rear Drum)",
            batterySpec = "12V 6Ah maintenance-free",
            fuseSpec = "15A main / 10A lighting",
            powerTorque = "2.35 kW @ 8,500 rpm • 2.9 Nm @ 6,500 rpm",
            dimensionsWeight = "1905 × 690 × 1125 mm • Wheelbase 1320 mm • 100 kg dry",
            fuelRecommendation = "Unleaded #95 (Sans Plomb) • 5.3 L tank",
            sourceLabel = "SYM Maroc (symaroc.com • 14 500 DH) — 4 ans / 30 000 km",
            passportScheduleNote = "SYM Maroc warranty: 4 years or 30,000 km (14 500 DH retail). Break-in at 300 km & 1,000 km, then SAE 10W-40 every 2,000–3,000 km and gear oil every 5,000 km.",
            notes = "Compact sporty 49.6 cc urban scooter (14 500 DH, 100 kg) with 12-inch wheels (120/70-12 & 130/70-12), front disc / rear drum brakes, telescopic fork, and left-side spring shock.",
            recommendedEngineOilProduct = iponeR4000Scoot10w40(
                changeVolumeMl = 750,
                maxVolumeMl = 800,
                breakInNote = "300 km break-in change, then every 2,000–3,000 km.",
                compatibilityNote = "IPONE R4000 Scoot 10W-40 (91 MAD) fits SYM 49.6 cc air-cooled 4T engines."
            ),
            recommendedGearOilProduct = iponeTranscoot125ml(
                changeVolumeMl = 110,
                fullVolumeMl = 120,
                compatibilityNote = "Single 125 ml IPONE Transcoot tube (47 MAD) covers the 110 ml final drive."
            ),
            maintenanceGuide = sym50ccDetailedGuide(
                oilNote = "0.7–0.8 L SAE 10W-40 API SJ / JASO MB.",
                gearNote = "0.11 L SAE 85W-140 or 80W-90 hypoid gear oil.",
                brakeNote = "Front hydraulic disc & rear drum shoe adjustment.",
                tireNote = "12\" tires — Front 120/70-12 / Rear 130/70-12."
            )
        ),
        ScooterSpec(
            id = "sym_fiddle_3_50",
            brand = ScooterBrand.SYM,
            model = "Fiddle III 50",
            yearFrom = 2016,
            yearTo = 2026,
            engineCc = 49,
            cooling = "Air-cooled 4T",
            tankCapacityLiters = 6.5,
            engineOilCapacity = "0.7–0.8 L (change)",
            engineOilSpec = "SAE 10W-40 • API SJ / JASO MB",
            gearOilSpec = "0.11 L • SAE 85W-140 / 80W-90 hypoid",
            sparkPlug = "NGK CR7HSA (0.6–0.7 mm)",
            frontTireSize = "110/70-12",
            rearTireSize = "120/70-12",
            tirePressureNote = "Front 1.75–2.0 bar • Rear 2.0–2.25 bar (cold)",
            brakeFluidSpec = "DOT 4 (Front Disc 226 mm / Rear Drum 110 mm)",
            batterySpec = "12V 6Ah maintenance-free",
            fuseSpec = "15A main / 10A lighting",
            powerTorque = "2.6 kW @ 7,500 rpm • CVT automatic",
            dimensionsWeight = "1890 × 695 × 1135 mm • Seat 800 mm • 107 kg dry",
            fuelRecommendation = "Unleaded #95 (Sans Plomb) • 6.5 L tank",
            sourceLabel = "SYM Maroc (symaroc.com) — 4 ans / 30 000 km",
            passportScheduleNote = "SYM Maroc warranty: 4 years or 30,000 km (whichever comes first). Break-in at 300 km & 1,000 km, then SAE 10W-40 every 2,000–3,000 km.",
            notes = "Neo-retro 49.5 cc city scooter (107 kg) with generous 6.5 L fuel tank, 12-inch wheels, 226 mm front disc / 110 mm rear drum, electric + kick start, and 800 mm seat.",
            recommendedEngineOilProduct = iponeR4000Scoot10w40(
                changeVolumeMl = 750,
                maxVolumeMl = 800,
                breakInNote = "300 km break-in change, then every 2,000–3,000 km.",
                compatibilityNote = "IPONE R4000 Scoot 10W-40 (91 MAD) meets JASO MB for SYM 4T 50cc engines."
            ),
            recommendedGearOilProduct = iponeTranscoot125ml(
                changeVolumeMl = 110,
                fullVolumeMl = 120,
                compatibilityNote = "Single 125 ml IPONE Transcoot tube (47 MAD) covers one gear oil change."
            ),
            maintenanceGuide = sym50ccDetailedGuide(
                oilNote = "0.7–0.8 L SAE 10W-40 API SJ / JASO MB.",
                gearNote = "0.11 L SAE 85W-140 or 80W-90 hypoid gear oil.",
                brakeNote = "Front 226 mm hydraulic disc & rear 110 mm mechanical drum.",
                tireNote = "12\" tires — Front 110/70-12 / Rear 120/70-12."
            )
        ),
        ScooterSpec(
            id = "sym_jet_14_50",
            brand = ScooterBrand.SYM,
            model = "Jet 14 50",
            yearFrom = 2018,
            yearTo = 2026,
            engineCc = 49,
            cooling = "Air-cooled 4T (2V)",
            tankCapacityLiters = 7.5,
            engineOilCapacity = "0.7–0.8 L (change)",
            engineOilSpec = "SAE 10W-40 • API SJ / JASO MB",
            gearOilSpec = "0.11 L • SAE 85W-140 / 80W-90 hypoid",
            sparkPlug = "NGK CR7HSA (0.6–0.7 mm)",
            frontTireSize = "110/90-14",
            rearTireSize = "110/80-14",
            tirePressureNote = "Front 2.0 bar • Rear 2.25 bar (cold)",
            brakeFluidSpec = "DOT 4 (Front Disc 260 mm / Rear Drum 130 mm)",
            batterySpec = "12V 6Ah maintenance-free",
            fuseSpec = "15A main / 10A lighting",
            powerTorque = "2.6 kW @ 7,500 rpm • CVT automatic",
            dimensionsWeight = "1990 × 730 × 1115 mm • Seat 813 mm • 119 kg dry",
            fuelRecommendation = "Unleaded #95 (Sans Plomb) • 7.5 L tank",
            sourceLabel = "SYM Maroc (symaroc.com) — 4 ans / 30 000 km",
            passportScheduleNote = "SYM Maroc warranty: 4 years or 30,000 km (whichever comes first). Break-in at 300 km & 1,000 km, then SAE 10W-40 every 2,000–3,000 km.",
            notes = "Sporty 49.46 cc urban scooter (119 kg) with 14-inch wheels, large 260 mm front disc / 130 mm rear drum, 7.5 L long-range tank, hydraulic front fork, and electric + kick start.",
            recommendedEngineOilProduct = iponeR4000Scoot10w40(
                changeVolumeMl = 750,
                maxVolumeMl = 800,
                breakInNote = "300 km break-in change, then every 2,000–3,000 km.",
                compatibilityNote = "IPONE R4000 Scoot 10W-40 (91 MAD) fits SYM Jet 14 50 4T."
            ),
            recommendedGearOilProduct = iponeTranscoot125ml(
                changeVolumeMl = 110,
                fullVolumeMl = 120,
                compatibilityNote = "Single 125 ml IPONE Transcoot tube (47 MAD) covers one gear oil change."
            ),
            maintenanceGuide = sym50ccDetailedGuide(
                oilNote = "0.7–0.8 L SAE 10W-40 API SJ / JASO MB.",
                gearNote = "0.11 L SAE 85W-140 or 80W-90 hypoid gear oil.",
                brakeNote = "Front 260 mm disc pads & rear 130 mm drum shoes.",
                tireNote = "14\" wheels — Front 110/90-14 / Rear 110/80-14."
            )
        ),
        ScooterSpec(
            id = "sym_xpro_50",
            brand = ScooterBrand.SYM,
            model = "X'Pro 50",
            yearFrom = 2018,
            yearTo = 2026,
            engineCc = 49,
            cooling = "Air-cooled 4T",
            tankCapacityLiters = 9.0,
            engineOilCapacity = "0.7–0.8 L (change)",
            engineOilSpec = "SAE 10W-40 • API SJ / JASO MB",
            gearOilSpec = "0.11 L • SAE 85W-140 / 80W-90 hypoid",
            sparkPlug = "NGK CR7HSA (0.6–0.7 mm)",
            frontTireSize = "120/70-12",
            rearTireSize = "130/70-12",
            tirePressureNote = "Front 2.0 bar • Rear 2.25–2.5 bar (loaded delivery)",
            brakeFluidSpec = "DOT 4 (Front Disc 190 mm / Rear Drum 110 mm)",
            batterySpec = "12V 6Ah maintenance-free",
            fuseSpec = "15A main / 10A lighting",
            powerTorque = "2.3 kW (~3.13 ch) @ 7,500 rpm • CVT automatic",
            dimensionsWeight = "1910 × 780 × 1125 mm • Seat 830 mm • 114 kg dry",
            fuelRecommendation = "Unleaded #95 (Sans Plomb) • XL 9.0 L delivery tank",
            sourceLabel = "SYM Maroc (symaroc.com) — 4 ans / 30 000 km",
            passportScheduleNote = "SYM Maroc warranty: 4 years or 30,000 km. For commercial delivery duty, change oil every 1,500–2,000 km and check rear dual shocks & tire pressure weekly.",
            notes = "Heavy-duty 49.46 cc professional delivery & utility scooter featuring a massive 9.0 L fuel tank, reinforced rear cargo rack, dual rear shocks, 12-inch wheels, and electric + kick start.",
            recommendedEngineOilProduct = iponeR4000Scoot10w40(
                changeVolumeMl = 750,
                maxVolumeMl = 800,
                breakInNote = "Heavy delivery duty: change every 1,500–2,000 km after 300 km break-in.",
                compatibilityNote = "IPONE R4000 Scoot 10W-40 (91 MAD) protects hard-working delivery engines in city heat."
            ),
            recommendedGearOilProduct = iponeTrans4_80w140(
                changeVolumeMl = 110,
                fullVolumeMl = 120,
                compatibilityNote = "For high-mileage delivery fleets, IPONE Trans 4 80W-140 (1 L, 140 MAD) handles heavy rear loads across ~8 changes."
            ),
            maintenanceGuide = sym50ccDetailedGuide(
                oilNote = "0.7–0.8 L SAE 10W-40 API SJ / JASO MB (every 1,500–2,000 km in delivery use).",
                gearNote = "0.11 L SAE 85W-140 or 80W-90 hypoid gear oil.",
                brakeNote = "Front 190 mm disc & rear 110 mm drum (inspect pads/shoes closely under heavy cargo).",
                tireNote = "12\" tires — Front 120/70-12 / Rear 130/70-12."
            )
        ),
        ScooterSpec(
            id = "sym_symphony_s_125",
            brand = ScooterBrand.SYM,
            model = "Symphony S 125",
            yearFrom = 2014,
            yearTo = 2026,
            engineCc = 125,
            blueprintRes = R.drawable.img_blueprint_sym_symphony_s_50_1798815736818,
            heroImageRes = R.drawable.img_hero_sym_symphony_s_50_1798815670286,
            cooling = "Air-cooled 4T (2V)",
            tankCapacityLiters = 4.8,
            engineOilCapacity = "0.8 L (change)",
            engineOilSpec = "SAE 10W-40 • API SJ / JASO MB",
            gearOilSpec = "0.17–0.18 L • SAE 85W-140 / 80W-90",
            sparkPlug = "NGK CR7HSA",
            frontTireSize = "110/70-16",
            rearTireSize = "110/70-16",
            tirePressureNote = "Front 2.0 bar • Rear 2.25 bar",
            brakeFluidSpec = "DOT 4 (Front Disc 260 mm / Rear Disc 240 mm)",
            dimensionsWeight = "2000 × 690 × 1125 mm • Seat 800 mm • 100 kg dry",
            sourceLabel = "SYM Maroc (symaroc.com) — 5 ans / 100 000 km",
            passportScheduleNote = "SYM Maroc 125cc+ warranty: 5 years or 100,000 km (whichever comes first). Break-in at 300 km, oil every 2,500–3,000 km.",
            notes = "Featherweight 124.6 cc 16-inch high-wheel city commuter (100 kg dry) with dual rear shocks, 260 mm front / 240 mm rear discs, electric + kick start, and 800 mm seat.",
            recommendedEngineOilProduct = iponeR4000Scoot10w40(
                changeVolumeMl = 800,
                maxVolumeMl = 900,
                breakInNote = "Initial change at 300 km, then every 2,500–3,000 km.",
                compatibilityNote = "IPONE R4000 Scoot 10W-40 (91 MAD) fits SYM 125cc dry-clutch CVT scooters."
            ),
            recommendedGearOilProduct = iponeTrans4_80w140(
                changeVolumeMl = 180,
                fullVolumeMl = 190,
                compatibilityNote = "IPONE Trans 4 80W-140 (1 L, 140 MAD) matches SYM's 85W-140 hypoid spec across ~5 changes."
            ),
            maintenanceGuide = symStandardGuide(2500.0, false, "0.8 L SAE 10W-40 JASO MB", "0.18 L SAE 85W-140 / 80W-90")
        ),
        ScooterSpec(
            id = "sym_symphony_sr_125",
            brand = ScooterBrand.SYM,
            model = "Symphony SR 125",
            yearFrom = 2014,
            yearTo = 2026,
            engineCc = 125,
            cooling = "Air-cooled 4T",
            tankCapacityLiters = 5.4,
            engineOilCapacity = "0.7–0.8 L (change)",
            engineOilSpec = "SAE 10W-40 • API SJ+",
            gearOilSpec = "0.17–0.18 L • SAE 85W-140 / 80W-90",
            sparkPlug = "NGK CR7HSA",
            frontTireSize = "110/70-16",
            rearTireSize = "120/70-16",
            tirePressureNote = "Front ~2.0 bar • Rear ~2.25 bar",
            passportScheduleNote = "SYM Maroc 125cc+ warranty: 5 years or 100,000 km (whichever comes first).",
            recommendedEngineOilProduct = iponeR4000Scoot10w40(
                changeVolumeMl = 800,
                maxVolumeMl = 900,
                breakInNote = "Initial change at 300 km, then every 2,000–3,000 km.",
                compatibilityNote = "IPONE R4000 Scoot 10W-40 (91 MAD) suits SYM 125cc air-cooled engines."
            ),
            recommendedGearOilProduct = iponeTrans4_80w140(
                changeVolumeMl = 180,
                fullVolumeMl = 190,
                compatibilityNote = "IPONE Trans 4 80W-140 (1 L) matches SYM hypoid gear oil guidance."
            ),
            maintenanceGuide = symStandardGuide(2000.0, false, "0.8 L SAE 10W-40", "0.18 L SAE 85W-140 / 80W-90")
        ),
        ScooterSpec(
            id = "sym_symphony_st_125",
            brand = ScooterBrand.SYM,
            model = "Symphony ST 125 / New",
            yearFrom = 2016,
            yearTo = 2026,
            engineCc = 125,
            blueprintRes = R.drawable.img_blueprint_sym_symphony_st_50_1798815736941,
            heroImageRes = R.drawable.img_hero_sym_symphony_st_50_1798815670918,
            cooling = "Air / Liquid-cooled (E5 EFI)",
            tankCapacityLiters = 7.0,
            engineOilCapacity = "0.75–0.8 L (change)",
            engineOilSpec = "SAE 10W-40 • API SJ+",
            gearOilSpec = "0.17–0.18 L • SAE 85W-140",
            sparkPlug = "NGK CR7HSA / CR7E",
            frontTireSize = "110/70-16",
            rearTireSize = "120/80-14",
            tirePressureNote = "Front ~2.0 bar • Rear ~2.25 bar",
            brakeFluidSpec = "DOT 4 (Front Disc 260 mm + Rear Disc 240 mm CBS/ABS)",
            powerTorque = "8.4 kW (~11.4 ch) @ 8,500 rpm • 10.3 Nm @ 6,500 rpm",
            dimensionsWeight = "2070 × 735 × 1190 mm • Seat 785 mm • 127 kg",
            sourceLabel = "SYM Maroc (symaroc.com) — 5 ans / 100 000 km",
            passportScheduleNote = "SYM Maroc 125cc+ warranty: 5 years or 100,000 km (whichever comes first). Euro 5 ST 125 New features EFI + dual discs; check coolant on liquid-cooled editions.",
            notes = "High-wheel 16\"/14\" urban touring 125cc with EFI (ST 125 New: 11.4 ch, 10.3 Nm), 7 L tank, and front/rear disc brakes. Check coolant level on liquid-cooled editions.",
            hasEfi = true,
            recommendedEngineOilProduct = iponeR4000Scoot10w40(
                changeVolumeMl = 800,
                maxVolumeMl = 900,
                breakInNote = "Initial change at 300 km, then every 3,000 km.",
                compatibilityNote = "IPONE R4000 Scoot 10W-40 (91 MAD) fits both air-cooled and LC Euro 5 ST 125 trims."
            ),
            recommendedGearOilProduct = iponeTrans4_80w140(
                changeVolumeMl = 180,
                fullVolumeMl = 190,
                compatibilityNote = "IPONE Trans 4 80W-140 (1 L, 140 MAD) covers ~5 gearbox changes."
            ),
            maintenanceGuide = symStandardGuide(3000.0, true, "0.8 L SAE 10W-40", "0.18 L SAE 85W-140")
        ),
        ScooterSpec(
            id = "sym_symphony_st_200_new",
            brand = ScooterBrand.SYM,
            model = "Symphony ST 200 New",
            yearFrom = 2023,
            yearTo = 2026,
            engineCc = 169,
            blueprintRes = R.drawable.img_blueprint_sym_symphony_st_50_1798815736941,
            heroImageRes = R.drawable.img_hero_sym_symphony_st_50_1798815670918,
            cooling = "Air-cooled 4T (EFI)",
            tankCapacityLiters = 7.0,
            engineOilCapacity = "0.8 L (change) / 0.95 L (full)",
            engineOilSpec = "SAE 10W-40 • API SJ / JASO MB",
            gearOilSpec = "0.18 L • SAE 85W-140 / 80W-90",
            sparkPlug = "NGK CR7E",
            frontTireSize = "110/70-16",
            rearTireSize = "120/80-14",
            tirePressureNote = "Front 2.0 bar • Rear 2.25–2.5 bar",
            brakeFluidSpec = "DOT 4 (Front Disc 260 mm + Rear Disc 220 mm ABS)",
            powerTorque = "9.0 kW (~12.2 ch) @ 7,500 rpm • CVT automatic",
            dimensionsWeight = "2070 × 735 × 1190 mm • Seat 800 mm • 128 kg dry",
            fuelRecommendation = "Unleaded #95 • 7.0 L tank",
            sourceLabel = "SYM Maroc (symaroc.com • 28 000 DH) — 5 ans / 100 000 km",
            passportScheduleNote = "SYM Maroc 125cc+ warranty: 5 years or 100,000 km (28 000 DH retail). Break-in at 300 km & 1,000 km, then SAE 10W-40 every 3,000 km.",
            notes = "Versatile 168.9 cc EFI high-wheel commuter (28 000 DH, 128 kg) with 16\" front / 14\" rear wheels, dual rear shocks, 7 L tank, and front 260 mm / rear 220 mm disc brakes with ABS.",
            hasEfi = true,
            hasDualDiscAbs = true,
            recommendedEngineOilProduct = iponeR4000Scoot10w40(
                changeVolumeMl = 800,
                maxVolumeMl = 950,
                breakInNote = "Initial change at 300 km, then every 3,000 km.",
                compatibilityNote = "IPONE R4000 Scoot 10W-40 (91 MAD) suits SYM 168.9 cc EFI engines."
            ),
            recommendedGearOilProduct = iponeTrans4_80w140(
                changeVolumeMl = 180,
                fullVolumeMl = 190,
                compatibilityNote = "IPONE Trans 4 80W-140 (1 L) covers ~5 gearbox services."
            ),
            maintenanceGuide = symStandardGuide(3000.0, false, "0.8 L SAE 10W-40 JASO MB", "0.18 L SAE 85W-140")
        ),
        ScooterSpec(
            id = "sym_jet_14_125",
            brand = ScooterBrand.SYM,
            model = "Jet 14 125 (AC/LC)",
            yearFrom = 2017,
            yearTo = 2026,
            engineCc = 125,
            cooling = "Liquid-cooled 4T (EFI) / AC",
            tankCapacityLiters = 7.5,
            engineOilCapacity = "0.7–0.8 L (change) / 0.95 L (full)",
            engineOilSpec = "SAE 10W-40 • API SJ+",
            gearOilSpec = "0.17 L (change) / 0.18 L (full)",
            sparkPlug = "NGK CR7HSA / CR7E",
            frontTireSize = "100/90-14",
            rearTireSize = "110/80-14",
            tirePressureNote = "Front ~2.0 bar • Rear ~2.25 bar",
            brakeFluidSpec = "DOT 4 (Front & Rear Disc ABS on LC trim)",
            passportScheduleNote = "SYM Maroc 125cc+ warranty: 5 years or 100,000 km. Prefer the EFI liquid-cooled ABS trim for urban heat resilience.",
            hasEfi = true,
            hasDualDiscAbs = true,
            recommendedEngineOilProduct = iponeR4000Scoot10w40(
                changeVolumeMl = 800,
                maxVolumeMl = 950,
                breakInNote = "Initial change at 300 km, then every 3,000 km.",
                compatibilityNote = "IPONE R4000 Scoot 10W-40 (91 MAD) fits Jet 14 125 AC & LC."
            ),
            recommendedGearOilProduct = iponeTrans4_80w140(
                changeVolumeMl = 170,
                fullVolumeMl = 180,
                compatibilityNote = "IPONE Trans 4 80W-140 (1 L) provides durable hypoid gear protection."
            ),
            maintenanceGuide = symStandardGuide(3000.0, true, "0.8 L SAE 10W-40", "0.17 L hypoid gear oil")
        ),
        ScooterSpec(
            id = "sym_jet_x_125",
            brand = ScooterBrand.SYM,
            model = "Jet X 125",
            yearFrom = 2022,
            yearTo = 2026,
            engineCc = 125,
            cooling = "Liquid-cooled 4T (EFI)",
            tankCapacityLiters = 7.5,
            engineOilCapacity = "0.8 L (change) / 0.95 L (full)",
            engineOilSpec = "SAE 10W-40 • API SJ / JASO MB",
            gearOilSpec = "0.17–0.18 L • SAE 85W-140",
            sparkPlug = "NGK CR7E",
            frontTireSize = "100/90-14",
            rearTireSize = "100/90-14",
            tirePressureNote = "Front 2.0 bar • Rear 2.25 bar",
            brakeFluidSpec = "DOT 4 (Front Disc 260 mm + Rear Disc 220 mm ABS + TCS)",
            powerTorque = "7.5 kW (~10.2 ch) @ 8,500 rpm • CVT automatic",
            dimensionsWeight = "2000 × 760 × 1115 mm • Seat 770 mm • 128 kg dry",
            fuelRecommendation = "Unleaded #95 • 7.5 L tank",
            sourceLabel = "SYM Maroc (symaroc.com) — 5 ans / 100 000 km",
            passportScheduleNote = "SYM Maroc 125cc+ warranty: 5 years or 100,000 km (whichever comes first). Keyless start, liquid cooling, ABS + TCS — keep battery healthy and change oil every 3,000–4,000 km.",
            notes = "Aggressive sporty 124.6 cc liquid-cooled EFI city scooter (128 kg, 770 mm seat) featuring Keyless ignition, 14\" wheels, dual rear shocks, and front 260 mm / rear 220 mm discs with ABS + TCS.",
            hasEfi = true,
            hasDualDiscAbs = true,
            recommendedEngineOilProduct = iponeR4000Scoot10w40(
                changeVolumeMl = 800,
                maxVolumeMl = 950,
                breakInNote = "Initial change at 300 km, then every 3,000–4,000 km.",
                compatibilityNote = "IPONE R4000 Scoot 10W-40 (91 MAD) fits Jet X 125 LC EFI."
            ),
            recommendedGearOilProduct = iponeTrans4_80w140(
                changeVolumeMl = 180,
                fullVolumeMl = 190,
                compatibilityNote = "IPONE Trans 4 80W-140 (1 L) covers ~5 gearbox changes."
            ),
            maintenanceGuide = symStandardGuide(3000.0, true, "0.8 L SAE 10W-40 synthetic", "0.18 L SAE 85W-140")
        ),
        ScooterSpec(
            id = "sym_fiddle_125",
            brand = ScooterBrand.SYM,
            model = "Fiddle 125 (III / IV)",
            yearFrom = 2015,
            yearTo = 2026,
            engineCc = 125,
            cooling = "Liquid-cooled 4T (Fiddle IV EFI) / AC",
            tankCapacityLiters = 6.2,
            engineOilCapacity = "0.8 L (change)",
            engineOilSpec = "SAE 10W-40",
            gearOilSpec = "0.11 L • SAE 85W-140",
            sparkPlug = "NGK CR7HSA",
            frontTireSize = "110/70-12",
            rearTireSize = "120/70-12",
            tirePressureNote = "Front ~1.75–2.0 bar • Rear ~2.25 bar",
            brakeFluidSpec = "DOT 4 (Front & Rear Disc ABS on Fiddle IV)",
            passportScheduleNote = "SYM Maroc 125cc+ warranty: 5 years or 100,000 km.",
            hasEfi = true,
            hasDualDiscAbs = true,
            recommendedEngineOilProduct = iponeR4000Scoot10w40(
                changeVolumeMl = 800,
                maxVolumeMl = 900,
                breakInNote = "Initial change at 300 km, then every 2,500–3,000 km.",
                compatibilityNote = "IPONE R4000 Scoot 10W-40 (91 MAD) fits Fiddle 125."
            ),
            recommendedGearOilProduct = iponeTranscoot125ml(
                changeVolumeMl = 110,
                fullVolumeMl = 120,
                compatibilityNote = "Single 125 ml IPONE Transcoot tube (47 MAD) covers one gear oil change."
            ),
            maintenanceGuide = symStandardGuide(2500.0, true, "0.8 L SAE 10W-40", "0.11 L SAE 85W-140")
        ),
        ScooterSpec(
            id = "sym_cruisym_125",
            brand = ScooterBrand.SYM,
            model = "Cruisym α 125",
            yearFrom = 2018,
            yearTo = 2026,
            engineCc = 125,
            cooling = "Liquid-cooled 4T (EFI)",
            tankCapacityLiters = 12.0,
            engineOilCapacity = "0.8 L (change) / 1.0 L (full)",
            engineOilSpec = "SAE 10W-40 synthetic",
            gearOilSpec = "0.16–0.18 L • SAE 85W-140",
            sparkPlug = "NGK CR7E",
            frontTireSize = "120/70-14",
            rearTireSize = "140/60-13",
            tirePressureNote = "Front ~2.0 bar • Rear ~2.5 bar",
            brakeFluidSpec = "DOT 4 (Front & Rear Disc ABS)",
            passportScheduleNote = "SYM Maroc 125cc+ warranty: 5 years or 100,000 km.",
            hasEfi = true,
            hasDualDiscAbs = true,
            recommendedEngineOilProduct = iponeR4000Scoot10w40(
                changeVolumeMl = 800,
                maxVolumeMl = 1000,
                breakInNote = "Initial change at 300–1,000 km, then every 4,000 km.",
                compatibilityNote = "IPONE R4000 Scoot 10W-40 (91 MAD) covers Cruisym 125 LC EFI."
            ),
            recommendedGearOilProduct = iponeTrans4_80w140(
                changeVolumeMl = 170,
                fullVolumeMl = 180,
                compatibilityNote = "IPONE Trans 4 80W-140 (1 L) covers ~5 gearbox changes."
            ),
            maintenanceGuide = symStandardGuide(4000.0, true, "0.8 L SAE 10W-40 synthetic", "0.17 L SAE 85W-140")
        ),
        ScooterSpec(
            id = "sym_adx_125",
            brand = ScooterBrand.SYM,
            model = "ADX 125",
            yearFrom = 2023,
            yearTo = 2026,
            engineCc = 125,
            cooling = "Liquid-cooled 4T (EFI)",
            tankCapacityLiters = 15.0,
            engineOilCapacity = "0.8 L (change) / 1.0 L (full)",
            engineOilSpec = "SAE 10W-40 synthetic",
            gearOilSpec = "0.11–0.13 L • SAE 85W-140",
            sparkPlug = "NGK CR7E",
            frontTireSize = "120/70-13",
            rearTireSize = "130/70-13",
            tirePressureNote = "Front ~2.0 bar • Rear ~2.25 bar",
            brakeFluidSpec = "DOT 4 (Front & Rear Disc ABS + TCS)",
            passportScheduleNote = "SYM Maroc 125cc+ warranty: 5 years or 100,000 km.",
            notes = "Crossover adventure 125cc scooter with EFI, liquid cooling, ABS + TCS, large 15 L tank & Start/Stop.",
            hasEfi = true,
            hasDualDiscAbs = true,
            recommendedEngineOilProduct = iponeR4000Scoot10w40(
                changeVolumeMl = 800,
                maxVolumeMl = 1000,
                breakInNote = "Initial change at 300–1,000 km, then every 4,000 km.",
                compatibilityNote = "IPONE R4000 Scoot 10W-40 (91 MAD) fits ADX 125 LC EFI."
            ),
            recommendedGearOilProduct = iponeTranscoot125ml(
                changeVolumeMl = 120,
                fullVolumeMl = 130,
                compatibilityNote = "Single 125 ml IPONE Transcoot tube (47 MAD) covers one gear oil change."
            ),
            maintenanceGuide = symStandardGuide(4000.0, true, "0.8 L SAE 10W-40", "0.12 L SAE 85W-140")
        ),
        ScooterSpec(
            id = "sym_husky_adv_200",
            brand = ScooterBrand.SYM,
            model = "Husky ADV 200",
            yearFrom = 2024,
            yearTo = 2026,
            engineCc = 175,
            cooling = "Liquid-cooled 4T (OHC 4V, EFI)",
            tankCapacityLiters = 15.0,
            engineOilCapacity = "0.9 L (change) / 1.0 L (full)",
            engineOilSpec = "SAE 10W-40 synthetic • API SJ+",
            gearOilSpec = "0.16–0.18 L • SAE 85W-140",
            sparkPlug = "NGK CR7E",
            frontTireSize = "120/70-13",
            rearTireSize = "130/70-13",
            tirePressureNote = "Front 2.0 bar • Rear 2.25–2.5 bar",
            brakeFluidSpec = "DOT 4 (Front Disc 260 mm + Rear Disc 233 mm ABS + TCS)",
            powerTorque = "12.0 kW (~16.3 ch) @ 8,000 rpm • 15.6 Nm @ 7,000 rpm",
            dimensionsWeight = "1980 × 780 × 1225 mm • Seat 810 mm • Wheelbase 1390 mm",
            fuelRecommendation = "Unleaded #95 • XL 15.0 L adventure tank",
            sourceLabel = "SYM Maroc (symaroc.com) — 5 ans / 100 000 km",
            passportScheduleNote = "SYM Maroc 125cc+ warranty: 5 years or 100,000 km (whichever comes first). Check coolant and oil every 4,000 km.",
            notes = "Adventure-styled 175 cc 4-valve liquid-cooled EFI crossover with 15 L long-range tank, unilateral rear mono-shock, 13\" wheels, and 260 mm / 233 mm disc brakes with ABS + TCS.",
            hasEfi = true,
            hasDualDiscAbs = true,
            recommendedEngineOilProduct = iponeR4000Rs10w40(
                changeVolumeMl = 900,
                maxVolumeMl = 1000,
                breakInNote = "Initial change at 300–1,000 km, then every 4,000 km.",
                compatibilityNote = "IPONE R4000 RS 10W-40 (100 MAD) handles sustained highway & adventure heat."
            ),
            recommendedGearOilProduct = iponeTrans4_80w140(
                changeVolumeMl = 170,
                fullVolumeMl = 180,
                compatibilityNote = "IPONE Trans 4 80W-140 (1 L, 140 MAD) covers ~5 gearbox changes."
            ),
            maintenanceGuide = symStandardGuide(4000.0, true, "0.9 L SAE 10W-40 synthetic", "0.17 L SAE 85W-140")
        ),
        ScooterSpec(
            id = "sym_cruisym_300",
            brand = ScooterBrand.SYM,
            model = "Cruisym α 300",
            yearFrom = 2018,
            yearTo = 2026,
            engineCc = 278,
            cooling = "Liquid-cooled 4T (EFI)",
            tankCapacityLiters = 12.0,
            engineOilCapacity = "1.2 L (change) / 1.4 L (full)",
            engineOilSpec = "SAE 10W-40 synthetic",
            gearOilSpec = "0.18 L • SAE 85W-140",
            sparkPlug = "NGK CR8E",
            frontTireSize = "120/70-14",
            rearTireSize = "140/60-13",
            tirePressureNote = "Front ~2.0 bar • Rear ~2.5 bar",
            brakeFluidSpec = "DOT 4 (Front & Rear Disc ABS + TCS)",
            passportScheduleNote = "SYM Maroc 125cc+ warranty: 5 years or 100,000 km.",
            hasEfi = true,
            hasDualDiscAbs = true,
            recommendedEngineOilProduct = iponeR4000Rs10w40(
                changeVolumeMl = 1200,
                maxVolumeMl = 1400,
                breakInNote = "Requires ~1.2 L (buy 2× 1 L bottles); change every 5,000 km.",
                compatibilityNote = "IPONE R4000 RS 10W-40 (100 MAD) is ideal for 278 cc LC highway touring."
            ),
            recommendedGearOilProduct = iponeTrans4_80w140(
                changeVolumeMl = 180,
                fullVolumeMl = 190,
                compatibilityNote = "IPONE Trans 4 80W-140 (1 L) covers ~5 gearbox changes."
            ),
            maintenanceGuide = symStandardGuide(5000.0, true, "1.2 L SAE 10W-40 synthetic", "0.18 L SAE 85W-140")
        ),
        ScooterSpec(
            id = "sym_joyride_300",
            brand = ScooterBrand.SYM,
            model = "Joyride 300",
            yearFrom = 2023,
            yearTo = 2026,
            engineCc = 278,
            cooling = "Liquid-cooled 4T (EFI)",
            tankCapacityLiters = 11.5,
            engineOilCapacity = "1.2 L (change) / 1.4 L (full)",
            engineOilSpec = "SAE 10W-40 synthetic • API SJ+",
            gearOilSpec = "0.18 L • SAE 85W-140",
            sparkPlug = "NGK CR8E",
            frontTireSize = "120/70-15",
            rearTireSize = "140/70-14",
            tirePressureNote = "Front 2.0 bar • Rear 2.5 bar",
            brakeFluidSpec = "DOT 4 (Front Disc 260 mm + Rear Disc 240 mm ABS)",
            powerTorque = "19.0 kW (~25.8 ch) @ 8,000 rpm • CVT automatic",
            dimensionsWeight = "2215 × 765 × 1400 mm • Seat 770 mm • 186 kg dry",
            fuelRecommendation = "Unleaded #95 • 11.5 L tank",
            sourceLabel = "SYM Maroc (symaroc.com) — 5 ans / 100 000 km",
            passportScheduleNote = "SYM Maroc 125cc+ warranty: 5 years or 100,000 km (whichever comes first). Break-in at 300–1,000 km, then oil every 5,000 km.",
            notes = "Flat-floor comfort maxi-scooter (186 kg, low 770 mm seat) with 278.3 cc liquid-cooled EFI engine (25.8 ch), Keyless ignition, 15\"/14\" wheels, 11.5 L tank, and 260 mm / 240 mm disc brakes with ABS.",
            hasEfi = true,
            hasDualDiscAbs = true,
            recommendedEngineOilProduct = iponeR4000Rs10w40(
                changeVolumeMl = 1200,
                maxVolumeMl = 1400,
                breakInNote = "Requires ~1.2 L per change (buy 2× 1 L bottles); service every 5,000 km.",
                compatibilityNote = "IPONE R4000 RS 10W-40 (100 MAD) provides high-temp protection for 300cc touring."
            ),
            recommendedGearOilProduct = iponeTrans4_80w140(
                changeVolumeMl = 180,
                fullVolumeMl = 190,
                compatibilityNote = "IPONE Trans 4 80W-140 (1 L) covers ~5 gearbox changes."
            ),
            maintenanceGuide = symStandardGuide(5000.0, true, "1.2 L SAE 10W-40 synthetic", "0.18 L SAE 85W-140")
        ),
        ScooterSpec(
            id = "sym_husky_adv_300",
            brand = ScooterBrand.SYM,
            model = "Husky ADV 300",
            yearFrom = 2024,
            yearTo = 2026,
            engineCc = 278,
            cooling = "Liquid-cooled 4T (SOHC Euro 5+, EFI)",
            tankCapacityLiters = 16.0,
            engineOilCapacity = "1.2 L (change) / 1.4 L (full)",
            engineOilSpec = "SAE 10W-40 synthetic • API SJ+",
            gearOilSpec = "0.18 L • SAE 85W-140",
            sparkPlug = "NGK CR8E",
            frontTireSize = "120/70-15",
            rearTireSize = "140/70-14",
            tirePressureNote = "Front 2.0 bar • Rear 2.5 bar",
            brakeFluidSpec = "DOT 4 (Front & Rear Disc ABS + TCS)",
            powerTorque = "19.0 kW (~25.84 ch) @ 8,000 rpm • 26.0 Nm @ 6,000 rpm",
            dimensionsWeight = "2185 × 810 × 1325 mm • Seat 810 mm • Wheelbase 1510 mm",
            fuelRecommendation = "Unleaded #95 • XL 16.0 L adventure touring tank",
            sourceLabel = "SYM Maroc (symaroc.com) — 5 ans / 100 000 km",
            passportScheduleNote = "SYM Maroc 125cc+ warranty: 5 years or 100,000 km (whichever comes first). Euro 5+ engine — service every 5,000 km.",
            notes = "Long-range adventure maxi-scooter featuring a 278.3 cc Euro 5+ liquid-cooled EFI engine (25.84 ch / 26 Nm), massive 16 L tank, 15\"/14\" wheels, dual rear shocks, and front/rear disc brakes with ABS + TCS.",
            hasEfi = true,
            hasDualDiscAbs = true,
            recommendedEngineOilProduct = iponeR4000Rs10w40(
                changeVolumeMl = 1200,
                maxVolumeMl = 1400,
                breakInNote = "Requires ~1.2 L per change (buy 2× 1 L bottles); service every 5,000 km.",
                compatibilityNote = "IPONE R4000 RS 10W-40 (100 MAD) protects 278 cc Euro 5+ engines on long Moroccan roads."
            ),
            recommendedGearOilProduct = iponeTrans4_80w140(
                changeVolumeMl = 180,
                fullVolumeMl = 190,
                compatibilityNote = "IPONE Trans 4 80W-140 (1 L) covers ~5 gearbox changes."
            ),
            maintenanceGuide = symStandardGuide(5000.0, true, "1.2 L SAE 10W-40 synthetic", "0.18 L SAE 85W-140")
        ),
        ScooterSpec(
            id = "sym_adx_tg_400",
            brand = ScooterBrand.SYM,
            model = "ADX TG 400",
            yearFrom = 2025,
            yearTo = 2026,
            engineCc = 399,
            cooling = "Liquid-cooled 4T (Euro 5+, EFI)",
            tankCapacityLiters = 13.0,
            engineOilCapacity = "1.8 L (change) / 2.0 L (with filter)",
            engineOilSpec = "SAE 10W-40 synthetic • API SM / JASO MA2",
            gearOilSpec = "Final chain drive (clean & lube every 500–1,000 km)",
            sparkPlug = "NGK CR8E",
            frontTireSize = "120/70-15",
            rearTireSize = "150/70-14",
            tirePressureNote = "Front 2.25 bar • Rear 2.5 bar",
            brakeFluidSpec = "DOT 4 (Front & Rear Disc ABS + Switchable TCS)",
            powerTorque = "25.5 kW (~34.7 ch) @ 7,000 rpm • 37.2 Nm @ 5,500 rpm",
            dimensionsWeight = "2166 × 920 × 1460 mm • Seat 790 mm • 32 L storage • 213 kg dry",
            fuelRecommendation = "Unleaded #95 • ~4.0 L / 100 km (13.0 L tank)",
            sourceLabel = "SYM Maroc (symaroc.com) — 5 ans / 100 000 km",
            passportScheduleNote = "SYM Maroc 125cc+ warranty: 5 years or 100,000 km (whichever comes first). Final drive is a motorcycle chain — clean, lube & check slack every 500–1,000 km.",
            notes = "Flagship 399 cc Euro 5+ adventure maxi-scooter (34.7 ch / 37.2 Nm, 213 kg) with inverted front fork, adjustable preload mono-shock, final chain drive, Keyless ignition, adjustable windscreen, 32 L under-seat storage, and disc ABS + switchable TCS.",
            hasEfi = true,
            hasDualDiscAbs = true,
            recommendedEngineOilProduct = iponeR4000Rs10w40(
                changeVolumeMl = 1800,
                maxVolumeMl = 2000,
                breakInNote = "Requires ~1.8–2.0 L with oil filter (buy 2× 1 L bottles); service every 5,000 km.",
                compatibilityNote = "IPONE R4000 RS 10W-40 (100 MAD/L, JASO MA2) fits high-torque 399 cc chain-drive maxi-scooters."
            ),
            maintenanceGuide = symStandardGuide(5000.0, true, "1.8–2.0 L SAE 10W-40 synthetic + oil filter", "Final chain drive — clean, lubricate & inspect tension every 500–1,000 km")
        ),
        ScooterSpec(
            id = "sym_maxsym_tl_508",
            brand = ScooterBrand.SYM,
            model = "Maxsym TL 508",
            yearFrom = 2022,
            yearTo = 2026,
            engineCc = 508,
            cooling = "Liquid-cooled 4T Twin (Euro 5+, EFI)",
            tankCapacityLiters = 12.5,
            engineOilCapacity = "2.7 L (change) / 3.0 L (with filter)",
            engineOilSpec = "SAE 10W-40 full/semi-synthetic • JASO MA2",
            gearOilSpec = "Final chain drive (clean & lube every 500–1,000 km)",
            sparkPlug = "NGK CR8E (pair)",
            frontTireSize = "120/70-15 56H",
            rearTireSize = "160/60-15 67H",
            tirePressureNote = "Front 2.25 bar • Rear 2.5–2.8 bar",
            brakeFluidSpec = "DOT 4 (Dual Front 275 mm 4-Piston Radial + Rear 275 mm Disc ABS)",
            powerTorque = "33.5 kW (~45.55 ch) @ 6,750 rpm • Inline Twin",
            dimensionsWeight = "2215 × 800 × 1442 mm • Wheelbase 1543 mm • 227 kg dry",
            fuelRecommendation = "Unleaded SP98 E5 / #95 • 12.5 L tank",
            sourceLabel = "SYM Maroc (symaroc.com) — 5 ans / 100 000 km",
            passportScheduleNote = "SYM Maroc 125cc+ warranty: 5 years or 100,000 km (whichever comes first). Twin-cylinder wet-clutch engine + chain final drive — service oil & filter every 5,000 km and maintain chain tension.",
            notes = "Sport flagship 508 cc inline-twin maxi-scooter (45.55 ch, 227 kg) with inverted front fork, adjustable mono-shock, final chain drive, dual 275 mm radial 4-piston front discs + 275 mm rear disc with ABS, and 15-inch wheels.",
            hasEfi = true,
            hasDualDiscAbs = true,
            recommendedEngineOilProduct = iponeR4000Rs10w40(
                changeVolumeMl = 2700,
                maxVolumeMl = 3000,
                breakInNote = "Inline twin uses ~2.7–3.0 L with filter (buy 3× 1 L bottles); service every 5,000 km.",
                compatibilityNote = "IPONE R4000 RS 10W-40 (100 MAD/L, JASO MA2) is engineered for wet-clutch multi-cylinder powertrains."
            ),
            maintenanceGuide = symStandardGuide(5000.0, true, "2.7–3.0 L SAE 10W-40 JASO MA2 + oil filter", "Final chain drive — clean, lube & check slack every 500–1,000 km")
        ),

        // ==================== HONDA (5) ====================
        ScooterSpec(
            id = "honda_pcx_125",
            brand = ScooterBrand.HONDA,
            model = "PCX 125",
            yearFrom = 2014,
            yearTo = 2026,
            engineCc = 125,
            cooling = "Liquid-cooled 4T (eSP+ EFI)",
            tankCapacityLiters = 8.1,
            engineOilCapacity = "0.8 L (drain) / 0.85 L (strainer)",
            engineOilSpec = "SAE 10W-30 • JASO MB",
            gearOilSpec = "0.12 L • SAE 10W-30 MB",
            sparkPlug = "NGK LMAR8L-9 (0.8–0.9 mm)",
            frontTireSize = "110/70-14",
            rearTireSize = "130/70-13",
            tirePressureNote = "Front ~2.0 bar • Rear ~2.25 bar",
            hasEfi = true,
            recommendedEngineOilProduct = iponeR4000Rs10w30(
                changeVolumeMl = 800,
                maxVolumeMl = 850,
                breakInNote = "Initial change at 1,000 km, then every 6,000 km (or 4,000 km in dense Moroccan traffic).",
                compatibilityNote = "IPONE R4000 RS 10W-30 (100 MAD) matches Honda eSP+ SAE 10W-30 viscosity."
            ),
            maintenanceGuide = hondaScooterGuide(
                oilIntervalKm = 6000.0,
                beltIntervalKm = 24000.0,
                sparkIntervalKm = 12000.0,
                airFilterKm = 18000.0,
                oilNote = "0.8 L SAE 10W-30 JASO MB"
            )
        ),
        ScooterSpec(
            id = "honda_sh125i",
            brand = ScooterBrand.HONDA,
            model = "SH125i",
            yearFrom = 2013,
            yearTo = 2026,
            engineCc = 125,
            cooling = "Liquid-cooled 4V eSP+ EFI",
            tankCapacityLiters = 7.0,
            engineOilCapacity = "0.8 L (drain) / 0.9 L (full)",
            engineOilSpec = "SAE 10W-30 • JASO MB",
            gearOilSpec = "0.12 L • SAE 10W-30 MB",
            sparkPlug = "NGK LMAR8L-9 (0.8–0.9 mm)",
            frontTireSize = "100/80-16",
            rearTireSize = "120/80-16",
            tirePressureNote = "Front 2.0 bar • Rear 2.25 bar (2.5 bar with passenger) • Michelin City Grip 2 16\" upgrade recommended",
            brakeFluidSpec = "DOT 4 (240 mm Front & 240 mm Rear Disc • Dual-Channel ABS + HSTC)",
            batterySpec = "12V 7Ah AGM (YTZ8V)",
            fuseSpec = "30A main / 15A EFI & ABS / 10A lighting",
            powerTorque = "124.8 cm³ eSP+ 4V • 9.6 kW (~13.0 CH) @ 8,250 rpm • 12.0 Nm @ 6,500 rpm",
            dimensionsWeight = "2,085 × 740 × 1,129 mm • Wheelbase 1,353 mm • Seat 799 mm • 137 kg kerb",
            fuelRecommendation = "Sans Plomb 95 (SP95) • 7.0 L under-floor tank (~2.2 L/100 km)",
            sourceLabel = "Honda SH125i eSP+ Owner's Manual (JF90 Euro 5/5+)",
            passportScheduleNote = "1,000 km break-in check, then engine oil every 6,000 km (or 4,000 km in heavy Moroccan city stop-and-go), air filter & spark plug at 18,000 km, CVT V-belt at 24,000 km.",
            notes = "Flat floorboard, 16-inch high wheels, Idling Stop, Honda Smart Key & Smart Top Box, Dual-Channel ABS + HSTC traction control. Upgrade to Michelin City Grip 2 (100/80-16 & 120/80-16) for wet-road grip. Pre-2020 generations have ~7.5 L tank.",
            hasEfi = true,
            hasDualDiscAbs = true,
            hasHstc = true,
            blueprintRes = R.drawable.img_blueprint_honda_sh125i_1798827111214,
            heroImageRes = R.drawable.img_hero_honda_sh125i_1798827110616,
            recommendedEngineOilProduct = iponeR4000Rs10w30(
                changeVolumeMl = 800,
                maxVolumeMl = 900,
                breakInNote = "Initial change at 1,000 km, then every 6,000 km (or 4,000 km in dense Moroccan traffic).",
                compatibilityNote = "IPONE R4000 RS 10W-30 (100 MAD) matches Honda SH125i eSP+ 10W-30 viscosity."
            ),
            maintenanceGuide = hondaScooterGuide(
                oilIntervalKm = 6000.0,
                beltIntervalKm = 24000.0,
                sparkIntervalKm = 18000.0,
                airFilterKm = 18000.0,
                oilNote = "0.8–0.9 L SAE 10W-30 JASO MB"
            )
        ),
        ScooterSpec(
            id = "honda_sh350i",
            brand = ScooterBrand.HONDA,
            model = "SH350i",
            yearFrom = 2021,
            yearTo = 2026,
            engineCc = 330,
            cooling = "Liquid-cooled 4V eSP+ EFI",
            tankCapacityLiters = 9.1,
            engineOilCapacity = "1.3 L (drain) / 1.5 L (w/ filter)",
            engineOilSpec = "SAE 10W-30 • JASO MB",
            gearOilSpec = "0.16 L • SAE 10W-30 MB",
            sparkPlug = "NGK LMAR8L-9 (0.8–0.9 mm)",
            frontTireSize = "110/70-16",
            rearTireSize = "130/70R16",
            tirePressureNote = "Front 2.0 bar • Rear 2.25 bar (2.5 bar with passenger) • Michelin City Grip 2 16\" upgrade recommended",
            brakeFluidSpec = "DOT 4 (256 mm Front & 256 mm Rear Disc • Dual-Channel ABS + HSTC)",
            batterySpec = "12V 8.6Ah AGM (YTZ10S)",
            fuseSpec = "30A main / 15A EFI & ABS / 10A lighting",
            powerTorque = "330 cm³ eSP+ 4V • 21.5 kW (~29.2 CH) @ 7,500 rpm • 31.5 Nm @ 5,250 rpm",
            dimensionsWeight = "2,160 × 742 × 1,161 mm • Wheelbase 1,452 mm • Seat 805 mm • 174 kg kerb",
            fuelRecommendation = "Sans Plomb 95 (SP95) • 9.1 L tank (~3.3 L/100 km)",
            sourceLabel = "Honda SH350i eSP+ Owner's Manual (NF11 Euro 5/5+)",
            passportScheduleNote = "1,000 km break-in check, then engine oil every 8,000 km (or 5,000–6,000 km in dense urban traffic / summer heat), air filter & spark plug at 18,000 km, CVT V-belt at 24,000 km.",
            notes = "Flagship flat-floor 16-inch commuter & highway maxi-scooter with 330cc eSP+ 4V engine, Dual-Channel ABS + HSTC traction control, Honda Smart Key & matching Smart Top Box, and USB-C under-seat port. Upgrade to Michelin City Grip 2 (110/70-16 & 130/70R16) for superior rain & tram-track grip.",
            hasEfi = true,
            hasDualDiscAbs = true,
            hasHstc = true,
            blueprintRes = R.drawable.img_blueprint_honda_sh350i_1798827110819,
            heroImageRes = R.drawable.img_hero_honda_sh350i_1798827108830,
            recommendedEngineOilProduct = iponeR4000Rs10w30(
                changeVolumeMl = 1300,
                maxVolumeMl = 1500,
                breakInNote = "Initial change at 1,000 km; requires 1.3–1.5 L with filter (buy 2× 1 L bottles), then every 8,000 km.",
                compatibilityNote = "IPONE R4000 RS 10W-30 (100 MAD/L) suits Honda SH350i 330cc eSP+ engines."
            ),
            maintenanceGuide = hondaScooterGuide(
                oilIntervalKm = 8000.0,
                beltIntervalKm = 24000.0,
                sparkIntervalKm = 18000.0,
                airFilterKm = 18000.0,
                oilNote = "1.5 L SAE 10W-30 JASO MB with filter"
            )
        ),
        ScooterSpec(
            id = "honda_forza_125",
            brand = ScooterBrand.HONDA,
            model = "Forza 125",
            yearFrom = 2015,
            yearTo = 2026,
            engineCc = 125,
            cooling = "Liquid-cooled 4T (eSP+ EFI)",
            tankCapacityLiters = 11.7,
            engineOilCapacity = "0.8 L (drain) / 0.9 L (full)",
            engineOilSpec = "SAE 10W-30 • JASO MB",
            gearOilSpec = "0.14 L • SAE 10W-30 MB",
            sparkPlug = "NGK LMAR8L-9 (0.8–0.9 mm)",
            frontTireSize = "120/70-15",
            rearTireSize = "140/70-14",
            tirePressureNote = "Front ~2.0 bar • Rear ~2.25 bar",
            brakeFluidSpec = "DOT 4 (Front & Rear Disc ABS + HSTC)",
            hasEfi = true,
            hasDualDiscAbs = true,
            recommendedEngineOilProduct = iponeR4000Rs10w30(
                changeVolumeMl = 800,
                maxVolumeMl = 900,
                breakInNote = "Initial change at 1,000 km, then every 6,000 km.",
                compatibilityNote = "IPONE R4000 RS 10W-30 (100 MAD) matches Honda Forza 125 10W-30 spec."
            ),
            maintenanceGuide = hondaScooterGuide(
                oilIntervalKm = 6000.0,
                beltIntervalKm = 24000.0,
                sparkIntervalKm = 18000.0,
                airFilterKm = 18000.0,
                oilNote = "0.8 L SAE 10W-30 JASO MB"
            )
        ),
        ScooterSpec(
            id = "honda_adv_350",
            brand = ScooterBrand.HONDA,
            model = "ADV 350",
            yearFrom = 2022,
            yearTo = 2026,
            engineCc = 330,
            cooling = "Liquid-cooled 4T (eSP+ EFI)",
            tankCapacityLiters = 11.7,
            engineOilCapacity = "1.3 L (drain) / 1.5 L (w/ filter)",
            engineOilSpec = "SAE 10W-30 • JASO MB",
            gearOilSpec = "0.16 L • SAE 10W-30 MB",
            sparkPlug = "NGK LMAR8L-9 (0.8–0.9 mm)",
            frontTireSize = "120/70-15",
            rearTireSize = "140/70-14",
            tirePressureNote = "Front ~2.0 bar • Rear ~2.5 bar",
            brakeFluidSpec = "DOT 4 (Front & Rear Disc ABS + HSTC)",
            hasEfi = true,
            hasDualDiscAbs = true,
            recommendedEngineOilProduct = iponeR4000Rs10w30(
                changeVolumeMl = 1300,
                maxVolumeMl = 1500,
                breakInNote = "Requires 1.3–1.5 L with filter (buy 2× 1 L bottles); change every 8,000 km.",
                compatibilityNote = "IPONE R4000 RS 10W-30 (100 MAD/L) suits Honda 330cc eSP+ engines."
            ),
            maintenanceGuide = hondaScooterGuide(
                oilIntervalKm = 8000.0,
                beltIntervalKm = 24000.0,
                sparkIntervalKm = 18000.0,
                airFilterKm = 18000.0,
                oilNote = "1.5 L SAE 10W-30 JASO MB with filter"
            )
        ),
        ScooterSpec(
            id = "honda_xadv_750",
            brand = ScooterBrand.HONDA,
            model = "X-ADV 750",
            yearFrom = 2017,
            yearTo = 2026,
            engineCc = 745,
            cooling = "Liquid-cooled 4T Twin (EFI DCT)",
            tankCapacityLiters = 13.2,
            engineOilCapacity = "3.2 L (drain) / 3.4 L (w/ DCT filters)",
            engineOilSpec = "SAE 10W-30 • API SG+ / JASO MA",
            gearOilSpec = "DCT shared + clutch filter",
            sparkPlug = "NGK IFR6G-11K (1.0–1.1 mm)",
            frontTireSize = "120/70R17",
            rearTireSize = "160/60R15",
            tirePressureNote = "Front ~2.5 bar • Rear ~2.8 bar",
            brakeFluidSpec = "DOT 4 (Dual Front Disc + Rear Disc ABS)",
            notes = "Uses Dual Clutch Transmission (DCT) — replace both oil & DCT filters together.",
            hasEfi = true,
            hasDualDiscAbs = true,
            recommendedEngineOilProduct = iponeR4000Rs10w30(
                changeVolumeMl = 3200,
                maxVolumeMl = 3400,
                breakInNote = "Requires 3.2–3.4 L with both engine & DCT filters (buy 4× 1 L bottles).",
                compatibilityNote = "IPONE R4000 RS 10W-30 (JASO MA2, 100 MAD/L) is safe for Honda DCT wet clutches."
            ),
            maintenanceGuide = hondaScooterGuide(
                oilIntervalKm = 12000.0,
                beltIntervalKm = 24000.0,
                sparkIntervalKm = 48000.0,
                airFilterKm = 24000.0,
                oilNote = "3.4 L SAE 10W-30 + engine & DCT filters",
                isChainDrive = true
            )
        ),

        // ==================== YAMAHA (7) ====================
        ScooterSpec(
            id = "yamaha_neos_50",
            brand = ScooterBrand.YAMAHA,
            model = "Neo's 4 (50cc Petrol)",
            yearFrom = 2009,
            yearTo = 2024,
            engineCc = 49,
            blueprintRes = R.drawable.img_blueprint_yamaha_neos_50_1798824346593,
            heroImageRes = R.drawable.img_hero_yamaha_neos_50_1798824314509,
            cooling = "Liquid-cooled 4T (SOHC, 3V EFI Euro 4)",
            tankCapacityLiters = 5.4,
            engineOilCapacity = "0.78 L (change) / 0.85 L (total)",
            engineOilSpec = "SAE 10W-40 • API SJ+ / JASO MB (IPONE R4000 Scoot)",
            gearOilSpec = "0.11 L • SAE 80W-90 (IPONE Transcoot 125 ml)",
            sparkPlug = "NGK CR7E (0.7–0.8 mm)",
            frontTireSize = "120/70-12",
            rearTireSize = "130/70-12",
            tirePressureNote = "Front 1.75–2.0 bar (25–29 psi) • Rear 2.0–2.25 bar (29–33 psi)",
            brakeFluidSpec = "DOT 4 (Front Disc 190 mm / Rear Drum 110 mm)",
            batterySpec = "12V 6Ah MF (YTX7A-BS / YT7B-BS)",
            fuseSpec = "15A main / 7.5A–10A auxiliary",
            powerTorque = "2.3 kW (~3.1 CH) @ 7,000 rpm • 3.15 Nm @ 7,000 rpm",
            dimensionsWeight = "1840 × 663 × 1125 mm • Seat 790 mm • 95 kg wet",
            fuelRecommendation = "Unleaded #95 (E10 compatible)",
            sourceLabel = "Yamaha Neo's 4 (YF50) Owner's Manual — Morocco 50cc Cyclomoteur",
            passportScheduleNote = "Liquid-cooled 4-stroke EFI 50cc: break-in oil + gear oil at 1,000 km, then engine oil (0.78 L 10W-40) every 3,000 km, gear oil (0.11 L) every 6,000–10,000 km, and coolant flush every 2 years / 12,000 km.",
            notes = "Iconic Moroccan urban 50cc petrol scooter with signature twin-eye headlights, flat floorboard, whisper-quiet liquid-cooled 4-stroke EFI engine, and ultra-low fuel consumption (~2.2 L/100 km). Check coolant level monthly in Moroccan summer heat.",
            hasEfi = true,
            recommendedEngineOilProduct = iponeR4000Scoot10w40(
                changeVolumeMl = 780,
                maxVolumeMl = 850,
                breakInNote = "Initial change at 1,000 km, then every 3,000 km (0.78 L SAE 10W-40).",
                compatibilityNote = "IPONE R4000 Scoot 10W-40 (91 MAD) or Yamalube 10W-40 protects the liquid-cooled Neo's 4 engine in hot stop-and-go traffic."
            ),
            recommendedGearOilProduct = iponeTranscoot125ml(
                changeVolumeMl = 110,
                fullVolumeMl = 125,
                compatibilityNote = "IPONE Transcoot 80W-90 (125 ml nozzle tube, 47 MAD) matches the exact 0.11 L final gear fill cleanly."
            ),
            maintenanceGuide = listOf(
                MaintenanceGuideItem("Break-in Service", MaintenanceCategory.GENERAL, 1000.0, 60, "First Service", "Replace factory engine oil (0.78 L) & gear oil (0.11 L); check coolant level, brakes & fasteners"),
                MaintenanceGuideItem("Engine Oil Change", MaintenanceCategory.OIL_CHANGE, 3000.0, 365, "Replace", "0.78 L SAE 10W-40 (API SJ+ / JASO MB — IPONE R4000 Scoot) & clean mesh strainer"),
                MaintenanceGuideItem("Final Gear Oil", MaintenanceCategory.OIL_CHANGE, 6000.0, 730, "Replace", "0.11 L SAE 80W-90 (IPONE Transcoot 125 ml tube)"),
                MaintenanceGuideItem("Air Filter Element", MaintenanceCategory.FILTER, 6000.0, 365, "Clean / Replace", "Inspect/clean every 3,000 km; replace every 6,000 km (sooner in dusty city traffic)"),
                MaintenanceGuideItem("Spark Plug", MaintenanceCategory.SPARK_PLUG, 8000.0, 730, "Replace", "NGK CR7E (gap 0.7–0.8 mm); inspect at 4,000 km"),
                MaintenanceGuideItem("Coolant Flush", MaintenanceCategory.GENERAL, 12000.0, 730, "Replace", "Flush & refill silicate-free ethylene-glycol coolant every 2 years / 12,000 km"),
                MaintenanceGuideItem("Drive Belt & CVT Rollers", MaintenanceCategory.BELT, 12000.0, 1095, "Replace", "Inspect V-belt width, variator rollers, and clutch shoes; clean CVT dust"),
                MaintenanceGuideItem("Brake Fluid & Pads/Shoes", MaintenanceCategory.BRAKES, 12000.0, 730, "Replace", "Flush front 190 mm disc DOT 4 brake fluid every 2 years; inspect rear 110 mm drum shoes")
            )
        ),
        ScooterSpec(
            id = "yamaha_aerox_50",
            brand = ScooterBrand.YAMAHA,
            model = "Aerox 4 (50cc)",
            yearFrom = 2014,
            yearTo = 2024,
            engineCc = 49,
            blueprintRes = R.drawable.img_blueprint_yamaha_aerox_50_1798824316676,
            heroImageRes = R.drawable.img_hero_yamaha_aerox_50_1798824316902,
            cooling = "Liquid-cooled 4T (SOHC, 4V EFI Euro 4)",
            tankCapacityLiters = 6.0,
            engineOilCapacity = "0.78 L (change) / 0.85 L (total)",
            engineOilSpec = "SAE 10W-40 • API SJ+ / JASO MB (IPONE R4000 Scoot / RS)",
            gearOilSpec = "0.11 L • SAE 80W-90 (IPONE Transcoot 125 ml)",
            sparkPlug = "NGK CR7E (0.7–0.8 mm)",
            frontTireSize = "120/70-13",
            rearTireSize = "130/60-13",
            tirePressureNote = "Front 1.8–2.0 bar (26–29 psi) • Rear 2.0–2.25 bar (29–33 psi)",
            brakeFluidSpec = "DOT 4 (Front 190 mm Disc + Rear 190 mm Disc)",
            batterySpec = "12V 6Ah MF (YTX7A-BS / YT7B-BS)",
            fuseSpec = "15A main / 7.5A–10A auxiliary",
            powerTorque = "2.5 kW (~3.4 CH) @ 7,000–7,250 rpm • 3.3–3.5 Nm @ 4,500–6,500 rpm",
            dimensionsWeight = "1870 × 705 × 1155 mm • Seat 817 mm • 97 kg wet",
            fuelRecommendation = "Unleaded #95 (E10 compatible)",
            sourceLabel = "Yamaha Aerox 4 (NS50F) Owner's Manual — Morocco 50cc Sport",
            passportScheduleNote = "R-Series liquid-cooled 4-valve EFI 50cc: break-in oil + gear oil at 1,000 km, engine oil (0.78 L 10W-40) every 3,000 km, gear oil (0.11 L) every 6,000 km, coolant flush every 2 years / 12,000 km.",
            notes = "Benchmark R-series supersport 50cc scooter in Morocco: rigid sport tunnel chassis, 13-inch 5-spoke wheels, dual 190 mm front & rear hydraulic disc brakes, and lively 4-valve liquid-cooled EFI engine. Keep both brake circuits bled every 2 years and monitor coolant expansion tank.",
            hasEfi = true,
            recommendedEngineOilProduct = iponeR4000Scoot10w40(
                changeVolumeMl = 780,
                maxVolumeMl = 850,
                breakInNote = "Initial change at 1,000 km, then every 3,000 km (or IPONE R4000 RS 10W-40 for spirited riding).",
                compatibilityNote = "IPONE R4000 Scoot 10W-40 (91 MAD) or R4000 RS 10W-40 (100 MAD) suits the high-revving 4V Aerox 4 engine."
            ),
            recommendedGearOilProduct = iponeTranscoot125ml(
                changeVolumeMl = 110,
                fullVolumeMl = 125,
                compatibilityNote = "IPONE Transcoot 80W-90 (125 ml nozzle tube, 47 MAD) covers the exact 0.11 L final reduction fill."
            ),
            maintenanceGuide = listOf(
                MaintenanceGuideItem("Break-in Service", MaintenanceCategory.GENERAL, 1000.0, 60, "First Service", "Replace factory engine oil (0.78 L) & gear oil (0.11 L); check coolant, dual discs & fasteners"),
                MaintenanceGuideItem("Engine Oil Change", MaintenanceCategory.OIL_CHANGE, 3000.0, 365, "Replace", "0.78 L SAE 10W-40 (IPONE R4000 Scoot / RS 10W-40) & clean oil strainer screen"),
                MaintenanceGuideItem("Final Gear Oil", MaintenanceCategory.OIL_CHANGE, 6000.0, 730, "Replace", "0.11 L SAE 80W-90 (IPONE Transcoot 125 ml tube)"),
                MaintenanceGuideItem("Air Filter Element", MaintenanceCategory.FILTER, 6000.0, 365, "Clean / Replace", "Clean foam/paper element every 3,000 km; replace every 6,000 km"),
                MaintenanceGuideItem("Spark Plug", MaintenanceCategory.SPARK_PLUG, 8000.0, 730, "Replace", "NGK CR7E (gap 0.7–0.8 mm); inspect electrode wear at 4,000 km"),
                MaintenanceGuideItem("Coolant Flush", MaintenanceCategory.GENERAL, 12000.0, 730, "Replace", "Replace silicate-free ethylene-glycol coolant every 2 years / 12,000 km"),
                MaintenanceGuideItem("Drive Belt & CVT Rollers", MaintenanceCategory.BELT, 12000.0, 1095, "Replace", "Inspect sport CVT belt, variator rollers, and clutch; blow out belt dust"),
                MaintenanceGuideItem("Front & Rear Disc Brake Fluid", MaintenanceCategory.BRAKES, 12000.0, 730, "Replace", "Flush DOT 4 brake fluid on both 190 mm front & rear hydraulic discs every 2 years")
            )
        ),
        ScooterSpec(
            id = "yamaha_nmax_125",
            brand = ScooterBrand.YAMAHA,
            model = "NMAX 125",
            yearFrom = 2015,
            yearTo = 2026,
            engineCc = 125,
            cooling = "Liquid-cooled 4T (SOHC, 4V Blue Core VVA EFI)",
            tankCapacityLiters = 7.1,
            engineOilCapacity = "0.9 L (change) / 1.0 L (total)",
            engineOilSpec = "Yamalube SAE 10W-40 • API SG+ / JASO MB",
            gearOilSpec = "0.10–0.15 L • SAE 80W-90 / 10W-30 gear oil",
            sparkPlug = "NGK CPR8EA-9 (0.8–0.9 mm)",
            frontTireSize = "110/70-13",
            rearTireSize = "130/70-13",
            tirePressureNote = "Front 1.5–2.0 bar (22–29 psi) • Rear 2.25–2.5 bar (33–36 psi)",
            brakeFluidSpec = "DOT 4 (Front & Rear Disc ABS + TCS)",
            batterySpec = "12V 6Ah AGM (Yuasa YTZ7V)",
            powerTorque = "~12.1 HP (9.0 kW) @ 8,000 rpm • 11.2 Nm @ 6,000 rpm",
            dimensionsWeight = "~132 kg wet weight • ~0.9–1.0 L coolant total",
            fuelRecommendation = "Unleaded #95 (E10 compatible)",
            sourceLabel = "Yamaha specs • Mifa Motors Morocco (39,900–43,000 MAD)",
            notes = "Pre-2021 models have a 6.6 L fuel tank. Check chassis sticker for exact cold tire pressure and gear oil capacity (100 vs 150 ml by generation). Cold valve clearance: intake 0.06–0.10 mm, exhaust 0.21–0.25 mm.",
            hasEfi = true,
            hasDualDiscAbs = true,
            recommendedEngineOilProduct = iponeR4000Scoot10w40(
                changeVolumeMl = 900,
                maxVolumeMl = 1000,
                breakInNote = "Initial change at 1,000 km, then every 4,000 km (Blue Core VVA).",
                compatibilityNote = "IPONE R4000 Scoot 10W-40 (91 MAD) or Yamalube 10W-40 fits NMAX 125."
            ),
            recommendedGearOilProduct = iponeTranscoot125ml(
                changeVolumeMl = 100,
                fullVolumeMl = 150,
                compatibilityNote = "IPONE Transcoot 80W-90 (125 ml tube, 47 MAD) covers NMAX final gear service."
            ),
            maintenanceGuide = yamahaScooterGuide(4000.0, 20000.0, 12000.0, "0.9 L SAE 10W-40 API SG+ / JASO MB (Blue Core)") + listOf(
                MaintenanceGuideItem("Coolant Flush", MaintenanceCategory.GENERAL, 20000.0, 1095, "Replace", "~0.9–1.0 L silicate/phosphate-free ethylene-glycol coolant"),
                MaintenanceGuideItem("Valve Clearance Check", MaintenanceCategory.GENERAL, 12000.0, 730, "Inspect", "Cold check: intake 0.06–0.10 mm • exhaust 0.21–0.25 mm (check earlier if idle stalls)")
            )
        ),
        ScooterSpec(
            id = "yamaha_nmax_155",
            brand = ScooterBrand.YAMAHA,
            model = "NMAX 155",
            yearFrom = 2015,
            yearTo = 2026,
            engineCc = 155,
            cooling = "Liquid-cooled 4T (SOHC, 4V Blue Core VVA EFI)",
            tankCapacityLiters = 7.1,
            engineOilCapacity = "0.9 L (change) / 1.0 L (total)",
            engineOilSpec = "Yamalube SAE 10W-40 • API SG+ / JASO MB",
            gearOilSpec = "0.10 L change (0.13–0.15 L full) • SAE 80W-90 / 10W-30",
            sparkPlug = "NGK CPR8EA-9 (0.8–0.9 mm)",
            frontTireSize = "110/70-13",
            rearTireSize = "130/70-13",
            tirePressureNote = "Front 1.5 bar (22 psi) • Rear 2.5 bar (36 psi)",
            brakeFluidSpec = "DOT 4 (Front & Rear Disc ABS + TCS)",
            batterySpec = "12V 6Ah AGM (Yuasa YTZ7V)",
            powerTorque = "~15.1 HP (11.1 kW) @ 8,000 rpm • 14.4 Nm @ 6,000–6,500 rpm",
            dimensionsWeight = "~127–135 kg wet weight • ~0.9–1.0 L coolant total",
            fuelRecommendation = "Unleaded #95 (E10 compatible)",
            sourceLabel = "Yamaha specs • Mifa Motors Morocco (48,000 MAD Tech MAX)",
            notes = "Pre-2020/2021 generations have a 6.6 L tank. Tech MAX & Connected editions feature Smart Key, Start & Stop, and CCU module — keep the YTZ7V 6Ah battery healthy. Cold valve clearance: intake 0.06–0.10 mm, exhaust 0.21–0.25 mm.",
            hasEfi = true,
            hasDualDiscAbs = true,
            recommendedEngineOilProduct = iponeR4000Scoot10w40(
                changeVolumeMl = 900,
                maxVolumeMl = 1000,
                breakInNote = "Initial change at 1,000 km, then every 4,000 km (Blue Core 155 VVA).",
                compatibilityNote = "IPONE R4000 Scoot 10W-40 (91 MAD) or Yamalube 10W-40 fits NMAX 155."
            ),
            recommendedGearOilProduct = iponeTranscoot125ml(
                changeVolumeMl = 100,
                fullVolumeMl = 150,
                compatibilityNote = "IPONE Transcoot 80W-90 (125 ml tube, 47 MAD) covers NMAX 155 final gear service."
            ),
            maintenanceGuide = yamahaScooterGuide(4000.0, 20000.0, 12000.0, "0.9 L SAE 10W-40 API SG+ / JASO MB (Blue Core 155)") + listOf(
                MaintenanceGuideItem("Coolant Flush", MaintenanceCategory.GENERAL, 20000.0, 1095, "Replace", "~0.9–1.0 L silicate/phosphate-free ethylene-glycol coolant"),
                MaintenanceGuideItem("Valve Clearance Check", MaintenanceCategory.GENERAL, 12000.0, 730, "Inspect", "Cold check: intake 0.06–0.10 mm • exhaust 0.21–0.25 mm (check earlier if idle stalls)")
            )
        ),
        ScooterSpec(
            id = "yamaha_xmax_125",
            brand = ScooterBrand.YAMAHA,
            model = "XMAX 125",
            yearFrom = 2014,
            yearTo = 2026,
            engineCc = 125,
            cooling = "Liquid-cooled 4T (Blue Core EFI)",
            tankCapacityLiters = 13.2,
            engineOilCapacity = "1.0–1.15 L (change)",
            engineOilSpec = "Yamalube SAE 10W-40",
            gearOilSpec = "0.15 L • SAE 10W-30 / 85W",
            sparkPlug = "NGK CPR8EA-9",
            frontTireSize = "120/70-15",
            rearTireSize = "140/70-14",
            tirePressureNote = "Front ~2.0 bar • Rear ~2.25–2.5 bar",
            brakeFluidSpec = "DOT 4 (Front & Rear Disc ABS + TCS)",
            hasEfi = true,
            hasDualDiscAbs = true,
            recommendedEngineOilProduct = iponeR4000Scoot10w40(
                changeVolumeMl = 1000,
                maxVolumeMl = 1150,
                breakInNote = "Initial change at 1,000 km, then every 5,000 km.",
                compatibilityNote = "IPONE R4000 Scoot 10W-40 (91 MAD/L) or Yamalube 10W-40 fits XMAX 125."
            ),
            recommendedGearOilProduct = iponeTrans4_80w90(
                changeVolumeMl = 150,
                fullVolumeMl = 170,
                compatibilityNote = "IPONE Trans 4 80W-90 (1 L, 111 MAD) covers ~6 XMAX gearbox changes."
            ),
            maintenanceGuide = yamahaScooterGuide(5000.0, 20000.0, 20000.0, "1.1 L SAE 10W-40")
        ),
        ScooterSpec(
            id = "yamaha_xmax_300",
            brand = ScooterBrand.YAMAHA,
            model = "XMAX 300",
            yearFrom = 2017,
            yearTo = 2026,
            engineCc = 292,
            cooling = "Liquid-cooled 4T (Blue Core EFI)",
            tankCapacityLiters = 13.0,
            engineOilCapacity = "1.5 L (drain) / 1.6 L (w/ filter)",
            engineOilSpec = "Yamalube SAE 10W-40 • API SG+",
            gearOilSpec = "0.20 L • SAE 10W-30 / 85W GL-3",
            sparkPlug = "NGK LMAR8A-9",
            frontTireSize = "120/70-15",
            rearTireSize = "140/70-14",
            tirePressureNote = "Front ~2.0 bar • Rear ~2.5 bar",
            brakeFluidSpec = "DOT 4 (Front & Rear Disc ABS + TCS)",
            hasEfi = true,
            hasDualDiscAbs = true,
            recommendedEngineOilProduct = iponeR4000Rs10w40(
                changeVolumeMl = 1500,
                maxVolumeMl = 1600,
                breakInNote = "Requires 1.5–1.6 L with filter (buy 2× 1 L bottles); service every 5,000 km.",
                compatibilityNote = "IPONE R4000 RS 10W-40 (100 MAD/L) or Yamalube 10W-40 suits XMAX 300 touring."
            ),
            recommendedGearOilProduct = iponeTrans4_80w90(
                changeVolumeMl = 200,
                fullVolumeMl = 220,
                compatibilityNote = "IPONE Trans 4 80W-90 (1 L, 111 MAD) covers 5 XMAX 300 final gear changes."
            ),
            maintenanceGuide = yamahaScooterGuide(5000.0, 20000.0, 20000.0, "1.6 L SAE 10W-40 with filter")
        ),
        ScooterSpec(
            id = "yamaha_tmax_560",
            brand = ScooterBrand.YAMAHA,
            model = "TMAX 560 / Tech MAX",
            yearFrom = 2020,
            yearTo = 2026,
            engineCc = 562,
            cooling = "Liquid-cooled 4T Twin (EFI)",
            tankCapacityLiters = 15.0,
            engineOilCapacity = "2.6 L (drain) / 2.9 L (w/ filter)",
            engineOilSpec = "Yamalube SAE 10W-40 • API SG+ / JASO MA2",
            gearOilSpec = "Belt drive (check tension)",
            sparkPlug = "NGK LMAR7G (pair)",
            frontTireSize = "120/70R15",
            rearTireSize = "160/60R15",
            tirePressureNote = "Front ~2.25 bar • Rear ~2.5–2.8 bar",
            brakeFluidSpec = "DOT 4 (Dual Front Disc + Rear Disc ABS + TCS)",
            notes = "Valve clearance check scheduled at ~40,000 km.",
            hasEfi = true,
            hasDualDiscAbs = true,
            recommendedEngineOilProduct = iponeR4000Rs10w40(
                changeVolumeMl = 2600,
                maxVolumeMl = 2900,
                breakInNote = "Requires 2.6–2.9 L with filter (buy 3× 1 L bottles); service every 5,000 km.",
                compatibilityNote = "IPONE R4000 RS 10W-40 (JASO MA2, 100 MAD/L) suits TMAX 560 wet-clutch twin."
            ),
            maintenanceGuide = yamahaScooterGuide(5000.0, 20000.0, 20000.0, "2.9 L SAE 10W-40 synthetic + filter")
        ),

        // ==================== ZONTES (3) ====================
        ScooterSpec(
            id = "zontes_125_dm",
            brand = ScooterBrand.ZONTES,
            model = "125D / 125M",
            yearFrom = 2022,
            yearTo = 2026,
            engineCc = 125,
            cooling = "Liquid-cooled 4T (Bosch EFI)",
            tankCapacityLiters = 12.0,
            engineOilCapacity = "1.0–1.2 L (w/ filter)",
            engineOilSpec = "SAE 10W-40 synthetic",
            gearOilSpec = "0.12–0.15 L • SAE 80W-90",
            sparkPlug = "Check owner manual",
            frontTireSize = "100/80-14",
            rearTireSize = "120/70-14",
            tirePressureNote = "Front 2.3 bar (33 psi) • Rear 2.3 bar (33 psi)",
            brakeFluidSpec = "DOT 4 (Front & Rear Disc Dual-Channel ABS)",
            notes = "Reset the TFT dashboard service light after each oil change.",
            hasEfi = true,
            hasDualDiscAbs = true,
            recommendedEngineOilProduct = iponeR4000Rs10w40(
                changeVolumeMl = 1100,
                maxVolumeMl = 1200,
                breakInNote = "Initial change at 1,000 km, then every 4,000 km; reset TFT service indicator.",
                compatibilityNote = "IPONE R4000 RS 10W-40 (100 MAD/L) fits high-revving Zontes 125 LC engines."
            ),
            recommendedGearOilProduct = iponeTrans4_80w90(
                changeVolumeMl = 140,
                fullVolumeMl = 150,
                compatibilityNote = "IPONE Trans 4 80W-90 (1 L, 111 MAD) covers ~6 Zontes gearbox changes."
            ),
            maintenanceGuide = zontesScooterGuide(4000.0, "1.1 L SAE 10W-40 full synthetic + clean strainer")
        ),
        ScooterSpec(
            id = "zontes_350_dm",
            brand = ScooterBrand.ZONTES,
            model = "350D / 350M",
            yearFrom = 2022,
            yearTo = 2026,
            engineCc = 349,
            cooling = "Liquid-cooled 4T (Bosch EFI)",
            tankCapacityLiters = 12.0,
            engineOilCapacity = "1.5–1.7 L (w/ filter)",
            engineOilSpec = "SAE 10W-40 / 5W-40 synthetic",
            gearOilSpec = "0.15–0.18 L • SAE 80W-90",
            sparkPlug = "Check owner manual",
            frontTireSize = "120/70-14",
            rearTireSize = "140/70-14",
            tirePressureNote = "Front 2.3 bar (33 psi) • Rear 2.3 bar (33 psi)",
            brakeFluidSpec = "DOT 4 (Front & Rear Disc Dual-Channel ABS + TCS)",
            hasEfi = true,
            hasDualDiscAbs = true,
            recommendedEngineOilProduct = iponeR4000Rs10w40(
                changeVolumeMl = 1600,
                maxVolumeMl = 1700,
                breakInNote = "Requires 1.5–1.7 L with filter (buy 2× 1 L bottles); service every 4,000 km.",
                compatibilityNote = "IPONE R4000 RS 10W-40 (100 MAD/L) suits Zontes 349 cc high-compression engines."
            ),
            recommendedGearOilProduct = iponeTrans4_80w90(
                changeVolumeMl = 170,
                fullVolumeMl = 180,
                compatibilityNote = "IPONE Trans 4 80W-90 (1 L, 111 MAD) covers ~5 gearbox changes."
            ),
            maintenanceGuide = zontesScooterGuide(4000.0, "1.6 L SAE 10W-40 synthetic + filter")
        ),
        ScooterSpec(
            id = "zontes_350_e",
            brand = ScooterBrand.ZONTES,
            model = "350E (Grand Tourer)",
            yearFrom = 2023,
            yearTo = 2026,
            engineCc = 349,
            cooling = "Liquid-cooled 4T (Bosch EFI)",
            tankCapacityLiters = 16.0,
            engineOilCapacity = "1.5–1.7 L (w/ filter)",
            engineOilSpec = "SAE 10W-40 / 5W-40 synthetic",
            gearOilSpec = "0.15–0.18 L • SAE 80W-90",
            sparkPlug = "Check owner manual",
            frontTireSize = "120/70-15",
            rearTireSize = "140/70-14",
            tirePressureNote = "Front 2.3 bar (33 psi) • Rear 2.3–2.5 bar",
            brakeFluidSpec = "DOT 4 (Front & Rear Disc Dual-Channel ABS + TCS)",
            notes = "Large 16 L touring tank; reset TFT service indicator after oil change.",
            hasEfi = true,
            hasDualDiscAbs = true,
            recommendedEngineOilProduct = iponeR4000Rs10w40(
                changeVolumeMl = 1600,
                maxVolumeMl = 1700,
                breakInNote = "Requires 1.5–1.7 L with filter (buy 2× 1 L bottles); service every 4,000 km.",
                compatibilityNote = "IPONE R4000 RS 10W-40 (100 MAD/L) suits Zontes 350E touring heat."
            ),
            recommendedGearOilProduct = iponeTrans4_80w90(
                changeVolumeMl = 170,
                fullVolumeMl = 180,
                compatibilityNote = "IPONE Trans 4 80W-90 (1 L, 111 MAD) covers ~5 gearbox changes."
            ),
            maintenanceGuide = zontesScooterGuide(4000.0, "1.6 L SAE 10W-40 synthetic + filter")
        ),
        // ==================== YADEA (Electric ≤ 4 kW — Morocco Cyclomoteur • Culture Moto) ====================
        ScooterSpec(
            id = "yadea_u3",
            brand = ScooterBrand.YADEA,
            model = "U3",
            yearFrom = 2024,
            yearTo = 2026,
            engineCc = 0,
            powertrain = PowertrainType.ELECTRIC,
            motorPowerKw = 0.8,
            batteryVoltageV = 48,
            batteryCapacityAh = 26,
            batteryChemistry = "Graphene (TTFAR)",
            estimatedRangeKm = 60,
            chargeTimeHours = "6–7h",
            maxSpeedKmh = 45,
            cooling = "Electric Hub Motor (TTFAR)",
            tankCapacityLiters = 0.0,
            engineOilCapacity = "None (Electric)",
            engineOilSpec = "N/A — Electric Motor",
            gearOilSpec = "None (Direct Hub Drive)",
            sparkPlug = "N/A — Electric",
            frontTireSize = "3.00-10",
            rearTireSize = "3.00-10",
            tirePressureNote = "Front 2.0 bar • Rear 2.25 bar (cold)",
            brakeFluidSpec = "Front Disc / Rear Drum",
            batterySpec = "48V 26Ah TTFAR Graphene (1.25 kWh)",
            fuseSpec = "Main air circuit breaker (under seat)",
            powerTorque = "0.8 kW nominal TTFAR hub motor • Ultra-light urban glide",
            dimensionsWeight = "Compact neighborhood EV • 10\" wheels • ~65 kg",
            fuelRecommendation = "220V Moroccan home outlet (~1.8 MAD / full charge @ ~1.40 MAD/kWh ONEE)",
            sourceLabel = "Culture Moto Maroc (6 500 DH) — Yadea U3 Cyclomoteur ≤ 4 kW",
            passportScheduleNote = "Entry-level Culture Moto Maroc electric cyclomoteur (6 500 DH). Top up Graphene pack daily after rides and avoid draining below 20%.",
            notes = "Ultra-accessible lightweight electric urban commuter distributed by Culture Moto Maroc (6 500 DH), featuring a 48V 26Ah TTFAR Graphene battery (~60 km range) and minimal running cost.",
            maintenanceGuide = electricScooterGuide(
                chemistry = "48V 26Ah TTFAR Graphene (1.25 kWh)",
                tireNote = "10\" tubeless tires — Front 2.0 bar / Rear 2.25 bar.",
                brakeNote = "Inspect front brake pads & rear drum shoe free play every 3,000 km."
            )
        ),
        ScooterSpec(
            id = "yadea_rn",
            brand = ScooterBrand.YADEA,
            model = "RN",
            yearFrom = 2024,
            yearTo = 2026,
            engineCc = 0,
            powertrain = PowertrainType.ELECTRIC,
            motorPowerKw = 1.2,
            batteryVoltageV = 60,
            batteryCapacityAh = 26,
            batteryChemistry = "Graphene (TTFAR)",
            estimatedRangeKm = 75,
            chargeTimeHours = "6–7h",
            maxSpeedKmh = 45,
            cooling = "Electric Hub Motor (TTFAR)",
            tankCapacityLiters = 0.0,
            engineOilCapacity = "None (Electric)",
            engineOilSpec = "N/A — Electric Motor",
            gearOilSpec = "None (Direct Hub Drive)",
            sparkPlug = "N/A — Electric",
            frontTireSize = "90/90-10",
            rearTireSize = "90/90-10",
            tirePressureNote = "Front 2.1 bar • Rear 2.3 bar (cold)",
            brakeFluidSpec = "DOT 4 (Front Hydraulic Disc / Rear Drum)",
            batterySpec = "60V 26Ah TTFAR Graphene (1.56 kWh)",
            fuseSpec = "Main air circuit breaker (under seat)",
            powerTorque = "1.2 kW nominal TTFAR hub motor • Nimble urban torque",
            dimensionsWeight = "Compact urban frame • Flat footboard • ~82 kg",
            fuelRecommendation = "220V Moroccan home outlet (~2.2 MAD / full charge @ ~1.40 MAD/kWh ONEE)",
            sourceLabel = "Culture Moto Maroc (9 500 DH) — Yadea RN Cyclomoteur ≤ 4 kW",
            passportScheduleNote = "Culture Moto Maroc urban electric scooter (9 500 DH). Mandatory cyclomoteur insurance, certified helmet, and Permis AM. Keep Graphene pack charged after daily commutes.",
            notes = "Agile city electric scooter distributed by Culture Moto Maroc (9 500 DH) with 1.2 kW TTFAR hub motor, 60V 26Ah Graphene battery (~75 km range), flat footboard, and front hydraulic disc brake.",
            maintenanceGuide = electricScooterGuide(
                chemistry = "60V 26Ah TTFAR Graphene (1.56 kWh)",
                tireNote = "10\" tubeless tires (90/90-10) — Front 2.1 bar / Rear 2.3 bar.",
                brakeNote = "Front hydraulic disc pads & rear drum adjustment every 3,000 km."
            )
        ),
        ScooterSpec(
            id = "yadea_owin",
            brand = ScooterBrand.YADEA,
            model = "Owin",
            yearFrom = 2024,
            yearTo = 2026,
            engineCc = 0,
            powertrain = PowertrainType.ELECTRIC,
            motorPowerKw = 2.0,
            batteryVoltageV = 72,
            batteryCapacityAh = 26,
            batteryChemistry = "Graphene (TTFAR 3.0)",
            estimatedRangeKm = 90,
            chargeTimeHours = "6–7h",
            maxSpeedKmh = 45,
            cooling = "Electric Hub Motor (TTFAR)",
            tankCapacityLiters = 0.0,
            engineOilCapacity = "None (Electric)",
            engineOilSpec = "N/A — Electric Motor",
            gearOilSpec = "None (Direct Hub Drive)",
            sparkPlug = "N/A — Electric",
            frontTireSize = "90/80-12",
            rearTireSize = "90/80-12",
            tirePressureNote = "Front 2.25 bar • Rear 2.50 bar (cold)",
            brakeFluidSpec = "DOT 4 (Front & Rear Hydraulic Discs)",
            batterySpec = "72V 26Ah TTFAR Graphene (1.87 kWh)",
            fuseSpec = "Main air circuit breaker (under seat)",
            powerTorque = "2.0 kW nominal (2.8 kW peak) • Smooth silent city acceleration",
            dimensionsWeight = "12\" wheels • Modern LED bodywork • ~98 kg",
            fuelRecommendation = "220V Moroccan home outlet (~2.6 MAD / full charge @ ~1.40 MAD/kWh ONEE)",
            sourceLabel = "Culture Moto Maroc (14 900 DH) — Yadea Owin Cyclomoteur ≤ 4 kW",
            passportScheduleNote = "Culture Moto Maroc mid-range EV (14 900 DH, ≤ 4 kW cyclomoteur). Mandatory insurance & Permis AM. Charge after daily commutes; inspect 12\" tire pressure weekly for best range.",
            notes = "Refined modern urban electric scooter from Culture Moto Maroc (14 900 DH) featuring a 2.0 kW TTFAR motor, 72V 26Ah Graphene battery (~90 km range), 12\" wheels, full LED lighting, and front/rear hydraulic discs.",
            maintenanceGuide = electricScooterGuide(
                chemistry = "72V 26Ah TTFAR Graphene (1.87 kWh)",
                tireNote = "12\" tubeless tires (90/80-12) — Front 2.25 bar / Rear 2.50 bar.",
                brakeNote = "Front & rear hydraulic disc pads; verify rotor runout & fluid level."
            )
        ),
        ScooterSpec(
            id = "yadea_velax",
            brand = ScooterBrand.YADEA,
            model = "Velax",
            yearFrom = 2025,
            yearTo = 2026,
            engineCc = 0,
            powertrain = PowertrainType.ELECTRIC,
            motorPowerKw = 3.0,
            batteryVoltageV = 72,
            batteryCapacityAh = 30,
            batteryChemistry = "Lithium-ion (Fast Charge)",
            estimatedRangeKm = 105,
            chargeTimeHours = "4–6h",
            maxSpeedKmh = 45,
            cooling = "Electric Hub Motor (3.0 kW)",
            tankCapacityLiters = 0.0,
            engineOilCapacity = "None (Electric)",
            engineOilSpec = "N/A — Electric Motor",
            gearOilSpec = "None (Direct Hub Drive)",
            sparkPlug = "N/A — Electric",
            frontTireSize = "90/90-14",
            rearTireSize = "100/90-14",
            tirePressureNote = "Front 2.25 bar • Rear 2.50 bar (cold)",
            brakeFluidSpec = "DOT 4 (Front & Rear Hydraulic Discs CBS + Regen)",
            batterySpec = "72V 30Ah Lithium-ion (2.16 kWh)",
            fuseSpec = "Integrated BMS + main circuit breaker",
            powerTorque = "3.0 kW nominal (up to 3.8 kW peak) • Confident hill-climb torque",
            dimensionsWeight = "14\" high-stability wheels • Sporty commuter chassis • ~102 kg",
            fuelRecommendation = "220V Moroccan home outlet (~3.0 MAD / full charge @ ~1.40 MAD/kWh ONEE)",
            sourceLabel = "Culture Moto Maroc (15 500 DH) — Yadea Velax Cyclomoteur ≤ 4 kW",
            passportScheduleNote = "Culture Moto Maroc flagship ≤ 4 kW EV (15 500 DH). Qualifies as Cyclomoteur ≤ 4 kW (Permis AM, cyclomoteur insurance, certified helmet). Keep Lithium pack between 20–80% daily.",
            notes = "Sporty 14\"-wheel flagship electric cyclomoteur distributed by Culture Moto Maroc (15 500 DH), powered by a 3.0 kW motor and 72V 30Ah Lithium pack (~105 km range) with front/rear disc brakes and regenerative braking.",
            maintenanceGuide = electricScooterGuide(
                chemistry = "72V 30Ah Lithium-ion (2.16 kWh)",
                tireNote = "14\" tubeless tires — Front 2.25 bar / Rear 2.50 bar.",
                brakeNote = "Front & rear hydraulic disc brakes (CBS + regen); inspect pads every 4,000 km."
            )
        ),
        ScooterSpec(
            id = "yadea_e8s",
            brand = ScooterBrand.YADEA,
            model = "E8S (E8S-200)",
            yearFrom = 2022,
            yearTo = 2026,
            engineCc = 0,
            powertrain = PowertrainType.ELECTRIC,
            motorPowerKw = 2.0,
            batteryVoltageV = 72,
            batteryCapacityAh = 38,
            batteryChemistry = "Graphene (TTFAR 3.0)",
            estimatedRangeKm = 120,
            chargeTimeHours = "6–8h",
            maxSpeedKmh = 45,
            cooling = "Electric Hub Motor (TTFAR)",
            tankCapacityLiters = 0.0,
            engineOilCapacity = "None (Electric)",
            engineOilSpec = "N/A — Electric Motor",
            gearOilSpec = "None (Direct Hub Drive)",
            sparkPlug = "N/A — Electric",
            frontTireSize = "90/80-12",
            rearTireSize = "90/80-12",
            tirePressureNote = "Front 2.25 bar • Rear 2.50 bar (cold — crucial for EV range)",
            brakeFluidSpec = "DOT 4 (Front & Rear Hydraulic Discs + Regen)",
            batterySpec = "72V 38Ah TTFAR Graphene (2.74 kWh)",
            fuseSpec = "Main air circuit breaker (under seat)",
            powerTorque = "2.0 kW nominal (3.0 kW peak TTFAR) • High low-end hub torque",
            dimensionsWeight = "1830 × 710 × 1165 mm • 32 L under-seat storage • ~115 kg (with pack)",
            fuelRecommendation = "220V Moroccan home outlet (~3.8 MAD / full charge @ ~1.40 MAD/kWh ONEE)",
            sourceLabel = "Yadea E8S / E8S-200 — Morocco Electric Cyclomoteur (≤ 4 kW)",
            passportScheduleNote = "Cyclomoteur ≤ 4 kW in Morocco (~14,200 MAD retail): mandatory cyclomoteur insurance, certified helmet, ownership deed, and Permis AM. Keep Graphene pack topped up after daily rides and avoid deep discharge below 20%.",
            notes = "Best-selling long-range electric commuter in Morocco (~110–130 km real-world urban range, 2.0 kW nominal / 3.0 kW peak TTFAR hub motor, 72V 38Ah TTFAR Graphene battery, front & rear disc brakes, regenerative braking).",
            blueprintRes = R.drawable.img_blueprint_yadea_e8s_1798825220254,
            heroImageRes = R.drawable.img_hero_yadea_e8s_1798825184360,
            maintenanceGuide = electricScooterGuide(
                chemistry = "72V 38Ah TTFAR Graphene (2.74 kWh)",
                tireNote = "12\" tubeless tires (90/80-12) — Front 2.25 bar / Rear 2.50 bar.",
                brakeNote = "Front & rear hydraulic disc brakes (verify caliper alignment & pad wear)."
            )
        ),
        ScooterSpec(
            id = "yadea_g5",
            brand = ScooterBrand.YADEA,
            model = "G5",
            yearFrom = 2020,
            yearTo = 2026,
            engineCc = 0,
            powertrain = PowertrainType.ELECTRIC,
            motorPowerKw = 2.3,
            batteryVoltageV = 60,
            batteryCapacityAh = 32,
            batteryChemistry = "Removable Lithium-ion",
            estimatedRangeKm = 65,
            chargeTimeHours = "4–6h",
            maxSpeedKmh = 45,
            cooling = "Electric Hub Motor (GTR 3.0)",
            tankCapacityLiters = 0.0,
            engineOilCapacity = "None (Electric)",
            engineOilSpec = "N/A — Electric Motor",
            gearOilSpec = "None (Direct Hub Drive)",
            sparkPlug = "N/A — Electric",
            frontTireSize = "90/90-12",
            rearTireSize = "100/80-12",
            tirePressureNote = "Front 2.2 bar • Rear 2.4 bar (cold)",
            brakeFluidSpec = "DOT 4 (Front & Rear Hydraulic Discs)",
            batterySpec = "60V 32Ah Removable Panasonic 18650 Lithium (1.92 kWh)",
            fuseSpec = "Integrated BMS protection + main breaker",
            powerTorque = "2.3 kW nominal (GTR 3.0 brushless) • ~120 Nm wheel torque",
            dimensionsWeight = "1810 × 700 × 1150 mm • 26 L under-seat storage • ~85 kg (with pack)",
            fuelRecommendation = "Removable pack — charge at home or office (~2.7 MAD / full charge @ ~1.40 MAD/kWh)",
            sourceLabel = "Yadea G5 — Morocco Electric Cyclomoteur (≤ 4 kW)",
            passportScheduleNote = "Removable Lithium pack ideal for apartment riders in Casablanca/Rabat. Store indoors away from extreme heat (> 40°C) and keep between 20–80% for daily city trips.",
            notes = "Premium urban electric scooter with GTR 3.0 2.3 kW brushless hub motor, removable 60V 32Ah Lithium battery (~60–65 km range), 12\" wheels, front/rear hydraulic discs, 7\" VA LCD display, and IP57 waterproof battery casing.",
            blueprintRes = R.drawable.img_blueprint_yadea_g5_1798825222597,
            heroImageRes = R.drawable.img_hero_yadea_g5_1798825192416,
            maintenanceGuide = electricScooterGuide(
                chemistry = "60V 32Ah Removable Lithium-ion (1.92 kWh)",
                tireNote = "12\" tires — Front 90/90-12 (2.2 bar) / Rear 100/80-12 (2.4 bar).",
                brakeNote = "Front & rear hydraulic disc brakes (220 mm front rotor)."
            )
        ),
        ScooterSpec(
            id = "yadea_m6",
            brand = ScooterBrand.YADEA,
            model = "M6 / M6L",
            yearFrom = 2022,
            yearTo = 2026,
            engineCc = 0,
            powertrain = PowertrainType.ELECTRIC,
            motorPowerKw = 1.5,
            batteryVoltageV = 60,
            batteryCapacityAh = 20,
            batteryChemistry = "Graphene / Lithium",
            estimatedRangeKm = 60,
            chargeTimeHours = "6–7h",
            maxSpeedKmh = 45,
            cooling = "Electric Hub Motor (TTFAR)",
            tankCapacityLiters = 0.0,
            engineOilCapacity = "None (Electric)",
            engineOilSpec = "N/A — Electric Motor",
            gearOilSpec = "None (Direct Hub Drive)",
            sparkPlug = "N/A — Electric",
            frontTireSize = "90/90-10",
            rearTireSize = "90/90-10",
            tirePressureNote = "Front 2.0 bar • Rear 2.25 bar (cold)",
            brakeFluidSpec = "DOT 4 (Front Disc / Rear Drum)",
            batterySpec = "60V 20Ah Graphene or Lithium (1.20 kWh)",
            fuseSpec = "Main air circuit breaker (under seat)",
            powerTorque = "1.5 kW nominal (up to 2.1 kW peak) • Smooth urban delivery",
            dimensionsWeight = "1790 × 675 × 1090 mm • Low 740 mm seat • ~88 kg",
            fuelRecommendation = "220V home outlet (~1.7 MAD / full charge @ ~1.40 MAD/kWh ONEE)",
            sourceLabel = "Yadea M6 / M6L — Morocco Retro Electric Cyclomoteur (≤ 4 kW)",
            passportScheduleNote = "Lightweight retro city cyclomoteur (≤ 45 km/h, Permis AM & mandatory cyclomoteur insurance in Morocco). Ideal for short daily urban errands.",
            notes = "Compact neo-retro urban electric scooter with 1.5 kW hub motor, 60V 20Ah Graphene/Lithium battery (~60 km range), low seat height, LED round headlight, and front disc / rear drum braking.",
            maintenanceGuide = electricScooterGuide(
                chemistry = "60V 20Ah Graphene / Lithium (1.20 kWh)",
                tireNote = "10\" urban tires (90/90-10) — Front 2.0 bar / Rear 2.25 bar.",
                brakeNote = "Front hydraulic disc pads & rear mechanical drum shoe adjustment."
            )
        ),
        // ==================== TAILG — Electrika Motors Maroc (Electric ≤ 4 kW) ====================
        ScooterSpec(
            id = "tailg_d3000",
            brand = ScooterBrand.TAILG,
            model = "D3000",
            yearFrom = 2023,
            yearTo = 2026,
            engineCc = 0,
            powertrain = PowertrainType.ELECTRIC,
            motorPowerKw = 3.0,
            batteryVoltageV = 72,
            batteryCapacityAh = 30,
            batteryChemistry = "Lithium-ion",
            estimatedRangeKm = 110,
            chargeTimeHours = "5–6h",
            maxSpeedKmh = 45,
            cooling = "Electric Hub Motor (3.0 kW)",
            tankCapacityLiters = 0.0,
            engineOilCapacity = "None (Electric)",
            engineOilSpec = "N/A — Electric Motor",
            gearOilSpec = "None (Direct Hub Drive)",
            sparkPlug = "N/A — Electric",
            frontTireSize = "110/70-12",
            rearTireSize = "120/70-12",
            tirePressureNote = "Front 2.25 bar • Rear 2.50 bar (cold)",
            brakeFluidSpec = "DOT 4 (Front & Rear Hydraulic Discs)",
            batterySpec = "72V 30Ah Lithium-ion (2.16 kWh)",
            fuseSpec = "Integrated BMS + main circuit breaker",
            powerTorque = "3.0 kW nominal brushless hub motor • Strong hill-climb torque",
            dimensionsWeight = "1880 × 715 × 1140 mm • 12\" wheels • ~96 kg",
            fuelRecommendation = "220V home outlet (~3.0 MAD / full charge @ ~1.40 MAD/kWh ONEE)",
            sourceLabel = "TAILG D3000 (Electrika Motors Maroc) — Electric Cyclomoteur ≤ 4 kW",
            passportScheduleNote = "Distributed in Morocco by Electrika Motors Maroc. 3.0 kW stays within the ≤ 4 kW Cyclomoteur legal bracket (Permis AM, mandatory cyclomoteur insurance, certified helmet). Keep Lithium SOC within 20–80% daily.",
            notes = "Punchy 3.0 kW Moroccan electric commuter by TAILG (Electrika Motors Maroc) with 72V 30Ah Lithium pack (2.16 kWh, ~110 km range), 5–6h charge time, and front & rear disc brakes.",
            blueprintRes = R.drawable.img_blueprint_tailg_d3000_1798825223654,
            heroImageRes = R.drawable.img_hero_tailg_d3000_1798825192128,
            maintenanceGuide = electricScooterGuide(
                chemistry = "72V 30Ah Lithium-ion (2.16 kWh)",
                tireNote = "12\" tires — Front 110/70-12 (2.25 bar) / Rear 120/70-12 (2.50 bar).",
                brakeNote = "Front & rear hydraulic disc brakes; check pad wear every 4,000 km."
            )
        ),
        ScooterSpec(
            id = "tailg_nova",
            brand = ScooterBrand.TAILG,
            model = "Nova",
            yearFrom = 2024,
            yearTo = 2026,
            engineCc = 0,
            powertrain = PowertrainType.ELECTRIC,
            motorPowerKw = 2.0,
            batteryVoltageV = 72,
            batteryCapacityAh = 36,
            batteryChemistry = "Sodium-ion",
            estimatedRangeKm = 100,
            chargeTimeHours = "6–7h",
            maxSpeedKmh = 45,
            cooling = "Electric Hub Motor (2.0 kW)",
            tankCapacityLiters = 0.0,
            engineOilCapacity = "None (Electric)",
            engineOilSpec = "N/A — Electric Motor",
            gearOilSpec = "None (Direct Hub Drive)",
            sparkPlug = "N/A — Electric",
            frontTireSize = "90/90-12",
            rearTireSize = "90/90-12",
            tirePressureNote = "Front 2.2 bar • Rear 2.4 bar (cold)",
            brakeFluidSpec = "DOT 4 (Front & Rear Hydraulic Discs)",
            batterySpec = "72V 36Ah Sodium-ion (2.59 kWh)",
            fuseSpec = "Integrated BMS + main circuit breaker",
            powerTorque = "2.0 kW nominal brushless hub motor",
            dimensionsWeight = "1850 × 705 × 1135 mm • 12\" wheels • ~104 kg",
            fuelRecommendation = "220V home outlet (~3.6 MAD / full charge @ ~1.40 MAD/kWh ONEE)",
            sourceLabel = "TAILG Nova (Electrika Motors Maroc) — Sodium-ion Cyclomoteur ≤ 4 kW",
            passportScheduleNote = "Next-gen Sodium-ion battery by TAILG (Electrika Motors Maroc): high thermal stability in hot Moroccan summers and long cycle durability. Qualifies as Cyclomoteur ≤ 4 kW (Permis AM & cyclomoteur insurance).",
            notes = "2.0 kW electric commuter featuring a 72V 36Ah Sodium-ion battery (2.59 kWh, ~100 km range, 6–7h charge) engineered for heat resilience and high charge-cycle longevity across Moroccan cities.",
            maintenanceGuide = electricScooterGuide(
                chemistry = "72V 36Ah Sodium-ion (2.59 kWh)",
                tireNote = "12\" tires (90/90-12) — Front 2.2 bar / Rear 2.4 bar.",
                brakeNote = "Front & rear hydraulic disc brakes; inspect rotors & fluid level."
            )
        ),
        // ==================== CFMOTO Maroc (125cc+ Neo-Retro) ====================
        ScooterSpec(
            id = "cfmoto_150_aura",
            brand = ScooterBrand.CFMOTO,
            model = "150 AURA",
            yearFrom = 2024,
            yearTo = 2026,
            engineCc = 150,
            cooling = "Liquid-cooled 4V EFI (Euro V+)",
            tankCapacityLiters = 8.0,
            engineOilCapacity = "0.80 L (change) / 0.90 L (dry)",
            engineOilSpec = "SAE 10W-40 (API SN / JASO MB)",
            gearOilSpec = "0.12 L • SAE 80W-90 (API GL-5)",
            sparkPlug = "NGK CPR8EA-9 (0.8–0.9 mm gap)",
            frontTireSize = "120/70-12",
            rearTireSize = "120/70-12",
            tirePressureNote = "Front 2.0 bar • Rear 2.25 bar (2.5 bar with passenger) • Michelin City Grip 2 upgrade recommended",
            brakeFluidSpec = "DOT 4 (220 mm Front Disc dual-piston + 190 mm Rear Disc • Dual-Channel ABS AV/AR + TCS)",
            batterySpec = "12V 7Ah AGM / MF (YTX7A-BS)",
            fuseSpec = "20A main / 15A EFI & ABS / 10A lighting",
            powerTorque = "149.5 cm³ • 11.8 kW (~16.0 CH) @ 8,500 rpm • 14.3 Nm @ 6,500 rpm (58.3 × 56 mm, 11.6:1)",
            dimensionsWeight = "1,901 × 735 × 1,121 mm • Wheelbase 1,340 mm • Seat 770 mm • 132 kg kerb",
            fuelRecommendation = "Sans Plomb 95 (SP95) • 8.0 L tank",
            sourceLabel = "CFMOTO Maroc — 150 AURA (cfmoto.ma)",
            passportScheduleNote = "Official CFMOTO Maroc neo-retro 150cc scooter (149.5 cm³ LC 4V EFI Euro V+, Dual-Channel ABS + TCS). Mandatory 1,000 km break-in service at CFMOTO Casablanca / Marrakech, then oil every 3,000–4,000 km.",
            notes = "Neo-retro 149.5 cm³ single-cylinder liquid-cooled 4-valve EFI Euro V+ scooter (11.8 kW / 16.0 CH @ 8,500 rpm, 14.3 Nm @ 6,500 rpm, bore × stroke 58.3 × 56 mm, 11.6:1), dry centrifugal CVT, telescopic fork + dual rear shocks, 120/70-12 front & rear tires (Michelin City Grip 2 upgrade recommended), 220 mm dual-piston front + 190 mm rear discs with Dual-Channel ABS (AV/AR) + TCS, 8 L tank, 770 mm seat, 132 kg.",
            recommendedEngineOilProduct = iponeR4000Rs10w40(
                changeVolumeMl = 800,
                maxVolumeMl = 900,
                breakInNote = "First drain at 1,000 km, then every 3,000–4,000 km (use 3,000 km in dense Moroccan city traffic).",
                compatibilityNote = "High-shear ester semi-synthetic SAE 10W-40 suited for the 11.8 kW liquid-cooled 4V EFI 150 AURA."
            ),
            recommendedGearOilProduct = iponeTranscoot125ml(
                changeVolumeMl = 120,
                fullVolumeMl = 130,
                compatibilityNote = "Single 125 ml tube covers the 120 ml final reduction change on the CFMOTO 150 AURA."
            ),
            blueprintRes = R.drawable.img_blueprint_cfmoto_150_aura_1798825223310,
            heroImageRes = R.drawable.img_hero_cfmoto_150_aura_1798825193527,
            hasEfi = true,
            hasDualDiscAbs = true,
            hasTcs = true,
            maintenanceGuide = listOf(
                MaintenanceGuideItem(
                    "Break-in Service (1,000 km)",
                    MaintenanceCategory.GENERAL,
                    1000.0,
                    60,
                    "First Service",
                    "CFMOTO 1,000 km break-in: replace engine oil (0.80 L 10W-40) & final gear oil (0.12 L 80W-90), clean oil screen, inspect coolant level, ABS/TCS sensors, and chassis torque."
                ),
                MaintenanceGuideItem(
                    "Engine Oil Change",
                    MaintenanceCategory.OIL_CHANGE,
                    3500.0,
                    180,
                    "Replace",
                    "0.80 L SAE 10W-40 API SN (IPONE R4000 RS 10W-40) every 3,000–4,000 km; clean oil strainer mesh at every change."
                ),
                MaintenanceGuideItem(
                    "Transmission Gear Oil",
                    MaintenanceCategory.OIL_CHANGE,
                    6000.0,
                    365,
                    "Replace",
                    "0.12 L SAE 80W-90 API GL-5 (1× IPONE Transcoot 125 ml tube) every 6,000 km after the 1,000 km break-in drain."
                ),
                MaintenanceGuideItem(
                    "Air Filter & CVT Foam",
                    MaintenanceCategory.FILTER,
                    4000.0,
                    180,
                    "Clean / Replace",
                    "Inspect & clean paper air element and CVT cooling intake every 4,000 km; replace every 8,000 km (sooner in dusty Moroccan traffic)."
                ),
                MaintenanceGuideItem(
                    "Spark Plug",
                    MaintenanceCategory.SPARK_PLUG,
                    8000.0,
                    365,
                    "Replace",
                    "NGK CPR8EA-9 (0.8–0.9 mm gap). Replace every 8,000 km to keep Euro V+ EFI ignition crisp."
                ),
                MaintenanceGuideItem(
                    "Valve Clearance Check",
                    MaintenanceCategory.GENERAL,
                    8000.0,
                    365,
                    "Inspect / Adjust",
                    "Inspect 4-valve clearance on cold engine at 8,000 km intervals to preserve 11.8 kW peak output and easy starts."
                ),
                MaintenanceGuideItem(
                    "Dry Centrifugal CVT Belt & Rollers",
                    MaintenanceCategory.BELT,
                    15000.0,
                    730,
                    "Replace",
                    "Inspect drive belt width, variator rollers, and centrifugal clutch shoes at 8,000 km; replace belt & rollers together at 15,000 km."
                ),
                MaintenanceGuideItem(
                    "Dual-Channel ABS & TCS Brakes",
                    MaintenanceCategory.BRAKES,
                    5000.0,
                    180,
                    "Inspect / Flush",
                    "Inspect 220 mm front dual-piston & 190 mm rear disc pads and clean ABS/TCS tone rings; flush DOT 4 brake fluid every 2 years."
                ),
                MaintenanceGuideItem(
                    "Tires (120/70-12 AV/AR)",
                    MaintenanceCategory.TIRES,
                    4000.0,
                    90,
                    "Inspect",
                    "120/70-12 front (2.0 bar) & 120/70-12 rear (2.25–2.5 bar). Upgrade recommendation: Michelin City Grip 2 120/70-12 for wet Moroccan tarmac."
                ),
                MaintenanceGuideItem(
                    "Liquid Cooling System Flush",
                    MaintenanceCategory.GENERAL,
                    15000.0,
                    730,
                    "Replace",
                    "Check radiator expansion tank level monthly; flush & refill silicate-free ethylene-glycol coolant every 2 years / 15,000 km."
                )
            )
        )
    )

    fun modelsForBrand(brand: ScooterBrand): List<ScooterSpec> =
        allModels.filter { it.brand == brand }

    fun findById(id: String?): ScooterSpec? =
        if (id.isNullOrBlank()) null else allModels.firstOrNull { it.id == id }
}
