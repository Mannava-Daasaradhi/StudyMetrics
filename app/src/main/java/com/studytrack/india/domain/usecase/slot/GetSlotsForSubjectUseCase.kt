package com.studytrack.india.domain.usecase.slot

import com.studytrack.india.domain.model.ClassSlot
import com.studytrack.india.domain.repository.ClassSlotRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetSlotsForSubjectUseCase @Inject constructor(
    private val repo: ClassSlotRepository
) {
    operator fun invoke(subjectId: Long): Flow<List<ClassSlot>> = repo.observeBySubject(subjectId)
}
