package com.studytrack.india.presentation.logbook

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.studytrack.india.core.model.CaseType
import com.studytrack.india.core.model.LogEntryType
import com.studytrack.india.core.util.LogbookConstants
import com.studytrack.india.presentation.common.DatePickerField
import com.studytrack.india.presentation.logbook.components.FacultyNameField
import com.studytrack.india.presentation.logbook.components.PatientInitialsField
import com.studytrack.india.presentation.logbook.components.PhotoCaptureRow
import com.studytrack.india.presentation.logbook.components.PrivacyReminderCard
import com.studytrack.india.presentation.logbook.components.SecureScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogbookEditScreen(
    onBack: () -> Unit,
    viewModel: LogbookEditViewModel = hiltViewModel()
) {
    SecureScreen {
        val state by viewModel.state.collectAsState()
        val snackbarHostState = remember { SnackbarHostState() }

        val cameraLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.TakePicture()
        ) { success ->
            viewModel.onPhotoCaptureResult(success)
        }

        LaunchedEffect(Unit) {
            viewModel.events.collect { ev ->
                when (ev) {
                    is LogbookEditEvent.NavigateBack -> onBack()
                    is LogbookEditEvent.ShowMessage -> snackbarHostState.showSnackbar(ev.text)
                    is LogbookEditEvent.LaunchCamera ->
                        cameraLauncher.launch(Uri.parse(ev.outputUri))
                }
            }
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(if (state.isEditing) "Edit entry" else "New entry")
                    },
                    navigationIcon = {
                        IconButton(onClick = viewModel::onCancel) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Cancel")
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = viewModel::onSave,
                            enabled = !state.isSubmitting
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = "Save")
                        }
                    }
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { padding ->
            if (state.isLoading) {
                Box(
                    Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }
                return@Scaffold
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PrivacyReminderCard()

                state.subject?.let { subj ->
                    Text(
                        "Subject: ${subj.name}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                LogEntryTypeRadios(
                    selected = state.logEntryType,
                    onSelect = viewModel::onLogEntryTypeChange
                )

                CaseTypeRadios(
                    selected = state.caseType,
                    onSelect = viewModel::onCaseTypeChange
                )

                DatePickerField(
                    label = "Encounter date",
                    selectedDate = state.date,
                    onDateSelected = viewModel::onDateChange
                )
                state.dateError?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 16.dp)
                    )
                }

                PatientInitialsField(
                    value = state.patientInitials,
                    onValueChange = viewModel::onPatientInitialsChange,
                    isError = state.patientInitialsError != null,
                    errorText = state.patientInitialsError
                )

                if (state.logEntryType == LogEntryType.CASE) {
                    OutlinedTextField(
                        value = state.diagnosis,
                        onValueChange = viewModel::onDiagnosisChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Diagnosis *") },
                        singleLine = true,
                        isError = state.diagnosisError != null,
                        supportingText = state.diagnosisError?.let { { Text(it) } }
                    )
                } else {
                    OutlinedTextField(
                        value = state.procedureName,
                        onValueChange = viewModel::onProcedureNameChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Procedure name *") },
                        singleLine = true,
                        isError = state.procedureNameError != null,
                        supportingText = state.procedureNameError?.let { { Text(it) } }
                    )
                }

                OutlinedTextField(
                    value = state.caseNotes,
                    onValueChange = viewModel::onCaseNotesChange,
                    modifier = Modifier.fillMaxWidth().height(160.dp),
                    label = { Text("Clinical notes (optional)") },
                    isError = state.caseNotesError != null,
                    supportingText = {
                        Text(
                            state.caseNotesError
                                ?: "${state.caseNotes.length} / ${LogbookConstants.MAX_CASE_NOTES_LENGTH}"
                        )
                    }
                )

                FacultyNameField(
                    value = state.facultyName,
                    onValueChange = viewModel::onFacultyNameChange,
                    isError = state.facultyNameError != null
                )

                PhotoCaptureRow(
                    thumbnail = state.photoThumbnail,
                    hasPhoto = state.committedAbsolutePath != null && !state.pendingPhotoRemoval,
                    onLaunchCapture = viewModel::onLaunchCaptureRequested,
                    onRemove = viewModel::onRemovePhoto
                )

                state.errorMessage?.let { msg ->
                    Text(msg, color = MaterialTheme.colorScheme.error)
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun LogEntryTypeRadios(
    selected: LogEntryType,
    onSelect: (LogEntryType) -> Unit
) {
    Column {
        Text(
            "Entry type",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LogEntryType.values().forEach { type ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = selected == type,
                    onClick = { onSelect(type) }
                )
                Spacer(Modifier.padding(start = 4.dp))
                Text(type.displayName)
            }
        }
    }
}

@Composable
private fun CaseTypeRadios(
    selected: CaseType,
    onSelect: (CaseType) -> Unit
) {
    Column {
        Text(
            "Setting",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        CaseType.values().forEach { type ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = selected == type,
                    onClick = { onSelect(type) }
                )
                Spacer(Modifier.padding(start = 4.dp))
                Text(type.displayName)
            }
        }
    }
}
