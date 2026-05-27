package com.studytrack.india.core.model

import java.time.LocalDate

data class StudySessionAggregate(
    val key: AggregateKey,
    val sessionCount: Int,
    val activeMinutes: Int,
    val wallClockMinutes: Int
) {
    sealed interface AggregateKey {
        data class Day(val date: LocalDate) : AggregateKey
        data class Subject(val subjectId: Long?) : AggregateKey
    }
}
