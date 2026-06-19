package com.studytrack.india.domain.usecase.subject

import android.database.sqlite.SQLiteConstraintException
import com.studytrack.india.core.model.MedicalClassType
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.core.model.SubjectType
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.model.Subject
import com.studytrack.india.domain.repository.AcademicPeriodRepository
import com.studytrack.india.domain.repository.AppSettingsRepository
import com.studytrack.india.domain.repository.SubjectRepository
import java.time.LocalDate
import javax.inject.Inject

class CreateSubjectUseCase @Inject constructor(
    private val subjectRepo: SubjectRepository,
    private val periodRepo: AcademicPeriodRepository,
    private val settingsRepo: AppSettingsRepository,
    private val clock: IndianClock
) {
    suspend operator fun invoke(
        academicPeriodId: Long,
        name: String,
        code: String,
        subjectType: SubjectType?,
        classType: MedicalClassType?,
        credits: Int,
        subjectColor: Int,
        teacherName: String?,
        department: String?,
        minPostingHours: Int?,
        internalAssessmentDate1: LocalDate?,
        internalAssessmentDate2: LocalDate?,
        priorHeld: Int = 0,
        priorAttended: Int = 0
    ): SubjectSaveResult {
        val settings = settingsRepo.getOnce() ?: return SubjectSaveResult.NoSettings
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) return SubjectSaveResult.BlankName
        val trimmedCode = code.trim()
        if (trimmedCode.isEmpty()) return SubjectSaveResult.BlankCode
        if (credits < Subject.MIN_CREDITS || credits > Subject.MAX_CREDITS) return SubjectSaveResult.InvalidCredits

        val period = periodRepo.getById(academicPeriodId) ?: return SubjectSaveResult.PeriodNotFound
        if (period.profileType != settings.studentProfile) return SubjectSaveResult.ProfileMismatch

        if (settings.studentProfile == StudentProfile.ENGINEERING) {
            if (subjectType == null) return SubjectSaveResult.MissingSubjectType
            if (classType != null) return SubjectSaveResult.UnexpectedClassType
        } else {
            if (classType == null) return SubjectSaveResult.MissingClassType
            if (subjectType != null) return SubjectSaveResult.UnexpectedSubjectType
        }

        if (minPostingHours != null &&
            (minPostingHours < Subject.MIN_POSTING_HOURS || minPostingHours > Subject.MAX_POSTING_HOURS)
        ) return SubjectSaveResult.InvalidPostingHours

        if (!isValidBaseline(priorHeld, priorAttended)) return SubjectSaveResult.InvalidBaseline

        val subject = Subject(
            id = 0L,
            academicPeriodId = academicPeriodId,
            name = trimmedName.take(Subject.MAX_NAME_LENGTH),
            code = trimmedCode.take(Subject.MAX_CODE_LENGTH),
            subjectType = subjectType,
            classType = classType,
            credits = credits,
            subjectColor = subjectColor,
            teacherName = teacherName?.trim()?.take(Subject.MAX_TEACHER_LENGTH)?.ifEmpty { null },
            department = department?.trim()?.take(Subject.MAX_DEPARTMENT_LENGTH)?.ifEmpty { null },
            minPostingHours = minPostingHours,
            internalAssessmentDate1 = internalAssessmentDate1,
            internalAssessmentDate2 = internalAssessmentDate2,
            createdAt = clock.toEpochMillis(clock.currentDateTime()),
            priorHeld = priorHeld,
            priorAttended = priorAttended
        )

        return try {
            val id = subjectRepo.create(subject)
            SubjectSaveResult.Success(id)
        } catch (e: SQLiteConstraintException) {
            SubjectSaveResult.DuplicateCode
        } catch (e: Exception) {
            SubjectSaveResult.Error(e.message ?: "Unknown error")
        }
    }
}

/** Opening balance is valid when both are non-negative, within the sanity cap, and attended ≤ held. */
internal fun isValidBaseline(priorHeld: Int, priorAttended: Int): Boolean =
    priorHeld in 0..Subject.MAX_PRIOR_SESSIONS &&
        priorAttended in 0..priorHeld
