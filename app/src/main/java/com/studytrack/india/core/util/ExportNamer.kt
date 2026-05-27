package com.studytrack.india.core.util

import com.studytrack.india.core.model.ExportType
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExportNamer @Inject constructor(
    private val clock: IndianClock
) {

    fun name(
        type: ExportType,
        rangeStart: LocalDate? = null,
        rangeEnd: LocalDate? = null
    ): String {
        val today = clock.today().format(ISO_DATE)
        return when (type) {
            ExportType.ATTENDANCE_PDF ->
                "studytrack-attendance-summary-$today.${type.fileExtension}"
            ExportType.ATTENDANCE_CSV -> rangeName(
                "attendance-records", rangeStart, rangeEnd, today, type.fileExtension
            )
            ExportType.STUDY_SESSION_CSV -> rangeName(
                "study-sessions", rangeStart, rangeEnd, today, type.fileExtension
            )
            ExportType.LOGBOOK_CSV -> rangeName(
                "logbook", rangeStart, rangeEnd, today, type.fileExtension
            )
            ExportType.SUBJECT_CSV ->
                "studytrack-subjects-$today.${type.fileExtension}"
        }
    }

    private fun rangeName(
        kind: String,
        start: LocalDate?,
        end: LocalDate?,
        today: String,
        ext: String
    ): String {
        val s = start?.format(ISO_DATE) ?: today
        val e = end?.format(ISO_DATE) ?: today
        return "studytrack-$kind-$s${"_to_"}$e.$ext"
    }

    companion object {
        private val ISO_DATE: DateTimeFormatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd")
    }
}
