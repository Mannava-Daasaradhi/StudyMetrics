package com.studytrack.india.domain.usecase.holiday

import com.studytrack.india.domain.model.Holiday
import com.studytrack.india.domain.repository.HolidayRepository
import java.time.LocalDate
import javax.inject.Inject

class AddCustomHolidayUseCase @Inject constructor(
    private val repo: HolidayRepository
) {
    suspend operator fun invoke(name: String, date: LocalDate, state: String?): HolidaySaveResult {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) return HolidaySaveResult.BlankName
        val safeName = trimmedName.take(Holiday.MAX_NAME_LENGTH)
        val safeState = state?.trim()?.takeIf { it.isNotEmpty() }?.take(Holiday.MAX_STATE_LENGTH)
        val newId = repo.add(
            Holiday(id = 0L, date = date, name = safeName, isCustom = true, state = safeState)
        )
        return if (newId > 0L) HolidaySaveResult.Success(newId) else HolidaySaveResult.DuplicateOnDate
    }
}
