package com.studytrack.india.domain.usecase.home

import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.model.AcademicPeriod
import com.studytrack.india.domain.model.AppSettings
import com.studytrack.india.domain.model.Subject
import com.studytrack.india.domain.repository.AcademicPeriodRepository
import com.studytrack.india.domain.repository.AppSettingsRepository
import com.studytrack.india.domain.repository.SubjectRepository
import com.studytrack.india.domain.usecase.period.GetActivePeriodUseCase
import com.studytrack.india.domain.usecase.subject.GetAllSubjectsForActivePeriodUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ObserveUpcomingIasUseCaseTest {

    private val activePeriodId = 1L
    private val periodStart = LocalDate.of(2026, 1, 1)
    private val periodEnd = LocalDate.of(2026, 12, 31)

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

    private fun buildFakeSettingsRepo(): AppSettingsRepository =
        object : AppSettingsRepository {
            override fun observe(): Flow<AppSettings?> =
                flowOf(AppSettings.defaults(StudentProfile.ENGINEERING, "Test").copy(activeAcademicPeriodId = activePeriodId))
            override suspend fun getOnce(): AppSettings? =
                AppSettings.defaults(StudentProfile.ENGINEERING, "Test").copy(activeAcademicPeriodId = activePeriodId)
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
                AcademicPeriod(activePeriodId, "Sem 1", periodStart, periodEnd, StudentProfile.ENGINEERING, null, 0L)
            )
            override suspend fun getById(id: Long): AcademicPeriod? =
                AcademicPeriod(activePeriodId, "Sem 1", periodStart, periodEnd, StudentProfile.ENGINEERING, null, 0L)
            override suspend fun create(period: AcademicPeriod): Long = 0L
            override suspend fun update(period: AcademicPeriod) = Unit
            override suspend fun deleteById(id: Long): Int = 0
            override suspend fun count(): Int = 1
            override suspend fun deleteAll() = Unit
            override suspend fun replaceAll(items: List<AcademicPeriod>) = Unit
        }

    private fun buildSubject(
        id: Long,
        ia1: LocalDate? = null,
        ia2: LocalDate? = null
    ) = Subject(
        id = id,
        academicPeriodId = activePeriodId,
        name = "Subject $id",
        code = "S$id",
        subjectType = null,
        classType = null,
        credits = 3,
        subjectColor = 0,
        teacherName = null,
        department = null,
        minPostingHours = null,
        internalAssessmentDate1 = ia1,
        internalAssessmentDate2 = ia2,
        createdAt = 0L
    )

    private fun buildUseCase(subjects: List<Subject>, today: LocalDate): ObserveUpcomingIasUseCase {
        val periodRepo = buildFakePeriodRepo()
        val settingsRepo = buildFakeSettingsRepo()
        val subjectRepo = buildFakeSubjectRepo(subjects)
        val getActivePeriod = GetActivePeriodUseCase(periodRepo, settingsRepo)
        val getActiveSubjects = GetAllSubjectsForActivePeriodUseCase(getActivePeriod, subjectRepo)
        // Use a real IndianClock — its today() returns real IST date. We test with relative dates
        // so tests compare offsets from a fixed reference, not absolute dates.
        val clock = IndianClock()
        return ObserveUpcomingIasUseCase(getActiveSubjects, clock)
    }

    @Test
    fun `IA date within window is included`() = runTest {
        val today = IndianClock().today()
        val iaDate = today.plusDays(7)
        val subjects = listOf(buildSubject(1L, ia1 = iaDate))
        val useCase = buildUseCase(subjects, today)

        val result = useCase().first()

        assertEquals(1, result.size)
        assertEquals(iaDate, result[0].date)
        assertEquals(7, result[0].daysAway)
    }

    @Test
    fun `IA date outside 14-day window is excluded`() = runTest {
        val today = IndianClock().today()
        val iaDate = today.plusDays(15)
        val subjects = listOf(buildSubject(1L, ia1 = iaDate))
        val useCase = buildUseCase(subjects, today)

        val result = useCase().first()

        assertTrue(result.isEmpty())
    }

    @Test
    fun `past IA date is excluded`() = runTest {
        val today = IndianClock().today()
        val iaDate = today.minusDays(1)
        val subjects = listOf(buildSubject(1L, ia1 = iaDate))
        val useCase = buildUseCase(subjects, today)

        val result = useCase().first()

        assertTrue(result.isEmpty())
    }

    @Test
    fun `both IA dates of a subject are considered`() = runTest {
        val today = IndianClock().today()
        val ia1 = today.plusDays(3)
        val ia2 = today.plusDays(10)
        val subjects = listOf(buildSubject(1L, ia1 = ia1, ia2 = ia2))
        val useCase = buildUseCase(subjects, today)

        val result = useCase().first()

        assertEquals(2, result.size)
    }

    @Test
    fun `results are sorted ascending by date`() = runTest {
        val today = IndianClock().today()
        val subjects = listOf(
            buildSubject(1L, ia1 = today.plusDays(10)),
            buildSubject(2L, ia1 = today.plusDays(2)),
            buildSubject(3L, ia1 = today.plusDays(5))
        )
        val useCase = buildUseCase(subjects, today)

        val result = useCase().first()

        assertEquals(3, result.size)
        assertTrue(result[0].daysAway <= result[1].daysAway)
        assertTrue(result[1].daysAway <= result[2].daysAway)
    }
}
