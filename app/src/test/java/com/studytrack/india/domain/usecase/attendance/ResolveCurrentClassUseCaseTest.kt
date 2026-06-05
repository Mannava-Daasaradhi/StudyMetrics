package com.studytrack.india.domain.usecase.attendance

import com.studytrack.india.core.model.SessionType
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.model.AcademicPeriod
import com.studytrack.india.domain.model.AppSettings
import com.studytrack.india.domain.model.ClassSlot
import com.studytrack.india.domain.model.Subject
import com.studytrack.india.domain.repository.AcademicPeriodRepository
import com.studytrack.india.domain.repository.AppSettingsRepository
import com.studytrack.india.domain.repository.ClassSlotRepository
import com.studytrack.india.domain.repository.HolidayRepository
import com.studytrack.india.domain.repository.SubjectRepository
import com.studytrack.india.domain.model.Holiday
import com.studytrack.india.domain.usecase.holiday.IsHolidayUseCase
import com.studytrack.india.domain.usecase.period.GetActivePeriodUseCase
import com.studytrack.india.domain.usecase.subject.GetAllSubjectsForActivePeriodUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class ResolveCurrentClassUseCaseTest {

    private val activePeriodId = 1L
    // Fixed clock (Thu 2026-01-15 10:00 IST) so time-window resolution is deterministic, not wall-clock dependent.
    private val clock = IndianClock(
        Clock.fixed(
            LocalDateTime.of(2026, 1, 15, 10, 0).atZone(IndianClock.ZONE).toInstant(),
            IndianClock.ZONE
        )
    )
    private val today = clock.today()
    private val now = clock.currentTime()

    private fun settingsRepo() = object : AppSettingsRepository {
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

    private fun periodRepo() = object : AcademicPeriodRepository {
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

    private fun subjectRepo(subjects: List<Subject>) = object : SubjectRepository {
        override fun observeByPeriod(periodId: Long): Flow<List<Subject>> = flowOf(subjects)
        override fun observeAll(): Flow<List<Subject>> = flowOf(subjects)
        override fun observeById(id: Long): Flow<Subject?> = flowOf(null)
        override suspend fun getById(id: Long): Subject? = subjects.firstOrNull { it.id == id }
        override suspend fun create(subject: Subject): Long = 0L
        override suspend fun update(subject: Subject) = Unit
        override suspend fun deleteById(id: Long): Int = 0
        override suspend fun deleteByPeriod(periodId: Long): Int = 0
        override fun observeCountByPeriod(periodId: Long): Flow<Int> = flowOf(0)
        override suspend fun deleteAll() = Unit
        override suspend fun replaceAll(items: List<Subject>) = Unit
    }

    private fun slotRepo(slots: List<ClassSlot>) = object : ClassSlotRepository {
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

    private fun holidayRepo(isHoliday: Boolean) = object : HolidayRepository {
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

    private fun subject(id: Long) = Subject(
        id = id, academicPeriodId = activePeriodId, name = "Sub $id", code = "S$id",
        subjectType = null, classType = null, credits = 3, subjectColor = 0,
        teacherName = null, department = null, minPostingHours = null,
        internalAssessmentDate1 = null, internalAssessmentDate2 = null, createdAt = 0L
    )

    private fun slot(id: Long, subjectId: Long, start: LocalTime) = ClassSlot(
        id = id, subjectId = subjectId, dayOfWeek = today.dayOfWeek, startTime = start,
        endTime = start.plusHours(1), roomNumber = null, sessionType = SessionType.REGULAR, createdAt = 0L
    )

    private fun useCase(subjects: List<Subject>, slots: List<ClassSlot>, isHoliday: Boolean = false): ResolveCurrentClassUseCase {
        val getActivePeriod = GetActivePeriodUseCase(periodRepo(), settingsRepo())
        val getActiveSubjects = GetAllSubjectsForActivePeriodUseCase(getActivePeriod, subjectRepo(subjects))
        return ResolveCurrentClassUseCase(getActiveSubjects, slotRepo(slots), IsHolidayUseCase(holidayRepo(isHoliday)), clock)
    }

    @Test
    fun `class starting now is resolved as Single`() = runTest {
        val result = useCase(listOf(subject(1L)), listOf(slot(1L, 1L, now))).invoke()
        assertTrue(result is CurrentClassResult.Single)
        assertEquals(1L, (result as CurrentClassResult.Single).current.slot.id)
    }

    @Test
    fun `class far outside the window is None`() = runTest {
        val result = useCase(listOf(subject(1L)), listOf(slot(1L, 1L, now.plusHours(3)))).invoke()
        assertEquals(CurrentClassResult.None, result)
    }

    @Test
    fun `holiday short-circuits to Holiday`() = runTest {
        val result = useCase(listOf(subject(1L)), listOf(slot(1L, 1L, now)), isHoliday = true).invoke()
        assertEquals(CurrentClassResult.Holiday, result)
    }

    @Test
    fun `two overlapping classes return Multiple`() = runTest {
        val subjects = listOf(subject(1L), subject(2L))
        val slots = listOf(slot(1L, 1L, now), slot(2L, 2L, now.plusMinutes(10)))
        val result = useCase(subjects, slots).invoke()
        assertTrue(result is CurrentClassResult.Multiple)
        assertEquals(2, (result as CurrentClassResult.Multiple).candidates.size)
    }
}
