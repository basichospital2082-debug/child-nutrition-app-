package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "facilities")
data class FacilityEntity(
    @PrimaryKey val facilityId: String,
    val facilityName: String,
    val logoUrl: String = "",
    val province: String,
    val district: String,
    val municipality: String,
    val ward: String,
    val address: String,
    val phone: String,
    val email: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
