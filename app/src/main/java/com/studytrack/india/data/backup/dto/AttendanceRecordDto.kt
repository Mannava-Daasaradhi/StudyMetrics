package com.studytrack.india.data.backup.dto

import com.studytrack.india.core.model.AttendanceStatus
import com.studytrack.india.core.model.MarkedSource
import com.studytrack.india.domain.model.AttendanceRecord
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Serializable
data class AttendanceRecordDto(
    val id: Long,
    val subjectId: Long,
    val date: String,         // yyyy-MM-dd
    val slotId: Long?,
    val postingId: Long?,
    val status: String,       // AttendanceStatus.name
    val hoursAttended: Int?,
    val markedAt: Long,
    val markedSource: String, // MarkedSource.name
    val notes: String?,
    val createdAt: Long
)

fun AttendanceRecord.toDto(): AttendanceRecordDto = AttendanceRecordDto(
    id = id,
    subjectId = subjectId,
    date = date.format(DateTimeFormatter.ISO_LOCAL_DATE),
    slotId = slotId,
    postingId = postingId,
    status = status.name,
    hoursAttended = hoursAttended,
    markedAt = markedAt,
    markedSource = markedSource.name,
    notes = notes,
    createdAt = createdAt
)

fun AttendanceRecordDto.toDomain(): AttendanceRecord = AttendanceRecord(
    id = id,
    subjectId = subjectId,
    date = LocalDate.parse(date),
    slotId = slotId,
    postingId = postingId,
    status = AttendanceStatus.valueOf(status),
    hoursAttended = hoursAttended,
    markedAt = markedAt,
    markedSource = MarkedSource.valueOf(markedSource),
    notes = notes,
    createdAt = createdAt
)
