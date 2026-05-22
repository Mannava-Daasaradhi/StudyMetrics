package com.studytrack.india.domain.usecase.period

sealed interface PeriodSaveResult {
    data class Success(val periodId: Long) : PeriodSaveResult
    data object BlankName : PeriodSaveResult
    data object InvalidDateRange : PeriodSaveResult
    data object MissingPhase : PeriodSaveResult
    data object UnexpectedPhase : PeriodSaveResult
    data object NotFound : PeriodSaveResult
}
