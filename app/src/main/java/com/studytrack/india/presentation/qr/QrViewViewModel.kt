package com.studytrack.india.presentation.qr

import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.core.util.QrCodeGenerator
import com.studytrack.india.core.util.QrConstants
import com.studytrack.india.domain.model.QrPayload
import com.studytrack.india.domain.repository.ClassSlotRepository
import com.studytrack.india.domain.repository.SubjectRepository
import com.studytrack.india.domain.usecase.qr.GenerateQrCodeUseCase
import com.studytrack.india.domain.usecase.qr.GetQrCodeForSubjectUseCase
import com.studytrack.india.domain.usecase.qr.QrSaveResult
import com.studytrack.india.domain.usecase.qr.RotateQrCodeUseCase
import com.studytrack.india.presentation.navigation.Destinations
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

@HiltViewModel
class QrViewViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val subjectRepo: SubjectRepository,
    private val slotRepo: ClassSlotRepository,
    private val getCode: GetQrCodeForSubjectUseCase,
    private val generate: GenerateQrCodeUseCase,
    private val rotate: RotateQrCodeUseCase,
    private val generator: QrCodeGenerator,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter,
    savedState: SavedStateHandle
) : ViewModel() {

    private val subjectId: Long = savedState[Destinations.QrView.ARG_SUBJECT_ID] ?: 0L

    private val _state = MutableStateFlow(QrViewUiState())
    val state: StateFlow<QrViewUiState> = _state.asStateFlow()

    private val _events = Channel<QrViewEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            val subject = subjectRepo.getById(subjectId)
            if (subject == null) {
                _state.value = QrViewUiState(
                    isLoading = false,
                    errorMessage = "Subject not found (id=$subjectId)"
                )
                return@launch
            }
            _state.update { it.copy(subject = subject) }
            // Ensure a code exists (idempotent).
            when (val r = generate(subjectId)) {
                is QrSaveResult.Success -> {
                    _state.update { it.copy(qrCode = r.code, isLoading = false) }
                    renderBitmap(r.code.code)
                }
                QrSaveResult.SubjectNotFound -> _state.update {
                    it.copy(isLoading = false, errorMessage = "Subject not found")
                }
                is QrSaveResult.Error -> _state.update {
                    it.copy(isLoading = false, errorMessage = r.message)
                }
                else -> _state.update { it.copy(isLoading = false) }
            }
        }
        // Observe rotations / external changes.
        viewModelScope.launch {
            getCode(subjectId).collect { fresh ->
                if (fresh != null && fresh.code != _state.value.qrCode?.code) {
                    _state.update { it.copy(qrCode = fresh) }
                    renderBitmap(fresh.code)
                }
            }
        }
    }

    fun onRotate() {
        if (_state.value.isRotating) return
        _state.update { it.copy(isRotating = true) }
        viewModelScope.launch {
            when (val r = rotate(subjectId)) {
                is QrSaveResult.Success -> {
                    _state.update { it.copy(qrCode = r.code, isRotating = false) }
                    renderBitmap(r.code.code)
                    _events.trySend(QrViewEvent.ShowMessage("QR code rotated"))
                }
                is QrSaveResult.Error -> {
                    _state.update { it.copy(isRotating = false, errorMessage = r.message) }
                    _events.trySend(QrViewEvent.ShowMessage("Could not rotate: ${r.message}"))
                }
                else -> _state.update { it.copy(isRotating = false) }
            }
        }
    }

    /**
     * Build a payload for the FIRST slot of this subject (any day) so the
     * Bitmap is a valid scannable QR for that slot. If the subject has no
     * slots, build a payload with slotId=0 (which the scanner will reject
     * with SlotNotFound — but the user can still print the code for
     * inspection).
     *
     * Why one slot, not "today's slot": the QR payload encodes a fixed
     * slotId. A user printing the QR for posting on the classroom wall
     * needs a stable target; "today's slot" would expire daily. v1 uses
     * the smallest-id slot for that subject; future versions may add a
     * slot picker.
     */
    private suspend fun renderBitmap(code: String) {
        try {
            val slots = slotRepo.observeBySubject(subjectId).first()
            val slotId = slots.minByOrNull { it.id }?.id ?: 0L
            val payload = QrPayload.build(
                code = code,
                slotId = slotId,
                date = clock.today()
            ).format()
            val bmp: Bitmap = generator.render(payload)
            _state.update { it.copy(bitmap = bmp) }
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "QrViewViewModel.renderBitmap")
            _state.update { it.copy(errorMessage = "Could not render QR: ${t.message}") }
        }
    }

    fun onShare() {
        val bmp = _state.value.bitmap ?: return
        viewModelScope.launch {
            try {
                val dir = File(context.cacheDir, QrConstants.QR_CACHE_SUBDIR).apply {
                    if (!exists()) mkdirs()
                }
                val file = File(dir, "qr-$subjectId.png")
                FileOutputStream(file).use { out ->
                    bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                _events.trySend(QrViewEvent.ShareBitmapFile(file.absolutePath))
            } catch (t: Throwable) {
                crashReporter.recordCrash(t, "QrViewViewModel.onShare")
                _events.trySend(QrViewEvent.ShowMessage("Could not prepare share: ${t.message}"))
            }
        }
    }
}
