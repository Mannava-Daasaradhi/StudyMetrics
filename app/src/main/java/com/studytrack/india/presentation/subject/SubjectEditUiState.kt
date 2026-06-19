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
    // Mid-year opening balance (all optional, kept as text while editing).
    val priorHeldText: String = "",
    val priorAttendedText: String = "",
    val priorPercentText: String = "",
    val generalError: String? = null
) {
    val isMedical: Boolean get() = profileType == StudentProfile.MEDICAL
    val isClinicalPosting: Boolean get() = classType == MedicalClassType.CLINICAL_POSTING

    val priorHeldValue: Int? get() = priorHeldText.toIntOrNull()
    val priorAttendedValue: Int? get() = priorAttendedText.toIntOrNull()

    // Invalid when attended exceeds held, or held is over the sanity cap.
    val baselineInvalid: Boolean get() {
        val held = priorHeldValue
        val attended = priorAttendedValue
        return (held != null && held > Subject.MAX_PRIOR_SESSIONS) ||
            (attended != null && (held == null || attended > held))
    }

    // Live "= NN.N%" readout once both counts are present.
    val priorPercentLabel: String? get() {
        val held = priorHeldValue ?: return null
        val attended = priorAttendedValue ?: return null
        if (held <= 0 || attended > held) return null
        return "= %.1f%%".format(attended.toFloat() / held.toFloat() * 100f)
    }

    val canSave: Boolean get() = academicPeriodId > 0L &&
        name.isNotBlank() &&
        code.isNotBlank() &&
        (if (isMedical) classType != null else subjectType != null) &&
        !baselineInvalid &&
        !isSaving
}

sealed interface SubjectEditEvent {
    object Saved : SubjectEditEvent
    object NotFound : SubjectEditEvent
    object NoActivePeriod : SubjectEditEvent
}
