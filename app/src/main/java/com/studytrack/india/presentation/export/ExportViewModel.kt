package com.studytrack.india.presentation.export

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.model.ExportFile
import com.studytrack.india.core.model.ExportType
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.repository.AppSettingsRepository
import com.studytrack.india.domain.usecase.export.DeleteExportFileUseCase
import com.studytrack.india.domain.usecase.export.ExportResult
import com.studytrack.india.domain.usecase.export.GenerateAttendanceCsvUseCase
import com.studytrack.india.domain.usecase.export.GenerateAttendancePdfUseCase
import com.studytrack.india.domain.usecase.export.GenerateLogbookCsvUseCase
import com.studytrack.india.domain.usecase.export.GenerateStudySessionCsvUseCase
import com.studytrack.india.domain.usecase.export.GenerateSubjectCsvUseCase
import com.studytrack.india.domain.usecase.export.ObserveExportFilesUseCase
import com.studytrack.india.domain.usecase.period.GetActivePeriodUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class ExportViewModel @Inject constructor(
    private val appSettings: AppSettingsRepository,
    private val getActivePeriod: GetActivePeriodUseCase,
    private val observeExportFiles: ObserveExportFilesUseCase,
    private val generateAttendancePdf: GenerateAttendancePdfUseCase,
    private val generateAttendanceCsv: GenerateAttendanceCsvUseCase,
    private val generateStudySessionCsv: GenerateStudySessionCsvUseCase,
    private val generateLogbookCsv: GenerateLogbookCsvUseCase,
    private val generateSubjectCsv: GenerateSubjectCsvUseCase,
    private val deleteExportFile: DeleteExportFileUseCase,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter
) : ViewModel() {

    private val _state = MutableStateFlow(ExportUiState())
    val state: StateFlow<ExportUiState> = _state.asStateFlow()

    private val _events = Channel<ExportEvent>(capacity = Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var logbookWarningShownThisLaunch = false

    init {
        viewModelScope.launch {
            val settings = appSettings.observe().first() ?: return@launch
            val available = ExportType.entries.filter {
                !it.medicalOnly || settings.studentProfile == StudentProfile.MEDICAL
            }
            _state.update {
                it.copy(
                    studentProfile = settings.studentProfile,
                    availableTypes = available
                )
            }
            refreshRecentExports()
        }
    }

    fun onTypeSelected(type: ExportType) {
        _state.update { it.copy(selectedType = type) }
        when {
            type == ExportType.LOGBOOK_CSV && !logbookWarningShownThisLaunch -> {
                _state.update { it.copy(showLogbookWarning = true) }
            }
            type.requiresDateRange -> {
                viewModelScope.launch {
                    val (defaultStart, defaultEnd) = computeDefaultRange()
                    _state.update {
                        it.copy(
                            showDateRangePicker = true,
                            pendingStart = defaultStart,
                            pendingEnd = defaultEnd
                        )
                    }
                }
            }
            else -> generate(type, null, null)
        }
    }

    fun onLogbookWarningAcknowledged() {
        logbookWarningShownThisLaunch = true
        viewModelScope.launch {
            val (defaultStart, defaultEnd) = computeDefaultRange()
            _state.update {
                it.copy(
                    showLogbookWarning = false,
                    showDateRangePicker = true,
                    pendingStart = defaultStart,
                    pendingEnd = defaultEnd
                )
            }
        }
    }

    fun onLogbookWarningDismissed() {
        _state.update { it.copy(showLogbookWarning = false, selectedType = null) }
    }

    fun onDateRangeSelected(start: LocalDate, end: LocalDate) {
        val type = _state.value.selectedType ?: return
        _state.update {
            it.copy(
                showDateRangePicker = false,
                pendingStart = start,
                pendingEnd = end
            )
        }
        generate(type, start, end)
    }

    fun onDateRangeCancelled() {
        _state.update {
            it.copy(
                showDateRangePicker = false,
                selectedType = null,
                pendingStart = null,
                pendingEnd = null
            )
        }
    }

    fun onShare(file: ExportFile) {
        viewModelScope.launch { _events.send(ExportEvent.Share(file)) }
    }

    fun onOpen(file: ExportFile) {
        viewModelScope.launch { _events.send(ExportEvent.Open(file)) }
    }

    fun onDelete(file: ExportFile) {
        viewModelScope.launch {
            val ok = deleteExportFile(file.absolutePath)
            if (ok) {
                refreshRecentExports()
                _state.update { it.copy(snackbarMessage = "Deleted ${file.fileName}") }
            } else {
                _state.update { it.copy(snackbarMessage = "Couldn't delete the file.") }
            }
        }
    }

    fun onSnackbarShown() {
        _state.update { it.copy(snackbarMessage = null) }
    }

    private fun generate(type: ExportType, start: LocalDate?, end: LocalDate?) {
        _state.update {
            it.copy(
                isGenerating = true,
                generationLabel = "Generating ${type.displayName}…"
            )
        }
        viewModelScope.launch {
            val result = runCatching {
                when (type) {
                    ExportType.ATTENDANCE_PDF -> generateAttendancePdf()
                    ExportType.SUBJECT_CSV -> generateSubjectCsv()
                    ExportType.ATTENDANCE_CSV -> generateAttendanceCsv(start!!, end!!)
                    ExportType.STUDY_SESSION_CSV -> generateStudySessionCsv(start!!, end!!)
                    ExportType.LOGBOOK_CSV -> generateLogbookCsv(start!!, end!!)
                }
            }.getOrElse {
                crashReporter.recordCrash(it, "export.viewmodel.generate")
                ExportResult.Error(it.message ?: "Generation failed")
            }
            handleResult(result)
        }
    }

    private suspend fun handleResult(result: ExportResult) {
        when (result) {
            is ExportResult.Success -> {
                refreshRecentExports()
                _state.update {
                    it.copy(
                        isGenerating = false,
                        generationLabel = "",
                        selectedType = null,
                        pendingStart = null,
                        pendingEnd = null,
                        snackbarMessage = "${result.file.fileName} ready"
                    )
                }
                _events.send(ExportEvent.Share(result.file))
            }
            ExportResult.NoActivePeriod -> showError(
                "No active period — create one in Settings → Academic periods first."
            )
            ExportResult.NoData -> showError("Nothing to export in that date range.")
            ExportResult.InvalidRange -> showError(
                "Invalid date range — end must be on or before today, and after start."
            )
            ExportResult.NotMedical -> showError("Logbook export is for the medical profile only.")
            ExportResult.StorageFull -> showError("Out of storage — clear some space and try again.")
            ExportResult.WriteFailed -> showError("Couldn't write the export file.")
            is ExportResult.Error -> showError(result.message)
        }
    }

    private fun showError(message: String) {
        _state.update {
            it.copy(
                isGenerating = false,
                generationLabel = "",
                selectedType = null,
                pendingStart = null,
                pendingEnd = null,
                snackbarMessage = message
            )
        }
    }

    private suspend fun refreshRecentExports() {
        val files = observeExportFiles().first()
        _state.update { it.copy(recentExports = files) }
    }

    private suspend fun computeDefaultRange(): Pair<LocalDate, LocalDate> {
        val today = clock.today()
        val period = getActivePeriod().first()
        val start = period?.startDate?.coerceAtMost(today) ?: today.minusDays(30)
        return start to today
    }
}
