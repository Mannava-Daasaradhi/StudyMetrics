package com.studytrack.india.domain.usecase.logbook

sealed interface LogbookSaveResult {
    data class Success(val id: Long) : LogbookSaveResult
    data object SubjectNotFound : LogbookSaveResult
    data object PatientInitialsBlank : LogbookSaveResult
    data object PatientInitialsTooLong : LogbookSaveResult
    data object PatientInitialsContainsName : LogbookSaveResult
    data object DiagnosisRequired : LogbookSaveResult
    data object DiagnosisTooLong : LogbookSaveResult
    data object ProcedureNameRequired : LogbookSaveResult
    data object ProcedureNameTooLong : LogbookSaveResult
    data object CaseNotesTooLong : LogbookSaveResult
    data object FacultyNameTooLong : LogbookSaveResult
    data object DateInFuture : LogbookSaveResult
    data class Error(val message: String) : LogbookSaveResult
}
