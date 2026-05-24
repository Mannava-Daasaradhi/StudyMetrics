package com.studytrack.india.presentation.holiday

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HolidayEditScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: HolidayEditViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                HolidayEditEvent.Saved -> onSaved()
                HolidayEditEvent.NotFound -> {
                    snackbarHostState.showSnackbar("Holiday no longer exists")
                    onBack()
                }
                HolidayEditEvent.NotEditable -> {
                    snackbarHostState.showSnackbar("Official holidays cannot be edited")
                    onBack()
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.isEditing) "Edit Custom Holiday" else "New Custom Holiday") },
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
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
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
                label = { Text("Holiday name") },
                singleLine = true,
                isError = state.nameError != null,
                supportingText = { state.nameError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )
            DatePickerField(
                label = "Date",
                selectedDate = state.date,
                onDateSelected = viewModel::onDateChange
            )
            state.dateError?.let {
                Text(it, color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall)
            }
            OutlinedTextField(
                value = state.state,
                onValueChange = viewModel::onStateChange,
                label = { Text("State (optional)") },
                singleLine = true,
                supportingText = { Text("e.g. Tamil Nadu, West Bengal — leave blank if nation-wide") },
                modifier = Modifier.fillMaxWidth()
            )
            state.saveError?.let {
                Text(it, color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
