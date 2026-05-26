package com.studytrack.india.domain.usecase.prompt

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.repository.ClassSlotRepository
import com.studytrack.india.domain.usecase.holiday.IsHolidayUseCase
import com.studytrack.india.domain.usecase.subject.GetAllSubjectsForActivePeriodUseCase
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * Cold-start reconciliation: for every slot whose dayOfWeek matches
 * today, schedule a prompt for today (idempotent via KEEP). Skips
 * entirely if today is a holiday (rule #7).
 *
 * Invoked from StudyTrackApp.onCreate on @ApplicationScope. Re-runs on
 * every launch to catch new slots, cleared data, and re-granted permissions.
 */
class ReconcileTodayPromptsUseCase @Inject constructor(
    private val schedule: SchedulePromptUseCase,
    private val getActiveSubjects: GetAllSubjectsForActivePeriodUseCase,
    private val slotRepo: ClassSlotRepository,
    private val isHoliday: IsHolidayUseCase,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter
) {
    suspend operator fun invoke() {
        try {
            val today = clock.today()
            if (isHoliday(today)) return                              // rule #7
            val todayDow = today.dayOfWeek
            val subjects = getActiveSubjects().first()
            subjects.forEach { subject ->
                val slots = slotRepo.observeBySubject(subject.id)
                    .first()
                    .filter { it.dayOfWeek == todayDow }
                slots.forEach { slot -> schedule(slot, today) }
            }
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "ReconcileTodayPromptsUseCase")
        }
    }
}
