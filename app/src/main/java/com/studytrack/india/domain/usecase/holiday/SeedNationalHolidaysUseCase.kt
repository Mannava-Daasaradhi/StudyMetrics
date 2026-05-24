package com.studytrack.india.domain.usecase.holiday

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.data.seed.HolidaySeeder
import com.studytrack.india.domain.model.Holiday
import com.studytrack.india.domain.repository.AppSettingsRepository
import com.studytrack.india.domain.repository.HolidayRepository
import timber.log.Timber
import javax.inject.Inject

class SeedNationalHolidaysUseCase @Inject constructor(
    private val holidayRepo: HolidayRepository,
    private val settingsRepo: AppSettingsRepository,
    private val crashReporter: CrashReporter
) {
    suspend operator fun invoke(): Result {
        return try {
            val settings = settingsRepo.getOnce() ?: return Result.NoSettings
            if (settings.hasSeededHolidays) return Result.AlreadySeeded

            val templates = HolidaySeeder.nationalHolidaysForRange()
            val holidays = templates.map { tmpl ->
                Holiday(id = 0L, date = tmpl.date, name = tmpl.name, isCustom = false, state = null)
            }
            val resultIds = holidayRepo.addAll(holidays)
            val inserted = resultIds.count { it > 0L }
            settingsRepo.markHolidaysSeeded()
            Timber.i("Seeded $inserted/${holidays.size} national holidays for " +
                "${HolidaySeeder.MIN_YEAR}-${HolidaySeeder.MAX_YEAR}")
            Result.Success(inserted)
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "SeedNationalHolidaysUseCase")
            Result.Error(t.message ?: "Unknown")
        }
    }

    sealed interface Result {
        data class Success(val seededCount: Int) : Result
        data object AlreadySeeded : Result
        data object NoSettings : Result
        data class Error(val message: String) : Result
    }
}
