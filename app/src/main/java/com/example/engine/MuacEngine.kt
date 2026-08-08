package com.example.engine

data class MuacResult(
    val muacMm: Double,
    val muacCm: Double,
    val isApplicable: Boolean, // True for 6-59 months
    val classification: String, // "SAM", "MAM", "Normal", or "Not Applicable (<6m)"
    val statusLabelKey: String,
    val isSam: Boolean,
    val isMam: Boolean,
    val isNormal: Boolean
)

object MuacEngine {

    /**
     * Classifies MUAC according to Nepal National Health Protocol & WHO Standards.
     * MUAC thresholds:
     * - Age < 6 months: Not Applicable (<6m)
     * - MUAC < 115 mm (11.5 cm): Severe Acute Malnutrition (SAM)
     * - 115 mm <= MUAC < 125 mm (11.5-12.4 cm): Moderate Acute Malnutrition (MAM)
     * - MUAC >= 125 mm (12.5 cm): Normal
     */
    fun classifyMuac(
        rawMuacValue: Double,
        inputUnit: String = "mm", // "cm" or "mm"
        completedMonths: Int
    ): MuacResult {
        val muacMm = if (inputUnit.equals("cm", ignoreCase = true) || rawMuacValue < 35.0) {
            rawMuacValue * 10.0
        } else {
            rawMuacValue
        }

        val muacCm = muacMm / 10.0

        if (completedMonths < 6) {
            return MuacResult(
                muacMm = muacMm,
                muacCm = muacCm,
                isApplicable = false,
                classification = "Not Applicable (<6m)",
                statusLabelKey = "muac_not_applicable",
                isSam = false,
                isMam = false,
                isNormal = true
            )
        }

        return when {
            muacMm < 115.0 -> MuacResult(
                muacMm = muacMm,
                muacCm = muacCm,
                isApplicable = true,
                classification = "Severe Acute Malnutrition (SAM)",
                statusLabelKey = "muac_sam",
                isSam = true,
                isMam = false,
                isNormal = false
            )
            muacMm < 125.0 -> MuacResult(
                muacMm = muacMm,
                muacCm = muacCm,
                isApplicable = true,
                classification = "Moderate Acute Malnutrition (MAM)",
                statusLabelKey = "muac_mam",
                isSam = false,
                isMam = true,
                isNormal = false
            )
            else -> MuacResult(
                muacMm = muacMm,
                muacCm = muacCm,
                isApplicable = true,
                classification = "Normal MUAC (≥12.5 cm)",
                statusLabelKey = "muac_normal",
                isSam = false,
                isMam = false,
                isNormal = true
            )
        }
    }
}
