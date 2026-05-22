package com.studytrack.india.domain.usecase.settings

import com.studytrack.india.domain.model.AppSettings
import com.studytrack.india.domain.repository.AppSettingsRepository
import javax.inject.Inject

class UpdateCondonationPercentUseCase @Inject constructor(
    private val repo: AppSettingsRepository
) {
    suspend operator fun invoke(percent: Float) {
        val clamped = percent.coerceIn(
            AppSettings.MIN_CONDONATION_PERCENT,
            AppSettings.MAX_CONDONATION_PERCENT
        )
        repo.updateMaxCondonationPercent(clamped)
    }
}
