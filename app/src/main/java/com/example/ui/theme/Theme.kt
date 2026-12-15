package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val VwLightColorScheme = lightColorScheme(
    primary = VwNavy,
    onPrimary = VwCanvasWhite,
    primaryContainer = VwDeepBlue,
    onPrimaryContainer = VwCanvasWhite,
    secondary = VwSkyAccent,
    onSecondary = VwCanvasWhite,
    secondaryContainer = VwSkyLight,
    onSecondaryContainer = VwNavy,
    tertiary = VwDeepBlue,
    onTertiary = VwCanvasWhite,
    background = VwSurfaceOffWhite,
    onBackground = VwInk,
    surface = VwCanvasWhite,
    onSurface = VwInk,
    surfaceVariant = VwSurfaceVariant,
    onSurfaceVariant = VwSlateMuted,
    outline = VwHairlineBorder,
    outlineVariant = VwHairlineBorder,
    error = VwErrorRed,
    onError = VwCanvasWhite,
    errorContainer = VwErrorLight,
    onErrorContainer = VwErrorRed
)

val VwShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun NewcastleVwTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
            }
        }
    }

    MaterialTheme(
        colorScheme = VwLightColorScheme,
        typography = VwTypography,
        shapes = VwShapes,
        content = content
    )
}
