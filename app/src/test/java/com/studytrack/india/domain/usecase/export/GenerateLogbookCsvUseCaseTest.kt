package com.studytrack.india.domain.usecase.export

import com.studytrack.india.core.model.CaseType
import com.studytrack.india.core.model.LogEntryType
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.core.util.CsvExporter
import com.studytrack.india.core.util.ExportNamer
import com.studytrack.india.core.util.ExportPaths
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.model.AppSettings
import com.studytrack.india.domain.model.LogbookEntry
import com.studytrack.india.domain.model.LogbookFilter
import com.studytrack.india.domain.model.Subject
import com.studytrack.india.domain.repository.AppSettingsRepository
import com.studytrack.india.domain.repository.LogbookEntryRepository
import com.studytrack.india.domain.repository.SubjectRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.time.LocalDate

class GenerateLogbookCsvUseCaseTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val clock = IndianClock()
    private val today = clock.today()

    private fun buildUseCase(
        profile: StudentProfile = StudentProfile.MEDICAL,
        entries: List<LogbookEntry> = emptyList()
    ): GenerateLogbookCsvUseCase =
        GenerateLogbookCsvUseCase(
            logbookRepo = buildLogbookRepo(entries),
            subjectRepo = buildEmptySubjectRepo(),
            appSettings = buildSettingsRepo(profile),
            csvExporter = CsvExporter(NoOpCrashReporter),
            exportPaths = ExportPaths(tempFolder.root),
            exportNamer = ExportNamer(clock),
            clock = clock,
            crashReporter = NoOpCrashReporter,
            io = UnconfinedTestDispatcher()
        )

    @Test
    fun `returns NotMedical for engineering profile`() = runTest {
        val result = buildUseCase(profile = StudentProfile.ENGINEERING).invoke(
            today.minusDays(7), today
        )
        assertTrue(result is ExportResult.NotMedical)
    }

    @Test
    fun `returns InvalidRange when start is after end`() = runTest {
        val result = buildUseCase().invoke(today, today.minusDays(1))
        assertTrue(result is ExportResult.InvalidRange)
    }

    @Test
    fun `returns InvalidRange when end is in the future`() = runTest {
        val result = buildUseCase().invoke(today, today.plusDays(1))
        assertTrue(result is ExportResult.InvalidRange)
    }

    @Test
    fun `returns NoData when no entries in range`() = runTest {
        val result = buildUseCase(entries = emptyList()).invoke(today.minusDays(7), today)
        assertTrue(result is ExportResult.NoData)
    }

    @Test
    fun `returns Success with file for medical profile with entries`() = runTest {
        val entry = buildLogbookEntry(today)
        val result = buildUseCase(entries = listOf(entry)).invoke(today.minusDays(1), today)
        assertTrue(result is ExportResult.Success)
        assertTrue(File((result as ExportResult.Success).file.absolutePath).exists())
    }

    // ── Fakes ─────────────────────────────────────────────────────────────────

    private fun buildLogbookEntry(date: LocalDate) = LogbookEntry(
        id = 1L, subjectId = 1L, date = date,
        logEntryType = LogEntryType.CASE, caseType = CaseType.OPD,
        patientInitials = "AB", diagnosis = "Fever", procedureName = "",
        caseNotes = "", facultyName = "Dr. X", photoAbsolutePath = null,
        createdAt = 0L, updatedAt = 0L
    )

    private fun buildLogbookRepo(entries: List<LogbookEntry>): LogbookEntryRepository =
        object : LogbookEntryRepository {
            override suspend fun getById(id: Long): LogbookEntry? = null
            override fun observeById(id: Long): Flow<LogbookEntry?> = flowOf(null)
            override fun observeBySubject(subjectId: Long): Flow<List<LogbookEntry>> = flowOf(emptyList())
            override fun observeAll(): Flow<List<LogbookEntry>> = flowOf(entries)
            override fun observeInRange(start: LocalDate, end: LocalDate): Flow<List<LogbookEntry>> = flowOf(entries)
            override fun observeFiltered(filter: LogbookFilter): Flow<List<LogbookEntry>> = flowOf(emptyList())
            override fun observeCountBySubject(subjectId: Long): Flow<Int> = flowOf(0)
            override suspend fun insert(entry: LogbookEntry): Long = 0L
            override suspend fun update(entry: LogbookEntry) = Unit
            override suspend fun deleteById(id: Long): Int = 0
            override suspend fun deleteBySubject(subjectId: Long): Int = 0
            override suspend fun deleteAll() = Unit
            override suspend fun getAllPhotoAbsolutePaths(): List<String> = emptyList()
            override suspend fun replaceAll(items: List<LogbookEntry>) = Unit
        }

    private fun buildEmptySubjectRepo(): SubjectRepository =
        object : SubjectRepository {
            override fun observeByPeriod(periodId: Long): Flow<List<Subject>> = flowOf(emptyList())
            override fun observeAll(): Flow<List<Subject>> = flowOf(emptyList())
            override fun observeById(id: Long): Flow<Subject?> = flowOf(null)
            override suspend fun getById(id: Long): Subject? = null
            override suspend fun create(subject: Subject): Long = 0L
            override suspend fun update(subject: Subject) = Unit
            override suspend fun deleteById(id: Long): Int = 0
            override suspend fun deleteByPeriod(periodId: Long): Int = 0
            override fun observeCountByPeriod(periodId: Long): Flow<Int> = flowOf(0)
            override suspend fun deleteAll() = Unit
            override suspend fun replaceAll(items: List<Subject>) = Unit
        }

    private fun buildSettingsRepo(profile: StudentProfile): AppSettingsRepository =
        object : AppSettingsRepository {
            private val settings = AppSettings.defaults(profile, "Test")
            override fun observe(): Flow<AppSettings?> = flowOf(settings)
            override suspend fun getOnce(): AppSettings? = settings
            override suspend fun create(initial: AppSettings) = Unit
            override suspend fun updateStudentProfile(profile: StudentProfile) = Unit
            override suspend fun updateStudentName(name: String) = Unit
            override suspend fun updateAttendanceThreshold(threshold: Float) = Unit
            override suspend fun updateMaxCondonationPercent(percent: Float) = Unit
            override suspend fun updateGeofenceRadius(radius: Int) = Unit
            override suspend fun updateNotificationPreferences(c: Boolean, a: Boolean, cl: Boolean, ia: Boolean) = Unit
            override suspend fun updateActivePeriodId(periodId: Long) = Unit
            override suspend fun markHolidaysSeeded() = Unit
            override suspend fun dismissBatteryPrompt() = Unit
            override suspend fun setAttendancePromptEnabled(enabled: Boolean) = Unit
            override suspend fun setClassReminderEnabled(enabled: Boolean) = Unit
            override suspend fun setDailyAttendanceAlertEnabled(enabled: Boolean) = Unit
            override suspend fun setClinicalPostingReminderEnabled(enabled: Boolean) = Unit
            override suspend fun setIaCountdownEnabled(enabled: Boolean) = Unit
            override suspend fun replace(settings: AppSettings) = Unit
            override suspend fun reset() = Unit
        }
}
