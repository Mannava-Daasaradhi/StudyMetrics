package com.studytrack.india.presentation.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = PrimaryBlue, onPrimary = Color.White,
    primaryContainer = PrimaryBlueLight, onPrimaryContainer = PrimaryBlueDark,
    secondary = SecondaryOrange, onSecondary = Color.White,
    secondaryContainer = SecondaryOrange.copy(alpha = 0.2f), onSecondaryContainer = SecondaryOrangeDark,
    error = DangerRed, onError = Color.White,
    background = SurfaceLight, onBackground = OnSurfaceLight,
    surface = SurfaceLight, onSurface = OnSurfaceLight
)

private val DarkColors = darkColorScheme(
    primary = PrimaryBlueLight, onPrimary = PrimaryBlueDark,
    primaryContainer = PrimaryBlueDark, onPrimaryContainer = PrimaryBlueLight,
    secondary = SecondaryOrange, onSecondary = Color.Black,
    secondaryContainer = SecondaryOrangeDark, onSecondaryContainer = SecondaryOrange,
    error = DangerRed, onError = Color.White,
    background = SurfaceDark, onBackground = OnSurfaceDark,
    surface = SurfaceDark, onSurface = OnSurfaceDark
)

@Composable
fun StudyTrackTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val ctx = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
