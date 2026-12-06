package com.ahmedelemam.justdo

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.notifications.JustDoNotifier
import com.ahmedelemam.justdo.navigation.JustDoApp
import dagger.hilt.android.AndroidEntryPoint
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.ahmedelemam.justdo.splash.SplashOverlay
import com.ahmedelemam.justdo.feature.home.navigation.HomeKey
import com.ahmedelemam.justdo.feature.onboarding.navigation.OnboardingKey

@AndroidEntryPoint
class MainActivity : AppCompatActivity() { // AppCompat: per-app language on Android 8–12 too

    private val viewModel: MainActivityViewModel by viewModels()

    /** A task id handed over by a notification tap; consumed by JustDoApp once it has navigated. */
    private val openTaskId = mutableStateOf<Long?>(null)

    /** The morning summary's Add task button; consumed by JustDoApp once the sheet is open. */
    private val openAddTask = mutableStateOf(false)

    /** Western digits in every language (see withLatinDigits), also when the app simply follows an Arabic phone. */
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(newBase.withLatinDigits())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Must run before super.onCreate.
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        // Only on a fresh start: after rotation the back stack already holds the detail screen.
        if (savedInstanceState == null) handleNotificationIntent(intent)

        // Hold the splash until preferences (theme, onboarding flag) are loaded —
        // no flash of the wrong theme or the wrong first screen.
        splashScreen.setOnExitAnimationListener { provider -> provider.remove() }

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val darkTheme = uiState.darkThemeOverride ?: isSystemInDarkTheme()

            // Status/nav bar icons follow the app's theme, not just the system's.
            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
                    navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
                )
                onDispose {}
            }

            JustDoTheme(darkTheme = darkTheme) {
                // Survives rotation, so the animation plays once per launch only.
                var showSplashOverlay by rememberSaveable { mutableStateOf(true) }
                Box(Modifier.fillMaxSize()) {
                    (uiState as? MainActivityUiState.Success)?.let { state ->
                        JustDoApp(
                            startKey = if (state.preferences.onboardingCompleted) HomeKey else OnboardingKey,
                            openTaskId = openTaskId.value,
                            onOpenTaskHandled = { openTaskId.value = null },
                            openAddTask = openAddTask.value,
                            onOpenAddTaskHandled = { openAddTask.value = false },
                        )
                    }
                    if (showSplashOverlay) {
                        SplashOverlay(
                            isAppReady = uiState !is MainActivityUiState.Loading,
                            onFinished = { showSplashOverlay = false },
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleNotificationIntent(intent) // app already running: notification tapped
    }

    private fun handleNotificationIntent(intent: Intent?) {
        intent ?: return
        if (intent.getBooleanExtra(JustDoNotifier.EXTRA_ADD_TASK, false)) {
            intent.removeExtra(JustDoNotifier.EXTRA_ADD_TASK) // don't reopen it on a later recreate
            openAddTask.value = true
        }
        val taskId = intent.getLongExtra(JustDoNotifier.EXTRA_OPEN_TASK_ID, -1L).takeIf { it > 0 } ?: return
        intent.removeExtra(JustDoNotifier.EXTRA_OPEN_TASK_ID)
        openTaskId.value = taskId
    }
}
