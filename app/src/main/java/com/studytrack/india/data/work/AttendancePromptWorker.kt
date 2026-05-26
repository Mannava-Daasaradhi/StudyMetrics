package com.studytrack.india.data.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.domain.usecase.prompt.HandlePromptFireUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.time.LocalDate
import java.time.format.DateTimeParseException

/**
 * Background worker that fires 5 min after a class slot ends, checks
 * whether an attendance record already exists, and surfaces a
 * notification iff none was created by Modules 9 (geofence), 10 (QR),
 * or manual entry.
 *
 * Retry policy: NEVER retries. Every code path returns Result.success().
 * A failed worker that retries an hour later would surface a stale prompt.
 */
@HiltWorker
class AttendancePromptWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val handlePromptFire: HandlePromptFireUseCase,
    private val crashReporter: CrashReporter
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val slotId = inputData.getLong(KEY_SLOT_ID, -1L)
        val dateStr = inputData.getString(KEY_DATE)
        if (slotId <= 0 || dateStr.isNullOrEmpty()) {
            crashReporter.recordCrash(
                IllegalStateException("Bad worker input slotId=$slotId date=$dateStr"),
                "AttendancePromptWorker.doWork.inputValidation"
            )
            return Result.success()
        }
        val date = try {
            LocalDate.parse(dateStr)
        } catch (_: DateTimeParseException) {
            crashReporter.recordCrash(
                IllegalStateException("Bad date string in worker input: $dateStr"),
                "AttendancePromptWorker.doWork.dateParse"
            )
            return Result.success()
        }
        return try {
            handlePromptFire(slotId, date)
            Result.success()
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "AttendancePromptWorker.doWork slotId=$slotId date=$date")
            Result.success()
        }
    }

    companion object {
        const val KEY_SLOT_ID = "slot_id"
        const val KEY_DATE = "date"
    }
}
