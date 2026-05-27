package com.studytrack.india.domain.model

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class StudySession(
    val id: Long,
    val subjectId: Long?,
    val startTimeMs: Long,
    val endTimeMs: Long?,
    val pauseAccumulatedMs: Long,
    val notes: String,
    val createdAt: Long,
    val updatedAt: Long
) {
    val isActive: Boolean get() = endTimeMs == null

    val activeDurationMs: Long?
        get() = endTimeMs?.let { (it - startTimeMs - pauseAccumulatedMs).coerceAtLeast(0L) }

    val wallClockDurationMs: Long?
        get() = endTimeMs?.let { (it - startTimeMs).coerceAtLeast(0L) }

    fun startDateInZone(zone: ZoneId): LocalDate =
        Instant.ofEpochMilli(startTimeMs).atZone(zone).toLocalDate()
}
