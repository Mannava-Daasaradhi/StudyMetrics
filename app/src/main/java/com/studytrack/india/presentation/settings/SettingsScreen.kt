package com.studytrack.india.presentation.settings

import android.app.Activity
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
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Warning
import com.studytrack.india.BuildConfig
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.core.model.WipeResult
import com.studytrack.india.domain.model.AppSettings
import com.studytrack.india.domain.model.GeofenceLocation
import com.studytrack.india.presentation.backup.components.TypeToConfirmDialog
import kotlinx.coroutines.flow.collectLatest
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenPeriodList: () -> Unit,
    onOpenHolidayList: () -> Unit,
    onOpenDevMenu: () -> Unit,
    onNavigateToNotificationsSettings: () -> Unit,
    onNavigateToExport: () -> Unit,
    onNavigateToBackupRestore: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var showWipeStep1 by remember { mutableStateOf(false) }
    var showWipeStep2 by remember { mutableStateOf(false) }
    var wipeInProgress by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.messages.collectLatest { snackbarHostState.showSnackbar(it) }
    }

    LaunchedEffect(Unit) {
        viewModel.wipeEvents.collectLatest { result ->
            wipeInProgress = false
            when (result) {
                WipeResult.Success -> (context as? Activity)?.recreate()
                is WipeResult.PartialSuccess ->
                    snackbarHostState.showSnackbar("Wiped, but some steps failed: ${result.failedSteps.joinToString()}")
                is WipeResult.Error ->
                    snackbarHostState.showSnackbar("Wipe failed: ${result.message}")
            }
        }
    }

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
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { inner ->
        if (state.isLoading || state.settings == null) {
            Box(modifier = Modifier.fillMaxSize().padding(inner), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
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
            CampusGeofenceRow(
                campus = state.campus,
                onSet = viewModel::onSetCampusGeofence,
                onClear = viewModel::onClearCampusGeofence
            )

            Divider()
            SectionHeader("Notifications")
            ListItem(
                headlineContent = { Text("Notifications") },
                supportingContent = { Text("Manage per-channel reminders") },
                leadingContent = {
                    Icon(Icons.Outlined.Notifications, contentDescription = null)
                },
                modifier = Modifier.clickable { onNavigateToNotificationsSettings() }
            )
            ListItem(
                headlineContent = { Text("Export your data") },
                supportingContent = { Text("PDF and CSV reports you can share") },
                leadingContent = { Icon(Icons.Outlined.IosShare, contentDescription = null) },
                trailingContent = {
                    Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null)
                },
                modifier = Modifier.clickable { onNavigateToExport() }
            )
            ListItem(
                headlineContent = { Text("Backup & Restore") },
                supportingContent = { Text("Encrypted ZIP backup, restore, and full wipe") },
                leadingContent = { Icon(Icons.Outlined.Backup, contentDescription = null) },
                trailingContent = {
                    Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null)
                },
                modifier = Modifier.clickable { onNavigateToBackupRestore() }
            )

            Divider()
            SectionHeader("About")
            Text(
                "Personal study/attendance tool. Not a medical records system. Not a substitute for official college records.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            Text(
                "Version ${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
            )
            Spacer(Modifier.height(8.dp))
            HorizontalDivider()
            OutlinedButton(
                onClick = { showWipeStep1 = true },
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Icon(Icons.Outlined.DeleteForever, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Wipe all data")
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

    if (showWipeStep1) {
        AlertDialog(
            onDismissRequest = { showWipeStep1 = false },
            icon = { Icon(Icons.Outlined.Warning, contentDescription = null) },
            title = { Text("Permanently delete all your data?") },
            text = {
                Text(
                    "This will delete every subject, attendance record, " +
                        "logbook entry, photo, study session, and notification " +
                        "schedule on this device. The action is irreversible. " +
                        "Consider creating a backup first if you might want " +
                        "this data later."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showWipeStep1 = false
                    showWipeStep2 = true
                }) { Text("I understand — continue") }
            },
            dismissButton = {
                TextButton(onClick = { showWipeStep1 = false }) { Text("Cancel") }
            }
        )
    }

    if (showWipeStep2) {
        TypeToConfirmDialog(
            title = "Last chance — type WIPE to delete",
            body = "Once you tap Wipe, every byte of your study data on this device is gone. This cannot be undone.",
            confirmToken = "WIPE",
            confirmLabel = "Wipe",
            onConfirm = {
                showWipeStep2 = false
                wipeInProgress = true
                viewModel.runWipe()
            },
            onCancel = { showWipeStep2 = false }
        )
    }

    if (wipeInProgress) {
        AlertDialog(
            onDismissRequest = { },
            title = null,
            text = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator()
                    Spacer(Modifier.width(16.dp))
                    Text("Wiping everything…")
                }
            },
            confirmButton = { }
        )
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
private fun CampusGeofenceRow(campus: GeofenceLocation?, onSet: () -> Unit, onClear: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
        Text("Campus geofence", style = MaterialTheme.typography.bodyLarge)
        Text(
            if (campus == null)
                "Not set. One shared geofence that auto-marks whichever class is scheduled now — ideal when all classes are on one campus."
            else
                "Set at %.5f, %.5f".format(campus.latitude, campus.longitude),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row {
            TextButton(onClick = onSet) {
                Text(if (campus == null) "Set at current location" else "Update to current location")
            }
            if (campus != null) {
                TextButton(onClick = onClear) { Text("Remove") }
            }
        }
    }
}

