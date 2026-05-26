package com.studytrack.india.domain.model

import com.studytrack.india.core.model.SessionType
import java.time.DayOfWeek
import java.time.LocalTime

data class ClassSlot(
    val id: Long,
    val subjectId: Long,
    val dayOfWeek: DayOfWeek,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val roomNumber: String?,
    val sessionType: SessionType,
    val createdAt: Long
) {
    val durationMinutes: Long
        get() = java.time.Duration.between(startTime, endTime).toMinutes()

    companion object {
        const val MAX_ROOM_LENGTH: Int = 30
    }
}
