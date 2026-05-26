package com.studytrack.india.domain.model

data class PostingProgress(
    val postingId: Long,
    val department: String,
    val minHours: Int,
    val hoursDone: Int,
    val hoursShort: Int
) {
    val completionPercent: Float
        get() = if (minHours > 0) hoursDone.toFloat() / minHours.toFloat() * 100f else 100f
    val isComplete: Boolean get() = hoursShort == 0
}
