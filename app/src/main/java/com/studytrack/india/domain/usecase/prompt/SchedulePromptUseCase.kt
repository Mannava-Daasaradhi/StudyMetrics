package com.studytrack.india.domain.usecase.prompt

import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.core.util.NotificationConstants
import com.studytrack.india.data.work.AttendancePromptWorker
import com.studytrack.india.domain.model.ClassSlot
import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject

/**
 * Schedules ONE prompt worker for (slot, date).
 *
 * Idempotent via [ExistingWorkPolicy.KEEP] — re-running reconcile does not
 * reset the delay of an already-scheduled worker.
 *
 * If the computed trigger time is in the past, the call is a silent no-op.
 */
class SchedulePromptUseCase @Inject constructor(
    private val workManager: WorkManager,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter
) {
    operator fun invoke(
        slot: ClassSlot,
        date: LocalDate,
        offsetMinutes: Long = NotificationConstants.PROMPT_OFFSET_MINUTES
    ) {
        try {
            val nowZoned = clock.now()
            val triggerZoned: ZonedDateTime = ZonedDateTime
                .of(date, slot.endTime, nowZoned.zone)
                .plusMinutes(offsetMinutes)
            val delayMs = Duration.between(nowZoned, triggerZoned).toMillis()
            if (delayMs <= 0L) return            // past — silent skip

            val input = workDataOf(
                AttendancePromptWorker.KEY_SLOT_ID to slot.id,
                AttendancePromptWorker.KEY_DATE to date.toString()
            )
            val req = OneTimeWorkRequestBuilder<AttendancePromptWorker>()
                .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                .setInputData(input)
                .addTag(NotificationConstants.PROMPT_WORK_TAG)
                .build()

            val uniqueName = uniqueWorkName(slot.id, date)
            workManager.enqueueUniqueWork(uniqueName, ExistingWorkPolicy.KEEP, req)
        } catch (t: Throwable) {
            crashReporter.recordCrash(
                t, "SchedulePromptUseCase slotId=${slot.id} date=$date"
            )
        }
    }

    companion object {
        fun uniqueWorkName(slotId: Long, date: LocalDate): String =
            "${NotificationConstants.PROMPT_UNIQUE_WORK_PREFIX}_${slotId}_$date"
    }
}
