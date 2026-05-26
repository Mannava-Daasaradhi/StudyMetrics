package com.studytrack.india.presentation.slot

import com.studytrack.india.domain.model.ClassSlot
import com.studytrack.india.domain.model.Subject
import java.time.DayOfWeek

data class SlotListUiState(
    val isLoading: Boolean = true,
    val subject: Subject? = null,
    val slotsByDay: Map<DayOfWeek, List<ClassSlot>> = emptyMap(),
    val totalSlots: Int = 0,
    val errorMessage: String? = null,
    val notFound: Boolean = false
)
