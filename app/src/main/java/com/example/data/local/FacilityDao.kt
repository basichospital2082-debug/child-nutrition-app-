package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FacilityDao {
    @Query("SELECT * FROM facilities LIMIT 1")
    fun getFacility(): Flow<FacilityEntity?>

    @Query("SELECT * FROM facilities LIMIT 1")
    suspend fun getFacilitySync(): FacilityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFacility(facility: FacilityEntity)

    @Update
    suspend fun updateFacility(facility: FacilityEntity)
}
