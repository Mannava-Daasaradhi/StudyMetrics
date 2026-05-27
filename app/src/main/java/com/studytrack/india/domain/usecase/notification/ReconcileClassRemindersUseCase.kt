package com.studytrack.india.domain.usecase.notification

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.model.SessionType
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.repository.AppSettingsRepository
import com.studytrack.india.domain.repository.ClassSlotRepository
import com.studytrack.india.domain.usecase.holiday.IsHolidayUseCase
import com.studytrack.india.domain.usecase.subject.GetAllSubjectsForActivePeriodUseCase
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class ReconcileClassRemindersUseCase @Inject constructor(
    private val schedule: ScheduleClassReminderUseCase,
    private val getActiveSubjects: GetAllSubjectsForActivePeriodUseCase,
    private val slotRepo: ClassSlotRepository,
    private val isHoliday: IsHolidayUseCase,
    private val appSettings: AppSettingsRepository,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter
) {
    suspend operator fun invoke() {
        try {
            val settings = appSettings.observe().first() ?: return
            if (!settings.classReminderEnabled) return
            val today = clock.today()
            if (isHoliday(today)) return
            val todayDow = today.dayOfWeek
            val subjects = getActiveSubjects().first()
            subjects.forEach { subject ->
                val slots = slotRepo.observeBySubject(subject.id).first()
                    .filter { it.dayOfWeek == todayDow }
                    .filter { it.sessionType == SessionType.REGULAR }
                slots.forEach { slot -> schedule(slot, today) }
            }
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "ReconcileClassRemindersUseCase")
        }
    }
}
