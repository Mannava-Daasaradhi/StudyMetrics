package com.studytrack.india.presentation.subject

import com.studytrack.india.core.model.MedicalClassType
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.core.model.SubjectType
import com.studytrack.india.domain.model.Subject
import java.time.LocalDate

data class SubjectEditUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val academicPeriodId: Long = 0L,
    val profileType: StudentProfile? = null,
    val name: String = "",
    val nameError: String? = null,
    val code: String = "",
    val codeError: String? = null,
    val subjectType: SubjectType? = null,
    val classType: MedicalClassType? = null,
    val credits: Int = Subject.MIN_CREDITS,
    val subjectColor: Int = Subject.DEFAULT_COLOR,
    val teacherName: String = "",
    val department: String = "",
    val departmentError: String? = null,
    val minPostingHoursText: String = "",
    val minPostingHoursError: String? = null,
    val internalAssessmentDate1: LocalDate? = null,
    val internalAssessmentDate2: LocalDate? = null,
    val generalError: String? = null
) {
    val isMedical: Boolean get() = profileType == StudentProfile.MEDICAL
    val isClinicalPosting: Boolean get() = classType == MedicalClassType.CLINICAL_POSTING

    val canSave: Boolean get() = academicPeriodId > 0L &&
        name.isNotBlank() &&
        code.isNotBlank() &&
        (if (isMedical) classType != null else subjectType != null) &&
        !isSaving
}

sealed interface SubjectEditEvent {
    object Saved : SubjectEditEvent
    object NotFound : SubjectEditEvent
    object NoActivePeriod : SubjectEditEvent
}
