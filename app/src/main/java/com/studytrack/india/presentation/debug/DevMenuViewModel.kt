package com.studytrack.india.presentation.debug

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.debug.DebugSeeder
import com.studytrack.india.core.debug.LogRingBuffer
import com.studytrack.india.domain.usecase.period.GetAllPeriodsUseCase
import com.studytrack.india.domain.usecase.settings.GetAppSettingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DevMenuViewModel @Inject constructor(
    getAppSettings: GetAppSettingsUseCase,
    getAllPeriods: GetAllPeriodsUseCase,
    private val debugSeeder: DebugSeeder,
    private val crashReporter: CrashReporter,
    private val logRingBuffer: LogRingBuffer
) : ViewModel() {

    private val _uiState = MutableStateFlow(DevMenuUiState())
    val uiState: StateFlow<DevMenuUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        viewModelScope.launch {
            combine(getAppSettings(), getAllPeriods()) { s, p -> s to p }.collect { (settings, periods) ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        settingsDump = settings?.toString() ?: "null (onboarding not complete)",
                        periodCount = periods.size,
                        activePeriodId = settings?.activeAcademicPeriodId ?: 0L,
                        crashLogFiles = crashReporter.listLogFiles()
                            .map { f -> CrashLogFileInfo(f.name, f.length()) },
                        recentLogLines = logRingBuffer.snapshot()
                    )
                }
            }
        }
    }

    fun onSeedSampleData() {
        viewModelScope.launch {
            when (val r = debugSeeder.seedSamplePeriod()) {
                is DebugSeeder.SeedResult.Success ->
                    _messages.tryEmit("Sample period created (id=${r.periodId})")
                DebugSeeder.SeedResult.NoSettings ->
                    _messages.tryEmit("Onboarding not complete - cannot seed")
                is DebugSeeder.SeedResult.Error ->
                    _messages.tryEmit("Seed failed: ${r.message}")
            }
        }
    }

    fun onClearAllPeriods() {
        viewModelScope.launch {
            when (val r = debugSeeder.clearAllPeriods()) {
                DebugSeeder.ClearResult.Success ->
                    _messages.tryEmit("All periods cleared; active reset")
                is DebugSeeder.ClearResult.Error ->
                    _messages.tryEmit("Clear failed: ${r.message}")
            }
        }
    }

    fun onClearCrashLogs() {
        crashReporter.clearAllLogs()
        _uiState.update { it.copy(crashLogFiles = emptyList()) }
        viewModelScope.launch { _messages.tryEmit("Crash logs cleared") }
    }

    fun onClearLogBuffer() {
        logRingBuffer.clear()
        _uiState.update { it.copy(recentLogLines = emptyList()) }
        viewModelScope.launch { _messages.tryEmit("Log buffer cleared") }
    }

    fun onRefreshLogBuffer() {
        _uiState.update { it.copy(recentLogLines = logRingBuffer.snapshot()) }
    }

    fun onForceCrash() {
        throw RuntimeException("Forced crash from DevMenu - testing crash reporter")
    }
}
