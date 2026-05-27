package com.studytrack.india.presentation.logbook

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FilterListOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.studytrack.india.core.model.CaseType
import com.studytrack.india.core.model.LogEntryType
import com.studytrack.india.core.util.IstFormatters
import com.studytrack.india.domain.model.LogbookEntry
import com.studytrack.india.presentation.logbook.components.SecureScreen
import com.studytrack.india.presentation.logbook.components.SubjectPickerSheet
import java.time.Instant
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogbookListScreen(
    onBack: () -> Unit,
    onNavigateToEdit: (subjectId: Long, entryId: Long?) -> Unit,
    onNavigateToDetail: (Long) -> Unit,
    viewModel: LogbookListViewModel = hiltViewModel()
) {
    SecureScreen {
        val state by viewModel.state.collectAsState()
        val snackbarHostState = remember { SnackbarHostState() }

        LaunchedEffect(Unit) {
            viewModel.events.collect { ev ->
                when (ev) {
                    is LogbookListEvent.NavigateToEdit ->
                        onNavigateToEdit(ev.subjectId, ev.entryId)
                    is LogbookListEvent.NavigateToDetail ->
                        onNavigateToDetail(ev.entryId)
                    is LogbookListEvent.ShowMessage ->
                        snackbarHostState.showSnackbar(ev.text)
                }
            }
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            state.scopedSubject?.let { "Logbook — ${it.name}" }
                                ?: "Logbook"
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        if (!state.filter.isUnfiltered) {
                            IconButton(onClick = viewModel::onClearAllFilters) {
                                Icon(
                                    Icons.Outlined.FilterListOff,
                                    contentDescription = "Clear filters"
                                )
                            }
                        }
                        IconButton(onClick = { viewModel.onShowDateRangePicker(true) }) {
                            Icon(
                                Icons.Outlined.CalendarMonth,
                                contentDescription = "Date range"
                            )
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(onClick = viewModel::onAddClick) {
                    Icon(Icons.Filled.Add, contentDescription = "Add entry")
                }
            },
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {

                FilterChipRow(
                    selectedCaseType = state.filter.caseType,
                    selectedLogType = state.filter.logEntryType,
                    onCaseTypeFilter = viewModel::onCaseTypeFilter,
                    onLogTypeFilter = viewModel::onLogEntryTypeFilter
                )

                if (state.filter.fromDate != null || state.filter.toDate != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "From ${state.filter.fromDate ?: "…"} to ${state.filter.toDate ?: "…"}",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = viewModel::onClearDateRange) {
                                Text("Clear")
                            }
                        }
                    }
                }

                when {
                    state.isLoading -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    state.entries.isEmpty() -> {
                        EmptyLogbookState()
                    }
                    else -> {
                        LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
                            items(state.entries, key = { it.id }) { entry ->
                                EntryRow(
                                    entry = entry,
                                    subjectName = state.scopedSubject?.name
                                        ?: state.allSubjects
                                            .firstOrNull { it.id == entry.subjectId }
                                            ?.name
                                        ?: "(unknown subject)",
                                    onClick = { viewModel.onEntryClick(entry.id) }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (state.showSubjectPicker) {
            SubjectPickerSheet(
                subjects = state.allSubjects,
                onPick = { subj -> viewModel.onSubjectPicked(subj.id) },
                onDismiss = viewModel::onSubjectPickerDismiss
            )
        }

        if (state.showDateRangePicker) {
            val pickerState = rememberDateRangePickerState()
            DatePickerDialog(
                onDismissRequest = { viewModel.onShowDateRangePicker(false) },
                confirmButton = {
                    TextButton(onClick = {
                        val fromMs = pickerState.selectedStartDateMillis
                        val toMs = pickerState.selectedEndDateMillis
                        val from = fromMs?.let {
                            Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
                        }
                        val to = toMs?.let {
                            Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
                        }
                        viewModel.onDateRangeSelected(from, to)
                    }) { Text("OK") }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.onShowDateRangePicker(false) }) {
                        Text("Cancel")
                    }
                }
            ) {
                DateRangePicker(state = pickerState)
            }
        }
    }
}

@Composable
private fun FilterChipRow(
    selectedCaseType: CaseType?,
    selectedLogType: LogEntryType?,
    onCaseTypeFilter: (CaseType?) -> Unit,
    onLogTypeFilter: (LogEntryType?) -> Unit
) {
    Column(Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedCaseType == null,
                onClick = { onCaseTypeFilter(null) },
                label = { Text("All cases") }
            )
            CaseType.values().forEach { ct ->
                FilterChip(
                    selected = selectedCaseType == ct,
                    onClick = { onCaseTypeFilter(if (selectedCaseType == ct) null else ct) },
                    label = { Text(ct.displayName) }
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedLogType == null,
                onClick = { onLogTypeFilter(null) },
                label = { Text("Both") }
            )
            LogEntryType.values().forEach { lt ->
                FilterChip(
                    selected = selectedLogType == lt,
                    onClick = { onLogTypeFilter(if (selectedLogType == lt) null else lt) },
                    label = { Text("${lt.displayName}s") }
                )
            }
        }
    }
}

@Composable
private fun EntryRow(
    entry: LogbookEntry,
    subjectName: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        ListItem(
            headlineContent = {
                Text(
                    text = if (entry.isCase) entry.diagnosis else entry.procedureName,
                    style = MaterialTheme.typography.titleMedium
                )
            },
            supportingContent = {
                Column {
                    Text(
                        text = "${entry.patientInitials} • ${entry.caseType.displayName} • ${entry.logEntryType.displayName}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "$subjectName • ${IstFormatters.formatDate(entry.date)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )
    }
}

@Composable
private fun EmptyLogbookState() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "No logbook entries yet.",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                "Tap + to log your first case or procedure.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
