package com.studytrack.india.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.data.local.entity.AcademicPeriodEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AcademicPeriodDao {

    @Query("SELECT * FROM academic_periods ORDER BY startDate DESC, id DESC")
    fun observeAll(): Flow<List<AcademicPeriodEntity>>

    @Query("SELECT * FROM academic_periods WHERE profileType = :profileType ORDER BY startDate DESC, id DESC")
    fun observeByProfile(profileType: StudentProfile): Flow<List<AcademicPeriodEntity>>

    @Query("SELECT * FROM academic_periods WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<AcademicPeriodEntity?>

    @Query("SELECT * FROM academic_periods WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): AcademicPeriodEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: AcademicPeriodEntity): Long

    @Update
    suspend fun update(entity: AcademicPeriodEntity)

    @Query("DELETE FROM academic_periods WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("SELECT COUNT(*) FROM academic_periods")
    suspend fun count(): Int

    @Query("DELETE FROM academic_periods")
    suspend fun deleteAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<AcademicPeriodEntity>): List<Long>
}
