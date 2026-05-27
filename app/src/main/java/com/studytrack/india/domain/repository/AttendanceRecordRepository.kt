package com.studytrack.india.domain.repository

import com.studytrack.india.domain.model.AttendanceRecord
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface AttendanceRecordRepository {
    fun observeBySubject(subjectId: Long): Flow<List<AttendanceRecord>>
    fun observeInRange(start: LocalDate, end: LocalDate): Flow<List<AttendanceRecord>>
    fun observeBySubjectInRange(
        subjectId: Long, startInclusive: LocalDate, endInclusive: LocalDate
    ): Flow<List<AttendanceRecord>>
    suspend fun getBySubjectInRange(
        subjectId: Long, startInclusive: LocalDate, endInclusive: LocalDate
    ): List<AttendanceRecord>
    fun observeByDay(date: LocalDate): Flow<List<AttendanceRecord>>
    fun observeById(id: Long): Flow<AttendanceRecord?>
    suspend fun getById(id: Long): AttendanceRecord?
    suspend fun findExisting(
        subjectId: Long, date: LocalDate, slotId: Long?, postingId: Long?
    ): AttendanceRecord?
    suspend fun create(record: AttendanceRecord): Long
    suspend fun update(record: AttendanceRecord)
    suspend fun deleteById(id: Long): Int
    suspend fun deleteBySubject(subjectId: Long): Int
    suspend fun deleteAll()
    fun observeCountBySubject(subjectId: Long): Flow<Int>
    fun observeAll(): Flow<List<AttendanceRecord>>
    suspend fun replaceAll(items: List<AttendanceRecord>)
}
