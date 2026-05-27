package com.studytrack.india.presentation.battery

import com.studytrack.india.core.model.BatteryOptimizationStatus
import com.studytrack.india.core.model.OemInstruction

data class BatteryWalkthroughUiState(
    val isLoading: Boolean = true,
    val instruction: OemInstruction? = null,
    val status: BatteryOptimizationStatus = BatteryOptimizationStatus.UNKNOWN,
    val errorMessage: String? = null
)

sealed interface BatteryWalkthroughEvent {
    data class LaunchIntent(val intent: android.content.Intent) : BatteryWalkthroughEvent
    data class ShowMessage(val text: String) : BatteryWalkthroughEvent
}
