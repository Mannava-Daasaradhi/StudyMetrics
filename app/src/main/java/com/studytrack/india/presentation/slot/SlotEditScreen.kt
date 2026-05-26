package com.studytrack.india.presentation.slot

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
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studytrack.india.core.model.SessionType
import com.studytrack.india.presentation.common.DayOfWeekDropdown
import com.studytrack.india.presentation.common.TimePickerField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SlotEditScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: SlotEditViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                SlotEditEvent.Saved -> onSaved()
                SlotEditEvent.NotFound -> onBack()
                SlotEditEvent.SubjectNotFound -> onBack()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.isEditing) "Edit slot" else "New slot") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::onSave, enabled = state.canSave) {
                        Icon(Icons.Outlined.Check, contentDescription = "Save")
                    }
                }
            )
        }
    ) { inner ->
        if (state.isLoading) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.fillMaxSize().padding(inner),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = "Subject: ${state.subjectName}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))

            DayOfWeekDropdown(
                selected = state.dayOfWeek,
                onDaySelected = viewModel::onDayChange,
                modifier = Modifier.fillMaxWidth()
            )
            state.dayError?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
            Spacer(Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                TimePickerField(
                    label = "Start time",
                    selectedTime = state.startTime,
                    onTimeSelected = viewModel::onStartTimeChange,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                TimePickerField(
                    label = "End time",
                    selectedTime = state.endTime,
                    onTimeSelected = viewModel::onEndTimeChange,
                    modifier = Modifier.weight(1f).padding(start = 8.dp)
                )
            }
            state.timeError?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = state.roomNumber,
                onValueChange = viewModel::onRoomChange,
                label = { Text("Room number (optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))

            Text("Session type", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(4.dp))
            SessionType.entries.forEach { type ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = state.sessionType == type,
                        onClick = { viewModel.onSessionTypeChange(type) }
                    )
                    Text(type.displayName, style = MaterialTheme.typography.bodyMedium)
                }
            }

            state.generalError?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
