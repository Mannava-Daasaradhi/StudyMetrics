package com.studytrack.india.presentation.qr

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.core.util.QrConstants
import com.studytrack.india.domain.usecase.qr.HandleQrScanUseCase
import com.studytrack.india.domain.usecase.qr.QrScanResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QrScannerViewModel @Inject constructor(
    private val handleScan: HandleQrScanUseCase,
    private val clock: IndianClock
) : ViewModel() {

    private val _state = MutableStateFlow(QrScannerUiState())
    val state: StateFlow<QrScannerUiState> = _state.asStateFlow()

    private val _events = Channel<QrScannerEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    /**
     * Track the last raw payload + its arrival timestamp so duplicates seen
     * within SCAN_DEBOUNCE_MS are dropped silently. This prevents the
     * "camera sees QR for 30 consecutive frames → 30 toasts" problem.
     */
    @Volatile private var lastRaw: String? = null
    @Volatile private var lastSeenEpochMs: Long = 0L

    fun onCameraReady(ready: Boolean) {
        _state.update { it.copy(cameraReady = ready) }
    }

    fun onTorchToggle() {
        _state.update { it.copy(torchOn = !it.torchOn) }
    }

    fun onRawDetected(raw: String) {
        val now = clock.toEpochMillis(clock.currentDateTime())
        val cooldown = _state.value.cooldownUntilEpochMs
        if (cooldown != null && now < cooldown) return            // hard freeze
        if (raw == lastRaw && now - lastSeenEpochMs < QrConstants.SCAN_DEBOUNCE_MS) return
        lastRaw = raw
        lastSeenEpochMs = now

        if (_state.value.isProcessing) return
        _state.update { it.copy(isProcessing = true) }
        viewModelScope.launch {
            val result = handleScan(raw)
            val cooldownUntil = clock.toEpochMillis(clock.currentDateTime()) +
                    QrConstants.SCAN_DEBOUNCE_MS
            _state.update {
                it.copy(
                    isProcessing = false,
                    lastResult = result,
                    cooldownUntilEpochMs = cooldownUntil
                )
            }
            val message = when (result) {
                is QrScanResult.Success ->
                    "Marked present for ${result.subject.name}"
                is QrScanResult.Duplicate ->
                    "Already marked for today's session"
                is QrScanResult.Holiday ->
                    "Today is a holiday — attendance not recorded"
                is QrScanResult.WrongDay ->
                    "This slot is on ${result.slotDay.name}, today is ${result.today.name}"
                is QrScanResult.WrongDate ->
                    "QR is dated ${result.payloadDate}, today is ${result.today}"
                is QrScanResult.OutsideWindow ->
                    "Outside the ±15-minute window"
                is QrScanResult.SlotNotFound ->
                    "Slot not found (slotId=${result.slotId})"
                is QrScanResult.SubjectNotFound ->
                    "Subject not found (subjectId=${result.subjectId})"
                is QrScanResult.NoCodeConfigured ->
                    "No QR code is configured for this subject"
                is QrScanResult.CodeMismatch ->
                    "This QR does not belong to a known subject"
                is QrScanResult.InvalidPayload ->
                    "Not a StudyMetrics QR code"
                is QrScanResult.OutOfPeriod ->
                    "Date is outside the active academic period"
                is QrScanResult.Error ->
                    "Could not process: ${result.message}"
            }
            _events.trySend(QrScannerEvent.ShowMessage(message))
        }
    }

    fun clearCooldown() {
        _state.update { it.copy(cooldownUntilEpochMs = null) }
    }
}
