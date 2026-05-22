package com.studytrack.india.domain.usecase.settings

import com.studytrack.india.domain.model.AppSettings
import com.studytrack.india.domain.repository.AppSettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAppSettingsUseCase @Inject constructor(
    private val repo: AppSettingsRepository
) {
    operator fun invoke(): Flow<AppSettings?> = repo.observe()
}
