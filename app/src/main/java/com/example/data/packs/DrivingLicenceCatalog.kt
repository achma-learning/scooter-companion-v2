package com.example.data.packs

/**
 * Verified Moroccan Driving Licence (Permis) & Two-Wheeler Road-Law Catalog.
 *
 * Sources:
 * - Law 52-05 relating to the Highway Code, as amended by Law 116.14
 *   (Dahir 1.16.106, BO n° 6490 — 11 August 2016), consolidated edition.
 * - Ministry of Equipment, Transport, Logistics & Water —
 *   "Guide de l'enseignant de la conduite des motocycles" (30 pedagogical cards).
 */
data class LicenceCategoryRule(
    val code: String,
    val minAge: Int,
    val probationYears: Int,
    val probationPoints: Int,
    val practicalTestExempt: Boolean = false,
    val grants: List<String> = emptyList(),
    val articleRef: String
)

data class PointDeductionRule(
    val id: String,
    val points: Int,
    val refNumber: String,
    val isMisdemeanor: Boolean = false
)

data class FineTierRule(
    val degree: Int,
    val standardMad: Int,
    val immediate24hMad: Int,
    val within15DaysMad: Int,
    val courtRangeMad: String,
    val articleRef: String
)

data class EmergencyNumberRule(
    val number: String,
    val id: String
)

data class LawSourceCitation(
    val id: String,
    val referenceCode: String
)

object DrivingLicenceCatalog {
    const val BUNDLED_COUNTRY_CODE = "MA"
    const val RADAR_TOLERANCE_PCT = 10
    const val RADAR_TOLERANCE_MAX_KMH = 7
    const val AUTOROUTE_MIN_CC = 125
    const val AUTOROUTE_MIN_SPEED_KMH = 60
    const val BAC_LIMIT_BLOOD_G_L = 0.20
    const val BAC_LIMIT_BREATH_MG_L = 0.10
    const val MAX_POINTS_PROBATION = 20
    const val MAX_POINTS_FULL = 30

    /**
     * Maps engine displacement to the minimum Moroccan driving licence category.
     * - ≤50 cc → AM (moped / cyclomoteur)
     * - 51–125 cc → A1 (light motorcycle)
     * - >125 cc → A (all motorcycles)
     */
    fun recommendedCategoryForCc(engineCc: Int?): String? {
        if (engineCc == null || engineCc <= 0) return null
        return when {
            engineCc <= 50 -> "AM"
            engineCc <= 125 -> "A1"
            else -> "A"
        }
    }

    /**
     * Maps either a thermal scooter (engineCc) or an electric scooter (motorPowerKw)
     * to the minimum Moroccan driving licence category under Law 52-05 / 116.14:
     * - ≤50 cc thermal OR ≤4 kW electric (≤45 km/h) → AM (cyclomoteur)
     * - 51–125 cc OR >4–11 kW electric → A1
     * - >125 cc OR >11 kW electric → A
     */
    fun recommendedCategoryForSpec(
        engineCc: Int?,
        isElectric: Boolean = false,
        motorPowerKw: Double? = null
    ): String? {
        if (isElectric) {
            val kw = motorPowerKw ?: return "AM"
            return when {
                kw <= 4.0 -> "AM"
                kw <= 11.0 -> "A1"
                else -> "A"
            }
        }
        return recommendedCategoryForCc(engineCc)
    }

    val categories: List<LicenceCategoryRule> = listOf(
        LicenceCategoryRule(
            code = "AM",
            minAge = 14,
            probationYears = 0,
            probationPoints = 0,
            practicalTestExempt = true,
            grants = emptyList(),
            articleRef = "Art. 7, 8, 10, 11"
        ),
        LicenceCategoryRule(
            code = "A1",
            minAge = 16,
            probationYears = 2,
            probationPoints = 20,
            practicalTestExempt = false,
            grants = listOf("AM"),
            articleRef = "Art. 7, 8, 11, 23"
        ),
        LicenceCategoryRule(
            code = "A",
            minAge = 18,
            probationYears = 2,
            probationPoints = 20,
            practicalTestExempt = false,
            grants = listOf("A1", "AM"),
            articleRef = "Art. 7, 8, 11, 23"
        ),
        LicenceCategoryRule(
            code = "B",
            minAge = 18,
            probationYears = 2,
            probationPoints = 20,
            practicalTestExempt = false,
            grants = listOf("AM"),
            articleRef = "Art. 7, 8.4"
        )
    )

    val pointDeductions: List<PointDeductionRule> = listOf(
        PointDeductionRule(id = "dui", points = 6, refNumber = "#07", isMisdemeanor = true),
        PointDeductionRule(id = "hit_and_run", points = 6, refNumber = "#09", isMisdemeanor = true),
        PointDeductionRule(id = "speed_50", points = 6, refNumber = "#15", isMisdemeanor = true),
        PointDeductionRule(id = "suspended_ride", points = 4, refNumber = "#10–11", isMisdemeanor = true),
        PointDeductionRule(id = "red_light", points = 4, refNumber = "#19"),
        PointDeductionRule(id = "speed_30_50", points = 4, refNumber = "#20"),
        PointDeductionRule(id = "wrong_way", points = 4, refNumber = "#21"),
        PointDeductionRule(id = "illegal_overtake", points = 4, refNumber = "#23"),
        PointDeductionRule(id = "night_no_lights", points = 3, refNumber = "#24"),
        PointDeductionRule(id = "no_yield", points = 2, refNumber = "#22"),
        PointDeductionRule(id = "speed_20_30", points = 2, refNumber = "#28"),
        PointDeductionRule(id = "no_helmet", points = 2, refNumber = "#29"),
        PointDeductionRule(id = "phone", points = 1, refNumber = "#32")
    )

    val fineTiers: List<FineTierRule> = listOf(
        FineTierRule(
            degree = 1,
            standardMad = 700,
            immediate24hMad = 400,
            within15DaysMad = 500,
            courtRangeMad = "700–1,400 MAD",
            articleRef = "Art. 184 & 219"
        ),
        FineTierRule(
            degree = 2,
            standardMad = 500,
            immediate24hMad = 300,
            within15DaysMad = 350,
            courtRangeMad = "500–1,000 MAD",
            articleRef = "Art. 185 & 219"
        ),
        FineTierRule(
            degree = 3,
            standardMad = 300,
            immediate24hMad = 150,
            within15DaysMad = 200,
            courtRangeMad = "300–600 MAD",
            articleRef = "Art. 186 & 219"
        )
    )

    val emergencyNumbers: List<EmergencyNumberRule> = listOf(
        EmergencyNumberRule(number = "150", id = "civil_protection"),
        EmergencyNumberRule(number = "190", id = "police"),
        EmergencyNumberRule(number = "177", id = "gendarmerie"),
        EmergencyNumberRule(number = "5050", id = "adm")
    )

    val sources: List<LawSourceCitation> = listOf(
        LawSourceCitation(id = "law_52_05", referenceCode = "BO n° 6490 • 11 Aug 2016"),
        LawSourceCitation(id = "moto_guide", referenceCode = "30 Pedagogical Cards")
    )

    /**
     * Stopping distance formula from Ministry Pedagogical Cards 17 & 18.
     * - Reaction (1s): (speed / 10) × 3 meters
     * - Total dry stopping ≈ (speed / 10)² meters
     * - Dry braking ≈ max(totalDry - reaction, 0)
     * - Stopping in a bend, dry road ≈ straight line × 1.65 (card 18: +50% to +75%)
     */
    data class StoppingEstimate(
        val speedKmh: Int,
        val reactionMeters: Int,
        val dryBrakingMeters: Int,
        val dryTotalMeters: Int,
        val bendTotalMeters: Int
    )

    fun estimateStoppingDistance(speedKmh: Int): StoppingEstimate {
        val v = speedKmh.coerceIn(10, 140)
        val tens = v / 10.0
        val reaction = (tens * 3.0).toInt().coerceAtLeast(1)
        val dryTotal = (tens * tens).toInt().coerceAtLeast(reaction + 1)
        val dryBrake = (dryTotal - reaction).coerceAtLeast(1)
        val bendTotal = (dryTotal * 1.65).toInt()
        return StoppingEstimate(
            speedKmh = v,
            reactionMeters = reaction,
            dryBrakingMeters = dryBrake,
            dryTotalMeters = dryTotal,
            bendTotalMeters = bendTotal
        )
    }
}
