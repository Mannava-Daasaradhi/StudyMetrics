package com.studytrack.india.domain.usecase.period

import com.studytrack.india.domain.model.AppSettings
import com.studytrack.india.domain.repository.AcademicPeriodRepository
import com.studytrack.india.domain.repository.AppSettingsRepository
import javax.inject.Inject

class DeletePeriodUseCase @Inject constructor(
    private val periodRepo: AcademicPeriodRepository,
    private val settingsRepo: AppSettingsRepository
) {
    suspend operator fun invoke(periodId: Long): Result {
        val settings = settingsRepo.getOnce() ?: return Result.NoSettings
        if (settings.activeAcademicPeriodId == periodId) {
            settingsRepo.updateActivePeriodId(AppSettings.NO_ACTIVE_PERIOD_ID)
        }
        return if (periodRepo.deleteById(periodId) > 0) Result.Success else Result.NotFound
    }

    sealed interface Result {
        data object Success : Result
        data object NotFound : Result
        data object NoSettings : Result
    }
}
