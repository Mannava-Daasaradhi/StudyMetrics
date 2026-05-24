package com.studytrack.india.domain.usecase.subject

import com.studytrack.india.core.model.MbbsCurriculumTemplate
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.domain.model.Subject
import com.studytrack.india.domain.repository.AcademicPeriodRepository
import com.studytrack.india.domain.repository.AppSettingsRepository
import javax.inject.Inject

/**
 * Bulk-creates Subject rows from a list of MBBS curriculum templates. Delegates per-row
 * validation + insertion to [CreateSubjectUseCase] (Module 6) so all engineering/medical
 * profile rules, credits range, and code-uniqueness behaviour stay identical to the
 * manual SubjectEditScreen flow.
 *
 * Pre-checks (fail fast before touching CreateSubjectUseCase):
 *   1. Period must exist.
 *   2. Period.profileType must be MEDICAL.
 *   3. Period.mbbsPhase must be non-null.
 *   4. Settings must exist and settings.studentProfile must be MEDICAL (defence in
 *      depth against the sheet being opened with a stale profile).
 *
 * Per-template behaviour: each template is passed to CreateSubjectUseCase with
 * subjectColor rotated through [Subject.DEFAULT_COLOR_PALETTE] by template index.
 * - Success → inserted++
 * - any other SubjectSaveResult → skipped++ and the template name appended to
 *   skippedNames (so the UI snackbar can show what was skipped). The common reason
 *   in practice is DuplicateCode (template code already exists in this period).
 *
 * The use case NEVER throws for per-row failures. The caller treats partial success
 * (e.g. 3 inserted, 2 skipped) as a normal outcome.
 */
class QuickAddMbbsSubjectsUseCase @Inject constructor(
    private val createSubject: CreateSubjectUseCase,
    private val periodRepo: AcademicPeriodRepository,
    private val settingsRepo: AppSettingsRepository
) {
    suspend operator fun invoke(
        periodId: Long,
        templates: List<MbbsCurriculumTemplate>
    ): Result {
        val period = periodRepo.getById(periodId) ?: return Result.PeriodNotFound
        if (period.profileType != StudentProfile.MEDICAL) return Result.NotMedical
        period.mbbsPhase ?: return Result.NoPhase
        val settings = settingsRepo.getOnce() ?: return Result.NoSettings
        if (settings.studentProfile != StudentProfile.MEDICAL) return Result.NotMedical

        if (templates.isEmpty()) return Result.NothingToAdd

        var inserted = 0
        var skipped = 0
        val skippedNames = mutableListOf<String>()
        val palette = Subject.DEFAULT_COLOR_PALETTE

        templates.forEachIndexed { index, tmpl ->
            val color = palette[index % palette.size]
            val result = createSubject(
                academicPeriodId = periodId,
                name = tmpl.name,
                code = tmpl.code,
                subjectType = null,
                classType = tmpl.classType,
                credits = tmpl.credits,
                subjectColor = color,
                teacherName = null,
                department = tmpl.department,
                minPostingHours = tmpl.minPostingHours,
                internalAssessmentDate1 = null,
                internalAssessmentDate2 = null
            )
            when (result) {
                is SubjectSaveResult.Success -> inserted++
                else -> {
                    skipped++
                    skippedNames += tmpl.name
                }
            }
        }
        return Result.Success(inserted = inserted, skipped = skipped, skippedNames = skippedNames)
    }

    sealed interface Result {
        data class Success(
            val inserted: Int,
            val skipped: Int,
            val skippedNames: List<String>
        ) : Result
        data object PeriodNotFound : Result
        data object NotMedical : Result
        data object NoPhase : Result
        data object NoSettings : Result
        data object NothingToAdd : Result
    }
}
