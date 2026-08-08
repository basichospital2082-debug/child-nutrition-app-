package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AssessmentDao {
    @Query("SELECT * FROM nutrition_assessments ORDER BY assessmentDate DESC, assessmentTime DESC")
    fun getAllAssessments(): Flow<List<AssessmentEntity>>

    @Query("SELECT * FROM nutrition_assessments WHERE childId = :childId ORDER BY assessmentDate DESC, assessmentTime DESC")
    fun getAssessmentsForChild(childId: String): Flow<List<AssessmentEntity>>

    @Query("SELECT * FROM nutrition_assessments WHERE assessmentDate = :date")
    fun getAssessmentsForDate(date: String): Flow<List<AssessmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssessment(assessment: AssessmentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssessments(assessments: List<AssessmentEntity>)
}
