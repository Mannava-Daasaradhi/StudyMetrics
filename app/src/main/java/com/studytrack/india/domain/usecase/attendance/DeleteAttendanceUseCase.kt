package com.studytrack.india.domain.usecase.attendance

import com.studytrack.india.domain.repository.AttendanceRecordRepository
import javax.inject.Inject

class DeleteAttendanceUseCase @Inject constructor(
    private val repo: AttendanceRecordRepository
) {
    suspend operator fun invoke(id: Long): Result =
        if (repo.deleteById(id) > 0) Result.Success else Result.NotFound

    sealed interface Result {
        data object Success : Result
        data object NotFound : Result
    }
}
