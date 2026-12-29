package com.example.data.catalog

enum class GuaranteeImportance {
    MANDATORY,
    CRITICAL_SCOOTER,
    RECOMMENDED,
    OPTIONAL
}

data class InsuranceGuarantee(
    val code: String,
    val title: String,
    val subtitleFr: String,
    val summary: String,
    val scooterTip: String,
    val importance: GuaranteeImportance
)

data class InsuranceDeadline(
    val value: String,
    val title: String,
    val detail: String,
    val isCritical: Boolean = false
)

data class InsuranceHabit(
    val title: String,
    val detail: String
)

data class AgeCapRow(
    val ageBracket: String,
    val deathCapPercent: Int,
    val disabilityCapPercent: Int
)

data class DepreciationRow(
    val year: Int,
    val origBodyPct: Int,
    val origMechPct: Int,
    val adaptBodyPct: Int,
    val adaptMechPct: Int
)

data class MonthlyDepreciationPoint(
    val month: Int,
    val tourism2to8CvPct: Double
)

data class AcapsInsurer(
    val shortName: String,
    val legalName: String,
    val arabicName: String,
    val address: String,
    val acapsDecision: String,
    val boReference: String,
    val phone: String? = null,
    val websiteUrl: String? = null,
    val classNote: String
)

data class InsuranceOfficialSource(
    val title: String,
    val subtitle: String,
    val url: String
)

object InsuranceKnowledgeCatalog {

    const val BENCHMARK_ANNUAL_MAD = 1490.0
    const val BENCHMARK_MONTHLY_MAD = 124.0
    const val EXPERT_INSPECTION_THRESHOLD_MAD = 500.0
    const val VALUABLE_ITEM_THRESHOLD_MAD = 1500.0

    val keyNumbers: List<InsuranceDeadline> = listOf(
        InsuranceDeadline(
            value = "5 days",
            title = "Claim Declaration",
            detail = "Maximum time to declare any accident (under penalty of losing cover / déchéance). Written or verbal with receipt.",
            isCritical = true
        ),
        InsuranceDeadline(
            value = "24 h",
            title = "Theft Declaration",
            detail = "Report theft to your insurer within 24 hours (excl. weekends & holidays). Notify Police/Gendarmerie immediately & file opposition.",
            isCritical = true
        ),
        InsuranceDeadline(
            value = "> 500 MAD",
            title = "Expert Before Repair",
            detail = "Never repair before the insurer's expert inspects damage over 500 MAD — a fairing + mirror easily exceeds that.",
            isCritical = true
        ),
        InsuranceDeadline(
            value = "8 days",
            title = "Modifications / Recovery",
            detail = "Report engine/displacement changes (if not done beforehand) or recovery of a stolen scooter within 8 days."
        ),
        InsuranceDeadline(
            value = "30 days",
            title = "Cancel Notice / Theft Wait",
            detail = "Send cancellation notice 30 days before expiry (registered letter/receipt). Theft payout waiting period is also 30 days."
        ),
        InsuranceDeadline(
            value = "60 days",
            title = "Premium Change Notice",
            detail = "Insurer must warn you by registered letter ≥ 60 days before expiry to raise your premium; you can cancel at J-30."
        ),
        InsuranceDeadline(
            value = "2 / 5 yrs",
            title = "Prescription Limit",
            detail = "Legal deadline to act expires after 2 years (extended to 5 years for R20 driver & passenger injury claims)."
        ),
        InsuranceDeadline(
            value = "2/3 value",
            title = "Economic Total Loss",
            detail = "If repair costs exceed 2/3 of market value (valeur vénale), the scooter is declared a total loss (réforme économique)."
        )
    )

    val guarantees: List<InsuranceGuarantee> = listOf(
        InsuranceGuarantee(
            code = "R1",
            title = "Third-Party Liability",
            subtitleFr = "Responsabilité Civile (RC)",
            summary = "Mandatory under Moroccan Law n° 17-99 & Arrêté n° 1053-06. Covers bodily injury and property damage caused to others.",
            scooterTip = "Covers zero dirhams for your own injuries or your scooter. Never ride without the valid attestation on board.",
            importance = GuaranteeImportance.MANDATORY
        ),
        InsuranceGuarantee(
            code = "R20",
            title = "Driver & Passenger Protection",
            subtitleFr = "Protection Conducteur & Passagers (PCP)",
            summary = "Covers your own bodily injuries and unpaid passengers: Death, Permanent Disability (IPP per Annexe 2), and medical/hospital bills (tops up CNSS/mutuals).",
            scooterTip = "#1 priority on a scooter! If you slip alone on gravel/oil or suffer a hit-and-run, R1 pays nothing — check R20 capital on your CP.",
            importance = GuaranteeImportance.CRITICAL_SCOOTER
        ),
        InsuranceGuarantee(
            code = "R2",
            title = "Legal Protection",
            subtitleFr = "Protection Juridique",
            summary = "Insurer defends you if prosecuted over driving and pursues identified third parties at its expense to recover your damages.",
            scooterTip = "Excludes traffic fines, bail, and offenses. Crucial for the #1 city crash: a car driver who claims they didn't see you.",
            importance = GuaranteeImportance.RECOMMENDED
        ),
        InsuranceGuarantee(
            code = "R9",
            title = "Theft & Attempted Theft",
            subtitleFr = "Vol du véhicule assuré",
            summary = "Covers loss/damage after theft + up to 500 MAD/yr for replacing stolen carte grise, license, and CIN + approved recovery costs.",
            scooterTip = "CG fine print (p.19): requires a damaged anti-theft device! Keys left on the bike, family theft, or isolated wheel/mirror theft are excluded unless extended.",
            importance = GuaranteeImportance.RECOMMENDED
        ),
        InsuranceGuarantee(
            code = "R8",
            title = "Fire & Explosion",
            subtitleFr = "Incendie du véhicule assuré",
            summary = "Covers fire, explosion, and lightning damage to your scooter (confirm any under-seat or top-case gear coverage in writing).",
            scooterTip = "Excludes electrical short-circuits confined solely to wiring/electronics and theft occurring during a fire. Non-cumulable with R10.",
            importance = GuaranteeImportance.RECOMMENDED
        ),
        InsuranceGuarantee(
            code = "R14",
            title = "Vandalism",
            subtitleFr = "Actes de vandalisme",
            summary = "Intentional damage by a third party. Excluded by default unless explicitly added on your Conditions Particulières (CP).",
            scooterTip = "Requires filing a police complaint (dépôt de plainte). Worth asking if you park overnight on the street.",
            importance = GuaranteeImportance.OPTIONAL
        ),
        InsuranceGuarantee(
            code = "R3",
            title = "All-Risks Accidental",
            subtitleFr = "Dommages Tous Risques",
            summary = "Covers accidental damage including single-vehicle crashes, fire, theft, and glass. Non-cumulable with R4–R11.",
            scooterTip = "Rarely cheap on small scooters, but check extensions: Rachat de vétusté, Vol rétros/roues, Inondation, Événements climatiques.",
            importance = GuaranteeImportance.OPTIONAL
        ),
        InsuranceGuarantee(
            code = "R4–R7",
            title = "Collision & Damage Variants",
            subtitleFr = "Dommages véhicule / Collision étendue",
            summary = "R4/R5 cover accidental impacts & falling objects; R6/R7 require a collision with an identified motor vehicle (constat amiable) or pedestrian/cyclist (PV).",
            scooterTip = "Always fill a signed constat amiable or wait for a police report (PV) when a third party is involved.",
            importance = GuaranteeImportance.OPTIONAL
        ),
        InsuranceGuarantee(
            code = "R10",
            title = "Theft + Fire (First Event)",
            subtitleFr = "Vol & Incendie « au premier événement »",
            summary = "Lower-cost bundle covering either theft OR fire — whichever happens first. Non-cumulable with R8 or R9.",
            scooterTip = "Once one event is claimed, the other coverage ends automatically and immediately.",
            importance = GuaranteeImportance.OPTIONAL
        ),
        InsuranceGuarantee(
            code = "R11–R13",
            title = "Windscreen, Flood & Weather",
            subtitleFr = "Bris de glaces, Inondation, Climatiques",
            summary = "R11 covers windscreen/visor shields (if extended to two-wheelers). R12 covers abnormal flooding/sewer backup. R13 covers storms, hail, earthquakes, landslides.",
            scooterTip = "Crossing flooded oueds (fords) or closed roads is always excluded even with R12.",
            importance = GuaranteeImportance.OPTIONAL
        ),
        InsuranceGuarantee(
            code = "R15–R18",
            title = "Total Loss & Value Top-Ups",
            subtitleFr = "Valeur majorée & Perte totale",
            summary = "R15 adds extra payout above market value on total loss. R16–R18 cover total loss only (generally offered on brand-new bikes without lapse).",
            scooterTip = "Check whether your insurer actually offers R15–R18 on two-wheelers — many limit them to new motorcycles or cars.",
            importance = GuaranteeImportance.OPTIONAL
        )
    )

    val twoWheelerSpecifics: List<InsuranceHabit> = listOf(
        InsuranceHabit(
            title = "Engine Displacement (Cylindrée) Is Contractual",
            detail = "For 2- and 3-wheelers, cc is a declared risk factor. Any modification (e.g. débridage or big-bore kit) must be reported by registered letter beforehand (or within 8 days). Undeclared mods risk cancellation or reduced payout."
        ),
        InsuranceHabit(
            title = "Mirrors & Wheels Are NOT Covered by Default",
            detail = "Under R9 Theft, isolated theft of mirrors or wheels/tires is excluded unless you pay an explicit surcharge (extension Vol isolé des rétroviseurs / Vol des pneumatiques) listed on your CP."
        ),
        InsuranceHabit(
            title = "Top-Case, Helmet & Personal Gear Trap",
            detail = "Policy wording defines personal effects as items inside a car cabin/trunk. Get written confirmation from your agency before assuming items in a top-case or under-seat bay are covered."
        ),
        InsuranceHabit(
            title = "Added Electronics (GPS / Dashcam)",
            detail = "GPS trackers, dashcams, or mounted electronics are only covered if permanently mounted AND factory-fitted or expressly declared when installed."
        )
    )

    val r20AgeCaps: List<AgeCapRow> = listOf(
        AgeCapRow("Under 5 years", deathCapPercent = 10, disabilityCapPercent = 100),
        AgeCapRow("5 to 12 years", deathCapPercent = 50, disabilityCapPercent = 100),
        AgeCapRow("12 to 70 years", deathCapPercent = 100, disabilityCapPercent = 100),
        AgeCapRow("Over 70 years", deathCapPercent = 10, disabilityCapPercent = 50)
    )

    val claimSceneChecklist: List<String> = listOf(
        "Record both policy numbers & attestation numbers",
        "Note date, exact day, time, location & weather/road state",
        "Photograph vehicle positions, damage, plates & skid marks",
        "Write driver name, address & license number on scene",
        "Collect witness names & phone numbers before they leave",
        "Document causes, circumstances & any injuries accurately"
    )

    val fivePayoutHabits: List<InsuranceHabit> = listOf(
        InsuranceHabit(
            title = "Never Admit Fault on the Spot",
            detail = "Private liability admissions or side deals aren't binding on the insurer — you'd bind yourself alone. Describing facts plainly is safe."
        ),
        InsuranceHabit(
            title = "Don't Repair > 500 MAD Before the Expert",
            detail = "Repairing first destroys proof of damage and prevents inspection. Wait for the insurer's expert visit."
        ),
        InsuranceHabit(
            title = "Contest Lowball Offers (Expertise Contradictoire)",
            detail = "You can hire your own expert. If both experts disagree, a third decides by majority (fee split 50/50)."
        ),
        InsuranceHabit(
            title = "Never Settle Privately With the Third Party",
            detail = "After paying you, the insurer takes over your legal claim (subrogation). Blocking that via a private waiver can reduce or void your payout."
        ),
        InsuranceHabit(
            title = "Don't Let a Dispute Go Cold",
            detail = "Prescription is 2 years (5 years for R20 injury claims). Wait too long and you lose all legal rights."
        )
    )

    val generalExclusions: List<InsuranceHabit> = listOf(
        InsuranceHabit(
            title = "Paid Delivery Voids Personal Cover",
            detail = "Food, parcel, or courier delivery (transport à titre onéreux) on a personal policy voids cover at the exact moment you ride most. Declare commercial use!"
        ),
        InsuranceHabit(
            title = "Expired / Missing License or Alcohol / Drugs",
            detail = "An expired license equals NO license in the contract — even with a licensed passenger. Cover is void (except fire, theft, violence, or unauthorized use)."
        ),
        InsuranceHabit(
            title = "No Attestation On You = No Cover",
            detail = "Title III excludes damage when the required attestation/plate isn't carried at the moment of the crash — and proof is your responsibility."
        ),
        InsuranceHabit(
            title = "Races, Oueds & Closed Roads",
            detail = "No cover during rallies, races, impromptu runs, crossing oueds/fords, or riding on roads/bridges declared impassable."
        ),
        InsuranceHabit(
            title = "Natural Disasters & Garage Custody",
            detail = "Floods, hail, storms, earthquakes are excluded without R12/R13. Damage while entrusted to a mechanic/dealer is covered by THEIR garage policy, not yours."
        )
    )

    val nonPaymentSteps: List<InsuranceDeadline> = listOf(
        InsuranceDeadline("Day 0", "Renewal Due Date", "Pay BEFORE expiry to keep your 2-year uninterrupted loyalty discount (1 day late resets it to 0!)."),
        InsuranceDeadline("+10 days", "Formal Notice (Mise en demeure)", "Insurer may send a registered demand letter (Art. 21, Law n° 17-99)."),
        InsuranceDeadline("+20 days", "Cover Suspended", "You are NO LONGER covered, yet you still owe the full premium (rest of year if split)."),
        InsuranceDeadline("+10 days", "Policy Cancelled (Day 30)", "Cancellation takes effect on day 30 after the notice letter. Cover only resumes at noon the day AFTER full payment.")
    )

    /** Exact Sanlam CG Annexe 3 — Véhicule de tourisme (page 41). */
    val depreciationTable: List<DepreciationRow> = listOf(
        DepreciationRow(1, origBodyPct = 0, origMechPct = 0, adaptBodyPct = 0, adaptMechPct = 0),
        DepreciationRow(2, origBodyPct = 10, origMechPct = 15, adaptBodyPct = 5, adaptMechPct = 10),
        DepreciationRow(3, origBodyPct = 15, origMechPct = 20, adaptBodyPct = 10, adaptMechPct = 15),
        DepreciationRow(4, origBodyPct = 20, origMechPct = 25, adaptBodyPct = 15, adaptMechPct = 20),
        DepreciationRow(5, origBodyPct = 25, origMechPct = 30, adaptBodyPct = 20, adaptMechPct = 25),
        DepreciationRow(6, origBodyPct = 30, origMechPct = 35, adaptBodyPct = 25, adaptMechPct = 30),
        DepreciationRow(7, origBodyPct = 35, origMechPct = 40, adaptBodyPct = 30, adaptMechPct = 35),
        DepreciationRow(8, origBodyPct = 40, origMechPct = 45, adaptBodyPct = 35, adaptMechPct = 40),
        DepreciationRow(9, origBodyPct = 45, origMechPct = 50, adaptBodyPct = 40, adaptMechPct = 45),
        DepreciationRow(10, origBodyPct = 50, origMechPct = 55, adaptBodyPct = 45, adaptMechPct = 50)
    )

    /** Key checkpoints from Sanlam CG Annexe 1 — Barème mensuel (2–8 CV Tourisme). */
    val monthlyDepreciationCheckpoints: List<MonthlyDepreciationPoint> = listOf(
        MonthlyDepreciationPoint(12, 0.0),
        MonthlyDepreciationPoint(13, 20.0),
        MonthlyDepreciationPoint(24, 31.0),
        MonthlyDepreciationPoint(36, 38.2),
        MonthlyDepreciationPoint(48, 44.92),
        MonthlyDepreciationPoint(60, 50.32),
        MonthlyDepreciationPoint(72, 55.36),
        MonthlyDepreciationPoint(84, 59.94),
        MonthlyDepreciationPoint(96, 63.9),
        MonthlyDepreciationPoint(108, 67.5),
        MonthlyDepreciationPoint(120, 69.06)
    )

    /** All 7 ACAPS-licensed Moroccan auto/moto insurers from official uploaded ACAPS fiches. */
    val acapsInsurers: List<AcapsInsurer> = listOf(
        AcapsInsurer(
            shortName = "Sanlam Maroc",
            legalName = "Sanlam Maroc (ex-Saham Assurance)",
            arabicName = "سنلام المغرب",
            address = "216, Boulevard Zerktouni, Casablanca",
            acapsDecision = "P/EA/3.22 (28 Mar 2022)",
            boReference = "B.O. FR 7218 (03 Aug 2023) • AR 7087 (02 May 2022)",
            phone = "+212 522 42 06 06",
            websiteUrl = "https://www.sanlam.ma",
            classNote = "Reference Assur'Auto CG (42 pages) used for this guide. Approved: 7° Bodily, 10° Hull, 11° RC Auto, 20° Theft, 27° Legal."
        ),
        AcapsInsurer(
            shortName = "Wafa Assurance",
            legalName = "Wafa Assurance",
            arabicName = "تأمين الوفاء",
            address = "1, Boulevard Abdelmoumen, Casablanca",
            acapsDecision = "P/EA/20.20 (04 Nov 2020)",
            boReference = "B.O. FR 7132 (06 Oct 2022) • AR 6988 (20 May 2021)",
            websiteUrl = "https://www.wafaassurance.ma",
            classNote = "Approved: 7° Bodily, 10° Hull, 11° RC Auto, 20° Theft, 27° Legal Protection."
        ),
        AcapsInsurer(
            shortName = "RMA",
            legalName = "Royale Marocaine d'Assurance",
            arabicName = "الملكية المغربية للتأمين",
            address = "83, Avenue de l'Armée Royale, Casablanca",
            acapsDecision = "P/EA/01.25 (25 Jun 2025)",
            boReference = "B.O. FR 7430 (14 Aug 2025) • AR 7432 (21 Aug 2025)",
            websiteUrl = "https://www.rmaassurance.com",
            classNote = "Approved: 7° Bodily, 10° Hull, 11° RC Auto, 20° Theft, 27° Legal Protection."
        ),
        AcapsInsurer(
            shortName = "AXA Maroc",
            legalName = "AXA Assurance Maroc",
            arabicName = "أكسا التأمين المغرب",
            address = "120–122, Avenue Hassan II, Casablanca",
            acapsDecision = "P/EA/4.20 (04 Nov 2020)",
            boReference = "B.O. FR 7132 (06 Oct 2022) • AR 6988 (20 May 2021)",
            websiteUrl = "https://www.axa.ma",
            classNote = "Approved: 7° Bodily, 10° Hull, 11° RC Auto, 20° Theft, 27° Legal Protection."
        ),
        AcapsInsurer(
            shortName = "AtlantaSanad",
            legalName = "AtlantaSanad",
            arabicName = "أطلنطا سند",
            address = "181, Boulevard d'Anfa, Casablanca",
            acapsDecision = "P/EA/7.20 (04 Nov 2020)",
            boReference = "B.O. AR 7056 (13 Jan 2022)",
            websiteUrl = "https://www.atlantasanad.ma",
            classNote = "Approved: 7° Bodily, 10° Hull, 11° RC Auto, 20° Theft, 27° Legal Protection."
        ),
        AcapsInsurer(
            shortName = "Allianz Maroc",
            legalName = "Allianz Maroc",
            arabicName = "أليانز المغرب",
            address = "166–168, Boulevard Zerktouni, Casablanca",
            acapsDecision = "P/EA/15.20 (04 Nov 2020)",
            boReference = "B.O. FR 7132 (06 Oct 2022) • AR 6988 (20 May 2021)",
            websiteUrl = "https://www.allianz.ma",
            classNote = "Approved: 7° Bodily, 10° Hull, 11° RC Auto, 20° Theft, 27° Legal Protection."
        ),
        AcapsInsurer(
            shortName = "MCMA",
            legalName = "Mutuelle Centrale Marocaine d'Assurances",
            arabicName = "التعاضدية المركزية المغربية للتأمين",
            address = "Angle Av. Mohammed VI & Rue Houmane El Fatouaki, Rabat",
            acapsDecision = "P/EA/09.22 (21 Dec 2022)",
            boReference = "B.O. FR 7218 (03 Aug 2023) • AR 7174 (02 Mar 2023)",
            classNote = "Approved: 7° Bodily, 10° Hull, 11° RC Auto (incl. défense & recours), 20° Theft. Standalone 27° Legal Protection is not listed on its ACAPS sheet."
        )
    )

    val officialSources: List<InsuranceOfficialSource> = listOf(
        InsuranceOfficialSource(
            title = "Code des Assurances (Loi n° 17-99)",
            subtitle = "Consolidated official legal text (ACAPS PDF)",
            url = "https://www.acaps.ma/sites/default/files/2025-02/Loi_17-99_Code%20des%20assurances%20consolid%C3%A9_FR.pdf"
        ),
        InsuranceOfficialSource(
            title = "Arrêté n° 1053-06 (Standard RC Auto Terms)",
            subtitle = "Official standard terms for mandatory RC Auto (ACAPS PDF)",
            url = "https://www.acaps.ma/sites/default/files/publication_documents/arrete_1053_06_0.pdf"
        ),
        InsuranceOfficialSource(
            title = "ACAPS — Auto Insurance Public Guide",
            subtitle = "Consumer guidance from Morocco's insurance regulator",
            url = "https://acaps.ma/fr/grand-public/biens/assurance-automobile"
        ),
        InsuranceOfficialSource(
            title = "ACAPS — Licensed Insurers List",
            subtitle = "Verify any insurer or broker is regulated in Morocco",
            url = "https://acaps.ma/fr/professionels/assurance/organismes-controles-assurance"
        ),
        InsuranceOfficialSource(
            title = "Le360 — 2027 RC Auto Tariff Update",
            subtitle = "Reported ~10% HT hike planned from 1 January 2027",
            url = "https://fr.le360.ma/economie/rc-automobile-les-assureurs-preparent-une-nouvelle-hausse-de-pres-de-10-ht-des-le-1er-janvier_KAPDAQBXMVGZBALN2UF2FYBWYA/"
        ),
        InsuranceOfficialSource(
            title = "NARSA — Road Safety Agency",
            subtitle = "Official Moroccan road safety & licensing portal",
            url = "https://www.narsa.ma/"
        )
    )

    val quickCoveragePresets: List<String> = listOf(
        "RC (R1)",
        "RC + PCP (R20)",
        "RC + Vol/Inc (R9/R8)",
        "Tous Risques (R3)",
        "Third-Party",
        "Theft + Fire",
        "Comprehensive"
    )

    val cpChecklistChips: List<String> = listOf(
        "R20 PCP",
        "R2 Legal",
        "R9 Theft",
        "R8 Fire",
        "R14 Vandalism",
        "Vol Rétros/Roues",
        "Rachat Vétusté",
        "Attestation on bike"
    )

    fun depreciationForYear(year: Int): DepreciationRow =
        depreciationTable.firstOrNull { it.year == year.coerceIn(1, 10) } ?: depreciationTable.last()
}
