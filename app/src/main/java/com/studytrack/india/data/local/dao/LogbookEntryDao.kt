package com.studytrack.india.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.studytrack.india.data.local.entity.LogbookEntryEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface LogbookEntryDao {

    @Query("SELECT * FROM logbook_entries WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): LogbookEntryEntity?

    @Query("SELECT * FROM logbook_entries WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<LogbookEntryEntity?>

    @Query("SELECT * FROM logbook_entries WHERE subjectId = :subjectId ORDER BY date DESC, id DESC")
    fun observeBySubject(subjectId: Long): Flow<List<LogbookEntryEntity>>

    @Query("SELECT * FROM logbook_entries ORDER BY date DESC, id DESC")
    fun observeAll(): Flow<List<LogbookEntryEntity>>

    @Query("SELECT * FROM logbook_entries WHERE date >= :start AND date <= :end ORDER BY date ASC")
    fun observeInRange(start: LocalDate, end: LocalDate): Flow<List<LogbookEntryEntity>>

    @Query(
        """
        SELECT * FROM logbook_entries
        WHERE (:subjectId IS NULL OR subjectId = :subjectId)
          AND (:fromDate  IS NULL OR date >= :fromDate)
          AND (:toDate    IS NULL OR date <= :toDate)
          AND (:caseType  IS NULL OR caseType = :caseType)
          AND (:logType   IS NULL OR logEntryType = :logType)
        ORDER BY date DESC, id DESC
        """
    )
    fun observeFiltered(
        subjectId: Long?,
        fromDate: String?,
        toDate: String?,
        caseType: String?,
        logType: String?
    ): Flow<List<LogbookEntryEntity>>

    @Query("SELECT COUNT(*) FROM logbook_entries WHERE subjectId = :subjectId")
    fun observeCountBySubject(subjectId: Long): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: LogbookEntryEntity): Long

    @Update
    suspend fun update(entity: LogbookEntryEntity)

    @Query("DELETE FROM logbook_entries WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("DELETE FROM logbook_entries WHERE subjectId = :subjectId")
    suspend fun deleteBySubject(subjectId: Long): Int

    @Query("DELETE FROM logbook_entries")
    suspend fun deleteAll()

    @Query("SELECT photoUri FROM logbook_entries WHERE photoUri IS NOT NULL")
    suspend fun getAllPhotoUris(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<LogbookEntryEntity>): List<Long>
}
