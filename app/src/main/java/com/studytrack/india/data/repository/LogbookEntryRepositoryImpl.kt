package com.studytrack.india.data.repository

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.data.local.dao.LogbookEntryDao
import com.studytrack.india.data.local.entity.LogbookEntryEntity
import com.studytrack.india.domain.model.LogbookEntry
import com.studytrack.india.domain.model.LogbookFilter
import com.studytrack.india.domain.repository.LogbookEntryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LogbookEntryRepositoryImpl @Inject constructor(
    private val dao: LogbookEntryDao,
    private val crashReporter: CrashReporter
) : LogbookEntryRepository {

    override suspend fun getById(id: Long): LogbookEntry? =
        try {
            dao.getById(id)?.toDomain()
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "LogbookEntryRepository.getById id=$id")
            null
        }

    override fun observeById(id: Long): Flow<LogbookEntry?> =
        dao.observeById(id).map { it?.toDomain() }

    override fun observeBySubject(subjectId: Long): Flow<List<LogbookEntry>> =
        dao.observeBySubject(subjectId).map { list -> list.map { it.toDomain() } }

    override fun observeAll(): Flow<List<LogbookEntry>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeInRange(start: LocalDate, end: LocalDate): Flow<List<LogbookEntry>> =
        dao.observeInRange(start, end).map { list -> list.map { it.toDomain() } }

    override fun observeFiltered(filter: LogbookFilter): Flow<List<LogbookEntry>> =
        dao.observeFiltered(
            subjectId = filter.subjectId,
            fromDate = filter.fromDate?.toString(),
            toDate = filter.toDate?.toString(),
            caseType = filter.caseType?.name,
            logType = filter.logEntryType?.name
        ).map { list -> list.map { it.toDomain() } }

    override fun observeCountBySubject(subjectId: Long): Flow<Int> =
        dao.observeCountBySubject(subjectId)

    override suspend fun insert(entry: LogbookEntry): Long =
        try {
            dao.insert(entry.toEntity())
        } catch (t: Throwable) {
            crashReporter.recordCrash(
                t, "LogbookEntryRepository.insert subjectId=${entry.subjectId}"
            )
            -1L
        }

    override suspend fun update(entry: LogbookEntry) {
        try {
            dao.update(entry.toEntity())
        } catch (t: Throwable) {
            crashReporter.recordCrash(
                t, "LogbookEntryRepository.update id=${entry.id}"
            )
        }
    }

    override suspend fun deleteById(id: Long): Int =
        try {
            dao.deleteById(id)
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "LogbookEntryRepository.deleteById id=$id")
            0
        }

    override suspend fun deleteBySubject(subjectId: Long): Int =
        try {
            dao.deleteBySubject(subjectId)
        } catch (t: Throwable) {
            crashReporter.recordCrash(
                t, "LogbookEntryRepository.deleteBySubject subjectId=$subjectId"
            )
            0
        }

    override suspend fun deleteAll() {
        try {
            dao.deleteAll()
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "LogbookEntryRepository.deleteAll")
        }
    }

    override suspend fun getAllPhotoAbsolutePaths(): List<String> =
        try {
            dao.getAllPhotoUris()
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "LogbookEntryRepository.getAllPhotoUris")
            emptyList()
        }

    override suspend fun replaceAll(items: List<LogbookEntry>) {
        try {
            dao.deleteAll()
            dao.insertAll(items.map { it.toEntity() })
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "LogbookEntryRepository.replaceAll")
        }
    }
}

private fun LogbookEntryEntity.toDomain(): LogbookEntry = LogbookEntry(
    id = id,
    subjectId = subjectId,
    date = date,
    logEntryType = logEntryType,
    caseType = caseType,
    patientInitials = patientInitials,
    diagnosis = diagnosis,
    procedureName = procedureName,
    caseNotes = caseNotes,
    facultyName = facultyName,
    photoAbsolutePath = photoUri,
    createdAt = createdAt,
    updatedAt = updatedAt
)

private fun LogbookEntry.toEntity(): LogbookEntryEntity = LogbookEntryEntity(
    id = id,
    subjectId = subjectId,
    date = date,
    logEntryType = logEntryType,
    caseType = caseType,
    patientInitials = patientInitials,
    diagnosis = diagnosis,
    procedureName = procedureName,
    caseNotes = caseNotes,
    facultyName = facultyName,
    photoUri = photoAbsolutePath,
    createdAt = createdAt,
    updatedAt = updatedAt
)
