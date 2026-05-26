package com.studytrack.india.domain.model

import com.studytrack.india.core.model.AttendanceCategoryStatus
import com.studytrack.india.core.model.MedicalClassType
import com.studytrack.india.core.model.SubjectType

data class AttendanceSummary(
    val subjectId: Long,
    val subjectName: String,
    val subjectCode: String,
    val subjectColor: Int,
    val subjectType: SubjectType?,
    val classType: MedicalClassType?,
    val totalHeld: Int,
    val totalAttended: Int,
    val totalScheduled: Int,
    val currentPercent: Float,
    val maxAchievablePercent: Float,
    val status: AttendanceCategoryStatus,
    val thresholdPercent: Float,
    val postingProgress: List<PostingProgress>,
    val totalHoursShort: Int
) {
    val remainingScheduled: Int get() = (totalScheduled - totalHeld).coerceAtLeast(0)
    val hasAnyHeld: Boolean get() = totalHeld > 0
    val isClinical: Boolean
        get() = classType == MedicalClassType.CLINICAL_POSTING ||
            classType == MedicalClassType.WARD_ROUND
}
