package com.studytrack.india.domain.usecase.holiday

import com.studytrack.india.domain.model.Holiday
import com.studytrack.india.domain.repository.HolidayRepository
import java.time.LocalDate
import javax.inject.Inject

class UpdateCustomHolidayUseCase @Inject constructor(
    private val repo: HolidayRepository
) {
    suspend operator fun invoke(id: Long, name: String, date: LocalDate, state: String?): HolidaySaveResult {
        val existing = repo.getById(id) ?: return HolidaySaveResult.NotFound
        if (!existing.isCustom) return HolidaySaveResult.NotEditable
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) return HolidaySaveResult.BlankName
        val safeName = trimmedName.take(Holiday.MAX_NAME_LENGTH)
        val safeState = state?.trim()?.takeIf { it.isNotEmpty() }?.take(Holiday.MAX_STATE_LENGTH)
        repo.update(existing.copy(name = safeName, date = date, state = safeState))
        return HolidaySaveResult.Success(id)
    }
}
