package com.studytrack.india.domain.usecase.posting

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.domain.model.ClinicalPosting
import com.studytrack.india.domain.repository.ClinicalPostingRepository
import java.time.LocalDate
import javax.inject.Inject

class UpdatePostingUseCase @Inject constructor(
    private val repo: ClinicalPostingRepository,
    private val crashReporter: CrashReporter
) {
    suspend operator fun invoke(
        id: Long,
        department: String,
        postingStartDate: LocalDate,
        postingEndDate: LocalDate,
        minHours: Int
    ): PostingSaveResult {
        val existing = repo.getById(id) ?: return PostingSaveResult.NotFound
        val trimmedDept = department.trim()
        if (trimmedDept.isEmpty()) return PostingSaveResult.BlankDepartment
        if (postingStartDate.isAfter(postingEndDate)) return PostingSaveResult.InvalidDateRange
        if (minHours < ClinicalPosting.MIN_HOURS || minHours > ClinicalPosting.MAX_HOURS) {
            return PostingSaveResult.InvalidHours
        }
        val safeDept = trimmedDept.take(ClinicalPosting.MAX_DEPARTMENT_LENGTH)

        return try {
            repo.update(
                existing.copy(
                    department = safeDept,
                    postingStartDate = postingStartDate,
                    postingEndDate = postingEndDate,
                    minHours = minHours
                )
            )
            PostingSaveResult.Success(id)
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "UpdatePostingUseCase")
            PostingSaveResult.Error(t.message ?: "Unknown")
        }
    }
}
