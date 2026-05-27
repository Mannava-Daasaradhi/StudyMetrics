package com.studytrack.india.data.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.domain.usecase.notification.HandleClassReminderFireUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.time.LocalDate
import java.time.format.DateTimeParseException

@HiltWorker
class ClassReminderWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val handle: HandleClassReminderFireUseCase,
    private val crashReporter: CrashReporter
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val slotId = inputData.getLong(KEY_SLOT_ID, -1L)
        val dateStr = inputData.getString(KEY_DATE)
        if (slotId <= 0 || dateStr.isNullOrEmpty()) return Result.success()
        val date = try { LocalDate.parse(dateStr) } catch (_: DateTimeParseException) {
            return Result.success()
        }
        return try {
            handle(slotId, date)
            Result.success()
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "ClassReminderWorker slotId=$slotId date=$date")
            Result.success()
        }
    }

    companion object {
        const val KEY_SLOT_ID = "slot_id"
        const val KEY_DATE = "date"
    }
}
