package com.example.data.catalog

import androidx.annotation.DrawableRes
import com.example.R
import com.example.data.local.MaintenanceCategory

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
    ZONTES("Zontes", "China", "Z", R.drawable.logo_zontes)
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
    val maintenanceGuide: List<MaintenanceGuideItem>
) {
    val years: List<Int>
        get() = (yearTo downTo yearFrom).toList()

    val fullName: String
        get() = "${brand.displayName} $model"

    /** Concise manufacturer oil viscosity & transmission drive note for non-Kymco models. */
    val oilAndTransmissionSummary: String
        get() = buildString {
            append("Oil spec: $engineOilSpec ($engineOilCapacity). ")
            append("Transmission: $gearOilSpec. ")
            append("General rule: 10W-40 is the default viscosity unless the manufacturer specifies otherwise (e.g. Honda uses 10W-30). Always verify against your owner's manual.")
        }
}

object ScooterCatalog {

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
            cooling = "Air-cooled 4T (OHC)",
            tankCapacityLiters = 5.0,
            engineOilCapacity = "0.7 L change (0.8–0.85 L full • Passport max 0.9 L)",
            engineOilSpec = "SAE 15W-40 API SF/SG (Passport: 15W-50 early → 10W-40 JASO from 5,000 km)",
            gearOilSpec = "0.10 L change / 0.11 L full • SAE 90 (Passport: 80W-90 JASO)",
            sparkPlug = "CHAMPION P-RZ9HC (0.6–0.7 mm) • Passport 4T: NGK CR7HS",
            frontTireSize = "120/70-12",
            rearTireSize = "130/70-12",
            tirePressureNote = "Front 1.75 kg/cm² • Rear 2.0 / 2.25 kg/cm² (max 2.50 kg/cm²)",
            brakeFluidSpec = "DOT 4 (Front Disc / Rear Drum)",
            batterySpec = "12V 4Ah (closed maintenance-free)",
            fuseSpec = "7A (printed scan p.31 also mentions 10A; specs table: 7A)",
            powerTorque = "2.6 kW @ 7,500 rpm • 0.35 kg·m @ 7,000 rpm • Idle 1,700 rpm",
            dimensionsWeight = "1830 × 690 × 1130 mm • Wheelbase 1325 mm • 92.5 kg dry (max 150 kg)",
            fuelRecommendation = "Unleaded #92 or #95 (no additives) • Rated < 2 L / 100 km",
            sourceLabel = "OCR'd from your Kymco Agility 50 Manuals & Maroc Passport",
            passportScheduleNote = "Kymco Maroc 4-year unlimited-km warranty requires service at 300, 1,000, then every 2,000 km (stamps to 43,000 km). Keep under 30 km/h during first 1,000 km break-in. Max rear carrier 5 kg / under-seat 5 kg.",
            notes = "49.5 cc (39 × 41.4 mm, 11:1 compression), CDI ignition, electric + kick start, dry multi-mass CVT clutch.",
            recommendedEngineOilProduct = EngineOilRecommendation(
                productName = "IPONE R4000 Scoot 10W-40 (1 L)",
                brandName = "IPONE",
                oilType = "Semi-synthetic 4T scooter oil",
                viscosity = "SAE 10W-40",
                bottleVolumeMl = 1000,
                changeVolumeMl = 700,
                maxVolumeMl = 900,
                standardNote = "JASO MB • API SL / SP (dry-clutch CVT)",
                approxPriceMad = 91.0,
                retailerName = "Culture Moto (Kymco Maroc)",
                productUrl = "https://culturemoto.ma/product/r4000-scoot-10w40-1l-15/",
                breakInNote = "Use 10W-40 JASO from 5,000 km onward. Before 5,000 km (early break-in revisions), the Kymco Maroc passport lists 15W-50, and the owner's manual lists SAE 15W-40 API SF/SG.",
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
                MaintenanceGuideItem("Engine Oil Change", MaintenanceCategory.OIL_CHANGE, 2000.0, 180, "Replace", "At 300, 1,000, then every 2,000 km. 0.7 L SAE 15W-40 API SF/SG (Passport: 15W-50 early → 10W-40 JASO from 5,000 km). Recommended: IPONE R4000 Scoot 10W-40 (1 L, ~91 MAD — fill 700 ml only)."),
                MaintenanceGuideItem("Engine Oil Strainer", MaintenanceCategory.FILTER, 4000.0, 365, "Clean", "Clean oil strainer screen at 300, 3,000, 7,000, and 11,000 km (every 4,000 km)."),
                MaintenanceGuideItem("Transmission Gear Oil", MaintenanceCategory.OIL_CHANGE, 5000.0, 365, "Replace", "0.10 L exchange / 0.11 L full SAE 90 at 300, 1,000, then every 5,000 km. Maroc Passport: every 2,000 km (80W-90). Recommended: IPONE Transcoot 80W-90 (125 ml, ~47 MAD — fill 100 ml only)."),
                MaintenanceGuideItem("Air Cleaner Element", MaintenanceCategory.FILTER, 2000.0, 180, "Clean / Replace", "Clean every 1,000 km, replace every 2,000 km (more often in dusty areas). Never wash wet paper element with oil or solvent."),
                MaintenanceGuideItem("Spark Plug", MaintenanceCategory.SPARK_PLUG, 5000.0, 365, "Clean / Replace", "CHAMPION P-RZ9HC (Passport 4T: NGK CR7HS), gap 0.6–0.7 mm. Clean every 2,000 km; replace every 5,000 km."),
                MaintenanceGuideItem("Valve Clearance Check", MaintenanceCategory.GENERAL, 4000.0, 365, "Adjust", "Manual: adjust every 4,000 km. Maroc Passport: check compression & valves starting 5,000 km."),
                MaintenanceGuideItem("Carburetor Inspection", MaintenanceCategory.GENERAL, 4000.0, 365, "Inspect / Adjust", "Inspect & adjust idle (1,700 rpm) at 3,000, 7,000, 11,000 km (every 4,000 km)."),
                MaintenanceGuideItem("Fuel Filter Screen", MaintenanceCategory.FILTER, 8000.0, 730, "Replace", "Manual: replace every 8,000 km. Maroc Passport: inspect at 5,000/7,000/11,000 km, replace at 9,000 km."),
                MaintenanceGuideItem("Brake System & Free Play", MaintenanceCategory.BRAKES, 4000.0, 180, "Inspect / Adjust", "Inspect front disc & rear drum pads/shoes at 300, 3,000, 7,000, 11,000 km. Rear brake lever free play: 1–2 cm."),
                MaintenanceGuideItem("Brake Fluid Flush", MaintenanceCategory.BRAKES, 10000.0, 365, "Replace", "Replace DOT 4 brake fluid at 10,000 km or every year. Never mix brands."),
                MaintenanceGuideItem("Battery Charge & Terminals", MaintenanceCategory.BATTERY, 2000.0, 180, "Inspect", "12V 4Ah maintenance-free closed battery; inspect every 2,000 km and apply thin grease to clean terminals."),
                MaintenanceGuideItem("Tire Pressure & Tread", MaintenanceCategory.TIRES, 4000.0, 90, "Inspect", "Front 1.75 kg/cm² • Rear 2.0 kg/cm² (1 rider) / 2.25 kg/cm² (2 riders). Never exceed 2.50 kg/cm²."),
                MaintenanceGuideItem("Clutch & Variator Check", MaintenanceCategory.BELT, 3000.0, 365, "Inspect", "Per Maroc Passport: inspect clutch & variator every service starting 3,000 km."),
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
            id = "kymco_people_s_125",
            brand = ScooterBrand.KYMCO,
            model = "People S 125",
            yearFrom = 2018,
            yearTo = 2026,
            engineCc = 125,
            cooling = "Air-cooled",
            tankCapacityLiters = 6.2,
            engineOilCapacity = "0.8 L (with filter)",
            engineOilSpec = "SAE 10W-40 / 5W-40",
            gearOilSpec = "0.18 L • SAE 80W-90",
            sparkPlug = "NGK CR7HSA (0.6 mm)",
            frontTireSize = "100/80-16",
            rearTireSize = "120/80-14",
            tirePressureNote = "Front ~2.0 bar • Rear ~2.25 bar",
            notes = "ABS flat-floor high-wheel scooter with LED lighting.",
            maintenanceGuide = kymcoStandardGuide(
                oilIntervalKm = 3000.0,
                isLiquidCooled = false,
                sparkSpec = "NGK CR7HSA (or CR7HIX) • gap 0.6 mm",
                oilNote = "0.8 L SAE 10W-40 / 5W-40",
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
            cooling = "Liquid-cooled",
            tankCapacityLiters = 13.0,
            engineOilCapacity = "0.9–1.0 L (change)",
            engineOilSpec = "SAE 10W-40 / 5W-40 • API SJ+",
            gearOilSpec = "0.18 L (change) / 0.23 L (full)",
            sparkPlug = "NGK CPR7EA-9 (0.8–0.9 mm)",
            frontTireSize = "120/80-14",
            rearTireSize = "150/70-13",
            tirePressureNote = "Front ~2.0 bar • Rear ~2.25–2.5 bar",
            notes = "GT maxi-scooter (X-Town City version uses 10.5 L tank & 120/70-13 front).",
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
            model = "X-Town 300i",
            yearFrom = 2016,
            yearTo = 2026,
            engineCc = 276,
            cooling = "Liquid-cooled",
            tankCapacityLiters = 13.0,
            engineOilCapacity = "1.2–1.4 L (change)",
            engineOilSpec = "SAE 10W-40 / 5W-40 • API SJ+",
            gearOilSpec = "0.18 L (change) / 0.23 L (full)",
            sparkPlug = "NGK DPR6EA-9",
            frontTireSize = "120/80-14",
            rearTireSize = "150/70-13",
            tirePressureNote = "Front ~2.0 bar • Rear ~2.5 bar",
            notes = "Replace oil filter at each scheduled oil service.",
            maintenanceGuide = kymcoStandardGuide(
                oilIntervalKm = 5000.0,
                isLiquidCooled = true,
                sparkSpec = "NGK DPR6EA-9",
                oilNote = "1.2–1.4 L SAE 10W-40 with oil filter",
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
            brakeFluidSpec = "DOT 4 (ABS)",
            powerTorque = "~22.9 HP (17 kW) @ 7,250–7,500 rpm • 22.4–24 Nm @ 6,500 rpm",
            sourceLabel = "Culture Moto Morocco (58,900 MAD)",
            notes = "Flat-floor urban GT maxi-scooter with 13-inch wheels & ABS. Culture Moto ref: culturemoto.ma/product/scooter-kymco-agility-city-50-2t/ (slug recycled on store).",
            recommendedEngineOilProduct = EngineOilRecommendation(
                productName = "IPONE R4000 Scoot 10W-40 (1 L)",
                brandName = "IPONE",
                oilType = "Semi-synthetic 4T scooter oil",
                viscosity = "SAE 10W-40",
                bottleVolumeMl = 1000,
                changeVolumeMl = 900,
                maxVolumeMl = 1100,
                standardNote = "JASO MB • API SL / SP (buy 2 L if changing filter)",
                approxPriceMad = 91.0,
                retailerName = "Culture Moto (Kymco Maroc)",
                productUrl = "https://culturemoto.ma/product/r4000-scoot-10w40-1l-15/",
                breakInNote = "Use 10W-40 on schedule (change at 1,000 km break-in, then every 3,000–5,000 km per manual). Verify API/JASO spec in your owner's manual.",
                compatibilityNote = "0.9 L refill without filter (1 L bottle covers it) or 1.1 L with filter change (keep a second bottle on hand). Verify level via dipstick/sight glass."
            ),
            recommendedGearOilProduct = GearOilRecommendation(
                productName = "IPONE Transcoot 80W-90 (125 ml)",
                brandName = "IPONE",
                viscosity = "SAE 80W-90",
                bottleVolumeMl = 125,
                changeVolumeMl = 180,
                fullVolumeMl = 200,
                standardNote = "API GL-5 (buy 2 tubes — 180 ml needed)",
                approxPriceMad = 47.0,
                retailerName = "Culture Moto (Kymco Maroc)",
                productUrl = "https://culturemoto.ma/product/transcoot-125ml-25/",
                sku = "800200",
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
            model = "DTX-300",
            yearFrom = 2021,
            yearTo = 2026,
            engineCc = 276,
            cooling = "Liquid-cooled 4T (SOHC, EFI)",
            tankCapacityLiters = 12.5,
            engineOilCapacity = "1.3 L (change) / 1.5 L (full disassembly)",
            engineOilSpec = "SAE 10W-40 • API SJ+ / SL / JASO",
            gearOilSpec = "0.20 L (change) / 0.23 L (full) • SAE 80W-90",
            sparkPlug = "NGK CPR7E / CPR7EA-9 (0.7–0.8 mm)",
            frontTireSize = "120/80-14",
            rearTireSize = "150/70-13",
            tirePressureNote = "Front ~2.0 bar (29 psi) • Rear ~2.25 bar (32 psi)",
            brakeFluidSpec = "DOT 4 (ABS + TCS)",
            powerTorque = "~23 HP @ 7,500 rpm • 23.7 Nm @ 6,500 rpm",
            sourceLabel = "Culture Moto Morocco (67,900 MAD)",
            notes = "Crossover adventure maxi-scooter (dual-purpose tires, 1.7 L coolant total). Culture Moto ref: culturemoto.ma/product/maxi-scooter-kymco-dtx-300/ (EU DTX 360 variant is 321 cc).",
            recommendedEngineOilProduct = EngineOilRecommendation(
                productName = "IPONE R4000 Scoot 10W-40 (1 L)",
                brandName = "IPONE",
                oilType = "Semi-synthetic 4T scooter oil",
                viscosity = "SAE 10W-40",
                bottleVolumeMl = 1000,
                changeVolumeMl = 1300,
                maxVolumeMl = 1500,
                standardNote = "JASO MB • API SL / SP (buy 2× 1 L bottles)",
                approxPriceMad = 91.0,
                retailerName = "Culture Moto (Kymco Maroc)",
                productUrl = "https://culturemoto.ma/product/r4000-scoot-10w40-1l-15/",
                breakInNote = "Requires ~1.3 L per oil change (buy 2× 1 L bottles; ~0.7 L left over for top-ups). Verify displacement (276 vs 321 cc) & interval in your manual.",
                compatibilityNote = "Kymco Maroc recommends IPONE 10W-40. Always refill to the dipstick mark — do not pour both full liters in."
            ),
            recommendedGearOilProduct = GearOilRecommendation(
                productName = "IPONE Transcoot 80W-90 (125 ml)",
                brandName = "IPONE",
                viscosity = "SAE 80W-90",
                bottleVolumeMl = 125,
                changeVolumeMl = 200,
                fullVolumeMl = 230,
                standardNote = "API GL-5 (buy 2 tubes — 200 ml needed)",
                approxPriceMad = 47.0,
                retailerName = "Culture Moto (Kymco Maroc)",
                productUrl = "https://culturemoto.ma/product/transcoot-125ml-25/",
                sku = "800200",
                compatibilityNote = "DTX-300 gearbox requires ~200 ml gear oil (2× 125 ml tubes needed). Check level at the filler hole on level ground."
            ),
            maintenanceGuide = kymcoStandardGuide(
                oilIntervalKm = 5000.0,
                isLiquidCooled = true,
                sparkSpec = "NGK CPR7E / CPR7EA-9 • gap 0.7–0.8 mm",
                oilNote = "1.3 L (change) / 1.5 L (full) SAE 10W-40 with oil filter (buy 2× 1 L bottles)",
                gearNote = "0.20 L SAE 80W-90 gear oil (buy 2× 125 ml tubes)"
            )
        ),
        ScooterSpec(
            id = "kymco_ak_550",
            brand = ScooterBrand.KYMCO,
            model = "AK 550 / Premium",
            yearFrom = 2017,
            yearTo = 2026,
            engineCc = 550,
            cooling = "Liquid-cooled",
            tankCapacityLiters = 15.0,
            engineOilCapacity = "2.9–3.2 L (with filter)",
            engineOilSpec = "SAE 10W-40 / 5W-40 synthetic",
            gearOilSpec = "Belt final drive (check tension)",
            sparkPlug = "NGK CR7E (pair)",
            frontTireSize = "120/70R15",
            rearTireSize = "160/60R15",
            tirePressureNote = "Front ~2.25 bar • Rear ~2.5 bar",
            notes = "Twin-cylinder maxi-scooter; inspect final drive belt tension regularly.",
            maintenanceGuide = kymcoStandardGuide(
                oilIntervalKm = 5000.0,
                isLiquidCooled = true,
                sparkSpec = "Twin NGK CR7E spark plugs",
                oilNote = "3.0 L SAE 10W-40 synthetic + oil filter",
                gearNote = "Inspect final drive belt tension & wear"
            )
        ),

        // ==================== SYM (7) ====================
        ScooterSpec(
            id = "sym_symphony_sr_125",
            brand = ScooterBrand.SYM,
            model = "Symphony SR 125",
            yearFrom = 2014,
            yearTo = 2026,
            engineCc = 125,
            cooling = "Air-cooled",
            tankCapacityLiters = 5.4,
            engineOilCapacity = "0.7–0.8 L (change)",
            engineOilSpec = "SAE 10W-40 • API SJ+",
            gearOilSpec = "0.17–0.18 L • SAE 85W-140 / 80W-90",
            sparkPlug = "NGK CR7HSA",
            frontTireSize = "110/70-16",
            rearTireSize = "120/70-16",
            tirePressureNote = "Front ~2.0 bar • Rear ~2.25 bar",
            maintenanceGuide = symStandardGuide(2000.0, false, "0.8 L SAE 10W-40", "0.18 L SAE 85W-140 / 80W-90")
        ),
        ScooterSpec(
            id = "sym_symphony_st_125",
            brand = ScooterBrand.SYM,
            model = "Symphony ST 125",
            yearFrom = 2016,
            yearTo = 2026,
            engineCc = 125,
            cooling = "Air / Liquid-cooled (E5)",
            tankCapacityLiters = 7.0,
            engineOilCapacity = "0.75–0.8 L (change)",
            engineOilSpec = "SAE 10W-40 • API SJ+",
            gearOilSpec = "0.17–0.18 L • SAE 85W-140",
            sparkPlug = "NGK CR7HSA / CR7E",
            frontTireSize = "110/70-16",
            rearTireSize = "120/80-14",
            tirePressureNote = "Front ~2.0 bar • Rear ~2.25 bar",
            notes = "Check coolant level on Euro 5 liquid-cooled ST editions.",
            maintenanceGuide = symStandardGuide(3000.0, true, "0.8 L SAE 10W-40", "0.18 L SAE 85W-140")
        ),
        ScooterSpec(
            id = "sym_jet_14_125",
            brand = ScooterBrand.SYM,
            model = "Jet 14 125 (AC/LC)",
            yearFrom = 2017,
            yearTo = 2026,
            engineCc = 125,
            cooling = "Air or Liquid-cooled",
            tankCapacityLiters = 7.5,
            engineOilCapacity = "0.7–0.8 L (change) / 0.95 L (full)",
            engineOilSpec = "SAE 10W-40 • API SJ+",
            gearOilSpec = "0.17 L (change) / 0.18 L (full)",
            sparkPlug = "NGK CR7HSA / CR7E",
            frontTireSize = "100/90-14",
            rearTireSize = "110/80-14",
            tirePressureNote = "Front ~2.0 bar • Rear ~2.25 bar",
            maintenanceGuide = symStandardGuide(3000.0, true, "0.8 L SAE 10W-40", "0.17 L hypoid gear oil")
        ),
        ScooterSpec(
            id = "sym_fiddle_125",
            brand = ScooterBrand.SYM,
            model = "Fiddle 125 (III / IV)",
            yearFrom = 2015,
            yearTo = 2026,
            engineCc = 125,
            cooling = "Air or Liquid-cooled",
            tankCapacityLiters = 6.2,
            engineOilCapacity = "0.8 L (change)",
            engineOilSpec = "SAE 10W-40",
            gearOilSpec = "0.11 L • SAE 85W-140",
            sparkPlug = "NGK CR7HSA",
            frontTireSize = "110/70-12",
            rearTireSize = "120/70-12",
            tirePressureNote = "Front ~1.75–2.0 bar • Rear ~2.25 bar",
            maintenanceGuide = symStandardGuide(2500.0, false, "0.8 L SAE 10W-40", "0.11 L SAE 85W-140")
        ),
        ScooterSpec(
            id = "sym_cruisym_125",
            brand = ScooterBrand.SYM,
            model = "Cruisym α 125",
            yearFrom = 2018,
            yearTo = 2026,
            engineCc = 125,
            cooling = "Liquid-cooled",
            tankCapacityLiters = 12.0,
            engineOilCapacity = "0.8 L (change) / 1.0 L (full)",
            engineOilSpec = "SAE 10W-40 synthetic",
            gearOilSpec = "0.16–0.18 L • SAE 85W-140",
            sparkPlug = "NGK CR7E",
            frontTireSize = "120/70-14",
            rearTireSize = "140/60-13",
            tirePressureNote = "Front ~2.0 bar • Rear ~2.5 bar",
            maintenanceGuide = symStandardGuide(4000.0, true, "0.8 L SAE 10W-40 synthetic", "0.17 L SAE 85W-140")
        ),
        ScooterSpec(
            id = "sym_cruisym_300",
            brand = ScooterBrand.SYM,
            model = "Cruisym α 300",
            yearFrom = 2018,
            yearTo = 2026,
            engineCc = 278,
            cooling = "Liquid-cooled",
            tankCapacityLiters = 12.0,
            engineOilCapacity = "1.2 L (change) / 1.4 L (full)",
            engineOilSpec = "SAE 10W-40 synthetic",
            gearOilSpec = "0.18 L • SAE 85W-140",
            sparkPlug = "NGK CR8E",
            frontTireSize = "120/70-14",
            rearTireSize = "140/60-13",
            tirePressureNote = "Front ~2.0 bar • Rear ~2.5 bar",
            maintenanceGuide = symStandardGuide(5000.0, true, "1.2 L SAE 10W-40 synthetic", "0.18 L SAE 85W-140")
        ),
        ScooterSpec(
            id = "sym_adx_125",
            brand = ScooterBrand.SYM,
            model = "ADX 125",
            yearFrom = 2023,
            yearTo = 2026,
            engineCc = 125,
            cooling = "Liquid-cooled",
            tankCapacityLiters = 15.0,
            engineOilCapacity = "0.8 L (change) / 1.0 L (full)",
            engineOilSpec = "SAE 10W-40 synthetic",
            gearOilSpec = "0.11–0.13 L • SAE 85W-140",
            sparkPlug = "NGK CR7E",
            frontTireSize = "120/70-13",
            rearTireSize = "130/70-13",
            tirePressureNote = "Front ~2.0 bar • Rear ~2.25 bar",
            notes = "Crossover adventure scooter with large 15 L tank & Start/Stop.",
            maintenanceGuide = symStandardGuide(4000.0, true, "0.8 L SAE 10W-40", "0.12 L SAE 85W-140")
        ),

        // ==================== HONDA (5) ====================
        ScooterSpec(
            id = "honda_pcx_125",
            brand = ScooterBrand.HONDA,
            model = "PCX 125",
            yearFrom = 2014,
            yearTo = 2026,
            engineCc = 125,
            cooling = "Liquid-cooled",
            tankCapacityLiters = 8.1,
            engineOilCapacity = "0.8 L (drain) / 0.85 L (strainer)",
            engineOilSpec = "SAE 10W-30 • JASO MB",
            gearOilSpec = "0.12 L • SAE 10W-30 MB",
            sparkPlug = "NGK LMAR8L-9 (0.8–0.9 mm)",
            frontTireSize = "110/70-14",
            rearTireSize = "130/70-13",
            tirePressureNote = "Front ~2.0 bar • Rear ~2.25 bar",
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
            cooling = "Liquid-cooled",
            tankCapacityLiters = 7.0,
            engineOilCapacity = "0.9 L (after drain)",
            engineOilSpec = "SAE 10W-30 • JASO MB",
            gearOilSpec = "0.12 L • SAE 10W-30 MB",
            sparkPlug = "NGK LMAR8L-9 (0.8–0.9 mm)",
            frontTireSize = "100/80-16",
            rearTireSize = "120/80-16",
            tirePressureNote = "Front ~2.0 bar • Rear ~2.25 bar",
            notes = "Pre-2020 generations have ~7.5 L fuel tank.",
            maintenanceGuide = hondaScooterGuide(
                oilIntervalKm = 6000.0,
                beltIntervalKm = 24000.0,
                sparkIntervalKm = 18000.0,
                airFilterKm = 18000.0,
                oilNote = "0.9 L SAE 10W-30 JASO MB"
            )
        ),
        ScooterSpec(
            id = "honda_forza_125",
            brand = ScooterBrand.HONDA,
            model = "Forza 125",
            yearFrom = 2015,
            yearTo = 2026,
            engineCc = 125,
            cooling = "Liquid-cooled",
            tankCapacityLiters = 11.7,
            engineOilCapacity = "0.8 L (drain) / 0.9 L (full)",
            engineOilSpec = "SAE 10W-30 • JASO MB",
            gearOilSpec = "0.14 L • SAE 10W-30 MB",
            sparkPlug = "NGK LMAR8L-9 (0.8–0.9 mm)",
            frontTireSize = "120/70-15",
            rearTireSize = "140/70-14",
            tirePressureNote = "Front ~2.0 bar • Rear ~2.25 bar",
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
            cooling = "Liquid-cooled",
            tankCapacityLiters = 11.7,
            engineOilCapacity = "1.3 L (drain) / 1.5 L (w/ filter)",
            engineOilSpec = "SAE 10W-30 • JASO MB",
            gearOilSpec = "0.16 L • SAE 10W-30 MB",
            sparkPlug = "NGK LMAR8L-9 (0.8–0.9 mm)",
            frontTireSize = "120/70-15",
            rearTireSize = "140/70-14",
            tirePressureNote = "Front ~2.0 bar • Rear ~2.5 bar",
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
            cooling = "Liquid-cooled",
            tankCapacityLiters = 13.2,
            engineOilCapacity = "3.2 L (drain) / 3.4 L (w/ DCT filters)",
            engineOilSpec = "SAE 10W-30 • API SG+",
            gearOilSpec = "DCT shared + clutch filter",
            sparkPlug = "NGK IFR6G-11K (1.0–1.1 mm)",
            frontTireSize = "120/70R17",
            rearTireSize = "160/60R15",
            tirePressureNote = "Front ~2.5 bar • Rear ~2.8 bar",
            notes = "Uses Dual Clutch Transmission (DCT) — replace both oil & DCT filters together.",
            maintenanceGuide = hondaScooterGuide(
                oilIntervalKm = 12000.0,
                beltIntervalKm = 24000.0,
                sparkIntervalKm = 48000.0,
                airFilterKm = 24000.0,
                oilNote = "3.4 L SAE 10W-30 + engine & DCT filters",
                isChainDrive = true
            )
        ),

        // ==================== YAMAHA (5) ====================
        ScooterSpec(
            id = "yamaha_nmax_125",
            brand = ScooterBrand.YAMAHA,
            model = "NMAX 125",
            yearFrom = 2015,
            yearTo = 2026,
            engineCc = 125,
            cooling = "Liquid-cooled 4T (SOHC, 4V Blue Core VVA)",
            tankCapacityLiters = 7.1,
            engineOilCapacity = "0.9 L (change) / 1.0 L (total)",
            engineOilSpec = "Yamalube SAE 10W-40 • API SG+ / JASO MB",
            gearOilSpec = "0.10–0.15 L • SAE 80W-90 / 10W-30 gear oil",
            sparkPlug = "NGK CPR8EA-9 (0.8–0.9 mm)",
            frontTireSize = "110/70-13",
            rearTireSize = "130/70-13",
            tirePressureNote = "Front 1.5–2.0 bar (22–29 psi) • Rear 2.25–2.5 bar (33–36 psi)",
            brakeFluidSpec = "DOT 4 (ABS + TCS)",
            batterySpec = "12V 6Ah AGM (Yuasa YTZ7V)",
            powerTorque = "~12.1 HP (9.0 kW) @ 8,000 rpm • 11.2 Nm @ 6,000 rpm",
            dimensionsWeight = "~132 kg wet weight • ~0.9–1.0 L coolant total",
            fuelRecommendation = "Unleaded #95 (E10 compatible)",
            sourceLabel = "Yamaha specs • Mifa Motors Morocco (39,900–43,000 MAD)",
            notes = "Pre-2021 models have a 6.6 L fuel tank. Check chassis sticker for exact cold tire pressure and gear oil capacity (100 vs 150 ml by generation). Cold valve clearance: intake 0.06–0.10 mm, exhaust 0.21–0.25 mm.",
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
            cooling = "Liquid-cooled 4T (SOHC, 4V Blue Core VVA)",
            tankCapacityLiters = 7.1,
            engineOilCapacity = "0.9 L (change) / 1.0 L (total)",
            engineOilSpec = "Yamalube SAE 10W-40 • API SG+ / JASO MB",
            gearOilSpec = "0.10 L change (0.13–0.15 L full) • SAE 80W-90 / 10W-30",
            sparkPlug = "NGK CPR8EA-9 (0.8–0.9 mm)",
            frontTireSize = "110/70-13",
            rearTireSize = "130/70-13",
            tirePressureNote = "Front 1.5 bar (22 psi) • Rear 2.5 bar (36 psi)",
            brakeFluidSpec = "DOT 4 (ABS + TCS)",
            batterySpec = "12V 6Ah AGM (Yuasa YTZ7V)",
            powerTorque = "~15.1 HP (11.1 kW) @ 8,000 rpm • 14.4 Nm @ 6,000–6,500 rpm",
            dimensionsWeight = "~127–135 kg wet weight • ~0.9–1.0 L coolant total",
            fuelRecommendation = "Unleaded #95 (E10 compatible)",
            sourceLabel = "Yamaha specs • Mifa Motors Morocco (48,000 MAD Tech MAX)",
            notes = "Pre-2020/2021 generations have a 6.6 L tank. Tech MAX & Connected editions feature Smart Key, Start & Stop, and CCU module — keep the YTZ7V 6Ah battery healthy. Cold valve clearance: intake 0.06–0.10 mm, exhaust 0.21–0.25 mm.",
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
            cooling = "Liquid-cooled",
            tankCapacityLiters = 13.2,
            engineOilCapacity = "1.0–1.15 L (change)",
            engineOilSpec = "Yamalube SAE 10W-40",
            gearOilSpec = "0.15 L • SAE 10W-30 / 85W",
            sparkPlug = "NGK CPR8EA-9",
            frontTireSize = "120/70-15",
            rearTireSize = "140/70-14",
            tirePressureNote = "Front ~2.0 bar • Rear ~2.25–2.5 bar",
            maintenanceGuide = yamahaScooterGuide(5000.0, 20000.0, 20000.0, "1.1 L SAE 10W-40")
        ),
        ScooterSpec(
            id = "yamaha_xmax_300",
            brand = ScooterBrand.YAMAHA,
            model = "XMAX 300",
            yearFrom = 2017,
            yearTo = 2026,
            engineCc = 292,
            cooling = "Liquid-cooled",
            tankCapacityLiters = 13.0,
            engineOilCapacity = "1.5 L (drain) / 1.6 L (w/ filter)",
            engineOilSpec = "Yamalube SAE 10W-40 • API SG+",
            gearOilSpec = "0.20 L • SAE 10W-30 / 85W GL-3",
            sparkPlug = "NGK LMAR8A-9",
            frontTireSize = "120/70-15",
            rearTireSize = "140/70-14",
            tirePressureNote = "Front ~2.0 bar • Rear ~2.5 bar",
            maintenanceGuide = yamahaScooterGuide(5000.0, 20000.0, 20000.0, "1.6 L SAE 10W-40 with filter")
        ),
        ScooterSpec(
            id = "yamaha_tmax_560",
            brand = ScooterBrand.YAMAHA,
            model = "TMAX 560 / Tech MAX",
            yearFrom = 2020,
            yearTo = 2026,
            engineCc = 562,
            cooling = "Liquid-cooled",
            tankCapacityLiters = 15.0,
            engineOilCapacity = "2.6 L (drain) / 2.9 L (w/ filter)",
            engineOilSpec = "Yamalube SAE 10W-40 • API SG+",
            gearOilSpec = "Belt drive (check tension)",
            sparkPlug = "NGK LMAR7G (pair)",
            frontTireSize = "120/70R15",
            rearTireSize = "160/60R15",
            tirePressureNote = "Front ~2.25 bar • Rear ~2.5–2.8 bar",
            notes = "Valve clearance check scheduled at ~40,000 km.",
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
            cooling = "Liquid-cooled",
            tankCapacityLiters = 12.0,
            engineOilCapacity = "1.0–1.2 L (w/ filter)",
            engineOilSpec = "SAE 10W-40 synthetic",
            gearOilSpec = "0.12–0.15 L • SAE 80W-90",
            sparkPlug = "Check owner manual",
            frontTireSize = "100/80-14",
            rearTireSize = "120/70-14",
            tirePressureNote = "Front 2.3 bar (33 psi) • Rear 2.3 bar (33 psi)",
            notes = "Reset the TFT dashboard service light after each oil change.",
            maintenanceGuide = zontesScooterGuide(4000.0, "1.1 L SAE 10W-40 full synthetic + clean strainer")
        ),
        ScooterSpec(
            id = "zontes_350_dm",
            brand = ScooterBrand.ZONTES,
            model = "350D / 350M",
            yearFrom = 2022,
            yearTo = 2026,
            engineCc = 349,
            cooling = "Liquid-cooled",
            tankCapacityLiters = 12.0,
            engineOilCapacity = "1.5–1.7 L (w/ filter)",
            engineOilSpec = "SAE 10W-40 / 5W-40 synthetic",
            gearOilSpec = "0.15–0.18 L • SAE 80W-90",
            sparkPlug = "Check owner manual",
            frontTireSize = "120/70-14",
            rearTireSize = "140/70-14",
            tirePressureNote = "Front 2.3 bar (33 psi) • Rear 2.3 bar (33 psi)",
            maintenanceGuide = zontesScooterGuide(4000.0, "1.6 L SAE 10W-40 synthetic + filter")
        ),
        ScooterSpec(
            id = "zontes_350_e",
            brand = ScooterBrand.ZONTES,
            model = "350E (Grand Tourer)",
            yearFrom = 2023,
            yearTo = 2026,
            engineCc = 349,
            cooling = "Liquid-cooled",
            tankCapacityLiters = 16.0,
            engineOilCapacity = "1.5–1.7 L (w/ filter)",
            engineOilSpec = "SAE 10W-40 / 5W-40 synthetic",
            gearOilSpec = "0.15–0.18 L • SAE 80W-90",
            sparkPlug = "Check owner manual",
            frontTireSize = "120/70-15",
            rearTireSize = "140/70-14",
            tirePressureNote = "Front 2.3 bar (33 psi) • Rear 2.3–2.5 bar",
            notes = "Large 16 L touring tank; reset TFT service indicator after oil change.",
            maintenanceGuide = zontesScooterGuide(4000.0, "1.6 L SAE 10W-40 synthetic + filter")
        )
    )

    fun modelsForBrand(brand: ScooterBrand): List<ScooterSpec> =
        allModels.filter { it.brand == brand }

    fun findById(id: String?): ScooterSpec? =
        if (id.isNullOrBlank()) null else allModels.firstOrNull { it.id == id }
}
