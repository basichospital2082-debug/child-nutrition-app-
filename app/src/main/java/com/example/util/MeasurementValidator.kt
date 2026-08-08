package com.example.util

data class MeasurementValidationResult(
    val isValidFormat: Boolean = true,
    val hasWarning: Boolean = false,
    val warningMessageKey: String? = null,
    val convertedMuacMm: Double = 0.0
)

object MeasurementValidator {

    fun validateMeasurements(
        weightKgStr: String,
        lengthHeightCmStr: String,
        muacStr: String,
        muacUnit: String // "cm" or "mm"
    ): MeasurementValidationResult {
        var hasWarning = false
        var warningKey: String? = null

        val weightKg = weightKgStr.toDoubleOrNull()
        val lengthHeightCm = lengthHeightCmStr.toDoubleOrNull()
        val rawMuac = muacStr.toDoubleOrNull() ?: 0.0

        val muacMm = if (muacUnit.lowercase() == "cm") rawMuac * 10.0 else rawMuac

        if (weightKg != null) {
            if (weightKg < 1.0 || weightKg > 30.0) {
                hasWarning = true
                warningKey = "warn_measurement"
            }
        }

        if (lengthHeightCm != null) {
            if (lengthHeightCm < 35.0 || lengthHeightCm > 130.0) {
                hasWarning = true
                warningKey = "warn_measurement"
            }
        }

        if (muacMm > 0.0) {
            if (muacMm < 60.0 || muacMm > 250.0) {
                hasWarning = true
                warningKey = "warn_measurement"
            }
        }

        return MeasurementValidationResult(
            isValidFormat = true,
            hasWarning = hasWarning,
            warningMessageKey = warningKey,
            convertedMuacMm = muacMm
        )
    }
}
