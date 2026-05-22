package com.studytrack.india.domain.usecase.settings

import com.studytrack.india.domain.repository.AppSettingsRepository
import javax.inject.Inject

class UpdateActivePeriodIdUseCase @Inject constructor(
    private val repo: AppSettingsRepository
) {
    suspend operator fun invoke(periodId: Long) = repo.updateActivePeriodId(periodId)
}
