package com.studytrack.india.presentation.subject

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studytrack.india.core.model.MedicalClassType
import com.studytrack.india.core.model.SubjectType
import com.studytrack.india.domain.model.Subject
import com.studytrack.india.presentation.common.DatePickerField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectEditScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: SubjectEditViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                SubjectEditEvent.Saved -> onSaved()
                SubjectEditEvent.NotFound -> {
                    snackbarHostState.showSnackbar("Subject not found")
                    onBack()
                }
                SubjectEditEvent.NoActivePeriod -> {
                    snackbarHostState.showSnackbar("No active period — set one in Settings first")
                    onBack()
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.academicPeriodId == 0L || state.isLoading) "Subject" else if (state.name.isBlank()) "New Subject" else state.name) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Outlined.Check, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = viewModel::onSave,
                        enabled = state.canSave
                    ) {
                        if (state.isSaving) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        } else {
                            Icon(Icons.Outlined.Check, contentDescription = "Save")
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { inner ->
        if (state.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(inner),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }
        } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = state.name,
                onValueChange = viewModel::onNameChange,
                label = { Text("Subject name") },
                isError = state.nameError != null,
                supportingText = state.nameError?.let { { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.code,
                onValueChange = viewModel::onCodeChange,
                label = { Text("Subject code") },
                isError = state.codeError != null,
                supportingText = state.codeError?.let { { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Color", style = MaterialTheme.typography.labelLarge)
            ColorPickerGrid(
                palette = Subject.DEFAULT_COLOR_PALETTE,
                selectedColor = state.subjectColor,
                onColorSelected = viewModel::onColorChange
            )

            Text("Credits: ${state.credits}", style = MaterialTheme.typography.labelLarge)
            androidx.compose.material3.Slider(
                value = state.credits.toFloat(),
                onValueChange = { viewModel.onCreditsChange(it.toInt()) },
                valueRange = Subject.MIN_CREDITS.toFloat()..Subject.MAX_CREDITS.toFloat(),
                steps = Subject.MAX_CREDITS - Subject.MIN_CREDITS - 1,
                modifier = Modifier.fillMaxWidth()
            )

            // Teacher field — supportingText per rule #11 (amendment)
            OutlinedTextField(
                value = state.teacherName,
                onValueChange = viewModel::onTeacherNameChange,
                label = { Text("Teacher (optional)") },
                placeholder = { Text("e.g. Dr. R.K.M.") },
                supportingText = { Text("Initials recommended — e.g. 'Dr. R.K.M.'") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            BaselineAttendanceSection(
                attendedText = state.priorAttendedText,
                heldText = state.priorHeldText,
                percentText = state.priorPercentText,
                percentLabel = state.priorPercentLabel,
                isInvalid = state.baselineInvalid,
                onAttendedChange = viewModel::onPriorAttendedChange,
                onHeldChange = viewModel::onPriorHeldChange,
                onPercentChange = viewModel::onPriorPercentChange
            )

            if (!state.isMedical) {
                Text("Subject type", style = MaterialTheme.typography.labelLarge)
                SubjectType.values().forEach { type ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.onSubjectTypeChange(type) }
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(
                            selected = state.subjectType == type,
                            onClick = { viewModel.onSubjectTypeChange(type) }
                        )
                        Text(type.displayName, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            } else {
                Text("Class type", style = MaterialTheme.typography.labelLarge)
                MedicalClassType.values().forEach { type ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.onClassTypeChange(type) }
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(
                            selected = state.classType == type,
                            onClick = { viewModel.onClassTypeChange(type) }
                        )
                        Text(type.displayName, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                if (state.isClinicalPosting) {
                    OutlinedTextField(
                        value = state.department,
                        onValueChange = viewModel::onDepartmentChange,
                        label = { Text("Department") },
                        isError = state.departmentError != null,
                        supportingText = state.departmentError?.let { { Text(it) } },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = state.minPostingHoursText,
                        onValueChange = viewModel::onMinPostingHoursChange,
                        label = { Text("Minimum posting hours") },
                        isError = state.minPostingHoursError != null,
                        supportingText = state.minPostingHoursError?.let { { Text(it) } },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                DatePickerField(
                    label = "IA Date 1 (optional)",
                    selectedDate = state.internalAssessmentDate1,
                    onDateSelected = viewModel::onIaDate1Change
                )

                DatePickerField(
                    label = "IA Date 2 (optional)",
                    selectedDate = state.internalAssessmentDate2,
                    onDateSelected = viewModel::onIaDate2Change
                )
            }

            if (state.generalError != null) {
                Text(
                    state.generalError!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(Modifier.height(16.dp))
        }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BaselineAttendanceSection(
    attendedText: String,
    heldText: String,
    percentText: String,
    percentLabel: String?,
    isInvalid: Boolean,
    onAttendedChange: (String) -> Unit,
    onHeldChange: (String) -> Unit,
    onPercentChange: (String) -> Unit
) {
    Text("Starting attendance (optional)", style = MaterialTheme.typography.labelLarge)
    Text(
        "Joined mid-term? Enter the figures your college already gave you so your " +
            "percentage stays accurate. Leave blank if you're starting fresh.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = attendedText,
            onValueChange = onAttendedChange,
            label = { Text("Attended") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = isInvalid,
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
        OutlinedTextField(
            value = heldText,
            onValueChange = onHeldChange,
            label = { Text("Out of (held)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = isInvalid,
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
    }
    OutlinedTextField(
        value = percentText,
        onValueChange = onPercentChange,
        label = { Text("Or only know your %?") },
        placeholder = { Text("e.g. 78") },
        supportingText = { Text("Fill 'Out of (held)' first, then we compute 'Attended'.") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    when {
        isInvalid -> Text(
            "Attended can't be more than classes held.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error
        )
        percentLabel != null -> Text(
            "Starting attendance $percentLabel",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ColorPickerGrid(
    palette: List<Int>,
    selectedColor: Int,
    onColorSelected: (Int) -> Unit
) {
    val columns = 6
    val rows = (palette.size + columns - 1) / columns
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (row in 0 until rows) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (col in 0 until columns) {
                    val index = row * columns + col
                    if (index < palette.size) {
                        val color = palette[index]
                        val isSelected = color == selectedColor
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(color))
                                .then(
                                    if (isSelected) Modifier.border(
                                        3.dp,
                                        MaterialTheme.colorScheme.onSurface,
                                        CircleShape
                                    ) else Modifier
                                )
                                .clickable { onColorSelected(color) }
                        )
                    }
                }
            }
        }
    }
}
