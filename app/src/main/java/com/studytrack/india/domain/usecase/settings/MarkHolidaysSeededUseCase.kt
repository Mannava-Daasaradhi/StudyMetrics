package com.studytrack.india.domain.usecase.settings

import com.studytrack.india.domain.repository.AppSettingsRepository
import javax.inject.Inject

class MarkHolidaysSeededUseCase @Inject constructor(
    private val repo: AppSettingsRepository
) {
    suspend operator fun invoke() = repo.markHolidaysSeeded()
}
