package com.ahmedelemam.justdo.core.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.LifecycleResumeEffect

@Stable
class NotificationPermissionState internal constructor(
    private val context: Context,
    private val launcher: ManagedActivityResultLauncher<String, Boolean>,
    private val granted: () -> Boolean,
) {
    /** True when the app may post notifications (permission granted and not blocked in settings). */
    val isGranted: Boolean get() = granted()

    /** Shows the system prompt on Android 13+ if needed. Older versions allow notifications by default. */
    fun requestIfNeeded() {
        if (isGranted || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    /** For when the prompt can't be shown any more (denied twice) or notifications were blocked in settings. */
    fun openSettings() {
        context.startActivity(
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
}

@Composable
fun rememberNotificationPermissionState(): NotificationPermissionState {
    val context = LocalContext.current
    fun check() = NotificationManagerCompat.from(context).areNotificationsEnabled()

    var granted by remember { mutableStateOf(check()) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted = check() }
    // Re-check when returning from system settings.
    LifecycleResumeEffect(Unit) {
        granted = check()
        onPauseOrDispose { }
    }
    return remember(context, launcher) { NotificationPermissionState(context, launcher) { granted } }
}