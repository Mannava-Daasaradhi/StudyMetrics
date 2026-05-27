package com.studytrack.india.domain.usecase.export

import com.studytrack.india.core.model.AttendanceStatus
import com.studytrack.india.core.model.MarkedSource
import com.studytrack.india.core.util.CsvExporter
import com.studytrack.india.core.util.ExportNamer
import com.studytrack.india.core.util.ExportPaths
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.model.AttendanceRecord
import com.studytrack.india.domain.model.ClassSlot
import com.studytrack.india.domain.model.ClinicalPosting
import com.studytrack.india.domain.model.Subject
import com.studytrack.india.domain.repository.AttendanceRecordRepository
import com.studytrack.india.domain.repository.ClassSlotRepository
import com.studytrack.india.domain.repository.ClinicalPostingRepository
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
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

class GenerateAttendanceCsvUseCaseTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val clock = IndianClock()
    private val today = clock.today()

    private fun buildUseCase(records: List<AttendanceRecord> = emptyList()): GenerateAttendanceCsvUseCase {
        val exportPaths = ExportPaths(tempFolder.root)
        val csvExporter = CsvExporter(NoOpCrashReporter)
        return GenerateAttendanceCsvUseCase(
            attendanceRepo = buildAttendanceRepo(records),
            subjectRepo = buildEmptySubjectRepo(),
            slotRepo = buildEmptySlotRepo(),
            postingRepo = buildEmptyPostingRepo(),
            csvExporter = csvExporter,
            exportPaths = exportPaths,
            exportNamer = ExportNamer(clock),
            clock = clock,
            crashReporter = NoOpCrashReporter,
            io = UnconfinedTestDispatcher()
        )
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
    fun `returns NoData when no records in range`() = runTest {
        val result = buildUseCase(emptyList()).invoke(today.minusDays(7), today)
        assertTrue(result is ExportResult.NoData)
    }

    @Test
    fun `returns Success with file when records exist`() = runTest {
        val record = buildRecord(today)
        val result = buildUseCase(listOf(record)).invoke(today.minusDays(1), today)
        assertTrue(result is ExportResult.Success)
        assertTrue(File((result as ExportResult.Success).file.absolutePath).exists())
    }

    // ── Fakes ─────────────────────────────────────────────────────────────────

    private fun buildRecord(date: LocalDate) = AttendanceRecord(
        id = 1L, subjectId = 1L, date = date, slotId = null, postingId = null,
        status = AttendanceStatus.PRESENT, hoursAttended = null,
        markedAt = 0L, markedSource = MarkedSource.MANUAL, notes = null, createdAt = 0L
    )

    private fun buildAttendanceRepo(records: List<AttendanceRecord>): AttendanceRecordRepository =
        object : AttendanceRecordRepository {
            override fun observeBySubject(subjectId: Long): Flow<List<AttendanceRecord>> = flowOf(emptyList())
            override fun observeInRange(start: LocalDate, end: LocalDate): Flow<List<AttendanceRecord>> = flowOf(records)
            override fun observeBySubjectInRange(subjectId: Long, startInclusive: LocalDate, endInclusive: LocalDate): Flow<List<AttendanceRecord>> = flowOf(emptyList())
            override suspend fun getBySubjectInRange(subjectId: Long, startInclusive: LocalDate, endInclusive: LocalDate): List<AttendanceRecord> = emptyList()
            override fun observeByDay(date: LocalDate): Flow<List<AttendanceRecord>> = flowOf(emptyList())
            override fun observeById(id: Long): Flow<AttendanceRecord?> = flowOf(null)
            override suspend fun getById(id: Long): AttendanceRecord? = null
            override suspend fun findExisting(subjectId: Long, date: LocalDate, slotId: Long?, postingId: Long?): AttendanceRecord? = null
            override suspend fun create(record: AttendanceRecord): Long = 0L
            override suspend fun update(record: AttendanceRecord) = Unit
            override suspend fun deleteById(id: Long): Int = 0
            override suspend fun deleteBySubject(subjectId: Long): Int = 0
            override suspend fun deleteAll() = Unit
            override fun observeCountBySubject(subjectId: Long): Flow<Int> = flowOf(0)
            override fun observeAll(): Flow<List<AttendanceRecord>> = flowOf(emptyList())
            override suspend fun replaceAll(items: List<AttendanceRecord>) = Unit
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

    private fun buildEmptySlotRepo(): ClassSlotRepository =
        object : ClassSlotRepository {
            override fun observeBySubject(subjectId: Long): Flow<List<ClassSlot>> = flowOf(emptyList())
            override fun observeAll(): Flow<List<ClassSlot>> = flowOf(emptyList())
            override fun observeById(id: Long): Flow<ClassSlot?> = flowOf(null)
            override suspend fun getById(id: Long): ClassSlot? = null
            override fun observeByDay(dayOfWeek: DayOfWeek): Flow<List<ClassSlot>> = flowOf(emptyList())
            override fun observeCountBySubject(subjectId: Long): Flow<Int> = flowOf(0)
            override suspend fun create(slot: ClassSlot): Long = 0L
            override suspend fun update(slot: ClassSlot) = Unit
            override suspend fun deleteById(id: Long): Int = 0
            override suspend fun deleteBySubject(subjectId: Long): Int = 0
            override suspend fun deleteAll() = Unit
            override suspend fun replaceAll(items: List<ClassSlot>) = Unit
        }

    private fun buildEmptyPostingRepo(): ClinicalPostingRepository =
        object : ClinicalPostingRepository {
            override fun observeBySubject(subjectId: Long): Flow<List<ClinicalPosting>> = flowOf(emptyList())
            override fun observeAll(): Flow<List<ClinicalPosting>> = flowOf(emptyList())
            override fun observeById(id: Long): Flow<ClinicalPosting?> = flowOf(null)
            override suspend fun getById(id: Long): ClinicalPosting? = null
            override fun observeCountBySubject(subjectId: Long): Flow<Int> = flowOf(0)
            override suspend fun create(posting: ClinicalPosting): Long = 0L
            override suspend fun update(posting: ClinicalPosting) = Unit
            override suspend fun deleteById(id: Long): Int = 0
            override suspend fun deleteBySubject(subjectId: Long): Int = 0
            override suspend fun deleteAll() = Unit
            override suspend fun replaceAll(items: List<ClinicalPosting>) = Unit
        }
}
