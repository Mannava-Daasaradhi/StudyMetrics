package com.studytrack.india.domain.usecase.subject

sealed interface SubjectSaveResult {
    data class Success(val id: Long) : SubjectSaveResult
    object BlankName : SubjectSaveResult
    object BlankCode : SubjectSaveResult
    object InvalidCredits : SubjectSaveResult
    object PeriodNotFound : SubjectSaveResult
    object NoSettings : SubjectSaveResult
    object ProfileMismatch : SubjectSaveResult
    object MissingSubjectType : SubjectSaveResult
    object UnexpectedSubjectType : SubjectSaveResult
    object MissingClassType : SubjectSaveResult
    object UnexpectedClassType : SubjectSaveResult
    object InvalidPostingHours : SubjectSaveResult
    object InvalidBaseline : SubjectSaveResult
    object DuplicateCode : SubjectSaveResult
    object NotFound : SubjectSaveResult
    data class Error(val message: String) : SubjectSaveResult
}
