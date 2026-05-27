package com.studytrack.india.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.studytrack.india.data.local.entity.SubjectEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectDao {

    @Query("SELECT * FROM subjects WHERE academicPeriodId = :periodId ORDER BY name ASC")
    fun observeByPeriod(periodId: Long): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM subjects WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<SubjectEntity?>

    @Query("SELECT * FROM subjects WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): SubjectEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: SubjectEntity): Long

    @Update
    suspend fun update(entity: SubjectEntity)

    @Query("DELETE FROM subjects WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("DELETE FROM subjects WHERE academicPeriodId = :periodId")
    suspend fun deleteByPeriod(periodId: Long): Int

    @Query("SELECT COUNT(*) FROM subjects WHERE academicPeriodId = :periodId")
    fun observeCountByPeriod(periodId: Long): Flow<Int>

    @Query("SELECT * FROM subjects ORDER BY academicPeriodId ASC, name ASC")
    fun observeAll(): Flow<List<SubjectEntity>>

    @Query("DELETE FROM subjects")
    suspend fun deleteAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<SubjectEntity>): List<Long>
}
