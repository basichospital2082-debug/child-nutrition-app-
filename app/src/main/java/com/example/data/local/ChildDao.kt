package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ChildDao {
    @Query("SELECT * FROM children WHERE active = 1 ORDER BY createdAt DESC")
    fun getAllChildren(): Flow<List<ChildEntity>>

    @Query("SELECT * FROM children WHERE childId = :childId LIMIT 1")
    suspend fun getChildById(childId: String): ChildEntity?

    @Query("SELECT * FROM children WHERE childId = :childId LIMIT 1")
    fun getChildFlowById(childId: String): Flow<ChildEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChild(child: ChildEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChildren(children: List<ChildEntity>)

    @Update
    suspend fun updateChild(child: ChildEntity)

    @Query("DELETE FROM children WHERE childId = :childId")
    suspend fun deleteChild(childId: String)
}
