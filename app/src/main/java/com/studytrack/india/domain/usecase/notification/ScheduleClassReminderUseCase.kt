package com.studytrack.india.domain.usecase.notification

import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.core.util.NotificationConstants
import com.studytrack.india.data.work.ClassReminderWorker
import com.studytrack.india.domain.model.ClassSlot
import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class ScheduleClassReminderUseCase @Inject constructor(
    private val workManager: WorkManager,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter
) {
    operator fun invoke(
        slot: ClassSlot,
        date: LocalDate,
        leadMinutes: Long = NotificationConstants.CLASS_REMINDER_LEAD_MINUTES
    ) {
        try {
            val nowZoned = clock.now()
            val trigger: ZonedDateTime = ZonedDateTime
                .of(date, slot.startTime, nowZoned.zone)
                .minusMinutes(leadMinutes)
            val delayMs = Duration.between(nowZoned, trigger).toMillis()
            if (delayMs <= 0L) return

            val input = workDataOf(
                ClassReminderWorker.KEY_SLOT_ID to slot.id,
                ClassReminderWorker.KEY_DATE to date.toString()
            )
            val req = OneTimeWorkRequestBuilder<ClassReminderWorker>()
                .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                .setInputData(input)
                .addTag(NotificationConstants.CLASS_REMINDER_WORK_TAG)
                .build()
            workManager.enqueueUniqueWork(
                uniqueWorkName(slot.id, date),
                ExistingWorkPolicy.KEEP,
                req
            )
        } catch (t: Throwable) {
            crashReporter.recordCrash(
                t, "ScheduleClassReminderUseCase slotId=${slot.id} date=$date"
            )
        }
    }

    companion object {
        fun uniqueWorkName(slotId: Long, date: LocalDate): String =
            "${NotificationConstants.CLASS_REMINDER_WORK_PREFIX}_${slotId}_$date"
    }
}
