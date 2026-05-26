package com.studytrack.india.domain.usecase.posting

import com.studytrack.india.domain.model.ClinicalPosting
import com.studytrack.india.domain.repository.ClinicalPostingRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetPostingsForSubjectUseCase @Inject constructor(
    private val repo: ClinicalPostingRepository
) {
    operator fun invoke(subjectId: Long): Flow<List<ClinicalPosting>> = repo.observeBySubject(subjectId)
}
