package com.studytrack.india.presentation.quickmark

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.studytrack.india.core.model.AttendanceStatus
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickMarkScreen(
    onBack: () -> Unit,
    vm: QuickMarkViewModel = hiltViewModel()
) {
    val state by vm.state.collectAsState()
    val snackbarHost = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        vm.events.collect { ev ->
            when (ev) {
                is QuickMarkEvent.ShowMessage -> snackbarHost.showSnackbar(ev.text)
                QuickMarkEvent.NavigateBack -> onBack()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mark attendance") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHost) }
    ) { padding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)
        ) {
            when {
                state.isLoading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
                state.errorMessage != null -> Text(
                    modifier = Modifier.align(Alignment.Center),
                    text = state.errorMessage ?: "",
                    style = MaterialTheme.typography.bodyMedium
                )
                else -> Content(state, vm::onStatusSelected, vm::onSave)
            }
        }
    }
}

@Composable
private fun Content(
    state: QuickMarkUiState,
    onStatusSelected: (AttendanceStatus) -> Unit,
    onSave: () -> Unit
) {
    val timeFmt = DateTimeFormatter.ofPattern("HH:mm")
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = state.subject?.name.orEmpty(),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "${state.date}  ·  ${state.slot?.startTime?.format(timeFmt)} – " +
                   (state.slot?.endTime?.format(timeFmt) ?: ""),
            style = MaterialTheme.typography.bodyMedium
        )
        if (state.alreadyMarked) {
            ElevatedCard {
                Text(
                    modifier = Modifier.padding(12.dp),
                    text = "Attendance was already recorded for this slot. " +
                           "Open Attendance to edit it.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Status",
            style = MaterialTheme.typography.labelLarge
        )
        AttendanceStatus.values().forEach { status ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = state.selectedStatus == status,
                        onClick = { onStatusSelected(status) },
                        role = Role.RadioButton
                    )
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = state.selectedStatus == status,
                    onClick = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(status.displayName())
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onSave,
            enabled = !state.isSubmitting && !state.alreadyMarked,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (state.isSubmitting) "Saving…" else "Save")
        }
    }
}

private fun AttendanceStatus.displayName(): String = when (this) {
    AttendanceStatus.PRESENT -> "Present"
    AttendanceStatus.ABSENT -> "Absent"
    AttendanceStatus.ON_LEAVE -> "On leave"
    AttendanceStatus.EXCUSED -> "Excused"
}
