package com.studytrack.india.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.studytrack.india.data.local.entity.AttendanceRecordEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface AttendanceRecordDao {

    @Query("SELECT * FROM attendance_records WHERE subjectId = :subjectId ORDER BY date DESC, id DESC")
    fun observeBySubject(subjectId: Long): Flow<List<AttendanceRecordEntity>>

    @Query(
        "SELECT * FROM attendance_records WHERE subjectId = :subjectId " +
            "AND date BETWEEN :startInclusive AND :endInclusive ORDER BY date DESC, id DESC"
    )
    fun observeBySubjectInRange(
        subjectId: Long,
        startInclusive: LocalDate,
        endInclusive: LocalDate
    ): Flow<List<AttendanceRecordEntity>>

    @Query(
        "SELECT * FROM attendance_records WHERE subjectId = :subjectId " +
            "AND date BETWEEN :startInclusive AND :endInclusive"
    )
    suspend fun getBySubjectInRange(
        subjectId: Long,
        startInclusive: LocalDate,
        endInclusive: LocalDate
    ): List<AttendanceRecordEntity>

    @Query("SELECT * FROM attendance_records WHERE date >= :start AND date <= :end ORDER BY date ASC")
    fun observeInRange(start: LocalDate, end: LocalDate): Flow<List<AttendanceRecordEntity>>

    @Query("SELECT * FROM attendance_records WHERE date = :date ORDER BY subjectId ASC, id ASC")
    fun observeByDay(date: LocalDate): Flow<List<AttendanceRecordEntity>>

    @Query("SELECT * FROM attendance_records WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<AttendanceRecordEntity?>

    @Query("SELECT * FROM attendance_records WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): AttendanceRecordEntity?

    @Query(
        "SELECT * FROM attendance_records WHERE subjectId = :subjectId AND date = :date " +
            "AND slotId IS :slotId AND postingId IS :postingId LIMIT 1"
    )
    suspend fun findExisting(
        subjectId: Long,
        date: LocalDate,
        slotId: Long?,
        postingId: Long?
    ): AttendanceRecordEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: AttendanceRecordEntity): Long

    @Update
    suspend fun update(entity: AttendanceRecordEntity)

    @Query("DELETE FROM attendance_records WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("DELETE FROM attendance_records WHERE subjectId = :subjectId")
    suspend fun deleteBySubject(subjectId: Long): Int

    @Query("DELETE FROM attendance_records")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM attendance_records WHERE subjectId = :subjectId")
    fun observeCountBySubject(subjectId: Long): Flow<Int>

    @Query("SELECT * FROM attendance_records ORDER BY date ASC, id ASC")
    fun observeAll(): Flow<List<AttendanceRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<AttendanceRecordEntity>): List<Long>
}
