package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val LuxurySalonColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = ObsidianVoid,
    primaryContainer = GoldContainer,
    onPrimaryContainer = WarmGoldBright,
    secondary = AntiqueGold,
    onSecondary = ObsidianVoid,
    secondaryContainer = ObsidianHighest,
    onSecondaryContainer = SoftCream,
    tertiary = WarmGoldBright,
    onTertiary = ObsidianVoid,
    background = ObsidianVoid,
    onBackground = IvoryText,
    surface = CharcoalSurface,
    onSurface = IvoryText,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = WarmStone,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = ObsidianDark,
    surfaceContainer = CharcoalSurface,
    surfaceContainerHigh = ObsidianElevated,
    surfaceContainerHighest = ObsidianHighest,
    outline = GoldBorderSubtle,
    outlineVariant = BorderHairline,
    error = CrimsonDanger,
    onError = IvoryText,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonDanger
)

private val SalonShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PoliteSalonTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = LuxurySalonColorScheme,
        typography = Typography,
        shapes = SalonShapes,
        content = content
    )
}
