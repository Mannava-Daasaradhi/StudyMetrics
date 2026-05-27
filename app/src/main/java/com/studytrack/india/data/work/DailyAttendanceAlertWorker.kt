package com.studytrack.india.data.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.domain.usecase.notification.HandleDailyAttendanceAlertFireUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class DailyAttendanceAlertWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val handle: HandleDailyAttendanceAlertFireUseCase,
    private val crashReporter: CrashReporter
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try { handle(); Result.success() } catch (t: Throwable) {
            crashReporter.recordCrash(t, "DailyAttendanceAlertWorker")
            Result.success()
        }
    }
}
