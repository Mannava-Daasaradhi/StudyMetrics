package com.studytrack.india.domain.usecase.period

import com.studytrack.india.domain.repository.AcademicPeriodRepository
import com.studytrack.india.domain.repository.AppSettingsRepository
import javax.inject.Inject

class SetActivePeriodUseCase @Inject constructor(
    private val periodRepo: AcademicPeriodRepository,
    private val settingsRepo: AppSettingsRepository
) {
    suspend operator fun invoke(periodId: Long): Result {
        val period = periodRepo.getById(periodId) ?: return Result.NotFound
        val settings = settingsRepo.getOnce() ?: return Result.NoSettings
        if (period.profileType != settings.studentProfile) return Result.ProfileMismatch
        settingsRepo.updateActivePeriodId(periodId)
        return Result.Success
    }

    sealed interface Result {
        data object Success : Result
        data object NotFound : Result
        data object ProfileMismatch : Result
        data object NoSettings : Result
    }
}
