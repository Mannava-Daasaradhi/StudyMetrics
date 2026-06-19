package com.studytrack.india.presentation.subject

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.studytrack.india.core.model.MedicalClassType
import com.studytrack.india.core.model.StudentProfile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectDetailScreen(
    onBack: () -> Unit,
    onNavigateToEdit: (Long) -> Unit,
    onNavigateToManageSlots: (Long) -> Unit,
    onNavigateToManagePostings: (Long) -> Unit,
    onNavigateToManageGeofences: (Long) -> Unit,
    onNavigateToManageQr: (Long) -> Unit,
    onNavigateToLogbook: (Long) -> Unit,
    onNavigateToStartStudySession: (Long) -> Unit,
    onNavigateToMarkAttendance: (Long) -> Unit,
    onNavigateToAttendanceDetail: (Long) -> Unit,
    viewModel: SubjectDetailViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { ev ->
            when (ev) {
                SubjectDetailEvent.NavigateBack -> onBack()
                is SubjectDetailEvent.NavigateToEdit -> onNavigateToEdit(ev.subjectId)
                is SubjectDetailEvent.NavigateToManageSlots -> onNavigateToManageSlots(ev.subjectId)
                is SubjectDetailEvent.NavigateToManagePostings -> onNavigateToManagePostings(ev.subjectId)
                is SubjectDetailEvent.NavigateToManageGeofences -> onNavigateToManageGeofences(ev.subjectId)
                is SubjectDetailEvent.NavigateToManageQr -> onNavigateToManageQr(ev.subjectId)
                is SubjectDetailEvent.NavigateToLogbook -> onNavigateToLogbook(ev.subjectId)
                is SubjectDetailEvent.NavigateToStartStudySession -> onNavigateToStartStudySession(ev.subjectId)
                is SubjectDetailEvent.NavigateToMarkAttendance -> onNavigateToMarkAttendance(ev.subjectId)
                is SubjectDetailEvent.NavigateToAttendanceDetail -> onNavigateToAttendanceDetail(ev.subjectId)
                is SubjectDetailEvent.ShowMessage -> snackbarHostState.showSnackbar(ev.text)
            }
        }
    }

    if (state.showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = viewModel::onDeleteDismiss,
            title = { Text("Delete subject?") },
            text = {
                Text(
                    "All class slots, clinical postings, geofences, QR codes, " +
                            "attendance records, logbook entries, and study sessions " +
                            "for this subject will be permanently deleted. This cannot be undone."
                )
            },
            confirmButton = {
                TextButton(onClick = viewModel::onDeleteConfirm) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = viewModel::onDeleteDismiss) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.subject?.name ?: "Subject") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::onEdit) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit subject")
                    }
                    IconButton(onClick = viewModel::onDeleteClick) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete subject")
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
        } else state.subject?.let { subject ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("${subject.code} • ${subject.credits} credits",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)

            state.attendanceSummary?.let { s ->
                Column {
                    Text("Attendance",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary)
                    Text("Current: ${s.currentPercent.toInt()}% • Max: ${s.maxAchievablePercent.toInt()}% • Threshold: ${s.thresholdPercent.toInt()}%",
                        style = MaterialTheme.typography.bodyMedium)
                    if (subject.hasPriorBaseline) {
                        Text(
                            "Includes ${subject.priorAttended}/${subject.priorHeld} carried over from before tracking",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (s.currentPercent / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (state.studentProfile == StudentProfile.MEDICAL &&
                subject.classType == MedicalClassType.CLINICAL_POSTING &&
                state.postings.isNotEmpty()) {
                Column {
                    Text("Clinical postings",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary)
                    state.postings.forEach { p ->
                        val pr = state.postingProgress[p.id]
                        Text("${p.department}  ${pr?.hoursDone ?: 0}/${p.minHours} hrs  • ${pr?.hoursShort ?: p.minHours} hrs short",
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Column {
                Text("Total studied",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary)
                Text(
                    "${state.studyMinutesTotal / 60}h ${state.studyMinutesTotal % 60}m",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (state.studentProfile == StudentProfile.MEDICAL) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "${state.logbookCount} case${if (state.logbookCount == 1) "" else "s"} logged",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = viewModel::onLogbook) { Text("Open logbook") }
                }
            }

            // Slot summary
            Column {
                Row(verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()) {
                    Text("${state.slots.size} class slots",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f))
                    TextButton(onClick = viewModel::onManageSlots) { Text("Manage") }
                }
            }

            // Geofence + QR status rows
            Row(modifier = Modifier.fillMaxWidth()) {
                Text("Geofence: ${if (state.geofenceConfigured) "configured" else "not set"}",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = viewModel::onManageGeofences) { Text("Edit") }
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                Text("QR code: ${if (state.qrConfigured) "configured" else "not generated"}",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = viewModel::onManageQr) { Text("Edit") }
            }

            // IA dates
            if (subject.internalAssessmentDate1 != null || subject.internalAssessmentDate2 != null) {
                Column {
                    Text("Internal assessments",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary)
                    subject.internalAssessmentDate1?.let {
                        Text("IA 1: $it", style = MaterialTheme.typography.bodySmall)
                    }
                    subject.internalAssessmentDate2?.let {
                        Text("IA 2: $it", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Bottom action row
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = viewModel::onMarkAttendance,
                    modifier = Modifier.fillMaxWidth()) {
                    Text("Mark attendance")
                }
                OutlinedButton(onClick = viewModel::onStartStudySession,
                    modifier = Modifier.fillMaxWidth()) {
                    Text("Start study session for this subject")
                }
                OutlinedButton(onClick = viewModel::onViewAttendance,
                    modifier = Modifier.fillMaxWidth()) {
                    Text("View attendance history")
                }
            }
        }
        }
    }
}
