package com.studytrack.india.presentation.permissions

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

/**
 * Runtime POST_NOTIFICATIONS permission orchestrator. Mirrors the shape
 * of Module 9's LocationPermissionUtil and Module 10's CameraPermissionUtil.
 *
 * On API 32 and below, [granted] is always true — POST_NOTIFICATIONS
 * does not exist as a permission.
 */
data class NotificationPermissionSnapshot(
    val granted: Boolean,
    val shouldShowRationale: Boolean,
    val permanentlyDenied: Boolean
)

object NotificationPermissionUtil {

    fun snapshot(context: Context): NotificationPermissionSnapshot {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return NotificationPermissionSnapshot(
                granted = true,
                shouldShowRationale = false,
                permanentlyDenied = false
            )
        }
        val granted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        val activity = context as? Activity
        val rationale = activity?.let {
            ActivityCompat.shouldShowRequestPermissionRationale(
                it, Manifest.permission.POST_NOTIFICATIONS
            )
        } ?: false
        return NotificationPermissionSnapshot(
            granted = granted,
            shouldShowRationale = rationale,
            permanentlyDenied = false
        )
    }
}

class NotificationPermissionState(
    initial: NotificationPermissionSnapshot,
    private val launcher: () -> Unit
) {
    var snapshot: NotificationPermissionSnapshot = initial
        internal set

    val granted: Boolean get() = snapshot.granted
    val shouldShowRationale: Boolean get() = snapshot.shouldShowRationale
    val permanentlyDenied: Boolean get() = snapshot.permanentlyDenied

    fun request() { launcher() }
}

@Composable
fun rememberNotificationPermissionState(): NotificationPermissionState {
    val context = LocalContext.current
    var snapshot by remember { mutableStateOf(NotificationPermissionUtil.snapshot(context)) }
    var everRequested by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        everRequested = true
        val fresh = NotificationPermissionUtil.snapshot(context)
        snapshot = fresh.copy(
            permanentlyDenied = !granted && everRequested && !fresh.shouldShowRationale
        )
    }

    val state = remember(snapshot) {
        NotificationPermissionState(
            initial = snapshot,
            launcher = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    everRequested = true
                    launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        )
    }
    return state
}
