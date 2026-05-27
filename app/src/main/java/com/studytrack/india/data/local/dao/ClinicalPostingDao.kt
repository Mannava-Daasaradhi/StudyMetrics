package com.studytrack.india.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.studytrack.india.data.local.entity.ClinicalPostingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ClinicalPostingDao {

    @Query("SELECT * FROM clinical_postings WHERE subjectId = :subjectId ORDER BY postingStartDate DESC, id DESC")
    fun observeBySubject(subjectId: Long): Flow<List<ClinicalPostingEntity>>

    @Query("SELECT * FROM clinical_postings WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<ClinicalPostingEntity?>

    @Query("SELECT * FROM clinical_postings WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ClinicalPostingEntity?

    @Query("SELECT COUNT(*) FROM clinical_postings WHERE subjectId = :subjectId")
    fun observeCountBySubject(subjectId: Long): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: ClinicalPostingEntity): Long

    @Update
    suspend fun update(entity: ClinicalPostingEntity)

    @Query("DELETE FROM clinical_postings WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("DELETE FROM clinical_postings WHERE subjectId = :subjectId")
    suspend fun deleteBySubject(subjectId: Long): Int

    @Query("SELECT * FROM clinical_postings ORDER BY subjectId ASC, postingStartDate ASC")
    fun observeAll(): Flow<List<ClinicalPostingEntity>>

    @Query("DELETE FROM clinical_postings")
    suspend fun deleteAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<ClinicalPostingEntity>): List<Long>
}
