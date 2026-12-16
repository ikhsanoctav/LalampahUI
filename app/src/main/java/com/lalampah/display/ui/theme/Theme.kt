package com.lalampah.display.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Clean, bright transit theme matching the Lalampah mobile and web design
private val LightColorScheme = lightColorScheme(
    primary = LalampahBlue,
    onPrimary = PureWhite,
    primaryContainer = LalampahBlueLight,
    onPrimaryContainer = LalampahBlueDark,
    secondary = LalampahGreen,
    onSecondary = PureWhite,
    secondaryContainer = LalampahGreenLight,
    onSecondaryContainer = LalampahGreenDark,
    tertiary = LalampahYellow,
    onTertiary = PureWhite,
    background = SurfaceTint,
    onBackground = TextPrimary,
    surface = PureWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceTint,
    onSurfaceVariant = TextSecondary,
    error = LalampahRed
)

@Composable
fun LalampahDisplayTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            window.statusBarColor = SurfaceTint.toArgb()
            window.navigationBarColor = SurfaceTint.toArgb()
            try {
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = true
                insetsController.isAppearanceLightNavigationBars = true
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
