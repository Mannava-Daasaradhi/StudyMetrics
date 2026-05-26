package com.studytrack.india.domain.usecase.slot

sealed interface SlotSaveResult {
    data class Success(val slotId: Long) : SlotSaveResult
    data object InvalidTimeRange : SlotSaveResult
    data object SubjectNotFound : SlotSaveResult
    data object DuplicateSlot : SlotSaveResult
    data object NotFound : SlotSaveResult
    data class Error(val message: String) : SlotSaveResult
}
