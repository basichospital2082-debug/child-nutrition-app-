package com.example.util

import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

data class AgeResult(
    val ageYears: Int = 0,
    val completedMonths: Int = 0,
    val remainingDays: Int = 0,
    val totalDays: Long = 0,
    val ageGroup: String = "0–5 months",
    val isValid: Boolean = true,
    val errorMessageKey: String? = null,
    val isDobKnown: Boolean = true,
    val ageSource: String = "DOB" // "DOB" or "MANUAL"
)

object AgeCalculator {

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    fun calculateAge(
        dobString: String?,
        assessmentDateString: String = LocalDate.now().format(dateFormatter)
    ): AgeResult {
        if (dobString.isNull_or_blank_or_unknown()) {
            return AgeResult(
                isValid = false,
                errorMessageKey = "err_dob_missing",
                isDobKnown = false,
                ageSource = "DOB"
            )
        }
        return try {
            val dob = LocalDate.parse(dobString, dateFormatter)
            val assessmentDate = LocalDate.parse(assessmentDateString, dateFormatter)
            val today = LocalDate.now()

            // 1. Future DOB validation
            if (dob.isAfter(today)) {
                return AgeResult(
                    isValid = false,
                    errorMessageKey = "err_future_dob",
                    isDobKnown = true,
                    ageSource = "DOB"
                )
            }

            // 2. Assessment date earlier than DOB validation
            if (assessmentDate.isBefore(dob)) {
                return AgeResult(
                    isValid = false,
                    errorMessageKey = "err_assessment_before_dob",
                    isDobKnown = true,
                    ageSource = "DOB"
                )
            }

            val totalDays = ChronoUnit.DAYS.between(dob, assessmentDate)
            val period = Period.between(dob, assessmentDate)

            val ageYears = period.years
            val completedMonths = (period.years * 12) + period.months
            val remainingDays = period.days

            // 3. Age 0-59 completed months validation
            if (completedMonths >= 60 || completedMonths < 0) {
                return AgeResult(
                    ageYears = ageYears,
                    completedMonths = completedMonths,
                    remainingDays = remainingDays,
                    totalDays = totalDays,
                    ageGroup = getAgeGroup(completedMonths),
                    isValid = false,
                    errorMessageKey = "err_over_59_months",
                    isDobKnown = true,
                    ageSource = "DOB"
                )
            }

            AgeResult(
                ageYears = ageYears,
                completedMonths = completedMonths,
                remainingDays = remainingDays,
                totalDays = totalDays,
                ageGroup = getAgeGroup(completedMonths),
                isValid = true,
                errorMessageKey = null,
                isDobKnown = true,
                ageSource = "DOB"
            )
        } catch (e: Exception) {
            AgeResult(
                isValid = false,
                errorMessageKey = "err_future_dob",
                isDobKnown = true,
                ageSource = "DOB"
            )
        }
    }

    fun calculateManualAge(monthsStr: String, daysStr: String = "0"): AgeResult {
        val months = monthsStr.toIntOrNull()
        if (months == null) {
            return AgeResult(
                isValid = false,
                errorMessageKey = "err_invalid_manual_age",
                isDobKnown = false,
                ageSource = "MANUAL"
            )
        }
        val days = daysStr.toIntOrNull() ?: 0
        if (months < 0 || days < 0) {
            return AgeResult(
                isValid = false,
                errorMessageKey = "err_negative_age",
                isDobKnown = false,
                ageSource = "MANUAL"
            )
        }
        if (months >= 60) {
            return AgeResult(
                completedMonths = months,
                remainingDays = days,
                ageYears = months / 12,
                totalDays = (months * 30.4375 + days).toLong(),
                ageGroup = getAgeGroup(months),
                isValid = false,
                errorMessageKey = "err_over_59_months",
                isDobKnown = false,
                ageSource = "MANUAL"
            )
        }
        val years = months / 12
        val totalDaysEst = (months * 30.4375 + days).toLong()
        return AgeResult(
            ageYears = years,
            completedMonths = months,
            remainingDays = days,
            totalDays = totalDaysEst,
            ageGroup = getAgeGroup(months),
            isValid = true,
            errorMessageKey = null,
            isDobKnown = false,
            ageSource = "MANUAL"
        )
    }

    private fun String?.isNull_or_blank_or_unknown(): Boolean {
        return this.isNullOrBlank() || this.equals("Unknown", ignoreCase = true)
    }

    fun getAgeGroup(completedMonths: Int): String {
        return when (completedMonths) {
            in 0..5 -> "0–5 months"
            in 6..11 -> "6–11 months"
            in 12..23 -> "12–23 months"
            in 24..35 -> "24–35 months"
            in 36..47 -> "36–47 months"
            in 48..59 -> "48–59 months"
            else -> ">59 months"
        }
    }
}
