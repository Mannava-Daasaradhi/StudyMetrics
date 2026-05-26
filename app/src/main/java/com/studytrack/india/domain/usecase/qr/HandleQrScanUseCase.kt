package com.studytrack.india.domain.usecase.qr

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.model.AttendanceStatus
import com.studytrack.india.core.model.MarkedSource
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.core.util.QrConstants
import com.studytrack.india.domain.model.QrPayload
import com.studytrack.india.domain.repository.ClassSlotRepository
import com.studytrack.india.domain.repository.SubjectQrCodeRepository
import com.studytrack.india.domain.repository.SubjectRepository
import com.studytrack.india.domain.usecase.attendance.AttendanceSaveResult
import com.studytrack.india.domain.usecase.attendance.MarkAttendanceUseCase
import com.studytrack.india.domain.usecase.holiday.IsHolidayUseCase
import java.time.format.DateTimeFormatter
import javax.inject.Inject

class HandleQrScanUseCase @Inject constructor(
    private val qrRepo: SubjectQrCodeRepository,
    private val subjectRepo: SubjectRepository,
    private val slotRepo: ClassSlotRepository,
    private val isHoliday: IsHolidayUseCase,
    private val markAttendance: MarkAttendanceUseCase,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter
) {
    private val timeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    suspend operator fun invoke(rawPayload: String): QrScanResult {
        // ----- (a) parse -----
        val payload = QrPayload.parse(rawPayload)
            ?: return QrScanResult.InvalidPayload(rawPayload)

        return try {
            // ----- (b) date == today -----
            val today = clock.today()
            if (payload.date != today) {
                return QrScanResult.WrongDate(payloadDate = payload.date, today = today)
            }

            // ----- (c) slot lookup -----
            val slot = slotRepo.getById(payload.slotId)
                ?: return QrScanResult.SlotNotFound(payload.slotId)

            // ----- (d) subject lookup -----
            val subject = subjectRepo.getById(slot.subjectId)
                ?: return QrScanResult.SubjectNotFound(slot.subjectId)

            // ----- (e) stored code lookup + match -----
            val stored = qrRepo.getBySubject(subject.id)
                ?: return QrScanResult.NoCodeConfigured(subject.id)
            if (stored.code != payload.code) {
                return QrScanResult.CodeMismatch
            }

            // ----- (f) holiday check (rule #7) -----
            if (isHoliday(today)) {
                return QrScanResult.Holiday(today)
            }

            // ----- (g) day-of-week match -----
            val todayDow = today.dayOfWeek
            if (slot.dayOfWeek != todayDow) {
                return QrScanResult.WrongDay(slotDay = slot.dayOfWeek, today = todayDow)
            }

            // ----- (h) trigger window -----
            val now = clock.currentTime()
            val windowStart = slot.startTime.minusMinutes(QrConstants.WINDOW_MINUTES)
            val windowEnd = slot.endTime.plusMinutes(QrConstants.WINDOW_MINUTES)
            if (now.isBefore(windowStart) || now.isAfter(windowEnd)) {
                return QrScanResult.OutsideWindow(
                    slotStart = slot.startTime,
                    slotEnd = slot.endTime,
                    now = now
                )
            }

            // ----- (i) mark -----
            val notes = "Scanned via QR at ${now.format(timeFormatter)}"
            when (val r = markAttendance(
                subjectId = subject.id,
                date = today,
                slotId = slot.id,
                postingId = null,
                status = AttendanceStatus.PRESENT,
                hoursAttended = null,
                markedSource = MarkedSource.QR,
                notes = notes
            )) {
                is AttendanceSaveResult.Success ->
                    QrScanResult.Success(recordId = r.recordId, subject = subject, slot = slot)
                AttendanceSaveResult.DuplicateRecord -> {
                    // Re-fetch to surface the existing record id (best-effort).
                    val existingId: Long = try {
                        // findExisting is on the AttendanceRecordRepository (Module 8);
                        // since we don't have direct access here, we surface 0L if not
                        // resolvable. The ViewModel will show "Already marked".
                        0L
                    } catch (_: Throwable) {
                        0L
                    }
                    QrScanResult.Duplicate(existingRecordId = existingId)
                }
                AttendanceSaveResult.DateOutOfPeriod -> QrScanResult.OutOfPeriod
                AttendanceSaveResult.SubjectNotFound -> QrScanResult.SubjectNotFound(subject.id)
                AttendanceSaveResult.SlotMismatch -> QrScanResult.Error("Slot/subject mismatch")
                AttendanceSaveResult.PostingMismatch -> QrScanResult.Error("Posting/subject mismatch")
                AttendanceSaveResult.ExclusivityViolation -> QrScanResult.Error("Exclusivity violation")
                AttendanceSaveResult.HoursRequired -> QrScanResult.Error("Hours required")
                AttendanceSaveResult.HoursForbidden -> QrScanResult.Error("Hours forbidden")
                AttendanceSaveResult.InvalidHours -> QrScanResult.Error("Invalid hours")
                AttendanceSaveResult.NotFound -> QrScanResult.Error("Not found")
                is AttendanceSaveResult.Error -> QrScanResult.Error(r.message)
            }
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "HandleQrScanUseCase")
            QrScanResult.Error(t.message ?: "Unknown error handling QR scan")
        }
    }
}
