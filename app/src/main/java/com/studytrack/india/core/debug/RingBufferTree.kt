package com.studytrack.india.core.debug

import android.util.Log
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.core.util.IstFormatters
import timber.log.Timber

class RingBufferTree(
    private val ringBuffer: LogRingBuffer,
    private val crashReporter: CrashReporter,
    private val clock: IndianClock
) : Timber.DebugTree() {

    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        super.log(priority, tag, message, t)

        val ts = clock.currentDateTime().format(IstFormatters.DATETIME_DISPLAY)
        val level = when (priority) {
            Log.VERBOSE -> "V"; Log.DEBUG -> "D"; Log.INFO -> "I"
            Log.WARN -> "W"; Log.ERROR -> "E"; Log.ASSERT -> "A"; else -> "?"
        }
        ringBuffer.add("$ts $level/${tag ?: "App"}: $message")

        if (priority >= Log.ERROR) {
            crashReporter.recordError(tag, message, t)
        }
    }
}
