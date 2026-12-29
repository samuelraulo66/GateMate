package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "apartments")
data class ApartmentEntity(
    @PrimaryKey val id: String,
    val name: String,
    val tenantPassword: String = "0000",
    val status: String = "No Update",
    val lastUpdated: Long = System.currentTimeMillis(),
    val isSynced: Boolean = true,
    val enabled: Boolean = true,
    val position: Int = 0
) {
    val displayName: String
        get() = name.toApartmentDisplayLabel()
}

fun String.toApartmentDisplayLabel(): String {
    return this
}
