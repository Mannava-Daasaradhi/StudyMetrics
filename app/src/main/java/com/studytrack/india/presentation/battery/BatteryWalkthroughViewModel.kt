package com.studytrack.india.presentation.battery

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.model.OemIntentTarget
import com.studytrack.india.core.model.OemStep
import com.studytrack.india.domain.usecase.home.CheckBatteryOptimizationUseCase
import com.studytrack.india.domain.usecase.home.GetOemInstructionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BatteryWalkthroughViewModel @Inject constructor(
    private val getInstructions: GetOemInstructionsUseCase,
    private val checkBattery: CheckBatteryOptimizationUseCase,
    private val crashReporter: CrashReporter,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _state = MutableStateFlow(BatteryWalkthroughUiState())
    val state: StateFlow<BatteryWalkthroughUiState> = _state.asStateFlow()

    private val _events = Channel<BatteryWalkthroughEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        try {
            val instruction = getInstructions()
            _state.update {
                it.copy(
                    isLoading = false,
                    instruction = instruction,
                    status = checkBattery()
                )
            }
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "BatteryWalkthroughViewModel.init")
            _state.update {
                it.copy(isLoading = false, errorMessage = t.message ?: "Could not load")
            }
        }
        // Re-check battery status every 2s while screen is open
        viewModelScope.launch {
            while (isActive) {
                _state.update { it.copy(status = checkBattery()) }
                delay(2000L)
            }
        }
    }

    fun onRequestIgnore() {
        val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
            data = Uri.parse("package:${context.packageName}")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        _events.trySend(BatteryWalkthroughEvent.LaunchIntent(intent))
    }

    fun onStepClick(step: OemStep) {
        val intent = resolveStepIntent(step)
        if (intent == null) {
            _events.trySend(BatteryWalkthroughEvent.ShowMessage(
                "This step has to be performed manually — please follow the text instructions."
            ))
            return
        }
        _events.trySend(BatteryWalkthroughEvent.LaunchIntent(intent))
    }

    private fun resolveStepIntent(step: OemStep): Intent? {
        // Try the component target first
        step.intentTarget?.let { tgt ->
            val intent = Intent().apply {
                component = ComponentName(tgt.packageName, tgt.className)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            if (intent.resolveActivity(context.packageManager) != null) return intent
        }
        // Fallback to the action
        step.fallbackIntentAction?.let { action ->
            val intent = when (action) {
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS -> Intent(action).apply {
                    data = Uri.parse("package:${context.packageName}")
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                "android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS" -> Intent(action).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                else -> Intent(action).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK }
            }
            if (intent.resolveActivity(context.packageManager) != null) return intent
        }
        // Generic fallback — always resolves on AOSP
        return Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:${context.packageName}")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
    }
}
