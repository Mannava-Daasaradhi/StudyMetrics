package com.studytrack.india.domain.usecase.study

sealed interface StudySessionResult {
    data class Started(val sessionId: Long) : StudySessionResult
    data class Paused(val sessionId: Long) : StudySessionResult
    data class Resumed(val sessionId: Long) : StudySessionResult
    data class Stopped(val sessionId: Long, val activeMs: Long) : StudySessionResult
    data class Cancelled(val sessionId: Long) : StudySessionResult
    data object AlreadyActive : StudySessionResult
    data object NoActiveSession : StudySessionResult
    data object NotPaused : StudySessionResult
    data object NotRunning : StudySessionResult
    data object SubjectNotFound : StudySessionResult
    data object NotesTooLong : StudySessionResult
    data class Error(val message: String) : StudySessionResult
}
