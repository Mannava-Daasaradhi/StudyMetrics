package com.studytrack.india.domain.usecase.study

import com.studytrack.india.core.model.StudySessionState
import com.studytrack.india.data.session.StudySessionTickStateHolder
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

class ObserveStudySessionStateUseCase @Inject constructor(
    private val stateHolder: StudySessionTickStateHolder
) {
    operator fun invoke(): StateFlow<StudySessionState> = stateHolder.state
}
