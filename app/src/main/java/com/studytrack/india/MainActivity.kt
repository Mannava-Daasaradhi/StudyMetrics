package com.studytrack.india

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.studytrack.india.core.util.NotificationConstants
import com.studytrack.india.presentation.AppStartupViewModel
import com.studytrack.india.presentation.navigation.AppNavHost
import com.studytrack.india.presentation.theme.StudyTrackTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.MutableStateFlow

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val startupViewModel: AppStartupViewModel by viewModels()

    /** Holds a pending deep-link route. Nulled out after consumption. */
    private val pendingRoute = MutableStateFlow<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        splash.setKeepOnScreenCondition { startupViewModel.startDestination.value == null }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        readDeepLinkExtras(intent)
        setContent {
            val startDest by startupViewModel.startDestination.collectAsStateWithLifecycle()
            val destination = startDest
            if (destination != null) {
                StudyTrackTheme {
                    val navController = rememberNavController()
                    val route by pendingRoute.collectAsState()
                    LaunchedEffect(route) {
                        val r = route ?: return@LaunchedEffect
                        pendingRoute.value = null
                        navController.navigate(r) {
                            launchSingleTop = true
                        }
                    }
                    AppNavHost(navController = navController, startDestination = destination)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        readDeepLinkExtras(intent)
    }

    private fun readDeepLinkExtras(intent: Intent?) {
        val route = intent?.getStringExtra(NotificationConstants.EXTRA_DEEP_LINK_ROUTE)
        if (!route.isNullOrEmpty()) {
            pendingRoute.value = route
        }
    }
}
