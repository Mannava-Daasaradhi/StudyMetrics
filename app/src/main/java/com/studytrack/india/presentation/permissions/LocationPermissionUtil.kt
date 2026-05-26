package com.studytrack.india.presentation.permissions

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

/** Compose-friendly snapshot of the two location permission states. */
data class LocationPermissionState(
    val hasFine: Boolean,
    val hasBackground: Boolean
) {
    val isFullyGranted: Boolean = hasFine && hasBackground
}

object LocationPermissionUtil {

    fun snapshot(context: Context): LocationPermissionState {
        val fine = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val background = if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            fine  // implicit on API ≤ 28
        } else {
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_BACKGROUND_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        }
        return LocationPermissionState(fine, background)
    }

    /**
     * Android 11+ does not allow requesting ACCESS_BACKGROUND_LOCATION via
     * dialog when FINE has already been granted. The user must visit
     * Settings → App permissions → Location → "Allow all the time".
     */
    fun openAppSettings(activity: Activity) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", activity.packageName, null)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        activity.startActivity(intent)
    }
}

/**
 * Composable helper. Returns the current LocationPermissionState and a pair
 * of request lambdas:
 *   - requestFine(): launches the FINE_LOCATION runtime dialog
 *   - requestBackground(): launches the BACKGROUND runtime dialog on API 29,
 *     or App Settings on API 30+
 */
@Composable
fun rememberLocationPermissionState(): Triple<LocationPermissionState, () -> Unit, () -> Unit> {
    val context = LocalContext.current
    var state by remember { mutableStateOf(LocationPermissionUtil.snapshot(context)) }

    val fineLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { state = LocationPermissionUtil.snapshot(context) }

    val backgroundLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { state = LocationPermissionUtil.snapshot(context) }

    LaunchedEffect(Unit) {
        state = LocationPermissionUtil.snapshot(context)
    }

    val requestFine: () -> Unit = { fineLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) }
    val requestBackground: () -> Unit = {
        when {
            Build.VERSION.SDK_INT < Build.VERSION_CODES.Q -> { /* implicit; no-op */ }
            Build.VERSION.SDK_INT == Build.VERSION_CODES.Q ->
                backgroundLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
            else -> {
                val activity = (context as? Activity)
                if (activity != null) LocationPermissionUtil.openAppSettings(activity)
            }
        }
    }
    return Triple(state, requestFine, requestBackground)
}
