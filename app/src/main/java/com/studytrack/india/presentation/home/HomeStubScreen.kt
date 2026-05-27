package com.studytrack.india.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.core.model.StudySessionState
import com.studytrack.india.core.util.IstFormatters
import com.studytrack.india.presentation.study.components.ResumeSessionBanner

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeStubScreen(
    onOpenSettings: () -> Unit,
    onOpenSubjects: () -> Unit,
    onOpenAttendance: () -> Unit,
    onNavigateToQrScanner: () -> Unit,
    onNavigateToQrManager: () -> Unit,
    onNavigateToLogbookList: () -> Unit = {},
    onNavigateToStudySession: () -> Unit = {},
    onNavigateToStudyHistory: () -> Unit = {},
    viewModel: HomeStubViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("StudyTrack India") },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Outlined.Settings, contentDescription = "Settings")
                    }
                }
            )
        }
    ) { inner ->
        if (state.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(inner),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }
            return@Scaffold
        }

        val settings = state.settings ?: return@Scaffold
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .padding(24.dp),
            verticalArrangement = Arrangement.Top
        ) {
            if (state.studySessionState.hasActiveSession) {
                ResumeSessionBanner(
                    state = state.studySessionState,
                    elapsedMs = state.studySessionElapsedMs,
                    subjectName = state.studySessionSubjectName,
                    onClick = onNavigateToStudySession
                )
                Spacer(Modifier.height(8.dp))
            }
            Text(
                "Welcome, ${settings.studentName}",
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (settings.studentProfile == StudentProfile.ENGINEERING)
                    "Engineering profile — UGC 75% rule"
                else "Medical profile — NMC 75% per pillar",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Studied today: ${state.dailyStudyMinutes / 60}h ${state.dailyStudyMinutes % 60}m",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(24.dp))

            val active = state.activePeriod
            if (active == null) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("No active period", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Open Settings → Active period to set one up.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(active.name, style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${active.startDate.format(IstFormatters.DATE_DDMMYYYY_SLASH)} — " +
                                active.endDate.format(IstFormatters.DATE_DDMMYYYY_SLASH),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        active.mbbsPhase?.let {
                            Text(
                                it.displayName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Card(
                onClick = onOpenSubjects,
                modifier = Modifier.fillMaxWidth()
            ) {
                ListItem(
                    headlineContent = { Text("Subjects") },
                    supportingContent = {
                        Text(
                            if (state.subjectCount == 0) "No subjects yet"
                            else "${state.subjectCount} subject${if (state.subjectCount == 1) "" else "s"}"
                        )
                    },
                    leadingContent = {
                        Icon(Icons.Outlined.MenuBook, contentDescription = null)
                    },
                    trailingContent = {
                        Icon(Icons.Outlined.ChevronRight, contentDescription = null)
                    }
                )
            }

            Spacer(Modifier.height(12.dp))

            Card(
                onClick = onOpenAttendance,
                modifier = Modifier.fillMaxWidth()
            ) {
                ListItem(
                    headlineContent = { Text("Attendance") },
                    supportingContent = { Text("View % per subject and pillar") },
                    leadingContent = {
                        Icon(Icons.Outlined.BarChart, contentDescription = null)
                    },
                    trailingContent = {
                        Icon(Icons.Outlined.ChevronRight, contentDescription = null)
                    }
                )
            }

            Spacer(Modifier.height(12.dp))

            Card(modifier = Modifier.fillMaxWidth()) {
                ListItem(
                    headlineContent = { Text("Scan QR") },
                    supportingContent = { Text("Mark attendance by scanning a QR code") },
                    leadingContent = {
                        Icon(Icons.Filled.QrCodeScanner, contentDescription = null)
                    },
                    modifier = Modifier.clickable { onNavigateToQrScanner() }
                )
                HorizontalDivider()
                ListItem(
                    headlineContent = { Text("Manage QR codes") },
                    supportingContent = { Text("Per-subject scannable codes") },
                    leadingContent = {
                        Icon(Icons.Filled.QrCode2, contentDescription = null)
                    },
                    modifier = Modifier.clickable { onNavigateToQrManager() }
                )
            }

            if (state.isMedical) {
                Spacer(Modifier.height(12.dp))
                Card(modifier = Modifier.fillMaxWidth()) {
                    ListItem(
                        headlineContent = { Text("Logbook") },
                        supportingContent = {
                            Text("Log clinical cases and procedures")
                        },
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Outlined.MenuBook,
                                contentDescription = null
                            )
                        },
                        modifier = Modifier.clickable { onNavigateToLogbookList() }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Card(modifier = Modifier.fillMaxWidth()) {
                ListItem(
                    headlineContent = { Text("Start study session") },
                    leadingContent = { Icon(Icons.Outlined.Timer, contentDescription = null) },
                    modifier = Modifier.clickable { onNavigateToStudySession() }
                )
                HorizontalDivider()
                ListItem(
                    headlineContent = { Text("Study history") },
                    leadingContent = { Icon(Icons.Outlined.History, contentDescription = null) },
                    modifier = Modifier.clickable { onNavigateToStudyHistory() }
                )
            }
        }
    }
}
