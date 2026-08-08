package com.example.engine

enum class NutritionSeverity {
    CRITICAL,   // Red: SAM, Oedema present, WHZ < -3, MUAC < 11.5, HAZ < -3
    WARNING,    // Orange/Yellow: MAM, Moderate Stunting, Moderate Underweight, Overweight
    NORMAL      // Green: Normal
}

data class OverallNutritionResult(
    val primaryStatus: String,             // e.g. "SAM with Oedema (Emergency)" or "Severe Acute Malnutrition (SAM)"
    val statusKey: String,                 // String key for localization
    val severity: NutritionSeverity,       // CRITICAL, WARNING, NORMAL
    val isSam: Boolean,
    val isMam: Boolean,
    val isStunted: Boolean,
    val isUnderweight: Boolean,
    val isOverweight: Boolean,
    val oedemaClassification: String,      // "No Oedema", "Oedema Grade +", etc.
    val diagnosticSummary: String,         // Full details string
    val clinicalPathway: String,           // Standard clinical pathway guidance (non-prescriptive)
    val recommendedFollowUpDays: Int       // Recommended follow-up interval in days
)

object NutritionStatusEngine {

    fun calculateOverallStatus(
        whoResult: WhoCalculationResult,
        muacResult: MuacResult,
        oedemaPresent: Boolean,
        oedemaGrade: String = ""
    ): OverallNutritionResult {
        val hasOedema = oedemaPresent
        val isWhzSam = whoResult.whz < -3.0
        val isMuacSam = muacResult.isSam
        val isSamCombined = hasOedema || isWhzSam || isMuacSam

        val isWhzMam = whoResult.whz >= -3.0 && whoResult.whz < -2.0
        val isMuacMam = muacResult.isMam
        val isMamCombined = !isSamCombined && (isWhzMam || isMuacMam)

        val isSevereStunted = whoResult.haz < -3.0
        val isModerateStunted = whoResult.haz >= -3.0 && whoResult.haz < -2.0
        val isStuntedCombined = isSevereStunted || isModerateStunted

        val isSevereUnderweight = whoResult.waz < -3.0
        val isModerateUnderweight = whoResult.waz >= -3.0 && whoResult.waz < -2.0
        val isUnderweightCombined = isSevereUnderweight || isModerateUnderweight

        val isObese = whoResult.whz > 3.0 || whoResult.bmiz > 3.0
        val isOverweight = (whoResult.whz > 2.0 || whoResult.bmiz > 2.0) && !isObese

        // Oedema classification label
        val oedemaLabel = if (hasOedema) {
            "Bilateral Pitting Oedema Grade ${oedemaGrade.ifBlank { "+" }}"
        } else {
            "No Oedema"
        }

        // Determine Primary Status according to clinical hierarchy
        val (primaryStatus, statusKey, severity, followUpDays) = when {
            hasOedema -> Quadruple(
                "SAM with Oedema (Emergency)",
                "status_sam_oedema",
                NutritionSeverity.CRITICAL,
                7
            )
            isWhzSam || isMuacSam -> Quadruple(
                "Severe Acute Malnutrition (SAM)",
                "status_sam",
                NutritionSeverity.CRITICAL,
                7
            )
            isMamCombined -> Quadruple(
                "Moderate Acute Malnutrition (MAM)",
                "status_mam",
                NutritionSeverity.WARNING,
                14
            )
            isSevereStunted -> Quadruple(
                "Severe Stunting (LAZ/HAZ < -3 SD)",
                "status_severe_stunting",
                NutritionSeverity.CRITICAL,
                30
            )
            isModerateStunted -> Quadruple(
                "Moderate Stunting (-3 to -2 SD)",
                "status_moderate_stunting",
                NutritionSeverity.WARNING,
                30
            )
            isSevereUnderweight -> Quadruple(
                "Severe Underweight (WAZ < -3 SD)",
                "status_severe_underweight",
                NutritionSeverity.CRITICAL,
                14
            )
            isModerateUnderweight -> Quadruple(
                "Moderate Underweight (-3 to -2 SD)",
                "status_moderate_underweight",
                NutritionSeverity.WARNING,
                30
            )
            isObese -> Quadruple(
                "Obesity (WHZ/BMIZ > +3 SD)",
                "status_obese",
                NutritionSeverity.WARNING,
                30
            )
            isOverweight -> Quadruple(
                "Overweight (WHZ/BMIZ > +2 SD)",
                "status_overweight",
                NutritionSeverity.WARNING,
                30
            )
            else -> Quadruple(
                "Normal / Well Nourished",
                "status_normal",
                NutritionSeverity.NORMAL,
                30
            )
        }

        // Build Multi-finding Diagnostic Summary
        val summaryParts = mutableListOf<String>()
        if (hasOedema) summaryParts.add("Oedema (${oedemaGrade.ifBlank { "+" }})")
        if (isWhzSam) summaryParts.add("SAM by WHZ (${whoResult.whz})")
        else if (isWhzMam) summaryParts.add("MAM by WHZ (${whoResult.whz})")

        if (muacResult.isApplicable) {
            if (isMuacSam) summaryParts.add("SAM by MUAC (${muacResult.muacCm} cm)")
            else if (isMuacMam) summaryParts.add("MAM by MUAC (${muacResult.muacCm} cm)")
        }

        if (isSevereStunted) summaryParts.add("Severe Stunting (HAZ ${whoResult.haz})")
        else if (isModerateStunted) summaryParts.add("Moderate Stunting (HAZ ${whoResult.haz})")

        if (isSevereUnderweight) summaryParts.add("Severe Underweight (WAZ ${whoResult.waz})")
        else if (isModerateUnderweight) summaryParts.add("Moderate Underweight (WAZ ${whoResult.waz})")

        if (summaryParts.isEmpty()) {
            summaryParts.add("Normal growth parameters (WLZ, HAZ, WAZ within -2 to +2 SD)")
        }

        val diagnosticSummaryStr = summaryParts.joinToString(" • ")

        // Clinical Action Guidance (Non-prescriptive referral pathways per Nepal Protocol)
        val pathway = when {
            hasOedema || isSamCombined -> {
                "URGENT CLINICAL TRIAGE: Conduct Appetite Test and assess for IMNCI Danger Signs (vomiting, lethargy, high fever, hypothermia, convulsions). Refer to Outpatient Therapeutic Care (OTC) or Inpatient Nutrition Rehabilitation Home (NRH/ITP) per Nepal National Guidelines."
            }
            isMamCombined -> {
                "MAM PROTOCOL CARE: Enroll in Targeted Supplementary Feeding Program (SFP) or Outpatient Nutrition Counseling. Provide Infant and Young Child Feeding (IYCF) counseling and schedule follow-up in 14 days."
            }
            isStuntedCombined || isUnderweightCombined -> {
                "GROWTH MONITORING & COUNSELING: Provide intensive IYCF counseling, assess dietary diversity, promote micronutrient powder (Balvita) supplementation, and monitor monthly."
            }
            isObese || isOverweight -> {
                "LIFESTYLE & DIETARY COUNSELING: Counsel caregiver on balanced nutrition, reducing sugar/junk foods, promoting active play, and monitor monthly."
            }
            else -> {
                "ROUTINE GROWTH MONITORING: Continue routine immunization, vitamin A supplementation, deworming, and growth monitoring every month."
            }
        }

        return OverallNutritionResult(
            primaryStatus = primaryStatus,
            statusKey = statusKey,
            severity = severity,
            isSam = isSamCombined,
            isMam = isMamCombined,
            isStunted = isStuntedCombined,
            isUnderweight = isUnderweightCombined,
            isOverweight = isObese || isOverweight,
            oedemaClassification = oedemaLabel,
            diagnosticSummary = diagnosticSummaryStr,
            clinicalPathway = pathway,
            recommendedFollowUpDays = followUpDays
        )
    }

    private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
