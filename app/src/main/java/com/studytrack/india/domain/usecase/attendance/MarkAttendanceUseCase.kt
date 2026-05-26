package com.studytrack.india.domain.usecase.attendance

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.model.AttendanceStatus
import com.studytrack.india.core.model.MarkedSource
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.model.AttendanceRecord
import com.studytrack.india.domain.repository.AcademicPeriodRepository
import com.studytrack.india.domain.repository.AttendanceRecordRepository
import com.studytrack.india.domain.repository.ClassSlotRepository
import com.studytrack.india.domain.repository.ClinicalPostingRepository
import com.studytrack.india.domain.repository.SubjectRepository
import java.time.LocalDate
import javax.inject.Inject

class MarkAttendanceUseCase @Inject constructor(
    private val attendanceRepo: AttendanceRecordRepository,
    private val subjectRepo: SubjectRepository,
    private val periodRepo: AcademicPeriodRepository,
    private val slotRepo: ClassSlotRepository,
    private val postingRepo: ClinicalPostingRepository,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter
) {
    suspend operator fun invoke(
        subjectId: Long,
        date: LocalDate,
        slotId: Long?,
        postingId: Long?,
        status: AttendanceStatus,
        hoursAttended: Int?,
        markedSource: MarkedSource,
        notes: String?
    ): AttendanceSaveResult {
        val subject = subjectRepo.getById(subjectId) ?: return AttendanceSaveResult.SubjectNotFound

        if (slotId != null && postingId != null) return AttendanceSaveResult.ExclusivityViolation

        if (slotId != null) {
            val slot = slotRepo.getById(slotId) ?: return AttendanceSaveResult.SlotMismatch
            if (slot.subjectId != subjectId) return AttendanceSaveResult.SlotMismatch
        }
        if (postingId != null) {
            val posting = postingRepo.getById(postingId) ?: return AttendanceSaveResult.PostingMismatch
            if (posting.subjectId != subjectId) return AttendanceSaveResult.PostingMismatch
        }

        if (postingId == null && hoursAttended != null) return AttendanceSaveResult.HoursForbidden
        if (postingId != null && status.countsAsAttended && hoursAttended == null) {
            return AttendanceSaveResult.HoursRequired
        }
        if (hoursAttended != null && (hoursAttended < AttendanceRecord.MIN_HOURS || hoursAttended > AttendanceRecord.MAX_HOURS)) {
            return AttendanceSaveResult.InvalidHours
        }

        val period = periodRepo.getById(subject.academicPeriodId)
        if (period != null) {
            if (date.isBefore(period.startDate) || date.isAfter(period.endDate)) {
                return AttendanceSaveResult.DateOutOfPeriod
            }
        }

        val existing = attendanceRepo.findExisting(subjectId, date, slotId, postingId)
        if (existing != null) return AttendanceSaveResult.DuplicateRecord

        val safeNotes = notes?.trim()?.takeIf { it.isNotEmpty() }?.take(AttendanceRecord.MAX_NOTES_LENGTH)
        val nowMillis = clock.toEpochMillis(clock.currentDateTime())

        return try {
            val newId = attendanceRepo.create(
                AttendanceRecord(
                    id = 0L,
                    subjectId = subjectId,
                    date = date,
                    slotId = slotId,
                    postingId = postingId,
                    status = status,
                    hoursAttended = hoursAttended,
                    markedAt = nowMillis,
                    markedSource = markedSource,
                    notes = safeNotes,
                    createdAt = nowMillis
                )
            )
            AttendanceSaveResult.Success(newId)
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "MarkAttendanceUseCase")
            AttendanceSaveResult.Error(t.message ?: "Unknown")
        }
    }
}
