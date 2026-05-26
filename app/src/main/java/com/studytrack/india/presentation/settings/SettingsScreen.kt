package com.studytrack.india.presentation.settings

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studytrack.india.BuildConfig
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.domain.model.AppSettings
import com.studytrack.india.presentation.permissions.rememberNotificationPermissionState
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenPeriodList: () -> Unit,
    onOpenHolidayList: () -> Unit,
    onOpenDevMenu: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val notifPermission = rememberNotificationPermissionState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { inner ->
        if (state.isLoading || state.settings == null) {
            Box(modifier = Modifier.fillMaxSize().padding(inner), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }
        val settings = state.settings!!
        Column(modifier = Modifier.fillMaxSize().padding(inner).verticalScroll(rememberScrollState())) {
            SectionHeader("Profile")
            NameRow(settings.studentName, viewModel::onNameChanged)
            ProfileRow(settings.studentProfile, viewModel::onProfileChanged)
            ClickableSettingRow(
                label = "Active period",
                value = state.activePeriodDisplay,
                onClick = onOpenPeriodList
            )

            Divider()
            SectionHeader("Calendar")
            ClickableSettingRow(
                label = "Holidays",
                value = "Manage",
                onClick = onOpenHolidayList
            )

            Divider()
            SectionHeader("Attendance")
            SliderRow("Threshold", settings.attendanceThreshold,
                AppSettings.MIN_ATTENDANCE_THRESHOLD, AppSettings.MAX_ATTENDANCE_THRESHOLD, "%",
                viewModel::onThresholdChanged)
            SliderRow("Max condonable", settings.maxCondonationPercent,
                AppSettings.MIN_CONDONATION_PERCENT, AppSettings.MAX_CONDONATION_PERCENT, "%",
                viewModel::onCondonationChanged)

            Divider()
            SectionHeader("Location")
            IntSliderRow("Geofence radius", settings.geofenceRadiusMeters,
                AppSettings.MIN_GEOFENCE_RADIUS_METERS, AppSettings.MAX_GEOFENCE_RADIUS_METERS, "m",
                viewModel::onGeofenceRadiusChanged)

            Divider()
            SectionHeader("Notifications")
            // Module 11 — permission-state-aware row
            ListItem(
                headlineContent = { Text("Notification permission") },
                supportingContent = {
                    Text(
                        when {
                            notifPermission.granted -> "Allowed"
                            notifPermission.permanentlyDenied -> "Permission permanently denied"
                            notifPermission.shouldShowRationale -> "Required for attendance prompts"
                            else -> "Tap to allow attendance prompts"
                        }
                    )
                },
                trailingContent = {
                    when {
                        notifPermission.granted -> {
                            TextButton(onClick = {
                                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                context.startActivity(intent)
                            }) { Text("Manage") }
                        }
                        notifPermission.permanentlyDenied -> {
                            TextButton(onClick = {
                                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                context.startActivity(intent)
                            }) { Text("Open Settings") }
                        }
                        else -> Button(onClick = { notifPermission.request() }) { Text("Allow") }
                    }
                }
            )
            HorizontalDivider()
            SwitchRow("Class reminders (10 min before)", settings.notifyClassReminders) {
                viewModel.onNotificationToggle(classReminders = it)
            }
            SwitchRow("Daily attendance alerts (08:00 IST)", settings.notifyAttendanceAlerts) {
                viewModel.onNotificationToggle(attendanceAlerts = it)
            }
            if (state.isMedical) {
                SwitchRow("Clinical posting reminders", settings.notifyClinicalReminders) {
                    viewModel.onNotificationToggle(clinicalReminders = it)
                }
                SwitchRow("Internal assessment reminders", settings.notifyIaReminders) {
                    viewModel.onNotificationToggle(iaReminders = it)
                }
            }

            if (BuildConfig.DEBUG) {
                Divider()
                SectionHeader("Developer")
                ClickableSettingRow(
                    label = "Developer options",
                    value = "Debug only",
                    onClick = onOpenDevMenu
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(text = title.uppercase(), style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp))
}

@Composable
private fun ClickableSettingRow(label: String, value: String, onClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
        .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(value, style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(4.dp))
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun NameRow(currentName: String, onCommit: (String) -> Unit) {
    var draft by rememberSaveable(currentName) { mutableStateOf(currentName) }
    OutlinedTextField(
        value = draft,
        onValueChange = { draft = it.take(50) },
        label = { Text("Name") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onCommit(draft) }),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            .onFocusChanged { focus -> if (!focus.isFocused && draft != currentName) onCommit(draft) }
    )
}

@Composable
private fun ProfileRow(current: StudentProfile, onChange: (StudentProfile) -> Unit) {
    var showSheet by rememberSaveable { mutableStateOf(false) }
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Profile", style = MaterialTheme.typography.bodyLarge)
        Text(if (current == StudentProfile.ENGINEERING) "Engineering" else "Medical",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    TextButton(onClick = { showSheet = true }, modifier = Modifier.padding(horizontal = 16.dp)) {
        Text("Change profile")
    }
    if (showSheet) {
        AlertDialog(
            onDismissRequest = { showSheet = false },
            title = { Text("Switch profile?") },
            text = {
                Column {
                    Text("Existing data is preserved. Medical-only features (logbook, clinical postings) " +
                        "will be hidden if you choose Engineering and vice versa.")
                    Spacer(Modifier.height(16.dp))
                    StudentProfile.values().forEach { p ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = p == current, onClick = { onChange(p); showSheet = false })
                            Text(if (p == StudentProfile.ENGINEERING) "Engineering" else "Medical")
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showSheet = false }) { Text("Close") } }
        )
    }
}

@Composable
private fun SliderRow(label: String, value: Float, min: Float, max: Float, suffix: String,
                     onFinished: (Float) -> Unit) {
    var draft by remember(value) { mutableFloatStateOf(value) }
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            Text("${draft.roundToInt()}$suffix", style = MaterialTheme.typography.bodyMedium)
        }
        Slider(
            value = draft, onValueChange = { draft = it },
            valueRange = min..max,
            steps = ((max - min).toInt() - 1).coerceAtLeast(0),
            onValueChangeFinished = { onFinished(draft) }
        )
    }
}

@Composable
private fun IntSliderRow(label: String, value: Int, min: Int, max: Int, suffix: String,
                        onFinished: (Int) -> Unit) {
    SliderRow(label, value.toFloat(), min.toFloat(), max.toFloat(), suffix) { onFinished(it.roundToInt()) }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
