package com.studytrack.india.presentation.geofence

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AddLocation
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studytrack.india.domain.model.GeofenceLocation
import com.studytrack.india.presentation.permissions.LocationPermissionUtil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeofenceListScreen(
    vm: GeofenceListViewModel = hiltViewModel(),
    onBack: () -> Unit,
    onOpenEdit: (Long, Long?) -> Unit
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Track permission state locally so ON_RESUME can refresh it
    var localPermState by remember { mutableStateOf(LocationPermissionUtil.snapshot(context)) }

    val fineLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { localPermState = LocationPermissionUtil.snapshot(context) }

    val backgroundLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { localPermState = LocationPermissionUtil.snapshot(context) }

    val requestFine: () -> Unit = {
        fineLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }
    val requestBackground: () -> Unit = {
        when {
            Build.VERSION.SDK_INT < Build.VERSION_CODES.Q -> { /* implicit; no-op */ }
            Build.VERSION.SDK_INT == Build.VERSION_CODES.Q ->
                backgroundLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
            else -> {
                val activity = context as? android.app.Activity
                if (activity != null) LocationPermissionUtil.openAppSettings(activity)
            }
        }
    }

    // Refresh permission state when user returns from Settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                localPermState = LocationPermissionUtil.snapshot(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            when (event) {
                is GeofenceListEvent.ShowSnackbar -> snackbarHostState.showSnackbar(event.message)
                is GeofenceListEvent.OpenEdit -> onOpenEdit(event.subjectId, event.geofenceId)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (state.subject != null) "Geofences for ${state.subject!!.name}"
                        else "Geofences"
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { vm.onReregister() },
                        enabled = !state.isReregistering
                    ) {
                        Icon(Icons.Outlined.Refresh, contentDescription = "Re-register geofences")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { vm.onAdd() }) {
                Icon(Icons.Outlined.AddLocation, contentDescription = "Add geofence")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { inner ->
        when {
            state.isLoading -> Box(
                modifier = Modifier.fillMaxSize().padding(inner),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            state.notFound -> Box(
                modifier = Modifier.fillMaxSize().padding(inner),
                contentAlignment = Alignment.Center
            ) { Text("Subject not found.") }

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(inner)
            ) {
                // Play Services error banner
                if (!state.playServicesAvailable) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            )
                        ) {
                            Text(
                                "Google Play Services is unavailable on this device. Geofencing will not work.",
                                modifier = Modifier.padding(16.dp),
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
                // Fine location permission missing
                if (state.playServicesAvailable && !localPermState.hasFine) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    "Location permission required",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Spacer(Modifier.height(8.dp))
                                TextButton(onClick = requestFine) { Text("Grant") }
                            }
                        }
                    }
                }
                // Fine granted but background missing
                if (state.playServicesAvailable && localPermState.hasFine && !localPermState.hasBackground) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    "Allow location 'all the time' for background detection",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Spacer(Modifier.height(8.dp))
                                TextButton(onClick = requestBackground) { Text("Open Settings") }
                            }
                        }
                    }
                }

                // Privacy callout (business rule #12)
                item {
                    Text(
                        "Locations are stored on this device only and never uploaded.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                if (state.locations.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "No geofences. Tap + to add one.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(state.locations, key = { it.id }) { location ->
                        GeofenceLocationRow(
                            location = location,
                            onClick = { vm.onEdit(location.id) },
                            onDelete = { vm.onDelete(location.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GeofenceLocationRow(
    location: GeofenceLocation,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    ListItem(
        headlineContent = { Text(location.name) },
        supportingContent = {
            Text("%.5f, %.5f".format(location.latitude, location.longitude))
        },
        trailingContent = {
            IconButton(onClick = { showDeleteDialog = true }) {
                Icon(Icons.Outlined.Delete, contentDescription = "Delete")
            }
        },
        modifier = Modifier.clickable { onClick() }
    )

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete geofence?") },
            text = { Text("Remove \"${location.name}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    onDelete()
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }
}
