package com.studytrack.india.domain.usecase.posting

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.model.ClinicalPosting
import com.studytrack.india.domain.repository.AcademicPeriodRepository
import com.studytrack.india.domain.repository.ClinicalPostingRepository
import com.studytrack.india.domain.repository.SubjectRepository
import java.time.LocalDate
import javax.inject.Inject

class CreatePostingUseCase @Inject constructor(
    private val postingRepo: ClinicalPostingRepository,
    private val subjectRepo: SubjectRepository,
    private val periodRepo: AcademicPeriodRepository,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter
) {
    suspend operator fun invoke(
        subjectId: Long,
        department: String,
        postingStartDate: LocalDate,
        postingEndDate: LocalDate,
        minHours: Int
    ): PostingSaveResult {
        val subject = subjectRepo.getById(subjectId) ?: return PostingSaveResult.SubjectNotFound
        val period = periodRepo.getById(subject.academicPeriodId) ?: return PostingSaveResult.PeriodNotFound
        if (period.profileType != StudentProfile.MEDICAL) return PostingSaveResult.NotMedical

        val trimmedDept = department.trim()
        if (trimmedDept.isEmpty()) return PostingSaveResult.BlankDepartment
        if (postingStartDate.isAfter(postingEndDate)) return PostingSaveResult.InvalidDateRange
        if (minHours < ClinicalPosting.MIN_HOURS || minHours > ClinicalPosting.MAX_HOURS) {
            return PostingSaveResult.InvalidHours
        }

        val safeDept = trimmedDept.take(ClinicalPosting.MAX_DEPARTMENT_LENGTH)
        return try {
            val newId = postingRepo.create(
                ClinicalPosting(
                    id = 0L,
                    subjectId = subjectId,
                    department = safeDept,
                    postingStartDate = postingStartDate,
                    postingEndDate = postingEndDate,
                    minHours = minHours,
                    createdAt = clock.toEpochMillis(clock.currentDateTime())
                )
            )
            PostingSaveResult.Success(newId)
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "CreatePostingUseCase")
            PostingSaveResult.Error(t.message ?: "Unknown")
        }
    }
}
