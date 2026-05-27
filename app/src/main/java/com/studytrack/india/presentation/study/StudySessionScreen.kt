package com.studytrack.india.presentation.study

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.studytrack.india.core.model.StudySessionState
import com.studytrack.india.presentation.study.components.ElapsedTimeDisplay
import com.studytrack.india.presentation.study.components.SubjectPickerDropdown

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudySessionScreen(
    onBack: () -> Unit,
    viewModel: StudySessionViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { ev ->
            when (ev) {
                is StudySessionEvent.NavigateBack -> onBack()
                is StudySessionEvent.ShowMessage -> snackbarHostState.showSnackbar(ev.text)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Study session") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (state.isLoading) {
            androidx.compose.foundation.layout.Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ElapsedTimeDisplay(
                elapsedMs = state.elapsedMs,
                isPaused = state.state is StudySessionState.Paused
            )

            when (state.state) {
                StudySessionState.Idle -> IdleControls(state, viewModel)
                is StudySessionState.Running -> RunningControls(state, viewModel)
                is StudySessionState.Paused -> PausedControls(state, viewModel)
            }

            state.errorMessage?.let { msg ->
                Spacer(Modifier.height(16.dp))
                Text(msg, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun IdleControls(state: StudySessionUiState, vm: StudySessionViewModel) {
    val selected = state.availableSubjects.firstOrNull { it.id == state.selectedSubjectId }
    SubjectPickerDropdown(
        subjects = state.availableSubjects,
        selected = selected,
        onSelect = { s -> vm.onSubjectSelected(s?.id) },
        enabled = true
    )
    Spacer(Modifier.height(12.dp))
    OutlinedTextField(
        value = state.notesDraft,
        onValueChange = vm::onNotesChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Notes (optional)") },
        singleLine = true
    )
    Spacer(Modifier.height(24.dp))
    Button(
        onClick = vm::onStart,
        enabled = !state.isBusy,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Start studying")
    }
}

@Composable
private fun RunningControls(state: StudySessionUiState, vm: StudySessionViewModel) {
    Text(
        text = "Studying — ${state.activeSubject?.name ?: "General study"}",
        style = MaterialTheme.typography.titleMedium
    )
    Spacer(Modifier.height(24.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        OutlinedButton(onClick = vm::onPause) { Text("Pause") }
        Button(onClick = vm::onStop) { Text("Stop") }
    }
    if (state.cancellable) {
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = vm::onCancel, modifier = Modifier.fillMaxWidth()) {
            Text("Discard (within first 60 s)")
        }
    }
}

@Composable
private fun PausedControls(state: StudySessionUiState, vm: StudySessionViewModel) {
    Text(
        text = "Paused — ${state.activeSubject?.name ?: "General study"}",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(24.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        Button(onClick = vm::onResume) { Text("Resume") }
        OutlinedButton(onClick = vm::onStop) { Text("Stop") }
    }
}
