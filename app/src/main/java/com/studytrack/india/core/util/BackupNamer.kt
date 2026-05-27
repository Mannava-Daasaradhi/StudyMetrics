package com.studytrack.india.core.util

import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupNamer @Inject constructor(
    private val clock: IndianClock
) {
    /** studytrack-backup-2026-05-23-1430.zip */
    fun name(): String {
        val ts = clock.now().format(FMT)
        return "studytrack-backup-$ts.zip"
    }

    companion object {
        private val FMT: DateTimeFormatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmm", Locale.ENGLISH)
    }
}
