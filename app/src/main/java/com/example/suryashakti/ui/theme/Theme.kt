package com.example.suryashakti.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// High Contrast Colors
val PrimaryYellow = Color(0xFFFFEB3B)
val OnPrimaryBlack = Color(0xFF000000)
val BackgroundBlack = Color(0xFF121212)
val SurfaceDarkGray = Color(0xFF1E1E1E)
val SecondaryYellow = Color(0xFFFBC02D)
val ErrorRed = Color(0xFFCF6679)

private val HighContrastColorScheme = darkColorScheme(
    primary = PrimaryYellow,
    onPrimary = OnPrimaryBlack,
    secondary = SecondaryYellow,
    onSecondary = OnPrimaryBlack,
    background = BackgroundBlack,
    onBackground = PrimaryYellow, // Text will be yellow on black background
    surface = SurfaceDarkGray,
    onSurface = PrimaryYellow,
    error = ErrorRed,
    onError = OnPrimaryBlack
)

@Composable
fun SuryaShaktiTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = HighContrastColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
