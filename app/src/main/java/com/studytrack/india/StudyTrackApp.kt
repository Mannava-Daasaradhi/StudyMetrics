package com.studytrack.india

import android.app.Application
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.debug.LogRingBuffer
import com.studytrack.india.core.debug.ProductionLoggingTree
import com.studytrack.india.core.debug.RingBufferTree
import com.studytrack.india.core.debug.StrictModeInitializer
import com.studytrack.india.core.util.IndianClock
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber
import javax.inject.Inject

@HiltAndroidApp
class StudyTrackApp : Application() {

    @Inject lateinit var crashReporter: CrashReporter
    @Inject lateinit var logRingBuffer: LogRingBuffer
    @Inject lateinit var indianClock: IndianClock

    override fun onCreate() {
        super.onCreate()
        installLogging()
        crashReporter.installUncaughtHandler()
        if (BuildConfig.DEBUG) {
            StrictModeInitializer.install()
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
