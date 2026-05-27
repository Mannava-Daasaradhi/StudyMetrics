package com.studytrack.india.data.backup.dto

import com.studytrack.india.domain.model.StudySession
import kotlinx.serialization.Serializable

@Serializable
data class StudySessionDto(
    val id: Long,
    val subjectId: Long?,
    val startTimeMs: Long,
    val endTimeMs: Long?,
    val pauseAccumulatedMs: Long,
    val notes: String,
    val createdAt: Long,
    val updatedAt: Long
)

fun StudySession.toDto(): StudySessionDto = StudySessionDto(
    id = id,
    subjectId = subjectId,
    startTimeMs = startTimeMs,
    endTimeMs = endTimeMs,
    pauseAccumulatedMs = pauseAccumulatedMs,
    notes = notes,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun StudySessionDto.toDomain(): StudySession = StudySession(
    id = id,
    subjectId = subjectId,
    startTimeMs = startTimeMs,
    endTimeMs = endTimeMs,
    pauseAccumulatedMs = pauseAccumulatedMs,
    notes = notes,
    createdAt = createdAt,
    updatedAt = updatedAt
)
