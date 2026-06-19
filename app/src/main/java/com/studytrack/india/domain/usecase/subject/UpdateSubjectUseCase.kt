package com.studytrack.india.domain.usecase.subject

import android.database.sqlite.SQLiteConstraintException
import com.studytrack.india.core.model.MedicalClassType
import com.studytrack.india.core.model.SubjectType
import com.studytrack.india.domain.model.Subject
import com.studytrack.india.domain.repository.SubjectRepository
import java.time.LocalDate
import javax.inject.Inject

class UpdateSubjectUseCase @Inject constructor(
    private val subjectRepo: SubjectRepository
) {
    suspend operator fun invoke(
        subjectId: Long,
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
        val existing = subjectRepo.getById(subjectId) ?: return SubjectSaveResult.NotFound

        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) return SubjectSaveResult.BlankName
        val trimmedCode = code.trim()
        if (trimmedCode.isEmpty()) return SubjectSaveResult.BlankCode
        if (credits < Subject.MIN_CREDITS || credits > Subject.MAX_CREDITS) return SubjectSaveResult.InvalidCredits

        if (minPostingHours != null &&
            (minPostingHours < Subject.MIN_POSTING_HOURS || minPostingHours > Subject.MAX_POSTING_HOURS)
        ) return SubjectSaveResult.InvalidPostingHours

        if (!isValidBaseline(priorHeld, priorAttended)) return SubjectSaveResult.InvalidBaseline

        // Lock academicPeriodId and discriminator (subjectType vs classType) to existing row
        val updatedSubject = existing.copy(
            name = trimmedName.take(Subject.MAX_NAME_LENGTH),
            code = trimmedCode.take(Subject.MAX_CODE_LENGTH),
            subjectType = existing.subjectType,
            classType = existing.classType,
            credits = credits,
            subjectColor = subjectColor,
            teacherName = teacherName?.trim()?.take(Subject.MAX_TEACHER_LENGTH)?.ifEmpty { null },
            department = department?.trim()?.take(Subject.MAX_DEPARTMENT_LENGTH)?.ifEmpty { null },
            minPostingHours = if (existing.isClinicalPosting) minPostingHours else null,
            internalAssessmentDate1 = internalAssessmentDate1,
            internalAssessmentDate2 = internalAssessmentDate2,
            priorHeld = priorHeld,
            priorAttended = priorAttended
        )

        return try {
            subjectRepo.update(updatedSubject)
            SubjectSaveResult.Success(subjectId)
        } catch (e: SQLiteConstraintException) {
            SubjectSaveResult.DuplicateCode
        } catch (e: Exception) {
            SubjectSaveResult.Error(e.message ?: "Unknown error")
        }
    }
}
