package com.studytrack.india.domain.usecase.subject

import com.studytrack.india.domain.model.Subject
import com.studytrack.india.domain.repository.SubjectRepository
import com.studytrack.india.domain.usecase.period.GetActivePeriodUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class GetAllSubjectsForActivePeriodUseCase @Inject constructor(
    private val getActivePeriod: GetActivePeriodUseCase,
    private val subjectRepo: SubjectRepository
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<List<Subject>> =
        getActivePeriod().flatMapLatest { period ->
            if (period == null) flowOf(emptyList())
            else subjectRepo.observeByPeriod(period.id)
        }
}
