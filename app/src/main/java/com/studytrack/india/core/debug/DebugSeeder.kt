package com.studytrack.india.core.debug

import com.studytrack.india.core.model.MbbsPhase
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.model.AppSettings
import com.studytrack.india.domain.repository.AcademicPeriodRepository
import com.studytrack.india.domain.repository.AppSettingsRepository
import com.studytrack.india.domain.usecase.period.CreatePeriodUseCase
import com.studytrack.india.domain.usecase.period.PeriodSaveResult
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DebugSeeder @Inject constructor(
    private val periodRepo: AcademicPeriodRepository,
    private val settingsRepo: AppSettingsRepository,
    private val createPeriod: CreatePeriodUseCase,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter
) {

    suspend fun seedSamplePeriod(): SeedResult {
        return try {
            val settings = settingsRepo.getOnce() ?: return SeedResult.NoSettings
            val today = clock.today()
            val (name, mbbsPhase) = if (settings.studentProfile == StudentProfile.MEDICAL) {
                "DEBUG: Sample Phase 1" to MbbsPhase.PHASE_1
            } else {
                "DEBUG: Sample Semester" to null
            }
            when (val result = createPeriod(
                name = name,
                startDate = today.minusDays(60),
                endDate = today.plusDays(120),
                profileType = settings.studentProfile,
                mbbsPhase = mbbsPhase
            )) {
                is PeriodSaveResult.Success -> SeedResult.Success(result.periodId)
                else -> SeedResult.Error(result::class.simpleName ?: "unknown")
            }
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "DebugSeeder.seedSamplePeriod")
            SeedResult.Error(t.message ?: "Unknown error")
        }
    }

    suspend fun clearAllPeriods(): ClearResult = try {
        settingsRepo.updateActivePeriodId(AppSettings.NO_ACTIVE_PERIOD_ID)
        periodRepo.deleteAll()
        ClearResult.Success
    } catch (t: Throwable) {
        crashReporter.recordCrash(t, "DebugSeeder.clearAllPeriods")
        ClearResult.Error(t.message ?: "Unknown error")
    }

    sealed interface SeedResult {
        data class Success(val periodId: Long) : SeedResult
        data object NoSettings : SeedResult
        data class Error(val message: String) : SeedResult
    }

    sealed interface ClearResult {
        data object Success : ClearResult
        data class Error(val message: String) : ClearResult
    }
}
