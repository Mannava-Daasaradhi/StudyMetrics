package com.studytrack.india.domain.usecase.notification

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.repository.AppSettingsRepository
import com.studytrack.india.domain.usecase.subject.GetAllSubjectsForActivePeriodUseCase
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class ReconcileIaCountdownsUseCase @Inject constructor(
    private val schedule: ScheduleIaCountdownUseCase,
    private val getActiveSubjects: GetAllSubjectsForActivePeriodUseCase,
    private val appSettings: AppSettingsRepository,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter
) {
    suspend operator fun invoke() {
        try {
            val settings = appSettings.observe().first() ?: return
            if (!settings.iaCountdownEnabled) return
            val today = clock.today()
            val subjects = getActiveSubjects().first()
            subjects.forEach { subj ->
                subj.internalAssessmentDate1?.takeIf { !it.isBefore(today) }
                    ?.let { schedule(subj.id, it) }
                subj.internalAssessmentDate2?.takeIf { !it.isBefore(today) }
                    ?.let { schedule(subj.id, it) }
            }
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "ReconcileIaCountdownsUseCase")
        }
    }
}
