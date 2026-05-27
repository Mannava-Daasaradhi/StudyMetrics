package com.studytrack.india.data.session

import com.studytrack.india.core.model.StudySessionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StudySessionTickStateHolder @Inject constructor() {

    private val _state = MutableStateFlow<StudySessionState>(StudySessionState.Idle)
    val state: StateFlow<StudySessionState> = _state.asStateFlow()

    fun set(state: StudySessionState) { _state.value = state }

    fun current(): StudySessionState = _state.value

    fun clear() { _state.value = StudySessionState.Idle }
}
