package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val logId: Long = 0,
    val userId: String,
    val userName: String,
    val action: String, // e.g., "CHILD_CREATED", "ASSESSMENT_CREATED", "BACKUP_EXPORTED", "DATA_SYNCHRONIZED"
    val recordId: String,
    val timestamp: Long = System.currentTimeMillis(),
    val dateTimeStr: String,
    val deviceAction: String,
    val syncStatus: String = "synced"
)
