package com.studytrack.india.core.util

import com.studytrack.india.core.model.ExportType
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class ExportNamerTest {

    private val clock = IndianClock()
    private val namer = ExportNamer(clock)

    @Test
    fun `ATTENDANCE_PDF produces today date with pdf extension`() {
        val today = clock.today()
        val name = namer.name(ExportType.ATTENDANCE_PDF)
        assertEquals("studytrack-attendance-summary-$today.pdf", name)
    }

    @Test
    fun `ATTENDANCE_CSV with range uses start_to_end format`() {
        val start = LocalDate.of(2026, 1, 1)
        val end = LocalDate.of(2026, 5, 31)
        val name = namer.name(ExportType.ATTENDANCE_CSV, start, end)
        assertEquals("studytrack-attendance-records-2026-01-01_to_2026-05-31.csv", name)
    }

    @Test
    fun `STUDY_SESSION_CSV with range`() {
        val start = LocalDate.of(2026, 3, 10)
        val end = LocalDate.of(2026, 3, 20)
        val name = namer.name(ExportType.STUDY_SESSION_CSV, start, end)
        assertEquals("studytrack-study-sessions-2026-03-10_to_2026-03-20.csv", name)
    }

    @Test
    fun `LOGBOOK_CSV with range`() {
        val start = LocalDate.of(2026, 1, 1)
        val end = LocalDate.of(2026, 12, 31)
        val name = namer.name(ExportType.LOGBOOK_CSV, start, end)
        assertEquals("studytrack-logbook-2026-01-01_to_2026-12-31.csv", name)
    }

    @Test
    fun `SUBJECT_CSV uses today date with csv extension`() {
        val today = clock.today()
        val name = namer.name(ExportType.SUBJECT_CSV)
        assertEquals("studytrack-subjects-$today.csv", name)
    }

    @Test
    fun `CSV without range falls back to today for both bounds`() {
        val today = clock.today()
        val name = namer.name(ExportType.ATTENDANCE_CSV)
        assertEquals("studytrack-attendance-records-${today}_to_${today}.csv", name)
    }
}
