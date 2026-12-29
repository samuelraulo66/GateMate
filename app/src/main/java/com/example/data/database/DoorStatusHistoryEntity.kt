package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "door_status_history")
data class DoorStatusHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val status: String, // "OPEN" or "LOCKED"
    val updatedBy: String,
    val userRole: String,
    val timestamp: Long = System.currentTimeMillis()
)
