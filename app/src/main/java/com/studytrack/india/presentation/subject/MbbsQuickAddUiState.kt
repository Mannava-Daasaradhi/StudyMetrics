package com.studytrack.india.presentation.subject

import com.studytrack.india.core.model.MbbsCurriculumTemplate
import com.studytrack.india.core.model.MbbsPhase

data class MbbsQuickAddUiState(
    val isLoading: Boolean = true,
    val phase: MbbsPhase? = null,
    val periodId: Long? = null,
    val periodName: String = "",
    val items: List<TemplateItem> = emptyList(),
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null
) {
    val isApplicable: Boolean get() = phase != null && periodId != null
    val selectedCount: Int get() = items.count { it.isSelected && !it.alreadyAdded }
    val canSubmit: Boolean get() = !isSubmitting && selectedCount > 0
    val canSelectAll: Boolean get() = items.any { !it.alreadyAdded && !it.isSelected }
    val canClear: Boolean get() = items.any { it.isSelected && !it.alreadyAdded }

    data class TemplateItem(
        val template: MbbsCurriculumTemplate,
        val alreadyAdded: Boolean,
        val isSelected: Boolean
    )
}

sealed interface MbbsQuickAddEvent {
    data class Completed(val inserted: Int, val skipped: Int) : MbbsQuickAddEvent
    data object NotApplicable : MbbsQuickAddEvent
}
