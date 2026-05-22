package com.studytrack.india.core.debug

import android.util.Log
import timber.log.Timber

class ProductionLoggingTree(
    private val crashReporter: CrashReporter
) : Timber.Tree() {

    override fun isLoggable(tag: String?, priority: Int): Boolean = priority >= Log.WARN

    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        crashReporter.recordError(tag, message, t)
    }
}
