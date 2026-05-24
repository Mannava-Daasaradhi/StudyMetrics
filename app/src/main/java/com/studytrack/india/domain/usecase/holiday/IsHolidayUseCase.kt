package com.studytrack.india.domain.usecase.holiday

import com.studytrack.india.domain.repository.HolidayRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject

/**
 * THE critical contract of Module 5. Every later module that counts a slot as "held"
 * MUST call this. Examples:
 *   - Module 7 (Class Slots): slot on a holiday is skipped from "held" count.
 *   - Module 8 (AttendanceCalculator): held = scheduled - holidays in period.
 *   - Module 9 (Geofencing): geofence trigger on a holiday does NOT prompt the user.
 *   - Module 11 (WorkManager auto-prompt): does not fire on holidays.
 */
class IsHolidayUseCase @Inject constructor(
    private val repo: HolidayRepository
) {
    suspend operator fun invoke(date: LocalDate): Boolean = repo.isHoliday(date)
    fun observe(date: LocalDate): Flow<Boolean> = repo.observeIsHoliday(date)
}
