package com.studytrack.india.domain.usecase.posting

import com.studytrack.india.domain.model.ClinicalPosting
import com.studytrack.india.domain.repository.ClinicalPostingRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetPostingByIdUseCase @Inject constructor(
    private val repo: ClinicalPostingRepository
) {
    operator fun invoke(id: Long): Flow<ClinicalPosting?> = repo.observeById(id)
    suspend fun once(id: Long): ClinicalPosting? = repo.getById(id)
}
