package com.studytrack.india

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.studytrack.india.presentation.AppStartupViewModel
import com.studytrack.india.presentation.navigation.AppNavHost
import com.studytrack.india.presentation.theme.StudyTrackTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val startupViewModel: AppStartupViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        splash.setKeepOnScreenCondition { startupViewModel.startDestination.value == null }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val startDest by startupViewModel.startDestination.collectAsStateWithLifecycle()
            val destination = startDest
            if (destination != null) {
                StudyTrackTheme {
                    val navController = rememberNavController()
                    AppNavHost(navController = navController, startDestination = destination)
                }
            }
        }
    }
}
