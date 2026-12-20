package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = VoltLime,
    onPrimary = Color(0xFF101500),
    primaryContainer = Color(0xFF283308),
    onPrimaryContainer = VoltLime,
    secondary = GlacierTeal,
    onSecondary = Color(0xFF002026),
    secondaryContainer = Color(0xFF10333B),
    onSecondaryContainer = GlacierTeal,
    tertiary = EmberCoral,
    onTertiary = Color(0xFF2B0A00),
    tertiaryContainer = Color(0xFF3E190F),
    onTertiaryContainer = EmberCoral,
    background = ObsidianBackground,
    onBackground = ObsidianOnSurface,
    surface = ObsidianSurface,
    onSurface = ObsidianOnSurface,
    surfaceVariant = ObsidianSurfaceContainerHigh,
    onSurfaceVariant = ObsidianOnSurfaceVariant,
    surfaceContainerLowest = ObsidianBackground,
    surfaceContainerLow = ObsidianSurfaceContainerLow,
    surfaceContainer = ObsidianSurfaceContainer,
    surfaceContainerHigh = ObsidianSurfaceContainerHigh,
    surfaceContainerHighest = Color(0xFF2E384B),
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineVariant,
    error = AlertRedDark,
    onError = Color(0xFF2E0406),
    errorContainer = AlertRedContainerDark,
    onErrorContainer = Color(0xFFFFD6D6),
)

private val LightColorScheme = lightColorScheme(
    primary = VoltLimeDeep,
    onPrimary = Color.White,
    primaryContainer = VoltLimeSoft,
    onPrimaryContainer = Color(0xFF192200),
    secondary = GlacierTealDeep,
    onSecondary = Color.White,
    secondaryContainer = GlacierTealSoft,
    onSecondaryContainer = Color(0xFF002025),
    tertiary = EmberCoralDeep,
    onTertiary = Color.White,
    tertiaryContainer = EmberCoralSoft,
    onTertiaryContainer = Color(0xFF390B00),
    background = ChalkBackground,
    onBackground = ChalkOnSurface,
    surface = ChalkSurface,
    onSurface = ChalkOnSurface,
    surfaceVariant = ChalkSurfaceContainerHigh,
    onSurfaceVariant = ChalkOnSurfaceVariant,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = ChalkSurfaceContainerLow,
    surfaceContainer = ChalkSurfaceContainer,
    surfaceContainerHigh = ChalkSurfaceContainerHigh,
    surfaceContainerHighest = Color(0xFFD5DACB),
    outline = ChalkOutline,
    outlineVariant = ChalkOutlineVariant,
    error = AlertRedLight,
    onError = Color.White,
    errorContainer = AlertRedContainerLight,
    onErrorContainer = Color(0xFF410002),
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun FormCoachTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
