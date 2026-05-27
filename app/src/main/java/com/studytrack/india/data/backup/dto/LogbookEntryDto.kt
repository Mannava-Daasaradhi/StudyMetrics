package com.studytrack.india.data.backup.dto

import com.studytrack.india.core.model.CaseType
import com.studytrack.india.core.model.LogEntryType
import com.studytrack.india.domain.model.LogbookEntry
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Serializable
data class LogbookEntryDto(
    val id: Long,
    val subjectId: Long,
    val date: String,           // yyyy-MM-dd
    val logEntryType: String,   // LogEntryType.name
    val caseType: String,       // CaseType.name
    val patientInitials: String,
    val diagnosis: String,
    val procedureName: String,
    val caseNotes: String,
    val facultyName: String,
    val photoFileName: String?, // filename only, no absolute path
    val createdAt: Long,
    val updatedAt: Long
)

fun LogbookEntry.toDto(): LogbookEntryDto = LogbookEntryDto(
    id = id,
    subjectId = subjectId,
    date = date.format(DateTimeFormatter.ISO_LOCAL_DATE),
    logEntryType = logEntryType.name,
    caseType = caseType.name,
    patientInitials = patientInitials,
    diagnosis = diagnosis,
    procedureName = procedureName,
    caseNotes = caseNotes,
    facultyName = facultyName,
    photoFileName = photoAbsolutePath?.let { java.io.File(it).name },
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun LogbookEntryDto.toDomain(filesDir: java.io.File): LogbookEntry = LogbookEntry(
    id = id,
    subjectId = subjectId,
    date = LocalDate.parse(date),
    logEntryType = LogEntryType.valueOf(logEntryType),
    caseType = CaseType.valueOf(caseType),
    patientInitials = patientInitials,
    diagnosis = diagnosis,
    procedureName = procedureName,
    caseNotes = caseNotes,
    facultyName = facultyName,
    photoAbsolutePath = photoFileName?.let {
        java.io.File(filesDir, "logbook_photos/$it").absolutePath
    },
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun LogbookEntryDto.toDomain(): LogbookEntry = LogbookEntry(
    id = id,
    subjectId = subjectId,
    date = LocalDate.parse(date),
    logEntryType = LogEntryType.valueOf(logEntryType),
    caseType = CaseType.valueOf(caseType),
    patientInitials = patientInitials,
    diagnosis = diagnosis,
    procedureName = procedureName,
    caseNotes = caseNotes,
    facultyName = facultyName,
    photoAbsolutePath = photoFileName,
    createdAt = createdAt,
    updatedAt = updatedAt
)
