package com.studytrack.india.domain.usecase.period

import com.studytrack.india.domain.model.AcademicPeriod
import com.studytrack.india.domain.model.AppSettings
import com.studytrack.india.domain.repository.AcademicPeriodRepository
import com.studytrack.india.domain.repository.AppSettingsRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetActivePeriodUseCase @Inject constructor(
    private val periodRepo: AcademicPeriodRepository,
    private val settingsRepo: AppSettingsRepository
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<AcademicPeriod?> =
        settingsRepo.observe().flatMapLatest { settings ->
            when {
                settings == null -> flowOf(null)
                settings.activeAcademicPeriodId == AppSettings.NO_ACTIVE_PERIOD_ID -> flowOf(null)
                else -> periodRepo.observeById(settings.activeAcademicPeriodId).map { period ->
                    if (period != null && period.profileType == settings.studentProfile) period else null
                }
            }
        }
}
