package com.studytrack.india.presentation.study

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.studytrack.india.core.util.IstFormatters
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.model.StudySession
import java.time.Instant
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyHistoryScreen(
    onBack: () -> Unit,
    onNavigateToDetail: (Long) -> Unit,
    viewModel: StudyHistoryViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.events.collect { ev ->
            when (ev) {
                is StudyHistoryEvent.NavigateToDetail -> onNavigateToDetail(ev.sessionId)
                is StudyHistoryEvent.NavigateBack -> onBack()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Study history") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.onShowDateRangePicker(true) }) {
                        Icon(Icons.Outlined.CalendarMonth, contentDescription = "Date range")
                    }
                }
            )
        }
    ) { padding ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }
        Column(Modifier.fillMaxSize().padding(padding)) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "${state.fromDate} → ${state.toDate} • " +
                            "${state.sessions.size} sessions",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            if (state.sessions.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No sessions in this range.", style = MaterialTheme.typography.bodyMedium)
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
                    state.dailyTotalsMinutes.entries
                        .sortedByDescending { it.key }
                        .forEach { (day, totalMin) ->
                            item(key = "header-$day") {
                                Text(
                                    "${IstFormatters.formatDate(day)} • ${totalMin / 60}h ${totalMin % 60}m",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                            items(
                                state.sessions.filter {
                                    it.startDateInZone(IndianClock.ZONE) == day
                                },
                                key = { it.id }
                            ) { session ->
                                SessionRow(
                                    session,
                                    subjectName = session.subjectId
                                        ?.let { state.subjects[it]?.name }
                                        ?: "General study",
                                    onClick = { viewModel.onSessionClick(session.id) }
                                )
                            }
                        }
                }
            }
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
                    TextButton(onClick = { viewModel.onShowDateRangePicker(false) }) { Text("Cancel") }
                }
            ) {
                DateRangePicker(state = pickerState)
            }
        }
    }
}

@Composable
private fun SessionRow(session: StudySession, subjectName: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
        tonalElevation = 1.dp
    ) {
        val active = session.activeDurationMs ?: 0L
        val mins = (active / 60_000L).toInt()
        ListItem(
            headlineContent = { Text(subjectName, style = MaterialTheme.typography.titleMedium) },
            supportingContent = {
                Text(
                    "${mins / 60}h ${mins % 60}m • " +
                            "${Instant.ofEpochMilli(session.startTimeMs)
                                .atZone(IndianClock.ZONE)
                                .toLocalTime().withSecond(0).withNano(0)}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        )
    }
}
