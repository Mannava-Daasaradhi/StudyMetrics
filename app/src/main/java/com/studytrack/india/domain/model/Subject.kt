package com.studytrack.india.domain.model

import com.studytrack.india.core.model.MedicalClassType
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.core.model.SubjectType
import java.time.LocalDate

data class Subject(
    val id: Long,
    val academicPeriodId: Long,
    val name: String,
    val code: String,
    val subjectType: SubjectType?,
    val classType: MedicalClassType?,
    val credits: Int,
    val subjectColor: Int,
    val teacherName: String?,
    val department: String?,
    val minPostingHours: Int?,
    val internalAssessmentDate1: LocalDate?,
    val internalAssessmentDate2: LocalDate?,
    val createdAt: Long,

    // Mid-year opening balance carried over from before app tracking began.
    val priorHeld: Int = 0,
    val priorAttended: Int = 0
) {
    val isMedical: Boolean get() = classType != null
    val isClinicalPosting: Boolean get() = classType == MedicalClassType.CLINICAL_POSTING

    val hasPriorBaseline: Boolean get() = priorHeld > 0

    companion object {
        const val MAX_NAME_LENGTH: Int = 80
        const val MAX_CODE_LENGTH: Int = 20
        const val MAX_TEACHER_LENGTH: Int = 80
        const val MAX_DEPARTMENT_LENGTH: Int = 50
        const val MIN_CREDITS: Int = 1
        const val MAX_CREDITS: Int = 10
        const val MIN_POSTING_HOURS: Int = 0
        const val MAX_POSTING_HOURS: Int = 500
        // Sanity cap on a seeded opening balance — no real term has this many sessions.
        const val MAX_PRIOR_SESSIONS: Int = 2000

        val DEFAULT_COLOR_PALETTE: List<Int> = listOf(
            0xFFEF5350.toInt(),
            0xFFEC407A.toInt(),
            0xFFAB47BC.toInt(),
            0xFF7E57C2.toInt(),
            0xFF5C6BC0.toInt(),
            0xFF42A5F5.toInt(),
            0xFF26C6DA.toInt(),
            0xFF66BB6A.toInt(),
            0xFFD4E157.toInt(),
            0xFFFFCA28.toInt(),
            0xFFFFA726.toInt(),
            0xFF78909C.toInt()
        )

        val DEFAULT_COLOR: Int = DEFAULT_COLOR_PALETTE[5]
    }
}
