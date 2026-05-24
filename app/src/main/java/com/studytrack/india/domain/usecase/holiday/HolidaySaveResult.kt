package com.studytrack.india.domain.usecase.holiday

sealed interface HolidaySaveResult {
    data class Success(val holidayId: Long) : HolidaySaveResult
    data object BlankName : HolidaySaveResult
    data object NotFound : HolidaySaveResult
    data object NotEditable : HolidaySaveResult
    data object DuplicateOnDate : HolidaySaveResult
}
