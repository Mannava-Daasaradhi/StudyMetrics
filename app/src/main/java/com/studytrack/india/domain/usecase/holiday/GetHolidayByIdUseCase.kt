package com.studytrack.india.domain.usecase.holiday

import com.studytrack.india.domain.model.Holiday
import com.studytrack.india.domain.repository.HolidayRepository
import javax.inject.Inject

class GetHolidayByIdUseCase @Inject constructor(
    private val repo: HolidayRepository
) {
    suspend operator fun invoke(id: Long): Holiday? = repo.getById(id)
}
