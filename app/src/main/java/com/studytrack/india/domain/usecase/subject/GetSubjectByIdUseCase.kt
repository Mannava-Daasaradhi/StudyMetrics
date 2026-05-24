package com.studytrack.india.domain.usecase.subject

import com.studytrack.india.domain.model.Subject
import com.studytrack.india.domain.repository.SubjectRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetSubjectByIdUseCase @Inject constructor(
    private val repo: SubjectRepository
) {
    operator fun invoke(id: Long): Flow<Subject?> = repo.observeById(id)
    suspend fun once(id: Long): Subject? = repo.getById(id)
}
