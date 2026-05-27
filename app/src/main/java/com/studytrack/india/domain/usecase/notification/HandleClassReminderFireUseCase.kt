package com.studytrack.india.domain.usecase.notification

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.notification.NotificationHelper
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.repository.AppSettingsRepository
import com.studytrack.india.domain.repository.ClassSlotRepository
import com.studytrack.india.domain.repository.SubjectRepository
import com.studytrack.india.domain.usecase.holiday.IsHolidayUseCase
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import javax.inject.Inject

class HandleClassReminderFireUseCase @Inject constructor(
    private val slotRepo: ClassSlotRepository,
    private val subjectRepo: SubjectRepository,
    private val isHoliday: IsHolidayUseCase,
    private val appSettings: AppSettingsRepository,
    private val notifications: NotificationHelper,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter
) {
    suspend operator fun invoke(
        slotId: Long, date: LocalDate
    ): NotificationDispatchResult {
        return try {
            val settings = appSettings.observe().first() ?: return NotificationDispatchResult.Suppressed
            if (!settings.classReminderEnabled) return NotificationDispatchResult.Suppressed
            if (isHoliday(date)) return NotificationDispatchResult.SuppressedHoliday
            val slot = slotRepo.getById(slotId)
                ?: return NotificationDispatchResult.SlotNotFound
            val subject = subjectRepo.getById(slot.subjectId)
                ?: return NotificationDispatchResult.SubjectNotFound
            if (slot.dayOfWeek != date.dayOfWeek) return NotificationDispatchResult.WrongDay
            if (date != clock.today()) return NotificationDispatchResult.StaleDate
            notifications.showClassReminder(slot, subject, date)
            NotificationDispatchResult.Prompted
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "HandleClassReminderFireUseCase slotId=$slotId")
            NotificationDispatchResult.Error(t.message ?: "Unknown")
        }
    }
}
