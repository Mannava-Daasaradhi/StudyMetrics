package com.studytrack.india.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import com.studytrack.india.core.model.BatteryOptimizationStatus
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.presentation.home.components.BatteryBanner
import com.studytrack.india.presentation.home.components.GreetingCard
import com.studytrack.india.presentation.home.components.PillarProgressRow
import com.studytrack.india.presentation.home.components.QuickActionsList
import com.studytrack.india.presentation.home.components.SubjectQuickCard
import com.studytrack.india.presentation.home.components.TodayScheduleSection
import com.studytrack.india.presentation.study.components.ResumeSessionBanner

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToBatteryWalkthrough: () -> Unit,
    onNavigateToSubjectDetail: (Long) -> Unit,
    onNavigateToStudySession: () -> Unit,
    onNavigateToStudyHistory: () -> Unit,
    onNavigateToAttendanceSummary: () -> Unit,
    onNavigateToSubjectList: () -> Unit,
    onNavigateToScanQr: () -> Unit,
    onNavigateToLogbookList: () -> Unit,
    onNavigateToHolidays: () -> Unit,
    onNavigateToPeriods: () -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { ev ->
            when (ev) {
                HomeEvent.NavigateToBatteryWalkthrough -> onNavigateToBatteryWalkthrough()
                is HomeEvent.NavigateToSubjectDetail -> onNavigateToSubjectDetail(ev.subjectId)
                HomeEvent.NavigateToStudySession -> onNavigateToStudySession()
                HomeEvent.NavigateToStudyHistory -> onNavigateToStudyHistory()
                HomeEvent.NavigateToAttendanceSummary -> onNavigateToAttendanceSummary()
                HomeEvent.NavigateToSubjectList -> onNavigateToSubjectList()
                HomeEvent.NavigateToScanQr -> onNavigateToScanQr()
                HomeEvent.NavigateToLogbookList -> onNavigateToLogbookList()
                HomeEvent.NavigateToHolidays -> onNavigateToHolidays()
                HomeEvent.NavigateToPeriods -> onNavigateToPeriods()
                HomeEvent.NavigateToSettings -> onNavigateToSettings()
                is HomeEvent.ShowMessage -> snackbarHostState.showSnackbar(ev.text)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("StudyTrack India") },
                actions = {
                    IconButton(onClick = viewModel::onSettings) {
                        Icon(Icons.Outlined.Settings, contentDescription = "Settings")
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
            return@Scaffold
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Battery banner — only when not on whitelist AND not dismissed
            if (state.batteryStatus != BatteryOptimizationStatus.IGNORED
                && !state.batteryBannerDismissed) {
                item("battery-banner") {
                    BatteryBanner(
                        onOpenWalkthrough = viewModel::onOpenBatteryWalkthrough,
                        onDismiss = viewModel::onDismissBatteryBanner
                    )
                }
            }

            // Resume session banner — when a study session is active
            if (state.sessionState.hasActiveSession) {
                item("session-banner") {
                    ResumeSessionBanner(
                        state = state.sessionState,
                        elapsedMs = state.sessionElapsedMs,
                        subjectName = state.subjects.firstOrNull {
                            it.id == state.sessionState.subjectId
                        }?.name,
                        onClick = viewModel::onResumeSession
                    )
                }
            }

            item("greeting") {
                GreetingCard(
                    greetingName = state.greetingName,
                    dailyStudyMinutes = state.dailyStudyMinutes,
                    atRiskCount = state.atRiskCount,
                    upcomingIas = state.upcomingIas
                )
            }

            item("schedule") {
                TodayScheduleSection(items = state.todaySchedule)
            }

            if (state.studentProfile == StudentProfile.MEDICAL
                && state.pillarSummaries.isNotEmpty()) {
                item("pillars") {
                    PillarProgressRow(pillars = state.pillarSummaries)
                }
            }

            item("subjects-header") {
                Text(
                    "Subjects",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            items(state.subjects, key = { "subj-${it.id}" }) { subj ->
                SubjectQuickCard(
                    subject = subj,
                    summary = state.subjectSummaries[subj.id],
                    logbookCount = state.subjectLogbookCounts[subj.id],
                    isMedical = state.studentProfile == StudentProfile.MEDICAL,
                    onClick = { viewModel.onSubjectClick(subj.id) }
                )
            }

            item("quick-actions") {
                QuickActionsList(
                    isMedical = state.studentProfile == StudentProfile.MEDICAL,
                    onStudySession = viewModel::onStartStudySession,
                    onStudyHistory = viewModel::onStudyHistory,
                    onAttendanceSummary = viewModel::onAttendanceSummary,
                    onSubjectList = viewModel::onSubjects,
                    onScanQr = viewModel::onScanQr,
                    onLogbook = viewModel::onLogbook,
                    onHolidays = viewModel::onHolidays,
                    onPeriods = viewModel::onPeriods,
                    onSettings = viewModel::onSettings
                )
            }
        }
    }
}
