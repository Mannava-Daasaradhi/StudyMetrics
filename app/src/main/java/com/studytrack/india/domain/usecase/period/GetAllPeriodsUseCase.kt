package com.studytrack.india.domain.usecase.period

import com.studytrack.india.domain.model.AcademicPeriod
import com.studytrack.india.domain.repository.AcademicPeriodRepository
import com.studytrack.india.domain.repository.AppSettingsRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class GetAllPeriodsUseCase @Inject constructor(
    private val periodRepo: AcademicPeriodRepository,
    private val settingsRepo: AppSettingsRepository
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<List<AcademicPeriod>> =
        settingsRepo.observe().flatMapLatest { settings ->
            if (settings == null) flowOf(emptyList())
            else periodRepo.observeByProfile(settings.studentProfile)
        }
}
