package io.github.anvilhawk.mediccalc.domain

enum class YsiteCategory(val label: String) {
    ALL("All"),
    PRESSOR("Pressors"),
    SEDATION("Sedation / RSI"),
    CARDIAC("Cardiac"),
    RESUS_ABX("Resus / Blood"),
    FLUID("IV Fluids")
}

enum class YsiteStatus(val label: String, val badgeText: String, val priority: Int) {
    INCOMPATIBLE("DO NOT MIX (INCOMPATIBLE)", "INCOMPATIBLE", 4),
    UNVERIFIED("NO DATA — SEPARATE LINE", "NO DATA", 3),
    CONDITIONAL("CAUTION / CHECK CONC.", "CAUTION", 2),
    COMPATIBLE("Y-SITE COMPATIBLE", "COMPATIBLE", 1)
}

data class YsiteDrug(
    val id: String,
    val name: String,
    val category: YsiteCategory,
    val note: String
)

data class YsitePairResult(
    val drugA: YsiteDrug,
    val drugB: YsiteDrug,
    val status: YsiteStatus,
    val reason: String
)

data class YsiteCheckResult(
    val selectedDrugs: List<YsiteDrug>,
    val overallStatus: YsiteStatus,
    val headline: String,
    val actionGuidance: String,
    val pairs: List<YsitePairResult>
)

data class YsiteQuickPair(
    val label: String,
    val detail: String,
    val drugIds: List<String>
)

object YsiteMath {

    val DRUGS: List<YsiteDrug> = listOf(
        // Pressors / Inotropes
        YsiteDrug("norepinephrine", "Norepinephrine", YsiteCategory.PRESSOR, "Acidic catecholamine; do not mix with alkaline solutions or flush bolus into line."),
        YsiteDrug("epinephrine", "Epinephrine", YsiteCategory.PRESSOR, "Acidic catecholamine; inactivated by alkaline meds (Sodium Bicarb, Furosemide)."),
        YsiteDrug("dopamine", "Dopamine", YsiteCategory.PRESSOR, "Acidic catecholamine; incompatible with Sodium Bicarb & Furosemide."),
        YsiteDrug("dobutamine", "Dobutamine", YsiteCategory.PRESSOR, "Incompatible with Heparin, Sodium Bicarbonate, and Furosemide."),
        YsiteDrug("vasopressin", "Vasopressin", YsiteCategory.PRESSOR, "Broadly compatible with catecholamines & standard drips."),
        YsiteDrug("milrinone", "Milrinone", YsiteCategory.PRESSOR, "Immediate precipitate with Furosemide; compatible with catecholamines."),
        YsiteDrug("phenylephrine", "Phenylephrine", YsiteCategory.PRESSOR, "Alpha-1 agonist; avoid alkaline medications."),

        // Sedation / Analgesia / RSI
        YsiteDrug("fentanyl", "Fentanyl", YsiteCategory.SEDATION, "Broadly compatible with standard pressors, sedatives & fluids."),
        YsiteDrug("propofol", "Propofol", YsiteCategory.SEDATION, "Lipid emulsion (10 mg/mL); dedicated lumen preferred when available."),
        YsiteDrug("ketamine", "Ketamine", YsiteCategory.SEDATION, "Avoid mixing with alkaline solutions (Sodium Bicarb, Furosemide) or Diazepam."),
        YsiteDrug("midazolam", "Midazolam", YsiteCategory.SEDATION, "Acidic pH (~3); precipitates with alkaline solutions (Bicarb, Furosemide)."),
        YsiteDrug("lorazepam", "Lorazepam", YsiteCategory.SEDATION, "Contains propylene glycol; incompatible with Ondansetron & Propofol."),
        YsiteDrug("dexmedetomidine", "Dexmedetomidine", YsiteCategory.SEDATION, "Broadly compatible with pressors & sedatives; never co-infuse with blood."),
        YsiteDrug("rocuronium", "Rocuronium", YsiteCategory.SEDATION, "Acidic RSI paralytic; flush line with 10 mL NS before/after push."),

        // Cardiac / Antihypertensives
        YsiteDrug("amiodarone", "Amiodarone", YsiteCategory.CARDIAC, "Incompatible with Heparin, Bicarb, Furosemide, Propofol & Ceftriaxone; D5W preferred for drips."),
        YsiteDrug("lidocaine", "Lidocaine", YsiteCategory.CARDIAC, "Broadly compatible with catecholamines & standard carrier fluids."),
        YsiteDrug("nitroglycerin", "Nitroglycerin", YsiteCategory.CARDIAC, "Non-PVC tubing preferred; broadly compatible with pressors & Heparin."),
        YsiteDrug("nicardipine", "Nicardipine", YsiteCategory.CARDIAC, "Incompatible with Sodium Bicarb, Furosemide, Heparin & Lactated Ringer's."),
        YsiteDrug("labetalol", "Labetalol", YsiteCategory.CARDIAC, "Incompatible with Sodium Bicarb, Furosemide, Heparin & Ceftriaxone."),

        // Resuscitation / Electrolytes / Blood / Abx
        YsiteDrug("heparin", "Heparin", YsiteCategory.RESUS_ABX, "Incompatible with Amiodarone, Dobutamine, Nicardipine & Labetalol."),
        YsiteDrug("insulin", "Regular Insulin", YsiteCategory.RESUS_ABX, "Incompatible with Sodium Bicarbonate; prime PVC tubing prior to infusion."),
        YsiteDrug("sodium_bicarb", "Sodium Bicarbonate", YsiteCategory.RESUS_ABX, "Strongly alkaline; precipitates/inactivates catecholamines, Calcium, Amiodarone & Midazolam."),
        YsiteDrug("calcium", "Calcium (Cl / Gluc)", YsiteCategory.RESUS_ABX, "NEVER co-infuse with Sodium Bicarbonate or Ceftriaxone (lethal precipitates)."),
        YsiteDrug("magnesium", "Magnesium Sulfate", YsiteCategory.RESUS_ABX, "Incompatible with Sodium Bicarbonate & Propofol; high-conc caution with Calcium."),
        YsiteDrug("furosemide", "Furosemide", YsiteCategory.RESUS_ABX, "Strongly alkaline; precipitates with catecholamines, Midazolam, Milrinone & Amiodarone."),
        YsiteDrug("ondansetron", "Ondansetron", YsiteCategory.RESUS_ABX, "Incompatible with Furosemide, Sodium Bicarbonate & Lorazepam."),
        YsiteDrug("txa", "Tranexamic Acid (TXA)", YsiteCategory.RESUS_ABX, "NEVER co-infuse in the same line as blood products or Penicillins."),
        YsiteDrug("ceftriaxone", "Ceftriaxone", YsiteCategory.RESUS_ABX, "NEVER Y-site with Calcium-containing fluids (LR, CaCl2, CaGluc)."),
        YsiteDrug("blood", "PRBC / Blood Products", YsiteCategory.RESUS_ABX, "ONLY 0.9% NaCl (NS) is compatible. Dedicated line required for all drugs & LR/D5W."),

        // IV Fluids
        YsiteDrug("ns", "0.9% NaCl (NS)", YsiteCategory.FLUID, "Standard carrier fluid; only fluid compatible with blood products."),
        YsiteDrug("d5w", "D5W", YsiteCategory.FLUID, "Preferred diluent for Amiodarone & Norepinephrine; NEVER use with blood products."),
        YsiteDrug("lr", "Lactated Ringer's (LR)", YsiteCategory.FLUID, "Contains Calcium (~2.7 mEq/L); NEVER co-infuse with Ceftriaxone, Blood, or Nicardipine.")
    )

    val QUICK_PAIRS: List<YsiteQuickPair> = listOf(
        YsiteQuickPair("Norepi + Vaso", "Dual Pressors", listOf("norepinephrine", "vasopressin")),
        YsiteQuickPair("Bicarb + Norepi", "pH Clash", listOf("sodium_bicarb", "norepinephrine")),
        YsiteQuickPair("Amio + Heparin", "Precipitate", listOf("amiodarone", "heparin")),
        YsiteQuickPair("Ceftriaxone + LR", "Ca Crystal", listOf("ceftriaxone", "lr")),
        YsiteQuickPair("Blood + NS", "Safe Carrier", listOf("blood", "ns")),
        YsiteQuickPair("Fentanyl + Midazolam", "Analgesia/Sed", listOf("fentanyl", "midazolam"))
    )

    private val DRUG_MAP: Map<String, YsiteDrug> = DRUGS.associateBy { it.id }

    fun findDrug(id: String): YsiteDrug? = DRUG_MAP[id]

    private fun pairKey(a: String, b: String): Pair<String, String> =
        if (a <= b) a to b else b to a

    private val PAIR_RULES: Map<Pair<String, String>, Pair<YsiteStatus, String>> = buildMap {
        fun addRule(a: String, b: String, status: YsiteStatus, reason: String) {
            put(pairKey(a, b), status to reason)
        }

        // Standard IV Fluids compatibilities
        val standardCarriers = listOf(
            "norepinephrine", "epinephrine", "dopamine", "dobutamine", "vasopressin",
            "milrinone", "phenylephrine", "fentanyl", "ketamine", "midazolam",
            "lorazepam", "dexmedetomidine", "rocuronium", "lidocaine", "nitroglycerin",
            "labetalol", "heparin", "insulin", "calcium", "magnesium", "ondansetron", "txa"
        )
        standardCarriers.forEach { id ->
            addRule(id, "ns", YsiteStatus.COMPATIBLE, "0.9% NaCl is a standard compatible carrier fluid.")
            addRule(id, "d5w", YsiteStatus.COMPATIBLE, "D5W is a standard compatible carrier fluid.")
            addRule(id, "lr", YsiteStatus.COMPATIBLE, "Lactated Ringer's is Y-site compatible at standard concentrations.")
        }

        // Propofol + Fluids
        addRule("propofol", "ns", YsiteStatus.COMPATIBLE, "0.9% NaCl flush/carrier Y-site compatible (replace lipid tubing q12h).")
        addRule("propofol", "d5w", YsiteStatus.COMPATIBLE, "D5W is compatible with Propofol emulsion.")
        addRule("propofol", "lr", YsiteStatus.COMPATIBLE, "LR is Y-site compatible with Propofol (avoid mixing Calcium additives into emulsion).")

        // Amiodarone + Fluids
        addRule("amiodarone", "d5w", YsiteStatus.COMPATIBLE, "D5W is the preferred diluent for continuous Amiodarone infusions.")
        addRule("amiodarone", "ns", YsiteStatus.CONDITIONAL, "Use D5W for continuous infusions >2 hrs; brief 0.9% NaCl flush/Y-site acceptable.")
        addRule("amiodarone", "lr", YsiteStatus.CONDITIONAL, "D5W preferred for Amiodarone drips; monitor Y-site closely.")

        // Nicardipine + Fluids
        addRule("nicardipine", "ns", YsiteStatus.COMPATIBLE, "0.9% NaCl is compatible with Nicardipine.")
        addRule("nicardipine", "d5w", YsiteStatus.COMPATIBLE, "D5W is compatible with Nicardipine.")
        addRule("nicardipine", "lr", YsiteStatus.INCOMPATIBLE, "Nicardipine forms precipitates/loses stability in Lactated Ringer's or alkaline buffers.")

        // Sodium Bicarbonate + Fluids
        addRule("sodium_bicarb", "ns", YsiteStatus.COMPATIBLE, "0.9% NaCl is compatible with Sodium Bicarbonate.")
        addRule("sodium_bicarb", "d5w", YsiteStatus.COMPATIBLE, "D5W is a standard diluent for Sodium Bicarbonate infusions.")
        addRule("sodium_bicarb", "lr", YsiteStatus.INCOMPATIBLE, "Calcium in Lactated Ringer's precipitates with Bicarbonate (calcium carbonate).")

        // Furosemide + Fluids
        addRule("furosemide", "ns", YsiteStatus.COMPATIBLE, "0.9% NaCl is the preferred carrier/flush for Furosemide.")
        addRule("furosemide", "lr", YsiteStatus.COMPATIBLE, "Lactated Ringer's is Y-site compatible with Furosemide.")
        addRule("furosemide", "d5w", YsiteStatus.CONDITIONAL, "NS/LR preferred; acidic D5W may cause precipitation if mixed directly in bag.")

        // Ceftriaxone + Fluids
        addRule("ceftriaxone", "ns", YsiteStatus.COMPATIBLE, "0.9% NaCl is compatible with Ceftriaxone.")
        addRule("ceftriaxone", "d5w", YsiteStatus.COMPATIBLE, "D5W is compatible with Ceftriaxone.")
        addRule("ceftriaxone", "lr", YsiteStatus.INCOMPATIBLE, "LR contains Calcium — forms lethal calcium-ceftriaxone precipitates. Flush well with NS.")

        // PRBC / Blood Products rules
        DRUGS.filter { it.id != "blood" }.forEach { other ->
            when (other.id) {
                "ns" -> addRule("blood", "ns", YsiteStatus.COMPATIBLE, "0.9% NaCl is the ONLY fluid safe to co-infuse with PRBC / blood products.")
                "lr" -> addRule("blood", "lr", YsiteStatus.INCOMPATIBLE, "Calcium in LR binds citrate anticoagulant and causes blood clots in tubing.")
                "d5w" -> addRule("blood", "d5w", YsiteStatus.INCOMPATIBLE, "D5W causes RBC agglutination and hemolysis.")
                "txa" -> addRule("blood", "txa", YsiteStatus.INCOMPATIBLE, "Never co-infuse TXA in the same IV line as blood products.")
                else -> addRule("blood", other.id, YsiteStatus.INCOMPATIBLE, "Do not co-infuse medications in the same line as blood products.")
            }
        }

        // Sodium Bicarbonate incompatibilities & checks
        listOf(
            "norepinephrine", "epinephrine", "dopamine", "dobutamine", "phenylephrine"
        ).forEach { pressor ->
            addRule("sodium_bicarb", pressor, YsiteStatus.INCOMPATIBLE, "Alkaline Sodium Bicarbonate rapidly inactivates catecholamine vasopressors.")
        }
        addRule("sodium_bicarb", "calcium", YsiteStatus.INCOMPATIBLE, "Forms immediate insoluble calcium carbonate precipitate.")
        addRule("sodium_bicarb", "magnesium", YsiteStatus.INCOMPATIBLE, "Precipitates magnesium carbonate/hydroxide in tubing.")
        addRule("sodium_bicarb", "amiodarone", YsiteStatus.INCOMPATIBLE, "Immediate precipitate / physical incompatibility.")
        addRule("sodium_bicarb", "midazolam", YsiteStatus.INCOMPATIBLE, "Alkaline pH precipitates acidic Midazolam.")
        addRule("sodium_bicarb", "ketamine", YsiteStatus.INCOMPATIBLE, "Alkaline pH precipitates Ketamine.")
        addRule("sodium_bicarb", "nicardipine", YsiteStatus.INCOMPATIBLE, "Alkaline pH causes immediate turbidity/precipitation with Nicardipine.")
        addRule("sodium_bicarb", "labetalol", YsiteStatus.INCOMPATIBLE, "White precipitate forms when Labetalol contacts Sodium Bicarbonate.")
        addRule("sodium_bicarb", "ondansetron", YsiteStatus.INCOMPATIBLE, "Immediate turbidity and precipitate.")
        addRule("sodium_bicarb", "rocuronium", YsiteStatus.INCOMPATIBLE, "Acidic Rocuronium precipitates with alkaline Sodium Bicarbonate.")
        addRule("sodium_bicarb", "insulin", YsiteStatus.INCOMPATIBLE, "Alkaline pH denatures/inactivates Regular Insulin.")
        addRule("sodium_bicarb", "lorazepam", YsiteStatus.CONDITIONAL, "High pH mismatch; avoid Y-site co-infusion without flushing.")
        addRule("sodium_bicarb", "fentanyl", YsiteStatus.CONDITIONAL, "Concentration-dependent precipitate reported; flush line with NS if pushing.")
        addRule("sodium_bicarb", "lidocaine", YsiteStatus.CONDITIONAL, "Alkalinization occurs; verify facility protocol before Y-site IV co-infusion.")
        addRule("sodium_bicarb", "heparin", YsiteStatus.COMPATIBLE, "Physically compatible at standard infusion concentrations.")
        addRule("sodium_bicarb", "nitroglycerin", YsiteStatus.COMPATIBLE, "Physically compatible at standard infusion concentrations.")
        addRule("sodium_bicarb", "furosemide", YsiteStatus.COMPATIBLE, "Both are alkaline solutions; physically compatible.")

        // Furosemide (Lasix) incompatibilities
        listOf(
            "norepinephrine", "epinephrine", "dopamine", "dobutamine", "phenylephrine",
            "milrinone", "amiodarone", "midazolam", "nicardipine", "labetalol",
            "ondansetron", "ketamine", "rocuronium"
        ).forEach { acidic ->
            addRule("furosemide", acidic, YsiteStatus.INCOMPATIBLE, "Alkaline Furosemide forms precipitate with acidic drug salts.")
        }
        addRule("furosemide", "fentanyl", YsiteStatus.CONDITIONAL, "Concentration-dependent incompatibility reported; flush line before Furosemide push.")
        addRule("furosemide", "lorazepam", YsiteStatus.CONDITIONAL, "Variable pH compatibility; flush line with NS before & after push.")
        addRule("furosemide", "heparin", YsiteStatus.COMPATIBLE, "Y-site compatible at standard concentrations.")
        addRule("furosemide", "insulin", YsiteStatus.COMPATIBLE, "Y-site compatible at standard concentrations.")
        addRule("furosemide", "nitroglycerin", YsiteStatus.COMPATIBLE, "Y-site compatible at standard concentrations.")

        // Ceftriaxone specific pairs
        addRule("ceftriaxone", "calcium", YsiteStatus.INCOMPATIBLE, "Lethal calcium-ceftriaxone precipitate risk — NEVER co-infuse.")
        addRule("ceftriaxone", "amiodarone", YsiteStatus.INCOMPATIBLE, "Physical incompatibility / haze reported.")
        addRule("ceftriaxone", "labetalol", YsiteStatus.INCOMPATIBLE, "Forms precipitate on Y-site contact.")
        addRule("ceftriaxone", "heparin", YsiteStatus.COMPATIBLE, "Y-site compatible.")
        addRule("ceftriaxone", "insulin", YsiteStatus.COMPATIBLE, "Y-site compatible.")
        addRule("ceftriaxone", "fentanyl", YsiteStatus.COMPATIBLE, "Y-site compatible.")
        addRule("ceftriaxone", "midazolam", YsiteStatus.COMPATIBLE, "Y-site compatible.")

        // Amiodarone pairs
        addRule("amiodarone", "heparin", YsiteStatus.INCOMPATIBLE, "Immediate white precipitate / turbidity when Amiodarone meets Heparin.")
        addRule("amiodarone", "propofol", YsiteStatus.INCOMPATIBLE, "Risk of Propofol lipid emulsion cracking / phase separation.")
        addRule("amiodarone", "magnesium", YsiteStatus.CONDITIONAL, "Variable precipitation at higher concentrations; prefer separate lumen.")
        listOf(
            "norepinephrine", "epinephrine", "dopamine", "dobutamine", "vasopressin",
            "milrinone", "fentanyl", "midazolam", "lidocaine", "nitroglycerin", "insulin"
        ).forEach { id ->
            addRule("amiodarone", id, YsiteStatus.COMPATIBLE, "Y-site compatible at standard ICU/transport infusion concentrations.")
        }

        // Heparin pairs
        addRule("heparin", "dobutamine", YsiteStatus.INCOMPATIBLE, "Dobutamine & Heparin form an immediate precipitate.")
        addRule("heparin", "nicardipine", YsiteStatus.INCOMPATIBLE, "Nicardipine & Heparin form a precipitate.")
        addRule("heparin", "labetalol", YsiteStatus.INCOMPATIBLE, "Labetalol & Heparin form a precipitate.")
        addRule("heparin", "propofol", YsiteStatus.CONDITIONAL, "Variable emulsion stability reported; dedicated Propofol line preferred.")
        addRule("heparin", "dopamine", YsiteStatus.CONDITIONAL, "Usually compatible, though high-conc haze reported; monitor tubing.")
        listOf(
            "norepinephrine", "epinephrine", "vasopressin", "milrinone", "fentanyl",
            "midazolam", "lorazepam", "lidocaine", "nitroglycerin", "insulin",
            "magnesium", "ondansetron"
        ).forEach { id ->
            addRule("heparin", id, YsiteStatus.COMPATIBLE, "Y-site compatible at standard infusion concentrations.")
        }

        // Propofol pairs
        listOf("dobutamine", "lorazepam", "magnesium", "calcium").forEach { id ->
            addRule("propofol", id, YsiteStatus.INCOMPATIBLE, "Causes Propofol emulsion cracking or precipitate; use dedicated lumen.")
        }
        addRule("propofol", "midazolam", YsiteStatus.CONDITIONAL, "Concentration-dependent emulsion breakdown reported; flush or separate port.")
        addRule("propofol", "rocuronium", YsiteStatus.CONDITIONAL, "Flush line with NS before & after RSI push to prevent bolus mix/venous pain.")
        listOf(
            "norepinephrine", "epinephrine", "dopamine", "vasopressin", "fentanyl",
            "ketamine", "dexmedetomidine", "lidocaine", "nitroglycerin", "insulin"
        ).forEach { id ->
            addRule("propofol", id, YsiteStatus.COMPATIBLE, "Y-site compatible in ICU studies; dedicated Propofol lumen still preferred.")
        }

        // Pressors & Inotropes among themselves + Sedation/Cardiac/Electrolytes
        val pressors = listOf(
            "norepinephrine", "epinephrine", "dopamine", "dobutamine", "vasopressin", "milrinone", "phenylephrine"
        )
        for (i in pressors.indices) {
            for (j in (i + 1) until pressors.size) {
                addRule(
                    pressors[i],
                    pressors[j],
                    YsiteStatus.COMPATIBLE,
                    "Compatible at Y-site; avoid bolusing or flushing shared vasopressor lumen."
                )
            }
        }
        pressors.forEach { p ->
            listOf(
                "fentanyl", "midazolam", "dexmedetomidine", "lidocaine", "nitroglycerin",
                "nicardipine", "labetalol", "insulin", "magnesium", "calcium"
            ).forEach { co ->
                if (!containsKey(pairKey(p, co))) {
                    addRule(p, co, YsiteStatus.COMPATIBLE, "Y-site compatible; avoid bolus interruption of vasopressor line.")
                }
            }
        }

        // Sedation / Analgesia / Cardiac / Electrolyte pairs
        addRule("lorazepam", "ondansetron", YsiteStatus.INCOMPATIBLE, "Forms precipitate on Y-site contact.")
        addRule("calcium", "magnesium", YsiteStatus.CONDITIONAL, "Incompatible at high concentrations (calcium sulfate precipitate); separate or dilute well.")
        addRule("txa", "norepinephrine", YsiteStatus.CONDITIONAL, "Limited Y-site infusion data; flush or use secondary port for 10-min TXA load.")
        addRule("txa", "epinephrine", YsiteStatus.CONDITIONAL, "Limited Y-site infusion data; flush or use secondary port for 10-min TXA load.")
        addRule("txa", "fentanyl", YsiteStatus.COMPATIBLE, "Y-site compatible for trauma resuscitation.")

        val sedativesAndCardiac = listOf(
            "fentanyl", "ketamine", "midazolam", "dexmedetomidine", "rocuronium",
            "lidocaine", "nitroglycerin", "nicardipine", "labetalol", "insulin"
        )
        for (i in sedativesAndCardiac.indices) {
            for (j in (i + 1) until sedativesAndCardiac.size) {
                val a = sedativesAndCardiac[i]
                val b = sedativesAndCardiac[j]
                // Ketamine + Diazepam isn't here, Rocuronium should always note flush
                if (a == "rocuronium" || b == "rocuronium") {
                    addRule(a, b, YsiteStatus.COMPATIBLE, "Y-site compatible; flush line with 10 mL NS after RSI push.")
                } else if (!containsKey(pairKey(a, b))) {
                    addRule(a, b, YsiteStatus.COMPATIBLE, "Y-site compatible at standard infusion concentrations.")
                }
            }
        }
    }

    fun checkPair(idA: String, idB: String): YsitePairResult {
        val drugA = findDrug(idA) ?: return YsitePairResult(
            drugA = YsiteDrug(idA, idA, YsiteCategory.ALL, ""),
            drugB = YsiteDrug(idB, idB, YsiteCategory.ALL, ""),
            status = YsiteStatus.UNVERIFIED,
            reason = "Unknown medication."
        )
        val drugB = findDrug(idB) ?: return YsitePairResult(
            drugA = drugA,
            drugB = YsiteDrug(idB, idB, YsiteCategory.ALL, ""),
            status = YsiteStatus.UNVERIFIED,
            reason = "Unknown medication."
        )
        if (idA == idB) {
            return YsitePairResult(drugA, drugB, YsiteStatus.COMPATIBLE, "Same medication / solution.")
        }
        val rule = PAIR_RULES[pairKey(idA, idB)]
        return if (rule != null) {
            YsitePairResult(drugA, drugB, rule.first, rule.second)
        } else {
            YsitePairResult(
                drugA = drugA,
                drugB = drugB,
                status = YsiteStatus.UNVERIFIED,
                reason = "No verified Y-site compatibility data for this pair — use a separate lumen or flush well with 0.9% NaCl."
            )
        }
    }

    fun statusAgainstSelection(candidateId: String, selectedIds: List<String>): YsiteStatus? {
        if (selectedIds.isEmpty()) return null
        val others = selectedIds.filter { it != candidateId }
        if (others.isEmpty()) return null
        return others.map { checkPair(candidateId, it).status }
            .maxByOrNull { it.priority }
    }

    fun evaluateSelection(selectedIds: List<String>): YsiteCheckResult {
        val selected = selectedIds.distinct().mapNotNull { findDrug(it) }
        if (selected.isEmpty()) {
            return YsiteCheckResult(
                selectedDrugs = emptyList(),
                overallStatus = YsiteStatus.UNVERIFIED,
                headline = "Select 2+ Medications or Fluids",
                actionGuidance = "Tap any 2 or more drugs/fluids below to check Y-site lumen compatibility.",
                pairs = emptyList()
            )
        }
        if (selected.size == 1) {
            val single = selected.first()
            return YsiteCheckResult(
                selectedDrugs = selected,
                overallStatus = YsiteStatus.CONDITIONAL,
                headline = "${single.name} Selected — Pick 2nd Agent",
                actionGuidance = "${single.note} Tap any medication below (badges show compatibility with ${single.name}).",
                pairs = emptyList()
            )
        }

        val pairs = buildList {
            for (i in selected.indices) {
                for (j in (i + 1) until selected.size) {
                    add(checkPair(selected[i].id, selected[j].id))
                }
            }
        }
        val worst = pairs.maxByOrNull { it.status.priority }?.status ?: YsiteStatus.COMPATIBLE
        val incompatibleCount = pairs.count { it.status == YsiteStatus.INCOMPATIBLE }
        val unverifiedCount = pairs.count { it.status == YsiteStatus.UNVERIFIED }
        val cautionCount = pairs.count { it.status == YsiteStatus.CONDITIONAL }

        val headline = when (worst) {
            YsiteStatus.INCOMPATIBLE -> "DO NOT MIX ($incompatibleCount Conflict${if (incompatibleCount > 1) "s" else ""})"
            YsiteStatus.UNVERIFIED -> "UNVERIFIED PAIR ($unverifiedCount No Data)"
            YsiteStatus.CONDITIONAL -> "CAUTION ($cautionCount Check${if (cautionCount > 1) "s" else ""})"
            YsiteStatus.COMPATIBLE -> "ALL ${pairs.size} PAIR${if (pairs.size > 1) "S" else ""} COMPATIBLE"
        }

        val guidance = when (worst) {
            YsiteStatus.INCOMPATIBLE -> "Use a separate IV access or dedicated multi-lumen port. Never flush a continuous vasopressor line."
            YsiteStatus.UNVERIFIED -> "Compatibility unverified in reference matrix. Treat as incompatible: use separate port or flush 10 mL NS between pushes."
            YsiteStatus.CONDITIONAL -> "Verify infusion concentration, carrier fluid, and tubing clarity; use separate port if prolonged co-infusion."
            YsiteStatus.COMPATIBLE -> "Y-site co-administration supported at standard concentrations. Visually inspect tubing for haze or crystals."
        }

        return YsiteCheckResult(
            selectedDrugs = selected,
            overallStatus = worst,
            headline = headline,
            actionGuidance = guidance,
            pairs = pairs.sortedByDescending { it.status.priority }
        )
    }
}
