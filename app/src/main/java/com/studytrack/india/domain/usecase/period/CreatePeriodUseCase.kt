package com.studytrack.india.domain.usecase.period

import com.studytrack.india.core.model.MbbsPhase
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.model.AcademicPeriod
import com.studytrack.india.domain.repository.AcademicPeriodRepository
import java.time.LocalDate
import javax.inject.Inject

class CreatePeriodUseCase @Inject constructor(
    private val repo: AcademicPeriodRepository,
    private val clock: IndianClock
) {
    suspend operator fun invoke(
        name: String,
        startDate: LocalDate,
        endDate: LocalDate,
        profileType: StudentProfile,
        mbbsPhase: MbbsPhase?
    ): PeriodSaveResult {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) return PeriodSaveResult.BlankName
        if (!startDate.isBefore(endDate)) return PeriodSaveResult.InvalidDateRange
        if (profileType == StudentProfile.MEDICAL && mbbsPhase == null) return PeriodSaveResult.MissingPhase
        if (profileType == StudentProfile.ENGINEERING && mbbsPhase != null) return PeriodSaveResult.UnexpectedPhase

        val safeName = trimmedName.take(AcademicPeriod.MAX_NAME_LENGTH)
        val newId = repo.create(
            AcademicPeriod(
                id = 0L,
                name = safeName,
                startDate = startDate,
                endDate = endDate,
                profileType = profileType,
                mbbsPhase = mbbsPhase,
                createdAt = clock.toEpochMillis(clock.currentDateTime())
            )
        )
        return PeriodSaveResult.Success(newId)
    }
}
