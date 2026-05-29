package com.studytrack.india.domain.usecase.home

import com.studytrack.india.core.model.AttendanceStatus
import com.studytrack.india.core.model.ScheduleSlotStatus
import com.studytrack.india.core.model.SessionType
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.model.AcademicPeriod
import com.studytrack.india.domain.model.AppSettings
import com.studytrack.india.domain.model.AttendanceRecord
import com.studytrack.india.domain.model.ClassSlot
import com.studytrack.india.domain.model.Subject
import com.studytrack.india.domain.repository.AcademicPeriodRepository
import com.studytrack.india.domain.repository.AppSettingsRepository
import com.studytrack.india.domain.repository.AttendanceRecordRepository
import com.studytrack.india.domain.repository.ClassSlotRepository
import com.studytrack.india.domain.repository.HolidayRepository
import com.studytrack.india.domain.repository.SubjectRepository
import com.studytrack.india.domain.usecase.holiday.IsHolidayUseCase
import com.studytrack.india.domain.usecase.period.GetActivePeriodUseCase
import com.studytrack.india.domain.usecase.subject.GetAllSubjectsForActivePeriodUseCase
import com.studytrack.india.domain.model.Holiday
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

class ObserveTodayScheduleUseCaseTest {

    private val activePeriodId = 1L
    private val today = IndianClock().today()

    private fun buildFakeSettingsRepo(): AppSettingsRepository =
        object : AppSettingsRepository {
            override fun observe(): Flow<AppSettings?> =
                flowOf(AppSettings.defaults(StudentProfile.ENGINEERING, "T").copy(activeAcademicPeriodId = activePeriodId))
            override suspend fun getOnce(): AppSettings? =
                AppSettings.defaults(StudentProfile.ENGINEERING, "T").copy(activeAcademicPeriodId = activePeriodId)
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

    private fun buildFakePeriodRepo(): AcademicPeriodRepository =
        object : AcademicPeriodRepository {
            override fun observeAll(): Flow<List<AcademicPeriod>> = flowOf(emptyList())
            override fun observeByProfile(profileType: StudentProfile): Flow<List<AcademicPeriod>> = flowOf(emptyList())
            override fun observeById(id: Long): Flow<AcademicPeriod?> = flowOf(
                AcademicPeriod(activePeriodId, "Sem 1", today.minusDays(30), today.plusDays(150), StudentProfile.ENGINEERING, null, 0L)
            )
            override suspend fun getById(id: Long): AcademicPeriod? = null
            override suspend fun create(period: AcademicPeriod): Long = 0L
            override suspend fun update(period: AcademicPeriod) = Unit
            override suspend fun deleteById(id: Long): Int = 0
            override suspend fun count(): Int = 1
            override suspend fun deleteAll() = Unit
            override suspend fun replaceAll(items: List<AcademicPeriod>) = Unit
        }

    private fun buildFakeSubjectRepo(subjects: List<Subject>): SubjectRepository =
        object : SubjectRepository {
            override fun observeByPeriod(periodId: Long): Flow<List<Subject>> = flowOf(subjects)
            override fun observeAll(): Flow<List<Subject>> = flowOf(subjects)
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

    private fun buildFakeSlotRepo(slots: List<ClassSlot>): ClassSlotRepository =
        object : ClassSlotRepository {
            override fun observeBySubject(subjectId: Long): Flow<List<ClassSlot>> = flowOf(slots.filter { it.subjectId == subjectId })
            override fun observeAll(): Flow<List<ClassSlot>> = flowOf(slots)
            override fun observeById(id: Long): Flow<ClassSlot?> = flowOf(null)
            override suspend fun getById(id: Long): ClassSlot? = null
            override fun observeByDay(dayOfWeek: DayOfWeek): Flow<List<ClassSlot>> = flowOf(slots.filter { it.dayOfWeek == dayOfWeek })
            override fun observeCountBySubject(subjectId: Long): Flow<Int> = flowOf(0)
            override suspend fun create(slot: ClassSlot): Long = 0L
            override suspend fun update(slot: ClassSlot) = Unit
            override suspend fun deleteById(id: Long): Int = 0
            override suspend fun deleteBySubject(subjectId: Long): Int = 0
            override suspend fun deleteAll() = Unit
            override suspend fun replaceAll(items: List<ClassSlot>) = Unit
        }

    private fun buildFakeAttendanceRepo(existingRecord: AttendanceRecord?): AttendanceRecordRepository =
        object : AttendanceRecordRepository {
            override fun observeBySubject(subjectId: Long): Flow<List<AttendanceRecord>> = flowOf(emptyList())
            override fun observeInRange(start: LocalDate, end: LocalDate): Flow<List<AttendanceRecord>> = flowOf(emptyList())
            override fun observeBySubjectInRange(subjectId: Long, startInclusive: LocalDate, endInclusive: LocalDate): Flow<List<AttendanceRecord>> = flowOf(emptyList())
            override suspend fun getBySubjectInRange(subjectId: Long, startInclusive: LocalDate, endInclusive: LocalDate): List<AttendanceRecord> = emptyList()
            override fun observeByDay(date: LocalDate): Flow<List<AttendanceRecord>> = flowOf(listOfNotNull(existingRecord))
            override fun observeById(id: Long): Flow<AttendanceRecord?> = flowOf(null)
            override suspend fun getById(id: Long): AttendanceRecord? = null
            override suspend fun findExisting(subjectId: Long, date: LocalDate, slotId: Long?, postingId: Long?): AttendanceRecord? = existingRecord
            override suspend fun create(record: AttendanceRecord): Long = 0L
            override suspend fun update(record: AttendanceRecord) = Unit
            override suspend fun deleteById(id: Long): Int = 0
            override suspend fun deleteBySubject(subjectId: Long): Int = 0
            override suspend fun deleteAll() = Unit
            override fun observeCountBySubject(subjectId: Long): Flow<Int> = flowOf(0)
            override fun observeAll(): Flow<List<AttendanceRecord>> = flowOf(emptyList())
            override suspend fun replaceAll(items: List<AttendanceRecord>) = Unit
        }

    private fun buildFakeHolidayRepo(isHoliday: Boolean): HolidayRepository =
        object : HolidayRepository {
            override fun observeAll(): Flow<List<Holiday>> = flowOf(emptyList())
            override fun observeInRange(startInclusive: LocalDate, endInclusive: LocalDate): Flow<List<Holiday>> = flowOf(emptyList())
            override suspend fun getById(id: Long): Holiday? = null
            override suspend fun isHoliday(date: LocalDate): Boolean = isHoliday
            override fun observeIsHoliday(date: LocalDate): Flow<Boolean> = flowOf(isHoliday)
            override suspend fun add(holiday: Holiday): Long = 0L
            override suspend fun addAll(holidays: List<Holiday>): List<Long> = emptyList()
            override suspend fun update(holiday: Holiday) = Unit
            override suspend fun deleteById(id: Long): Int = 0
            override suspend fun deleteAll() = Unit
            override suspend fun count(): Int = 0
            override suspend fun replaceAll(items: List<Holiday>) = Unit
        }

    private fun buildSubject(id: Long) = Subject(
        id = id, academicPeriodId = activePeriodId, name = "Sub $id", code = "S$id",
        subjectType = null, classType = null, credits = 3, subjectColor = 0,
        teacherName = null, department = null, minPostingHours = null,
        internalAssessmentDate1 = null, internalAssessmentDate2 = null, createdAt = 0L
    )

    private fun buildSlot(id: Long, subjectId: Long, day: DayOfWeek, start: LocalTime) = ClassSlot(
        id = id, subjectId = subjectId, dayOfWeek = day, startTime = start,
        endTime = start.plusHours(1), roomNumber = null, sessionType = SessionType.REGULAR, createdAt = 0L
    )

    private fun buildRecord(subjectId: Long, status: AttendanceStatus) = AttendanceRecord(
        id = 1L, subjectId = subjectId, date = today, slotId = 1L, postingId = null,
        status = status, hoursAttended = null, markedAt = 0L,
        markedSource = com.studytrack.india.core.model.MarkedSource.MANUAL,
        notes = null, createdAt = 0L
    )

    private fun buildUseCase(
        subjects: List<Subject>,
        slots: List<ClassSlot>,
        existingRecord: AttendanceRecord? = null,
        isHoliday: Boolean = false
    ): ObserveTodayScheduleUseCase {
        val periodRepo = buildFakePeriodRepo()
        val settingsRepo = buildFakeSettingsRepo()
        val subjectRepo = buildFakeSubjectRepo(subjects)
        val slotRepo = buildFakeSlotRepo(slots)
        val attendanceRepo = buildFakeAttendanceRepo(existingRecord)
        val holidayRepo = buildFakeHolidayRepo(isHoliday)
        val getActivePeriod = GetActivePeriodUseCase(periodRepo, settingsRepo)
        val getActiveSubjects = GetAllSubjectsForActivePeriodUseCase(getActivePeriod, subjectRepo)
        val isHolidayUseCase = IsHolidayUseCase(holidayRepo)
        val clock = IndianClock()
        return ObserveTodayScheduleUseCase(getActiveSubjects, slotRepo, subjectRepo, attendanceRepo, isHolidayUseCase, clock)
    }

    @Test
    fun `slot on today is returned`() = runTest {
        val subject = buildSubject(1L)
        val slot = buildSlot(1L, 1L, today.dayOfWeek, LocalTime.of(9, 0))
        val useCase = buildUseCase(listOf(subject), listOf(slot))

        val result = useCase().first()

        assertEquals(1, result.size)
        assertEquals(slot.id, result[0].slot.id)
    }

    @Test
    fun `slot on a different day is filtered out`() = runTest {
        val subject = buildSubject(1L)
        val otherDay = today.dayOfWeek.plus(1)
        val slot = buildSlot(1L, 1L, otherDay, LocalTime.of(9, 0))
        val useCase = buildUseCase(listOf(subject), listOf(slot))

        val result = useCase().first()

        assertTrue(result.isEmpty())
    }

    @Test
    fun `holiday flag is propagated to all items`() = runTest {
        val subject = buildSubject(1L)
        val slot = buildSlot(1L, 1L, today.dayOfWeek, LocalTime.of(9, 0))
        val useCase = buildUseCase(listOf(subject), listOf(slot), isHoliday = true)

        val result = useCase().first()

        assertEquals(1, result.size)
        assertTrue(result[0].isHoliday)
        assertEquals(ScheduleSlotStatus.HOLIDAY, result[0].displayStatus)
    }

    @Test
    fun `present attendance status is reflected in displayStatus`() = runTest {
        val subject = buildSubject(1L)
        val slot = buildSlot(1L, 1L, today.dayOfWeek, LocalTime.of(9, 0))
        val record = buildRecord(1L, AttendanceStatus.PRESENT)
        val useCase = buildUseCase(listOf(subject), listOf(slot), existingRecord = record)

        val result = useCase().first()

        assertEquals(1, result.size)
        assertEquals(ScheduleSlotStatus.MARKED_PRESENT, result[0].displayStatus)
    }

    @Test
    fun `absent attendance status is reflected in displayStatus`() = runTest {
        val subject = buildSubject(1L)
        val slot = buildSlot(1L, 1L, today.dayOfWeek, LocalTime.of(9, 0))
        val record = buildRecord(1L, AttendanceStatus.ABSENT)
        val useCase = buildUseCase(listOf(subject), listOf(slot), existingRecord = record)

        val result = useCase().first()

        assertEquals(ScheduleSlotStatus.MARKED_ABSENT, result[0].displayStatus)
    }

    @Test
    fun `slots are sorted ascending by start time`() = runTest {
        val subject = buildSubject(1L)
        val slot1 = buildSlot(1L, 1L, today.dayOfWeek, LocalTime.of(14, 0))
        val slot2 = buildSlot(2L, 1L, today.dayOfWeek, LocalTime.of(9, 0))
        val slot3 = buildSlot(3L, 1L, today.dayOfWeek, LocalTime.of(11, 30))
        val useCase = buildUseCase(listOf(subject), listOf(slot1, slot2, slot3))

        val result = useCase().first()

        assertEquals(3, result.size)
        assertTrue(result[0].slot.startTime <= result[1].slot.startTime)
        assertTrue(result[1].slot.startTime <= result[2].slot.startTime)
    }
}
