package com.example.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ApartmentDao {
    @Query("SELECT * FROM apartments ORDER BY position ASC, lastUpdated ASC")
    fun getAllApartmentsFlow(): Flow<List<ApartmentEntity>>

    @Query("SELECT * FROM apartments ORDER BY position ASC, lastUpdated ASC")
    suspend fun getAllApartments(): List<ApartmentEntity>

    @Query("SELECT * FROM apartments WHERE name = :name LIMIT 1")
    suspend fun getApartmentByName(name: String): ApartmentEntity?

    @Query("SELECT * FROM apartments WHERE id = :id LIMIT 1")
    suspend fun getApartmentById(id: String): ApartmentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApartments(apartments: List<ApartmentEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApartment(apartment: ApartmentEntity)

    @Query("UPDATE apartments SET status = :status, lastUpdated = :lastUpdated, isSynced = :isSynced WHERE id = :id")
    suspend fun updateApartmentStatus(id: String, status: String, lastUpdated: Long, isSynced: Boolean)

    @Query("UPDATE apartments SET status = :status, lastUpdated = :lastUpdated, isSynced = :isSynced WHERE name = :name")
    suspend fun updateApartmentStatusByName(name: String, status: String, lastUpdated: Long, isSynced: Boolean)

    @Query("UPDATE apartments SET name = :name, lastUpdated = :lastUpdated, isSynced = :isSynced WHERE id = :id")
    suspend fun updateApartmentName(id: String, name: String, lastUpdated: Long, isSynced: Boolean)

    @Query("UPDATE apartments SET tenantPassword = :password, lastUpdated = :lastUpdated, isSynced = :isSynced WHERE id = :id")
    suspend fun updateApartmentPassword(id: String, password: String, lastUpdated: Long, isSynced: Boolean)

    @Query("DELETE FROM apartments WHERE id = :id")
    suspend fun deleteApartmentById(id: String)

    @Query("SELECT * FROM apartments WHERE isSynced = 0")
    suspend fun getUnsyncedApartments(): List<ApartmentEntity>
}
