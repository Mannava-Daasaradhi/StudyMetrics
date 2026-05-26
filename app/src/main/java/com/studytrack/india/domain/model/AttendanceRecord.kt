package com.studytrack.india.domain.model

import com.studytrack.india.core.model.AttendanceStatus
import com.studytrack.india.core.model.MarkedSource
import java.time.LocalDate

data class AttendanceRecord(
    val id: Long,
    val subjectId: Long,
    val date: LocalDate,
    val slotId: Long?,
    val postingId: Long?,
    val status: AttendanceStatus,
    val hoursAttended: Int?,
    val markedAt: Long,
    val markedSource: MarkedSource,
    val notes: String?,
    val createdAt: Long
) {
    val countsAsAttended: Boolean get() = status.countsAsAttended
    val isAdHoc: Boolean get() = slotId == null && postingId == null
    val isPosting: Boolean get() = postingId != null

    companion object {
        const val MAX_NOTES_LENGTH: Int = 500
        const val MAX_HOURS: Int = 24
        const val MIN_HOURS: Int = 0
    }
}
