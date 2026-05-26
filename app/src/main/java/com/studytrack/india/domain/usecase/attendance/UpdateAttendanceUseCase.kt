package com.studytrack.india.domain.usecase.attendance

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.model.AttendanceStatus
import com.studytrack.india.domain.model.AttendanceRecord
import com.studytrack.india.domain.repository.AttendanceRecordRepository
import javax.inject.Inject

class UpdateAttendanceUseCase @Inject constructor(
    private val repo: AttendanceRecordRepository,
    private val crashReporter: CrashReporter
) {
    // Updates only mutable fields: status, hoursAttended, notes.
    // subjectId, date, slotId, postingId, markedSource, markedAt, createdAt are locked.
    suspend operator fun invoke(
        id: Long,
        status: AttendanceStatus,
        hoursAttended: Int?,
        notes: String?
    ): AttendanceSaveResult {
        val existing = repo.getById(id) ?: return AttendanceSaveResult.NotFound
        if (existing.postingId == null && hoursAttended != null) return AttendanceSaveResult.HoursForbidden
        if (existing.postingId != null && status.countsAsAttended && hoursAttended == null) {
            return AttendanceSaveResult.HoursRequired
        }
        if (hoursAttended != null && (hoursAttended < AttendanceRecord.MIN_HOURS || hoursAttended > AttendanceRecord.MAX_HOURS)) {
            return AttendanceSaveResult.InvalidHours
        }
        val safeNotes = notes?.trim()?.takeIf { it.isNotEmpty() }?.take(AttendanceRecord.MAX_NOTES_LENGTH)
        return try {
            repo.update(existing.copy(status = status, hoursAttended = hoursAttended, notes = safeNotes))
            AttendanceSaveResult.Success(id)
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "UpdateAttendanceUseCase")
            AttendanceSaveResult.Error(t.message ?: "Unknown")
        }
    }
}
