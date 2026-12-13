package com.javastudio.mobile.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.javastudio.mobile.data.settings.ThemeMode

private fun darkScheme(accent: Color) = darkColorScheme(
    primary = accent,
    onPrimary = Color(0xFF07101F),
    primaryContainer = accent.copy(alpha = 0.18f),
    onPrimaryContainer = StudioNightText,
    secondary = StudioGreen,
    onSecondary = Color(0xFF061A12),
    background = StudioNight,
    onBackground = StudioNightText,
    surface = StudioNightSurface,
    onSurface = StudioNightText,
    surfaceVariant = StudioNightRaised,
    onSurfaceVariant = StudioNightMuted,
    outline = StudioNightBorder,
    outlineVariant = StudioNightBorder.copy(alpha = 0.6f),
    error = StudioRed,
    onError = Color(0xFF29070A),
    errorContainer = StudioRed.copy(alpha = 0.16f),
    onErrorContainer = Color(0xFFFFD7D9),
)

private fun lightScheme(accent: Color) = lightColorScheme(
    primary = accent,
    onPrimary = Color.White,
    primaryContainer = accent.copy(alpha = 0.14f),
    onPrimaryContainer = StudioLightText,
    secondary = Color(0xFF187D55),
    onSecondary = Color.White,
    background = StudioLight,
    onBackground = StudioLightText,
    surface = StudioLightSurface,
    onSurface = StudioLightText,
    surfaceVariant = StudioLightRaised,
    onSurfaceVariant = StudioLightMuted,
    outline = StudioLightBorder,
    outlineVariant = StudioLightBorder.copy(alpha = 0.7f),
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
)

@Composable
fun JavaStudioTheme(
    themeMode: ThemeMode,
    accent: AccentChoice,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.Dark -> true
        ThemeMode.Light -> false
        ThemeMode.System -> isSystemInDarkTheme()
    }
    val colorScheme = if (dark) darkScheme(accent.dark) else lightScheme(accent.light)
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isStatusBarContrastEnforced = false
                window.isNavigationBarContrastEnforced = false
            }
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = StudioTypography,
        content = content,
    )
}
