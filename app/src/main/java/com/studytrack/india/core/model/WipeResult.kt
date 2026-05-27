package com.studytrack.india.core.model

sealed interface WipeResult {
    data object Success : WipeResult
    data class PartialSuccess(val failedSteps: List<String>) : WipeResult
    data class Error(val message: String) : WipeResult
}
