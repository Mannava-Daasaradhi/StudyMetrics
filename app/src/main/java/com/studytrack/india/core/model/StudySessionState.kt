package com.studytrack.india.core.model

sealed interface StudySessionState {

    val sessionId: Long? get() = when (this) {
        is Idle -> null
        is Running -> id
        is Paused -> id
    }

    val subjectId: Long? get() = when (this) {
        is Idle -> null
        is Running -> subject
        is Paused -> subject
    }

    fun elapsedMs(nowMs: Long): Long = when (this) {
        is Idle -> 0L
        is Running -> (nowMs - startTimeMs - accumulatedPauseMs).coerceAtLeast(0L)
        is Paused -> (pausedAtMs - startTimeMs - accumulatedPauseMs).coerceAtLeast(0L)
    }

    val isRunning: Boolean get() = this is Running

    val isPaused: Boolean get() = this is Paused

    val hasActiveSession: Boolean get() = this !is Idle

    data object Idle : StudySessionState

    data class Running(
        val id: Long,
        val subject: Long?,
        val startTimeMs: Long,
        val accumulatedPauseMs: Long
    ) : StudySessionState

    data class Paused(
        val id: Long,
        val subject: Long?,
        val startTimeMs: Long,
        val accumulatedPauseMs: Long,
        val pausedAtMs: Long
    ) : StudySessionState
}
