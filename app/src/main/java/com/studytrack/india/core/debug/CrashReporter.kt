package com.studytrack.india.core.debug

import android.content.Context
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.core.util.IstFormatters
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CrashReporter @Inject constructor(
    @ApplicationContext private val context: Context,
    private val clock: IndianClock
) {
    private val crashDir: File by lazy {
        File(context.filesDir, DIR_NAME).apply { mkdirs() }
    }

    fun recordCrash(throwable: Throwable, contextMsg: String? = null) {
        safe {
            val today = clock.today()
            val file = File(crashDir, "${today.format(IstFormatters.DATE_ISO)}.log")
            file.appendText(buildEntry("CRASH", throwable, contextMsg))
            rotateOldLogs()
        }
    }

    fun recordError(tag: String?, message: String, throwable: Throwable?) {
        safe {
            val today = clock.today()
            val file = File(crashDir, "${today.format(IstFormatters.DATE_ISO)}.log")
            file.appendText(buildEntry("ERROR", throwable, "[$tag] $message"))
            rotateOldLogs()
        }
    }

    fun installUncaughtHandler() {
        val original = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { t, e ->
            recordCrash(e, "Uncaught in thread ${t.name}")
            original?.uncaughtException(t, e)
        }
    }

    fun listLogFiles(): List<File> =
        crashDir.listFiles()?.sortedByDescending { it.lastModified() } ?: emptyList()

    fun readLogFile(name: String): String? = safe { File(crashDir, name).takeIf { it.exists() }?.readText() }

    fun clearAllLogs() {
        safe { crashDir.listFiles()?.forEach { it.delete() } }
    }

    private fun buildEntry(level: String, t: Throwable?, ctx: String?): String {
        val sw = StringWriter()
        t?.printStackTrace(PrintWriter(sw))
        val timestamp = clock.currentDateTime().format(IstFormatters.DATETIME_DISPLAY)
        return buildString {
            appendLine("============================")
            appendLine("$timestamp [$level]")
            if (ctx != null) appendLine("Context: $ctx")
            appendLine("----------------------------")
            if (t != null) appendLine(sw.toString())
            appendLine()
        }
    }

    private fun rotateOldLogs() {
        val cutoffMillis = clock.toEpochMillis(clock.today().minusDays(RETENTION_DAYS.toLong()))
        crashDir.listFiles()?.filter { it.lastModified() < cutoffMillis }?.forEach { it.delete() }
    }

    private inline fun <T> safe(block: () -> T): T? = try { block() } catch (_: Throwable) { null }

    companion object {
        const val DIR_NAME: String = "crash_logs"
        const val RETENTION_DAYS: Int = 7
    }
}
