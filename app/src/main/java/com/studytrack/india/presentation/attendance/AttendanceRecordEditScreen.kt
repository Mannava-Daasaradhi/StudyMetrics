package com.studytrack.india.presentation.attendance

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studytrack.india.core.model.AttendanceStatus
import com.studytrack.india.core.util.IstFormatters
import com.studytrack.india.domain.model.ClassSlot
import com.studytrack.india.domain.model.ClinicalPosting
import com.studytrack.india.presentation.common.DatePickerField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceRecordEditScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: AttendanceRecordEditViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                AttendanceRecordEditEvent.Saved -> onSaved()
                AttendanceRecordEditEvent.NotFound -> onBack()
                AttendanceRecordEditEvent.SubjectNotFound -> onBack()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.isEditing) "Edit record" else "Record attendance") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.onSave() },
                        enabled = state.canSave
                    ) {
                        Icon(Icons.Outlined.Check, contentDescription = "Save")
                    }
                }
            )
        }
    ) { inner ->
        if (state.isLoading) {
            Column(
                modifier = Modifier.fillMaxSize().padding(inner),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(32.dp))
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            state.subject?.let { subject ->
                Text(
                    "Subject: ${subject.name} (${subject.code})",
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(Modifier.height(16.dp))
            }

            DatePickerField(
                label = "Date",
                selectedDate = state.date,
                onDateSelected = { viewModel.onDateChange(it) },
                modifier = Modifier.fillMaxWidth()
            )
            state.dateError?.let {
                Spacer(Modifier.height(4.dp))
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }

            if (!state.isEditing) {
                Spacer(Modifier.height(16.dp))

                if (state.availableSlots.isNotEmpty()) {
                    SlotDropdown(
                        slots = state.availableSlots,
                        selectedSlotId = state.selectedSlotId,
                        enabled = state.selectedPostingId == null,
                        onSlotSelected = { viewModel.onSlotChange(it) }
                    )
                    Spacer(Modifier.height(12.dp))
                }

                if (state.availablePostings.isNotEmpty()) {
                    PostingDropdown(
                        postings = state.availablePostings,
                        selectedPostingId = state.selectedPostingId,
                        enabled = state.selectedSlotId == null,
                        onPostingSelected = { viewModel.onPostingChange(it) }
                    )
                    Spacer(Modifier.height(12.dp))
                }

                state.linkError?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(8.dp))
                }
            }

            Spacer(Modifier.height(8.dp))
            Text("Status", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(4.dp))
            AttendanceStatus.entries.forEach { status ->
                androidx.compose.foundation.layout.Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    RadioButton(
                        selected = state.status == status,
                        onClick = { viewModel.onStatusChange(status) }
                    )
                    Text(status.displayName, style = MaterialTheme.typography.bodyMedium)
                }
            }

            if (state.isPostingLinked && state.status.countsAsAttended) {
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = state.hoursText,
                    onValueChange = { viewModel.onHoursChange(it) },
                    label = { Text("Hours attended") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = state.hoursError != null,
                    supportingText = state.hoursError?.let { { Text(it) } },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = state.notes,
                onValueChange = { viewModel.onNotesChange(it) },
                label = { Text("Notes (optional)") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            state.generalError?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SlotDropdown(
    slots: List<ClassSlot>,
    selectedSlotId: Long?,
    enabled: Boolean,
    onSlotSelected: (Long?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedSlot = slots.firstOrNull { it.id == selectedSlotId }
    val displayText = selectedSlot?.let { slot ->
        val day = slot.dayOfWeek.name.lowercase().replaceFirstChar { it.uppercase() }.take(3)
        val start = slot.startTime.format(IstFormatters.TIME_HHMM_24H)
        val end = slot.endTime.format(IstFormatters.TIME_HHMM_24H)
        val room = slot.roomNumber?.let { " · $it" } ?: ""
        "$day $start–$end$room"
    } ?: "None / Ad-hoc"

    ExposedDropdownMenuBox(expanded = expanded && enabled, onExpandedChange = { if (enabled) expanded = it }) {
        OutlinedTextField(
            value = displayText,
            onValueChange = {},
            readOnly = true,
            label = { Text("Class slot") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded && enabled) },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().menuAnchor()
        )
        ExposedDropdownMenu(expanded = expanded && enabled, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text("None / Ad-hoc") },
                onClick = { onSlotSelected(null); expanded = false }
            )
            slots.forEach { slot ->
                val day = slot.dayOfWeek.name.lowercase().replaceFirstChar { it.uppercase() }.take(3)
                val start = slot.startTime.format(IstFormatters.TIME_HHMM_24H)
                val end = slot.endTime.format(IstFormatters.TIME_HHMM_24H)
                val room = slot.roomNumber?.let { " · $it" } ?: ""
                DropdownMenuItem(
                    text = { Text("$day $start–$end$room · ${slot.sessionType.displayName}") },
                    onClick = { onSlotSelected(slot.id); expanded = false }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PostingDropdown(
    postings: List<ClinicalPosting>,
    selectedPostingId: Long?,
    enabled: Boolean,
    onPostingSelected: (Long?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedPosting = postings.firstOrNull { it.id == selectedPostingId }
    val displayText = selectedPosting?.let { posting ->
        val start = posting.postingStartDate.format(IstFormatters.DATE_DDMMYYYY_SLASH)
        val end = posting.postingEndDate.format(IstFormatters.DATE_DDMMYYYY_SLASH)
        "${posting.department} ($start–$end, ${posting.minHours} hrs)"
    } ?: "None"

    ExposedDropdownMenuBox(expanded = expanded && enabled, onExpandedChange = { if (enabled) expanded = it }) {
        OutlinedTextField(
            value = displayText,
            onValueChange = {},
            readOnly = true,
            label = { Text("Clinical posting") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded && enabled) },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().menuAnchor()
        )
        ExposedDropdownMenu(expanded = expanded && enabled, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text("None") },
                onClick = { onPostingSelected(null); expanded = false }
            )
            postings.forEach { posting ->
                val start = posting.postingStartDate.format(IstFormatters.DATE_DDMMYYYY_SLASH)
                val end = posting.postingEndDate.format(IstFormatters.DATE_DDMMYYYY_SLASH)
                DropdownMenuItem(
                    text = { Text("${posting.department} ($start–$end, ${posting.minHours} hrs)") },
                    onClick = { onPostingSelected(posting.id); expanded = false }
                )
            }
        }
    }
}
