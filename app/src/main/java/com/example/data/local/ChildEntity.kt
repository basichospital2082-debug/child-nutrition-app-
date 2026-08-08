package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "children")
data class ChildEntity(
    @PrimaryKey val childId: String,
    val childName: String,
    val sex: String, // "Male" or "Female"
    val dateOfBirthKnown: Boolean = true,
    val ageCalculationMethod: String = "DOB", // "DOB" or "MANUAL"
    val dateOfBirth: String? = "", // YYYY-MM-DD or null
    val dateOfBirthBS: String? = "", // e.g. 2082-11-20 BS or null
    val manualAgeMonths: Int? = null,
    val manualAgeDays: Int? = null,
    val motherName: String = "",
    val fatherName: String = "",
    val caregiverName: String = "",
    val contactNumber: String? = "", // Optional
    val province: String = "",
    val district: String = "",
    val municipality: String = "",
    val ward: String = "",
    val tole: String = "",
    val facilityId: String = "",
    val createdBy: String = "",
    val serverId: String = childId,
    val syncStatus: String = "synced", // "pending", "syncing", "synced", "failed", "conflict"
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val active: Boolean = true
)
