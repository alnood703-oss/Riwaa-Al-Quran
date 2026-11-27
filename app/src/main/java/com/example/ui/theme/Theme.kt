package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val NoorDarkColorScheme = darkColorScheme(
    primary = LuxuryGold,
    onPrimary = NightBlack,
    primaryContainer = EmeraldDeep,
    onPrimaryContainer = IvoryWhite,
    secondary = EmeraldLight,
    onSecondary = IvoryWhite,
    secondaryContainer = EmeraldSoftTint,
    onSecondaryContainer = LuxuryGoldBright,
    tertiary = LuxuryGoldBright,
    onTertiary = NightBlack,
    tertiaryContainer = LuxuryGoldSoft,
    onTertiaryContainer = LuxuryGoldBright,
    background = NightBlack,
    onBackground = TextOnNightPrimary,
    surface = NightSurface,
    onSurface = TextOnNightPrimary,
    surfaceVariant = NightSurfaceElevated,
    onSurfaceVariant = TextOnNightSecondary,
    outline = NightCardBorder,
    outlineVariant = EmeraldDeep,
    error = SemanticError,
    onError = IvoryWhite
)

private val NoorLightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = IvoryWhite,
    primaryContainer = EmeraldSoftTint,
    onPrimaryContainer = LuxuryGoldBright,
    secondary = LuxuryGoldDark,
    onSecondary = IvoryWhite,
    secondaryContainer = IvoryGoldSoft,
    onSecondaryContainer = TextOnIvoryPrimary,
    tertiary = LuxuryGold,
    onTertiary = NightBlack,
    tertiaryContainer = EmeraldLightTint,
    onTertiaryContainer = EmeraldDeep,
    background = IvoryWhite,
    onBackground = TextOnIvoryPrimary,
    surface = IvoryCard,
    onSurface = TextOnIvoryPrimary,
    surfaceVariant = IvorySurface,
    onSurfaceVariant = TextOnIvorySecondary,
    outline = IvoryBorder,
    outlineVariant = IvoryOutlineSoft,
    error = SemanticError,
    onError = IvoryWhite
)

val NoorShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun NoorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) NoorDarkColorScheme else NoorLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NoorTypography,
            shapes = NoorShapes,
            content = content
        )
    }
}
