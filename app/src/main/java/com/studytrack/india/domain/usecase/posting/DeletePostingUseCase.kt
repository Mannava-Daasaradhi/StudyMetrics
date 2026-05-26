package com.studytrack.india.domain.usecase.posting

import com.studytrack.india.domain.repository.ClinicalPostingRepository
import javax.inject.Inject

class DeletePostingUseCase @Inject constructor(
    private val repo: ClinicalPostingRepository
) {
    suspend operator fun invoke(id: Long): Result =
        if (repo.deleteById(id) > 0) Result.Success else Result.NotFound

    sealed interface Result {
        data object Success : Result
        data object NotFound : Result
    }
}
