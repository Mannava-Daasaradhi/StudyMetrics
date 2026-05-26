package com.studytrack.india.domain.usecase.slot

import com.studytrack.india.domain.repository.ClassSlotRepository
import javax.inject.Inject

class DeleteSlotUseCase @Inject constructor(
    private val repo: ClassSlotRepository
) {
    suspend operator fun invoke(id: Long): Result =
        if (repo.deleteById(id) > 0) Result.Success else Result.NotFound

    sealed interface Result {
        data object Success : Result
        data object NotFound : Result
    }
}
