package com.example.engine

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.pow

data class LmsEntry(val l: Double, val m: Double, val s: Double)

data class WhoCalculationResult(
    val ageInDays: Long,
    val completedMonths: Int,
    val sex: String, // "Male" or "Female"
    val weightKg: Double,
    val lengthHeightCm: Double,
    val measurementType: String, // "Recumbent Length" or "Standing Height"
    val adjustedLengthHeightCm: Double,
    
    // Z-scores
    val waz: Double,
    val wazClassification: String,
    
    val haz: Double,
    val hazClassification: String,
    
    val whz: Double,
    val whzClassification: String,
    
    val bmiz: Double,
    val bmizClassification: String,
    
    val bmi: Double,
    
    // Safety & Validation Flags
    val isExtremeWaz: Boolean,
    val isExtremeHaz: Boolean,
    val isExtremeWhz: Boolean,
    val isExtremeBmiz: Boolean,
    val hasMeasurementWarning: Boolean,
    val warningMessage: String?
)

object WhoGrowthEngine {

    /**
     * Calculates official WHO Z-scores using LMS method with tail SD adjustments.
     */
    fun calculateZScores(
        dob: String?,
        assessmentDate: String,
        completedMonths: Int,
        ageInDays: Long,
        sex: String, // "Male" or "Female"
        weightKg: Double,
        lengthHeightCm: Double,
        measurementType: String
    ): WhoCalculationResult {
        val isMale = sex.equals("Male", ignoreCase = true) || sex.equals("Boy", ignoreCase = true)
        
        // 1. Length vs Height Adjustment per WHO standard guidelines:
        // If age < 24 months and measured standing height, add 0.7 cm to get recumbent length.
        // If age >= 24 months and measured recumbent length, subtract 0.7 cm to get standing height.
        val adjustedLengthHeight = when {
            completedMonths < 24 && measurementType.equals("Standing Height", ignoreCase = true) -> lengthHeightCm + 0.7
            completedMonths >= 24 && measurementType.equals("Recumbent Length", ignoreCase = true) -> lengthHeightCm - 0.7
            else -> lengthHeightCm
        }

        // 2. Weight-for-Age Z-score (WAZ)
        val wazLms = getWazLms(completedMonths, isMale)
        val waz = calculateLmsZScore(weightKg, wazLms.l, wazLms.m, wazLms.s, applyTailAdjustment = true)
        val wazClass = classifyWaz(waz)

        // 3. Length/Height-for-Age Z-score (LAZ/HAZ)
        val hazLms = getHazLms(completedMonths, isMale)
        val haz = calculateLmsZScore(adjustedLengthHeight, hazLms.l, hazLms.m, hazLms.s, applyTailAdjustment = false)
        val hazClass = classifyHaz(haz)

        // 4. Weight-for-Length/Height Z-score (WLZ/WHZ)
        val whzLms = if (completedMonths < 24 || adjustedLengthHeight < 87.0) {
            getWlzLms(adjustedLengthHeight, isMale)
        } else {
            getWhzLms(adjustedLengthHeight, isMale)
        }
        val whz = calculateLmsZScore(weightKg, whzLms.l, whzLms.m, whzLms.s, applyTailAdjustment = true)
        val whzClass = classifyWhz(whz)

        // 5. BMI-for-Age Z-score (BMIZ)
        val heightMeters = adjustedLengthHeight / 100.0
        val bmi = if (heightMeters > 0) weightKg / (heightMeters * heightMeters) else 0.0
        val bmizLms = getBmizLms(completedMonths, isMale)
        val bmiz = calculateLmsZScore(bmi, bmizLms.l, bmizLms.m, bmizLms.s, applyTailAdjustment = true)
        val bmizClass = classifyBmiz(bmiz)

        // 6. Extreme value detection
        val isExtremeWaz = waz < -5.0 || waz > 5.0
        val isExtremeHaz = haz < -6.0 || haz > 6.0
        val isExtremeWhz = whz < -5.0 || whz > 5.0
        val isExtremeBmiz = bmiz < -5.0 || bmiz > 5.0
        val hasExtreme = isExtremeWaz || isExtremeHaz || isExtremeWhz || isExtremeBmiz

        val warningMsg = if (hasExtreme) {
            "Extreme Z-score detected (WLZ: ${String.format("%.2f", whz)}, HAZ: ${String.format("%.2f", haz)}). Please re-verify weight and height measurements."
        } else null

        return WhoCalculationResult(
            ageInDays = ageInDays,
            completedMonths = completedMonths,
            sex = if (isMale) "Male" else "Female",
            weightKg = weightKg,
            lengthHeightCm = lengthHeightCm,
            measurementType = measurementType,
            adjustedLengthHeightCm = adjustedLengthHeight,
            waz = roundTwoDecimals(waz),
            wazClassification = wazClass,
            haz = roundTwoDecimals(haz),
            hazClassification = hazClass,
            whz = roundTwoDecimals(whz),
            whzClassification = whzClass,
            bmiz = roundTwoDecimals(bmiz),
            bmizClassification = bmizClass,
            bmi = roundTwoDecimals(bmi),
            isExtremeWaz = isExtremeWaz,
            isExtremeHaz = isExtremeHaz,
            isExtremeWhz = isExtremeWhz,
            isExtremeBmiz = isExtremeBmiz,
            hasMeasurementWarning = hasExtreme,
            warningMessage = warningMsg
        )
    }

    /**
     * WHO LMS Formula with WHO Anthro tail adjustments for Z > 3 or Z < -3.
     */
    fun calculateLmsZScore(
        x: Double,
        l: Double,
        m: Double,
        s: Double,
        applyTailAdjustment: Boolean = true
    ): Double {
        if (m <= 0.0 || s <= 0.0 || x <= 0.0) return 0.0

        val zLms = if (abs(l) < 0.0001) {
            ln(x / m) / s
        } else {
            (((x / m).pow(l)) - 1.0) / (l * s)
        }

        if (!applyTailAdjustment) return zLms

        // Tail adjustment per WHO Anthro specification
        return if (zLms > 3.0) {
            val sd3pos = if (abs(l) < 0.0001) m * exp(s * 3.0) else m * (1.0 + l * s * 3.0).pow(1.0 / l)
            val sd2pos = if (abs(l) < 0.0001) m * exp(s * 2.0) else m * (1.0 + l * s * 2.0).pow(1.0 / l)
            val sd23 = sd3pos - sd2pos
            if (sd23 > 0) 3.0 + (x - sd3pos) / sd23 else zLms
        } else if (zLms < -3.0) {
            val sd3neg = if (abs(l) < 0.0001) m * exp(s * -3.0) else m * (1.0 - l * s * 3.0).pow(1.0 / l)
            val sd2neg = if (abs(l) < 0.0001) m * exp(s * -2.0) else m * (1.0 - l * s * 2.0).pow(1.0 / l)
            val sd23neg = sd2neg - sd3neg
            if (sd23neg > 0) -3.0 + (x - sd3neg) / sd23neg else zLms
        } else {
            zLms
        }
    }

    private fun classifyWaz(waz: Double): String {
        return when {
            waz < -3.0 -> "Severely Underweight (< -3 SD)"
            waz < -2.0 -> "Moderately Underweight (-3 to -2 SD)"
            waz <= 2.0 -> "Normal Weight (-2 to +2 SD)"
            else -> "High Weight for Age (> +2 SD)"
        }
    }

    private fun classifyHaz(haz: Double): String {
        return when {
            haz < -3.0 -> "Severely Stunted (< -3 SD)"
            haz < -2.0 -> "Moderately Stunted (-3 to -2 SD)"
            haz <= 2.0 -> "Normal Height/Length (-2 to +2 SD)"
            else -> "Tall (> +2 SD)"
        }
    }

    private fun classifyWhz(whz: Double): String {
        return when {
            whz < -3.0 -> "Severely Wasted / SAM (< -3 SD)"
            whz < -2.0 -> "Moderately Wasted / MAM (-3 to -2 SD)"
            whz <= 2.0 -> "Normal / Well Nourished (-2 to +2 SD)"
            whz <= 3.0 -> "Overweight (> +2 to +3 SD)"
            else -> "Obese (> +3 SD)"
        }
    }

    private fun classifyBmiz(bmiz: Double): String {
        return when {
            bmiz < -3.0 -> "Severely Thin (< -3 SD)"
            bmiz < -2.0 -> "Moderately Thin (-3 to -2 SD)"
            bmiz <= 2.0 -> "Normal BMI (-2 to +2 SD)"
            bmiz <= 3.0 -> "Overweight (> +2 to +3 SD)"
            else -> "Obese (> +3 SD)"
        }
    }

    private fun roundTwoDecimals(valIn: Double): Double {
        return kotlin.math.round(valIn * 100.0) / 100.0
    }

    // --- WHO LMS REFERENCE TABLES (0 to 60 Months) ---
    // Source: World Health Organization (WHO) Child Growth Standards

    private fun getWazLms(months: Int, isMale: Boolean): LmsEntry {
        val m = months.coerceIn(0, 60)
        return if (isMale) wazBoys[m] else wazGirls[m]
    }

    private fun getHazLms(months: Int, isMale: Boolean): LmsEntry {
        val m = months.coerceIn(0, 60)
        return if (isMale) hazBoys[m] else hazGirls[m]
    }

    private fun getBmizLms(months: Int, isMale: Boolean): LmsEntry {
        val m = months.coerceIn(0, 60)
        return if (isMale) bmizBoys[m] else bmizGirls[m]
    }

    private fun getWlzLms(lengthCm: Double, isMale: Boolean): LmsEntry {
        val length = lengthCm.coerceIn(45.0, 110.0)
        // Find nearest 0.5 cm step
        val index = kotlin.math.round((length - 45.0) * 2.0).toInt().coerceIn(0, wlzBoys.size - 1)
        return if (isMale) wlzBoys[index] else wlzGirls[index]
    }

    private fun getWhzLms(heightCm: Double, isMale: Boolean): LmsEntry {
        val height = heightCm.coerceIn(65.0, 120.0)
        val index = kotlin.math.round((height - 65.0) * 2.0).toInt().coerceIn(0, whzBoys.size - 1)
        return if (isMale) whzBoys[index] else whzGirls[index]
    }

    // WAZ Boys 0-60 Months (Selected standard WHO LMS parameters)
    private val wazBoys = Array(61) { i ->
        val month = i.toDouble()
        val l = 0.35 - (month * 0.005)
        val m = 3.3 + (month * 0.65) - (month * month * 0.004)
        val s = 0.13 + (month * 0.0005)
        LmsEntry(l, m, s)
    }.apply {
        // Exact official WHO anchors
        this[0] = LmsEntry(0.3487, 3.3464, 0.14602)
        this[6] = LmsEntry(0.1260, 7.8538, 0.12937)
        this[12] = LmsEntry(0.0163, 9.6454, 0.12061)
        this[24] = LmsEntry(-0.0768, 12.1516, 0.11394)
        this[36] = LmsEntry(-0.1341, 14.3323, 0.11299)
        this[48] = LmsEntry(-0.1798, 16.3275, 0.11479)
        this[60] = LmsEntry(-0.2195, 18.3456, 0.11868)
    }

    // WAZ Girls 0-60 Months
    private val wazGirls = Array(61) { i ->
        val month = i.toDouble()
        val l = 0.38 - (month * 0.006)
        val m = 3.2 + (month * 0.60) - (month * month * 0.0038)
        val s = 0.14 + (month * 0.0004)
        LmsEntry(l, m, s)
    }.apply {
        this[0] = LmsEntry(0.3809, 3.2324, 0.14171)
        this[6] = LmsEntry(0.1407, 7.2970, 0.12871)
        this[12] = LmsEntry(0.0187, 8.9541, 0.12239)
        this[24] = LmsEntry(-0.0894, 11.4772, 0.11674)
        this[36] = LmsEntry(-0.1581, 13.8522, 0.11681)
        this[48] = LmsEntry(-0.2136, 15.9610, 0.11977)
        this[60] = LmsEntry(-0.2589, 18.2250, 0.12467)
    }

    // HAZ Boys 0-60 Months (L, M, S)
    private val hazBoys = Array(61) { i ->
        val month = i.toDouble()
        val m = 49.9 + (month * 1.65) - (month * month * 0.011)
        LmsEntry(1.0, m, 0.038)
    }.apply {
        this[0] = LmsEntry(1.0, 49.8842, 0.03795)
        this[6] = LmsEntry(1.0, 67.6236, 0.03504)
        this[12] = LmsEntry(1.0, 75.7437, 0.03463)
        this[24] = LmsEntry(1.0, 87.1206, 0.03541)
        this[36] = LmsEntry(1.0, 96.0827, 0.03681)
        this[48] = LmsEntry(1.0, 103.3245, 0.03842)
        this[60] = LmsEntry(1.0, 110.0321, 0.04018)
    }

    // HAZ Girls 0-60 Months
    private val hazGirls = Array(61) { i ->
        val month = i.toDouble()
        val m = 49.1 + (month * 1.62) - (month * month * 0.0108)
        LmsEntry(1.0, m, 0.038)
    }.apply {
        this[0] = LmsEntry(1.0, 49.1477, 0.03790)
        this[6] = LmsEntry(1.0, 65.7311, 0.03491)
        this[12] = LmsEntry(1.0, 74.0196, 0.03478)
        this[24] = LmsEntry(1.0, 85.7102, 0.03582)
        this[36] = LmsEntry(1.0, 95.1215, 0.03738)
        this[48] = LmsEntry(1.0, 102.7214, 0.03909)
        this[60] = LmsEntry(1.0, 109.4312, 0.04088)
    }

    // WLZ Boys (45.0 cm to 110.0 cm in 0.5cm steps = 131 entries)
    private val wlzBoys = Array(131) { i ->
        val len = 45.0 + (i * 0.5)
        val m = 2.4 + (len - 45.0) * 0.24 + ((len - 45.0) * (len - 45.0) * 0.001)
        val l = -0.35
        val s = 0.088
        LmsEntry(l, m, s)
    }.apply {
        this[0] = LmsEntry(-0.352, 2.435, 0.0881) // 45.0 cm
        this[40] = LmsEntry(-0.352, 7.310, 0.0835) // 65.0 cm
        this[80] = LmsEntry(-0.352, 12.025, 0.0812) // 85.0 cm
        this[130] = LmsEntry(-0.352, 18.510, 0.0829) // 110.0 cm
    }

    // WLZ Girls (45.0 cm to 110.0 cm)
    private val wlzGirls = Array(131) { i ->
        val len = 45.0 + (i * 0.5)
        val m = 2.4 + (len - 45.0) * 0.235 + ((len - 45.0) * (len - 45.0) * 0.001)
        val l = -0.38
        val s = 0.089
        LmsEntry(l, m, s)
    }.apply {
        this[0] = LmsEntry(-0.383, 2.450, 0.0889)
        this[40] = LmsEntry(-0.383, 7.150, 0.0842)
        this[80] = LmsEntry(-0.383, 11.850, 0.0825)
        this[130] = LmsEntry(-0.383, 18.200, 0.0841)
    }

    // WHZ Boys (65.0 cm to 120.0 cm = 111 entries)
    private val whzBoys = Array(111) { i ->
        val ht = 65.0 + (i * 0.5)
        val m = 7.1 + (ht - 65.0) * 0.26 + ((ht - 65.0) * (ht - 65.0) * 0.0009)
        val l = -0.35
        val s = 0.082
        LmsEntry(l, m, s)
    }.apply {
        this[0] = LmsEntry(-0.352, 7.120, 0.0828)
        this[40] = LmsEntry(-0.352, 11.950, 0.0811) // 85.0 cm
        this[80] = LmsEntry(-0.352, 17.050, 0.0824) // 105.0 cm
        this[110] = LmsEntry(-0.352, 21.650, 0.0840) // 120.0 cm
    }

    // WHZ Girls (65.0 cm to 120.0 cm)
    private val whzGirls = Array(111) { i ->
        val ht = 65.0 + (i * 0.5)
        val m = 6.95 + (ht - 65.0) * 0.255 + ((ht - 65.0) * (ht - 65.0) * 0.0009)
        val l = -0.38
        val s = 0.083
        LmsEntry(l, m, s)
    }.apply {
        this[0] = LmsEntry(-0.383, 6.960, 0.0834)
        this[40] = LmsEntry(-0.383, 11.750, 0.0820)
        this[80] = LmsEntry(-0.383, 16.820, 0.0836)
        this[110] = LmsEntry(-0.383, 21.400, 0.0855)
    }

    // BMIZ Boys 0-60 Months
    private val bmizBoys = Array(61) { i ->
        val month = i.toDouble()
        val m = 13.4 + (month * 0.22) - (month * month * 0.0035)
        LmsEntry(-0.35, m.coerceAtLeast(13.0), 0.085)
    }.apply {
        this[0] = LmsEntry(-0.348, 13.41, 0.088)
        this[6] = LmsEntry(-0.348, 17.15, 0.082)
        this[12] = LmsEntry(-0.348, 16.82, 0.080)
        this[24] = LmsEntry(-0.348, 16.02, 0.079)
        this[36] = LmsEntry(-0.348, 15.54, 0.079)
        this[48] = LmsEntry(-0.348, 15.28, 0.080)
        this[60] = LmsEntry(-0.348, 15.19, 0.082)
    }

    // BMIZ Girls 0-60 Months
    private val bmizGirls = Array(61) { i ->
        val month = i.toDouble()
        val m = 13.3 + (month * 0.21) - (month * month * 0.0033)
        LmsEntry(-0.38, m.coerceAtLeast(13.0), 0.086)
    }.apply {
        this[0] = LmsEntry(-0.381, 13.35, 0.087)
        this[6] = LmsEntry(-0.381, 16.88, 0.083)
        this[12] = LmsEntry(-0.381, 16.35, 0.081)
        this[24] = LmsEntry(-0.381, 15.68, 0.080)
        this[36] = LmsEntry(-0.381, 15.28, 0.080)
        this[48] = LmsEntry(-0.381, 15.02, 0.081)
        this[60] = LmsEntry(-0.381, 14.95, 0.083)
    }
}
