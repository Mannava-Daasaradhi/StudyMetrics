package com.studytrack.india.domain.usecase.slot

import com.studytrack.india.domain.model.ClassSlot
import com.studytrack.india.domain.repository.ClassSlotRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetSlotByIdUseCase @Inject constructor(
    private val repo: ClassSlotRepository
) {
    operator fun invoke(id: Long): Flow<ClassSlot?> = repo.observeById(id)
    suspend fun once(id: Long): ClassSlot? = repo.getById(id)
}
