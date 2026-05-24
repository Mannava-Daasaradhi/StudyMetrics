package com.studytrack.india.domain.usecase.holiday

import com.studytrack.india.domain.model.Holiday
import com.studytrack.india.domain.repository.HolidayRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject

class GetHolidaysInRangeUseCase @Inject constructor(
    private val repo: HolidayRepository
) {
    operator fun invoke(startInclusive: LocalDate, endInclusive: LocalDate): Flow<List<Holiday>> =
        repo.observeInRange(startInclusive, endInclusive)
}
