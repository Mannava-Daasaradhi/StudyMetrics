package com.studytrack.india.domain.usecase.holiday

import com.studytrack.india.domain.model.Holiday
import com.studytrack.india.domain.repository.HolidayRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllHolidaysUseCase @Inject constructor(
    private val repo: HolidayRepository
) {
    operator fun invoke(): Flow<List<Holiday>> = repo.observeAll()
}
