package com.studytrack.india.domain.usecase.holiday

import com.studytrack.india.domain.repository.HolidayRepository
import javax.inject.Inject

class DeleteHolidayUseCase @Inject constructor(
    private val repo: HolidayRepository
) {
    suspend operator fun invoke(id: Long): Result =
        if (repo.deleteById(id) > 0) Result.Success else Result.NotFound

    sealed interface Result {
        data object Success : Result
        data object NotFound : Result
    }
}
