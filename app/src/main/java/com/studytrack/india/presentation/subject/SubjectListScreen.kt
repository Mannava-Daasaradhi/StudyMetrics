package com.studytrack.india.presentation.subject

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studytrack.india.domain.model.Subject
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectListScreen(
    onBack: () -> Unit,
    onAddSubject: () -> Unit,
    onSubjectClick: (Long) -> Unit,
    onOpenSlots: (Long) -> Unit,
    onOpenPostings: (Long) -> Unit,
    onOpenGeofences: (Long) -> Unit,
    onOpenQrManagement: (Long) -> Unit,
    onOpenAttendance: (Long) -> Unit,
    onOpenLogbook: (Long) -> Unit = {},
    onStartStudySession: (Long) -> Unit = {},
    viewModel: SubjectListViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val error by viewModel.errorMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showQuickAddSheet by remember { mutableStateOf(false) }
    var subjectPendingDelete by remember { mutableStateOf<Subject?>(null) }

    LaunchedEffect(error) {
        error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.consumeError()
        }
    }

    val activePeriod = state.activePeriod
    val canQuickAdd = activePeriod != null && activePeriod.isMedical && activePeriod.mbbsPhase != null

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Subjects")
                        if (activePeriod != null) {
                            Text(
                                text = activePeriod.name,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (canQuickAdd) {
                        IconButton(onClick = { showQuickAddSheet = true }) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = "Quick add MBBS curriculum"
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (state.hasActivePeriod) {
                FloatingActionButton(onClick = onAddSubject) {
                    Icon(Icons.Default.Add, contentDescription = "Add subject")
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { inner ->
        when {
            state.isLoading -> Box(
                modifier = Modifier.fillMaxSize().padding(inner),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            !state.hasActivePeriod -> Box(
                modifier = Modifier.fillMaxSize().padding(inner),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text("No active period", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Set an academic period from Settings to manage subjects.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            state.subjects.isEmpty() -> Box(
                modifier = Modifier.fillMaxSize().padding(inner),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text("No subjects yet", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (canQuickAdd)
                            "Tap + to add manually, or use the curriculum icon to add MBBS subjects in bulk."
                        else
                            "Tap + to add your first subject.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(inner),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.subjects, key = { it.id }) { subject ->
                    SubjectCard(
                        subject = subject,
                        showPostings = activePeriod?.isMedical == true,
                        showLogbook = activePeriod?.isMedical == true,
                        onClick = { onSubjectClick(subject.id) },
                        onOpenSlots = { onOpenSlots(subject.id) },
                        onOpenPostings = { onOpenPostings(subject.id) },
                        onOpenGeofences = { onOpenGeofences(subject.id) },
                        onOpenQrManagement = { onOpenQrManagement(subject.id) },
                        onManageLogbook = { onOpenLogbook(subject.id) },
                        onStartStudySession = { onStartStudySession(subject.id) },
                        onOpenAttendance = { onOpenAttendance(subject.id) },
                        onDelete = { subjectPendingDelete = subject }
                    )
                }
            }
        }
    }

    subjectPendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { subjectPendingDelete = null },
            title = { Text("Delete subject?") },
            text = {
                Text(
                    "Deleting ${target.name} will also delete all attendance records, slots, " +
                        "postings, and log entries linked to it. This cannot be undone."
                )
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    viewModel.onDelete(target.id)
                    subjectPendingDelete = null
                }) { Text("Delete") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = {
                    subjectPendingDelete = null
                }) { Text("Cancel") }
            }
        )
    }

    if (showQuickAddSheet) {
        MbbsQuickAddSheet(
            onDismissRequest = { showQuickAddSheet = false },
            onCompleted = { inserted, skipped ->
                showQuickAddSheet = false
                scope.launch {
                    val msg = buildString {
                        append("Added ")
                        append(inserted)
                        append(" subject")
                        if (inserted != 1) append("s")
                        if (skipped > 0) {
                            append(" • ")
                            append(skipped)
                            append(" skipped (duplicate code)")
                        }
                    }
                    snackbarHostState.showSnackbar(msg)
                }
            }
        )
    }
}

@Composable
private fun SubjectCard(
    subject: Subject,
    showPostings: Boolean,
    showLogbook: Boolean = false,
    onClick: () -> Unit,
    onOpenSlots: () -> Unit,
    onOpenPostings: () -> Unit,
    onOpenGeofences: () -> Unit,
    onOpenQrManagement: () -> Unit,
    onManageLogbook: () -> Unit = {},
    onStartStudySession: () -> Unit = {},
    onOpenAttendance: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(Color(subject.subjectColor))
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp, top = 12.dp, bottom = 12.dp)
            ) {
                Text(subject.name, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        subject.code,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(8.dp))
                    val badge = subject.subjectType?.displayName
                        ?: subject.classType?.displayName
                        ?: ""
                    if (badge.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "${subject.credits} cr",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                subject.teacherName?.takeIf { it.isNotBlank() }?.let { teacher ->
                    Spacer(Modifier.height(2.dp))
                    Text(
                        teacher,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(Icons.Outlined.MoreVert, contentDescription = "More")
                }
                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    DropdownMenuItem(
                        text = { Text("Manage slots") },
                        onClick = {
                            menuExpanded = false
                            onOpenSlots()
                        }
                    )
                    if (showPostings) {
                        DropdownMenuItem(
                            text = { Text("Manage postings") },
                            onClick = {
                                menuExpanded = false
                                onOpenPostings()
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("Manage geofences") },
                        onClick = {
                            menuExpanded = false
                            onOpenGeofences()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Manage QR code") },
                        onClick = {
                            menuExpanded = false
                            onOpenQrManagement()
                        }
                    )
                    if (showLogbook) {
                        DropdownMenuItem(
                            text = { Text("Manage logbook") },
                            onClick = {
                                menuExpanded = false
                                onManageLogbook()
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("Start study session") },
                        onClick = {
                            menuExpanded = false
                            onStartStudySession()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("View attendance") },
                        onClick = {
                            menuExpanded = false
                            onOpenAttendance()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete") },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}
