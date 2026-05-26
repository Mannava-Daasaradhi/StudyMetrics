package com.studytrack.india.presentation.permissions

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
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
 * Single-shot CAMERA permission orchestrator. Mirrors Module 9's
 * LocationPermissionUtil shape.
 *
 * Why a single composable function instead of a ViewModel-level helper:
 * permission requests need an Activity context for shouldShowRationale, so
 * keeping the logic in Compose state hoisted from the screen is the
 * simplest path.
 *
 * Returns a [CameraPermissionState] holder; call [CameraPermissionState.request]
 * to trigger the system dialog.
 */
data class CameraPermissionSnapshot(
    val granted: Boolean,
    val shouldShowRationale: Boolean,
    val permanentlyDenied: Boolean
)

object CameraPermissionUtil {

    fun snapshot(context: Context): CameraPermissionSnapshot {
        val granted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        val activity = context as? Activity
        val rationale = activity?.let {
            ActivityCompat.shouldShowRequestPermissionRationale(
                it, Manifest.permission.CAMERA
            )
        } ?: false

        // "Permanently denied" heuristic: not granted AND (rationale not shown AND
        // we've previously requested). Detected indirectly — the host screen
        // tracks an `everRequested` boolean.
        return CameraPermissionSnapshot(
            granted = granted,
            shouldShowRationale = rationale,
            permanentlyDenied = false  // refined by caller using everRequested flag
        )
    }
}

class CameraPermissionState(
    initial: CameraPermissionSnapshot,
    private val launcher: () -> Unit
) {
    var snapshot: CameraPermissionSnapshot = initial
        internal set

    val granted: Boolean get() = snapshot.granted
    val shouldShowRationale: Boolean get() = snapshot.shouldShowRationale
    val permanentlyDenied: Boolean get() = snapshot.permanentlyDenied

    fun request() {
        launcher()
    }
}

@Composable
fun rememberCameraPermissionState(): CameraPermissionState {
    val context = LocalContext.current
    var snapshot by remember { mutableStateOf(CameraPermissionUtil.snapshot(context)) }
    var everRequested by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        everRequested = true
        // Re-snapshot after the user responds.
        val fresh = CameraPermissionUtil.snapshot(context)
        snapshot = fresh.copy(
            permanentlyDenied = !granted && everRequested && !fresh.shouldShowRationale
        )
    }

    val state = remember(snapshot) {
        CameraPermissionState(
            initial = snapshot,
            launcher = {
                everRequested = true
                launcher.launch(Manifest.permission.CAMERA)
            }
        )
    }
    return state
}
