package com.studytrack.india.domain.usecase.period

import com.studytrack.india.core.model.MbbsPhase
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.domain.model.AcademicPeriod
import com.studytrack.india.domain.repository.AcademicPeriodRepository
import java.time.LocalDate
import javax.inject.Inject

class UpdatePeriodUseCase @Inject constructor(
    private val repo: AcademicPeriodRepository
) {
    suspend operator fun invoke(
        id: Long,
        name: String,
        startDate: LocalDate,
        endDate: LocalDate,
        mbbsPhase: MbbsPhase?
    ): PeriodSaveResult {
        val existing = repo.getById(id) ?: return PeriodSaveResult.NotFound
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) return PeriodSaveResult.BlankName
        if (!startDate.isBefore(endDate)) return PeriodSaveResult.InvalidDateRange
        if (existing.profileType == StudentProfile.MEDICAL && mbbsPhase == null) return PeriodSaveResult.MissingPhase
        if (existing.profileType == StudentProfile.ENGINEERING && mbbsPhase != null) return PeriodSaveResult.UnexpectedPhase

        repo.update(
            existing.copy(
                name = trimmedName.take(AcademicPeriod.MAX_NAME_LENGTH),
                startDate = startDate,
                endDate = endDate,
                mbbsPhase = mbbsPhase
            )
        )
        return PeriodSaveResult.Success(id)
    }
}
