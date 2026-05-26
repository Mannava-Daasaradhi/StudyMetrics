package com.studytrack.india

import android.app.Application
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.debug.LogRingBuffer
import com.studytrack.india.core.debug.ProductionLoggingTree
import com.studytrack.india.core.debug.RingBufferTree
import com.studytrack.india.core.debug.StrictModeInitializer
import com.studytrack.india.core.util.ApplicationScope
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.usecase.geofence.RegisterAllGeofencesUseCase
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltAndroidApp
class StudyTrackApp : Application() {

    @Inject lateinit var crashReporter: CrashReporter
    @Inject lateinit var logRingBuffer: LogRingBuffer
    @Inject lateinit var indianClock: IndianClock
    @Inject lateinit var registerAllGeofences: RegisterAllGeofencesUseCase
    @Inject @ApplicationScope lateinit var appScope: CoroutineScope

    override fun onCreate() {
        super.onCreate()
        installLogging()
        crashReporter.installUncaughtHandler()
        if (BuildConfig.DEBUG) {
            StrictModeInitializer.install()
        }
        appScope.launch {
            try {
                val r = registerAllGeofences()
                Timber.i("Startup geofence registration: $r")
            } catch (t: Throwable) {
                crashReporter.recordCrash(t, "StudyTrackApp.onCreate.registerAllGeofences")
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
