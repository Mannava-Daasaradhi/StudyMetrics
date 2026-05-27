package com.studytrack.india.domain.usecase.export

import com.studytrack.india.core.util.CsvExporter
import com.studytrack.india.core.util.ExportNamer
import com.studytrack.india.core.util.ExportPaths
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.model.StudySession
import com.studytrack.india.domain.model.Subject
import com.studytrack.india.domain.repository.StudySessionRepository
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

class GenerateStudySessionCsvUseCaseTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val clock = IndianClock()
    private val today = clock.today()

    private fun buildUseCase(sessions: List<StudySession> = emptyList()): GenerateStudySessionCsvUseCase =
        GenerateStudySessionCsvUseCase(
            sessionRepo = buildSessionRepo(sessions),
            subjectRepo = buildEmptySubjectRepo(),
            csvExporter = CsvExporter(NoOpCrashReporter),
            exportPaths = ExportPaths(tempFolder.root),
            exportNamer = ExportNamer(clock),
            clock = clock,
            crashReporter = NoOpCrashReporter,
            io = UnconfinedTestDispatcher()
        )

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
    fun `returns NoData when no sessions in range`() = runTest {
        val result = buildUseCase(sessions = emptyList()).invoke(today.minusDays(7), today)
        assertTrue(result is ExportResult.NoData)
    }

    @Test
    fun `returns Success with file when sessions exist`() = runTest {
        val startMs = today.minusDays(1).atStartOfDay(IndianClock.ZONE).toInstant().toEpochMilli()
        val endMs = today.atStartOfDay(IndianClock.ZONE).toInstant().toEpochMilli()
        val session = buildSession(startMs, endMs)
        val result = buildUseCase(listOf(session)).invoke(today.minusDays(1), today)
        assertTrue(result is ExportResult.Success)
        assertTrue(File((result as ExportResult.Success).file.absolutePath).exists())
    }

    // ── Fakes ─────────────────────────────────────────────────────────────────

    private fun buildSession(startMs: Long, endMs: Long) = StudySession(
        id = 1L, subjectId = null, startTimeMs = startMs, endTimeMs = endMs,
        pauseAccumulatedMs = 0L, notes = "", createdAt = 0L, updatedAt = 0L
    )

    private fun buildSessionRepo(sessions: List<StudySession>): StudySessionRepository =
        object : StudySessionRepository {
            override suspend fun getById(id: Long): StudySession? = null
            override fun observeById(id: Long): Flow<StudySession?> = flowOf(null)
            override suspend fun getActive(): StudySession? = null
            override fun observeActive(): Flow<StudySession?> = flowOf(null)
            override fun observeInRange(fromMs: Long, toMs: Long): Flow<List<StudySession>> = flowOf(sessions)
            override fun observeBySubject(subjectId: Long?): Flow<List<StudySession>> = flowOf(emptyList())
            override fun observeActiveMillisInRange(fromMs: Long, toMs: Long): Flow<Long> = flowOf(0L)
            override fun observeActiveMillisForSubject(subjectId: Long): Flow<Long> = flowOf(0L)
            override suspend fun insert(session: StudySession): Long = 0L
            override suspend fun update(session: StudySession) = Unit
            override suspend fun deleteById(id: Long): Int = 0
            override suspend fun deleteAll() = Unit
            override fun observeAll(): Flow<List<StudySession>> = flowOf(emptyList())
            override suspend fun replaceAll(items: List<StudySession>) = Unit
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
}
