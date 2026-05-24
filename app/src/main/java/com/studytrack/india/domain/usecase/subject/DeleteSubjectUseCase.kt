package com.studytrack.india.domain.usecase.subject

import com.studytrack.india.domain.repository.SubjectRepository
import javax.inject.Inject

class DeleteSubjectUseCase @Inject constructor(
    private val repo: SubjectRepository
) {
    sealed interface Result {
        object Success : Result
        object NotFound : Result
    }

    suspend operator fun invoke(id: Long): Result {
        val deleted = repo.deleteById(id)
        return if (deleted > 0) Result.Success else Result.NotFound
    }
}
