package com.studytrack.india.data.backup.dto

import com.studytrack.india.core.model.SessionType
import com.studytrack.india.domain.model.ClassSlot
import kotlinx.serialization.Serializable
import java.time.DayOfWeek
import java.time.LocalTime

@Serializable
data class ClassSlotDto(
    val id: Long,
    val subjectId: Long,
    val dayOfWeek: String,   // DayOfWeek.name
    val startTime: String,   // HH:mm
    val endTime: String,     // HH:mm
    val roomNumber: String?,
    val sessionType: String, // SessionType.name
    val createdAt: Long
)

fun ClassSlot.toDto(): ClassSlotDto = ClassSlotDto(
    id = id,
    subjectId = subjectId,
    dayOfWeek = dayOfWeek.name,
    startTime = startTime.toString(),
    endTime = endTime.toString(),
    roomNumber = roomNumber,
    sessionType = sessionType.name,
    createdAt = createdAt
)

fun ClassSlotDto.toDomain(): ClassSlot = ClassSlot(
    id = id,
    subjectId = subjectId,
    dayOfWeek = DayOfWeek.valueOf(dayOfWeek),
    startTime = LocalTime.parse(startTime),
    endTime = LocalTime.parse(endTime),
    roomNumber = roomNumber,
    sessionType = SessionType.valueOf(sessionType),
    createdAt = createdAt
)
