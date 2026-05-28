package com.studytrack.india

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.debug.LogRingBuffer
import com.studytrack.india.core.debug.ProductionLoggingTree
import com.studytrack.india.core.debug.RingBufferTree
import com.studytrack.india.core.debug.StrictModeInitializer
import com.studytrack.india.core.notification.NotificationHelper
import com.studytrack.india.core.util.ApplicationScope
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.usecase.geofence.RegisterAllGeofencesUseCase
import com.studytrack.india.domain.usecase.notification.ReconcileClassRemindersUseCase
import com.studytrack.india.domain.usecase.notification.ReconcileIaCountdownsUseCase
import com.studytrack.india.domain.usecase.notification.ScheduleClinicalPostingReminderUseCase
import com.studytrack.india.domain.usecase.notification.ScheduleDailyAttendanceAlertUseCase
import com.studytrack.india.domain.usecase.prompt.ReconcileTodayPromptsUseCase
import com.studytrack.india.domain.usecase.study.ReconcileActiveSessionUseCase
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltAndroidApp
class StudyTrackApp : Application(), Configuration.Provider {

    @Inject lateinit var crashReporter: CrashReporter
    @Inject lateinit var logRingBuffer: LogRingBuffer
    @Inject lateinit var indianClock: IndianClock
    @Inject lateinit var workerFactory: HiltWorkerFactory
    @Inject lateinit var registerAllGeofences: RegisterAllGeofencesUseCase
    @Inject lateinit var reconcileTodayPrompts: ReconcileTodayPromptsUseCase
    @Inject lateinit var reconcileActiveSession: ReconcileActiveSessionUseCase
    @Inject lateinit var reconcileClassReminders: ReconcileClassRemindersUseCase
    @Inject lateinit var scheduleDailyAlert: ScheduleDailyAttendanceAlertUseCase
    @Inject lateinit var scheduleClinical: ScheduleClinicalPostingReminderUseCase
    @Inject lateinit var reconcileIaCountdowns: ReconcileIaCountdownsUseCase
    @Inject lateinit var notificationHelper: NotificationHelper

    @Inject @ApplicationScope lateinit var appScope: CoroutineScope

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        // Module 18 — one-time plaintext-to-encrypted DB migration.
        // Runs synchronously before Hilt builds the DI graph.
        com.studytrack.india.data.local.security.MigrationRunner(base).run()
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .setMinimumLoggingLevel(Log.INFO)
            .build()

    override fun onCreate() {
        super.onCreate()
        installLogging()
        crashReporter.installUncaughtHandler()
        if (BuildConfig.DEBUG) {
            StrictModeInitializer.install()
        }

        // Module 9 — Re-register geofences on every cold start.
        appScope.launch {
            try {
                val r = registerAllGeofences()
                Timber.i("Startup geofence registration: $r")
            } catch (t: Throwable) {
                crashReporter.recordCrash(t, "StudyTrackApp.onCreate.registerAllGeofences")
            }
        }

        // Module 11 — Ensure notification channels exist before first worker fires.
        notificationHelper.ensureAllChannels()

        // Modules 11 → 13 → 14 reconcile chain (serial, each step idempotent).
        appScope.launch {
            try { reconcileTodayPrompts() } catch (t: Throwable) {
                crashReporter.recordCrash(t, "StudyTrackApp.reconcileTodayPrompts")
            }
            try { reconcileActiveSession() } catch (t: Throwable) {
                crashReporter.recordCrash(t, "StudyTrackApp.reconcileActiveSession")
            }
            try { reconcileClassReminders() } catch (t: Throwable) {
                crashReporter.recordCrash(t, "StudyTrackApp.reconcileClassReminders")
            }
            try { scheduleDailyAlert() } catch (t: Throwable) {
                crashReporter.recordCrash(t, "StudyTrackApp.scheduleDailyAlert")
            }
            try { scheduleClinical() } catch (t: Throwable) {
                crashReporter.recordCrash(t, "StudyTrackApp.scheduleClinical")
            }
            try { reconcileIaCountdowns() } catch (t: Throwable) {
                crashReporter.recordCrash(t, "StudyTrackApp.reconcileIaCountdowns")
            }
        }

        Timber.i("StudyTrackApp.onCreate complete (debug=${BuildConfig.DEBUG})")
    }

    private fun installLogging() {
        if (BuildConfig.DEBUG) {
            Timber.plant(RingBufferTree(logRingBuffer, crashReporter, indianClock))
        } else {
            Timber.plant(ProductionLoggingTree(crashReporter))
        }
    }
}
