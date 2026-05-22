package com.studytrack.india.domain.usecase.period

import com.studytrack.india.domain.model.AcademicPeriod
import com.studytrack.india.domain.repository.AcademicPeriodRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetPeriodByIdUseCase @Inject constructor(
    private val repo: AcademicPeriodRepository
) {
    operator fun invoke(id: Long): Flow<AcademicPeriod?> = repo.observeById(id)
}
