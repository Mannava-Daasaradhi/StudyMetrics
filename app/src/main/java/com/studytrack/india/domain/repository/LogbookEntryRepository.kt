package com.studytrack.india.domain.repository

import com.studytrack.india.domain.model.LogbookEntry
import com.studytrack.india.domain.model.LogbookFilter
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface LogbookEntryRepository {

    suspend fun getById(id: Long): LogbookEntry?

    fun observeById(id: Long): Flow<LogbookEntry?>

    fun observeBySubject(subjectId: Long): Flow<List<LogbookEntry>>

    fun observeAll(): Flow<List<LogbookEntry>>

    fun observeInRange(start: LocalDate, end: LocalDate): Flow<List<LogbookEntry>>

    fun observeFiltered(filter: LogbookFilter): Flow<List<LogbookEntry>>

    fun observeCountBySubject(subjectId: Long): Flow<Int>

    suspend fun insert(entry: LogbookEntry): Long

    suspend fun update(entry: LogbookEntry)

    suspend fun deleteById(id: Long): Int

    suspend fun deleteBySubject(subjectId: Long): Int

    suspend fun deleteAll()

    suspend fun getAllPhotoAbsolutePaths(): List<String>

    suspend fun replaceAll(items: List<LogbookEntry>)
}
