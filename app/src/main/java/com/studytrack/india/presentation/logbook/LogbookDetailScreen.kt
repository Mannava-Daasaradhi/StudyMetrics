package com.studytrack.india.presentation.logbook

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.studytrack.india.core.util.IstFormatters
import com.studytrack.india.presentation.logbook.components.SecureScreen

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LogbookDetailScreen(
    onBack: () -> Unit,
    onNavigateToEdit: (subjectId: Long, entryId: Long) -> Unit,
    onNavigateToPhotoViewer: (String) -> Unit,
    viewModel: LogbookDetailViewModel = hiltViewModel()
) {
    SecureScreen {
        val state by viewModel.state.collectAsState()
        val snackbarHostState = remember { SnackbarHostState() }

        LaunchedEffect(Unit) {
            viewModel.events.collect { ev ->
                when (ev) {
                    is LogbookDetailEvent.NavigateBack -> onBack()
                    is LogbookDetailEvent.NavigateToEdit ->
                        onNavigateToEdit(ev.subjectId, ev.entryId)
                    is LogbookDetailEvent.NavigateToPhotoViewer ->
                        onNavigateToPhotoViewer(ev.absolutePath)
                    is LogbookDetailEvent.ShowMessage ->
                        snackbarHostState.showSnackbar(ev.text)
                }
            }
        }

        if (state.showDeleteConfirm) {
            AlertDialog(
                onDismissRequest = viewModel::onDeleteDismiss,
                title = { Text("Delete entry?") },
                text = { Text("This removes the entry and its photo. Cannot be undone.") },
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
                    title = { Text("Logbook entry") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        IconButton(onClick = viewModel::onEditClick) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit")
                        }
                        IconButton(onClick = viewModel::onDeleteClick) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete")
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
            val entry = state.entry ?: return@Scaffold

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (entry.isCase) entry.diagnosis else entry.procedureName,
                    style = MaterialTheme.typography.headlineSmall
                )

                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(onClick = {}, label = { Text(entry.logEntryType.displayName) })
                    AssistChip(onClick = {}, label = { Text(entry.caseType.displayName) })
                    state.subject?.let { subj ->
                        AssistChip(onClick = {}, label = { Text(subj.name) })
                    }
                }

                LabeledDetail("Patient initials", entry.patientInitials)
                LabeledDetail("Date", IstFormatters.formatDate(entry.date))
                if (entry.facultyName.isNotBlank()) {
                    LabeledDetail("Faculty / resident", entry.facultyName)
                }

                if (entry.caseNotes.isNotBlank()) {
                    Text(
                        "Clinical notes",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(entry.caseNotes, style = MaterialTheme.typography.bodyMedium)
                }

                state.photoPreview?.let { bmp ->
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Photo",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Image(
                        bitmap = bmp,
                        contentDescription = "Logbook photo",
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { viewModel.onPhotoClick() },
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }
    }
}

@Composable
private fun LabeledDetail(label: String, value: String) {
    Column {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}
