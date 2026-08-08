package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "nutrition_assessments")
data class AssessmentEntity(
    @PrimaryKey val assessmentId: String,
    val childId: String,
    val facilityId: String,
    val assessmentDate: String, // YYYY-MM-DD
    val assessmentTime: String, // HH:mm
    val assessedBy: String,
    val weightKg: Double,
    val lengthHeightCm: Double,
    val measurementType: String, // "Recumbent Length" or "Standing Height"
    val muacMm: Double,
    val oedemaPresent: Boolean,
    val oedemaGrade: String = "", // "", "+", "++", "+++"
    val rightFoot: Boolean = false,
    val leftFoot: Boolean = false,
    val bothFeet: Boolean = false,
    val ageInDays: Long = 0,
    val completedMonths: Int = 0,
    val ageYears: Int = 0,
    val remainingDays: Int = 0,
    val dateOfBirthKnown: Boolean = true,
    val ageCalculationMethod: String = "DOB", // "DOB" or "MANUAL"
    val manualAgeMonths: Int? = null,
    val manualAgeDays: Int? = null,

    // Reserved fields for Part 2 calculation engine
    val waz: Double? = null,
    val wazClassification: String? = null,
    val haz: Double? = null,
    val hazClassification: String? = null,
    val whz: Double? = null,
    val whzClassification: String? = null,
    val bmiz: Double? = null,
    val bmizClassification: String? = null,
    val muacClassification: String? = null,
    val oedemaClassification: String? = null,
    val overallNutritionStatus: String = "Pending Part 2 calculation engine",
    val calculationVersion: String = "PART_1",
    val serverId: String = assessmentId,
    val syncStatus: String = "synced", // "pending", "syncing", "synced", "failed", "conflict"

    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
