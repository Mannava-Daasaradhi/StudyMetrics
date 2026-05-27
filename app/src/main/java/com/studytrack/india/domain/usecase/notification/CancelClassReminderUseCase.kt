package com.studytrack.india.domain.usecase.notification

import androidx.work.WorkManager
import com.studytrack.india.core.debug.CrashReporter
import java.time.LocalDate
import javax.inject.Inject

class CancelClassReminderUseCase @Inject constructor(
    private val workManager: WorkManager,
    private val crashReporter: CrashReporter
) {
    operator fun invoke(slotId: Long, date: LocalDate) {
        try {
            workManager.cancelUniqueWork(
                ScheduleClassReminderUseCase.uniqueWorkName(slotId, date)
            )
        } catch (t: Throwable) {
            crashReporter.recordCrash(
                t, "CancelClassReminderUseCase slotId=$slotId date=$date"
            )
        }
    }
}
