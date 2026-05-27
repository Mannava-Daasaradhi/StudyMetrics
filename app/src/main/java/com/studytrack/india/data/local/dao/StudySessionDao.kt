package com.studytrack.india.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.studytrack.india.data.local.entity.StudySessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StudySessionDao {

    @Query("SELECT * FROM study_sessions WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): StudySessionEntity?

    @Query("SELECT * FROM study_sessions WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<StudySessionEntity?>

    @Query("SELECT * FROM study_sessions WHERE endTimeMs IS NULL LIMIT 1")
    suspend fun getActive(): StudySessionEntity?

    @Query("SELECT * FROM study_sessions WHERE endTimeMs IS NULL LIMIT 1")
    fun observeActive(): Flow<StudySessionEntity?>

    @Query(
        """
        SELECT * FROM study_sessions
        WHERE startTimeMs >= :fromMs AND startTimeMs <= :toMs
        ORDER BY startTimeMs DESC, id DESC
        """
    )
    fun observeInRange(fromMs: Long, toMs: Long): Flow<List<StudySessionEntity>>

    @Query(
        """
        SELECT * FROM study_sessions
        WHERE (:subjectId IS NULL OR subjectId = :subjectId)
          AND endTimeMs IS NOT NULL
        ORDER BY startTimeMs DESC, id DESC
        """
    )
    fun observeBySubject(subjectId: Long?): Flow<List<StudySessionEntity>>

    @Query(
        """
        SELECT COALESCE(
            SUM(
                MAX(0, (endTimeMs - startTimeMs - pauseAccumulatedMs))
            ), 0
        ) FROM study_sessions
        WHERE endTimeMs IS NOT NULL
          AND endTimeMs >= :fromMs AND endTimeMs < :toMs
        """
    )
    fun observeActiveMillisInRange(fromMs: Long, toMs: Long): Flow<Long>

    @Query(
        """
        SELECT COALESCE(
            SUM(
                MAX(0, (endTimeMs - startTimeMs - pauseAccumulatedMs))
            ), 0
        ) FROM study_sessions
        WHERE subjectId = :subjectId AND endTimeMs IS NOT NULL
        """
    )
    fun observeActiveMillisForSubject(subjectId: Long): Flow<Long>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: StudySessionEntity): Long

    @Update
    suspend fun update(entity: StudySessionEntity)

    @Query("DELETE FROM study_sessions WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("DELETE FROM study_sessions")
    suspend fun deleteAll()

    @Query("SELECT * FROM study_sessions ORDER BY startTimeMs ASC, id ASC")
    fun observeAll(): Flow<List<StudySessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<StudySessionEntity>): List<Long>
}
