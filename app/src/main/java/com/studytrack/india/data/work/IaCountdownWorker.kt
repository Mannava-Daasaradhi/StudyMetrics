package com.studytrack.india.data.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.domain.usecase.notification.HandleIaCountdownFireUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.time.LocalDate
import java.time.format.DateTimeParseException

@HiltWorker
class IaCountdownWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val handle: HandleIaCountdownFireUseCase,
    private val crashReporter: CrashReporter
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val subjectId = inputData.getLong(KEY_SUBJECT_ID, -1L)
        val dateStr = inputData.getString(KEY_IA_DATE)
        if (subjectId <= 0 || dateStr.isNullOrEmpty()) return Result.success()
        val iaDate = try { LocalDate.parse(dateStr) } catch (_: DateTimeParseException) {
            return Result.success()
        }
        return try {
            handle(subjectId, iaDate)
            Result.success()
        } catch (t: Throwable) {
            crashReporter.recordCrash(
                t, "IaCountdownWorker subjectId=$subjectId iaDate=$iaDate"
            )
            Result.success()
        }
    }

    companion object {
        const val KEY_SUBJECT_ID = "subject_id"
        const val KEY_IA_DATE = "ia_date"
    }
}
