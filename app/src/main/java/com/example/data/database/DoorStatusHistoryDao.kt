package com.example.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DoorStatusHistoryDao {
    @Query("SELECT * FROM door_status_history ORDER BY timestamp DESC LIMIT 50")
    fun getLatestHistoryFlow(): Flow<List<DoorStatusHistoryEntity>>

    @Query("SELECT * FROM door_status_history ORDER BY timestamp DESC LIMIT 50")
    suspend fun getLatestHistory(): List<DoorStatusHistoryEntity>

    @Query("SELECT * FROM door_status_history ORDER BY timestamp DESC LIMIT 1")
    fun getCurrentStatusFlow(): Flow<DoorStatusHistoryEntity?>

    @Query("SELECT * FROM door_status_history ORDER BY timestamp DESC LIMIT 1")
    suspend fun getCurrentStatus(): DoorStatusHistoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: DoorStatusHistoryEntity)

    @Query("DELETE FROM door_status_history")
    suspend fun clearAll()
}
