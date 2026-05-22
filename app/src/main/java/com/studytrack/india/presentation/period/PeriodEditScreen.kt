package com.studytrack.india.presentation.period

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studytrack.india.presentation.common.DatePickerField
import com.studytrack.india.presentation.common.MbbsPhaseDropdown

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeriodEditScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: PeriodEditViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                PeriodEditEvent.Saved -> onSaved()
                PeriodEditEvent.PeriodNotFound -> onBack()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.isEditing) "Edit Period" else "New Period") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(onClick = viewModel::onSave, enabled = state.canSave) {
                        if (state.isSubmitting) CircularProgressIndicator(modifier = Modifier.size(20.dp))
                        else Text("Save")
                    }
                }
            )
        }
    ) { inner ->
        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(inner)) {
                CircularProgressIndicator(modifier = Modifier.padding(24.dp))
            }
            return@Scaffold
        }
        Column(
            modifier = Modifier.fillMaxSize().padding(inner).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = state.name,
                onValueChange = viewModel::onNameChange,
                label = { Text("Name") },
                singleLine = true,
                isError = state.nameError != null,
                supportingText = { state.nameError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            DatePickerField(
                label = "Start date",
                selectedDate = state.startDate,
                onDateSelected = viewModel::onStartDateChange
            )

            DatePickerField(
                label = "End date",
                selectedDate = state.endDate,
                onDateSelected = viewModel::onEndDateChange
            )

            state.dateError?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            if (state.isMedical) {
                MbbsPhaseDropdown(
                    selected = state.mbbsPhase,
                    onPhaseSelected = viewModel::onMbbsPhaseChange
                )
                state.phaseError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
