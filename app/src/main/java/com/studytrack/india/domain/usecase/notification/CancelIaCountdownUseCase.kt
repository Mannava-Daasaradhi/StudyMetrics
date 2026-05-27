package com.studytrack.india.domain.usecase.notification

import androidx.work.WorkManager
import com.studytrack.india.core.debug.CrashReporter
import java.time.LocalDate
import javax.inject.Inject

class CancelIaCountdownUseCase @Inject constructor(
    private val workManager: WorkManager,
    private val crashReporter: CrashReporter
) {
    operator fun invoke(subjectId: Long, iaDate: LocalDate) {
        try {
            workManager.cancelUniqueWork(
                ScheduleIaCountdownUseCase.uniqueWorkName(subjectId, iaDate)
            )
        } catch (t: Throwable) {
            crashReporter.recordCrash(
                t, "CancelIaCountdownUseCase subjectId=$subjectId iaDate=$iaDate"
            )
        }
    }
}
