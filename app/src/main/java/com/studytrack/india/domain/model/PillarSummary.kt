package com.studytrack.india.domain.model

import com.studytrack.india.core.model.AttendanceCategoryStatus

data class PillarSummary(
    val pillar: Pillar,
    val totalHeld: Int,
    val totalAttended: Int,
    val totalScheduled: Int,
    val currentPercent: Float,
    val maxAchievablePercent: Float,
    val status: AttendanceCategoryStatus,
    val thresholdPercent: Float,
    val subjectCount: Int
) {
    enum class Pillar(val displayName: String) {
        THEORY("Theory"),
        PRACTICAL("Practical"),
        CLINICAL("Clinical")
    }
}
