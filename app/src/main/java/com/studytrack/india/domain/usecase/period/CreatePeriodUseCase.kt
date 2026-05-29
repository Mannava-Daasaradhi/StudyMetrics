package com.studytrack.india.domain.usecase.period

import com.studytrack.india.core.model.MbbsPhase
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.model.AcademicPeriod
import com.studytrack.india.domain.model.AppSettings
import com.studytrack.india.domain.repository.AcademicPeriodRepository
import com.studytrack.india.domain.repository.AppSettingsRepository
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import javax.inject.Inject

class CreatePeriodUseCase @Inject constructor(
    private val repo: AcademicPeriodRepository,
    private val settingsRepo: AppSettingsRepository,
    private val clock: IndianClock
) {
    suspend operator fun invoke(
        name: String,
        startDate: LocalDate,
        endDate: LocalDate,
        profileType: StudentProfile,
        mbbsPhase: MbbsPhase?
    ): PeriodSaveResult {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) return PeriodSaveResult.BlankName
        if (!startDate.isBefore(endDate)) return PeriodSaveResult.InvalidDateRange
        if (profileType == StudentProfile.MEDICAL && mbbsPhase == null) return PeriodSaveResult.MissingPhase
        if (profileType == StudentProfile.ENGINEERING && mbbsPhase != null) return PeriodSaveResult.UnexpectedPhase

        val safeName = trimmedName.take(AcademicPeriod.MAX_NAME_LENGTH)
        val newId = repo.create(
            AcademicPeriod(
                id = 0L,
                name = safeName,
                startDate = startDate,
                endDate = endDate,
                profileType = profileType,
                mbbsPhase = mbbsPhase,
                createdAt = clock.toEpochMillis(clock.currentDateTime())
            )
        )
        // Why: a brand-new user creating their first period otherwise lands back on an empty
        // Home (nothing is "active", so subjects/attendance have nowhere to attach). Auto-
        // activate when no period is active yet so first-run setup just works. Existing users
        // who already have an active period keep their choice untouched.
        val settings = settingsRepo.observe().first()
        if (settings == null || settings.activeAcademicPeriodId == AppSettings.NO_ACTIVE_PERIOD_ID) {
            settingsRepo.updateActivePeriodId(newId)
        }
        return PeriodSaveResult.Success(newId)
    }
}
