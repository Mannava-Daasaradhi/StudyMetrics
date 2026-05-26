package com.studytrack.india.domain.usecase.prompt

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.notification.NotificationHelper
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.repository.AttendanceRecordRepository
import com.studytrack.india.domain.repository.ClassSlotRepository
import com.studytrack.india.domain.repository.SubjectRepository
import com.studytrack.india.domain.usecase.holiday.IsHolidayUseCase
import java.time.LocalDate
import javax.inject.Inject

/**
 * Called by AttendancePromptWorker. Decides whether to surface a
 * notification and, if so, builds and posts it via NotificationHelper.
 */
class HandlePromptFireUseCase @Inject constructor(
    private val slotRepo: ClassSlotRepository,
    private val subjectRepo: SubjectRepository,
    private val attendanceRepo: AttendanceRecordRepository,
    private val isHoliday: IsHolidayUseCase,
    private val notifications: NotificationHelper,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter
) {
    suspend operator fun invoke(slotId: Long, date: LocalDate): PromptDispatchResult {
        return try {
            // (a) holiday — rule #7, fires first
            if (isHoliday(date)) return PromptDispatchResult.SuppressedHoliday

            // (b) slot existence
            val slot = slotRepo.getById(slotId)
                ?: return PromptDispatchResult.SlotDeleted

            // (c) subject existence
            val subject = subjectRepo.getById(slot.subjectId)
                ?: return PromptDispatchResult.SubjectDeleted

            // (d) defensive day-of-week match
            if (slot.dayOfWeek != date.dayOfWeek) {
                return PromptDispatchResult.WrongDay
            }

            // (e) date == today (worker may fire late after device-off)
            if (date != clock.today()) {
                return PromptDispatchResult.StaleDate
            }

            // (f) duplicate-record check across ALL sources
            val existing = attendanceRepo.findExisting(
                subjectId = subject.id,
                date = date,
                slotId = slot.id,
                postingId = null
            )
            if (existing != null) {
                return PromptDispatchResult.AlreadyMarked(existing.id)
            }

            // (g) surface
            notifications.showAttendancePrompt(slot = slot, subject = subject, date = date)
            PromptDispatchResult.Prompted
        } catch (t: Throwable) {
            crashReporter.recordCrash(
                t, "HandlePromptFireUseCase slotId=$slotId date=$date"
            )
            PromptDispatchResult.Error(t.message ?: "Unknown")
        }
    }
}
