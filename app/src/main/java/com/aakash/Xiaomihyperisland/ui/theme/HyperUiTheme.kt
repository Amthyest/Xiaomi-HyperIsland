package com.aakash.Xiaomihyperisland.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

val HyperLightColorScheme: ColorScheme = lightColorScheme(
    primary = HyperColors.HyperBlue,
    onPrimary = HyperColors.HyperWhite,
    primaryContainer = HyperColors.LightBlueContainer,
    onPrimaryContainer = HyperColors.LightOnBlueContainer,
    secondary = HyperColors.HyperTeal,
    onSecondary = HyperColors.HyperWhite,
    secondaryContainer = HyperColors.LightTealContainer,
    onSecondaryContainer = HyperColors.LightOnTealContainer,
    tertiary = HyperColors.HyperPurple,
    onTertiary = HyperColors.HyperWhite,
    tertiaryContainer = HyperColors.LightPurpleContainer,
    onTertiaryContainer = HyperColors.LightOnPurpleContainer,
    error = HyperColors.HyperRed,
    onError = HyperColors.HyperWhite,
    errorContainer = HyperColors.LightRedContainer,
    onErrorContainer = HyperColors.LightOnRedContainer,
    background = HyperColors.HyperLightBackground,
    onBackground = HyperColors.HyperBlack,
    surface = HyperColors.HyperWhite,
    onSurface = HyperColors.HyperBlack,
    surfaceVariant = HyperColors.HyperLightInactiveSurface,
    onSurfaceVariant = HyperColors.HyperLightSecondaryText,
    surfaceContainerLowest = HyperColors.HyperWhite,
    surfaceContainerLow = HyperColors.HyperLightPaneBackground,
    surfaceContainer = HyperColors.HyperWhite,
    surfaceContainerHigh = HyperColors.HyperLightSurfaceElevated,
    surfaceContainerHighest = HyperColors.HyperLightInactiveSurface,
    outline = HyperColors.HyperLightSecondaryText,
    outlineVariant = HyperColors.HyperDivider,
    inverseSurface = HyperColors.HyperDarkSurface,
    inverseOnSurface = HyperColors.HyperWhite,
    inversePrimary = HyperColors.HyperBlue,
    surfaceTint = HyperColors.HyperBlue
)

val HyperDarkColorScheme: ColorScheme = darkColorScheme(
    primary = HyperColors.HyperBlue,
    onPrimary = HyperColors.HyperWhite,
    primaryContainer = HyperColors.DarkBlueContainer,
    onPrimaryContainer = HyperColors.DarkOnBlueContainer,
    secondary = HyperColors.HyperTeal,
    onSecondary = HyperColors.HyperWhite,
    secondaryContainer = HyperColors.DarkTealContainer,
    onSecondaryContainer = HyperColors.DarkOnTealContainer,
    tertiary = HyperColors.HyperPurple,
    onTertiary = HyperColors.HyperWhite,
    tertiaryContainer = HyperColors.DarkPurpleContainer,
    onTertiaryContainer = HyperColors.DarkOnPurpleContainer,
    error = HyperColors.HyperRed,
    onError = HyperColors.HyperWhite,
    errorContainer = HyperColors.DarkRedContainer,
    onErrorContainer = HyperColors.DarkOnRedContainer,
    background = HyperColors.HyperDarkBackground,
    onBackground = HyperColors.HyperWhite,
    surface = HyperColors.HyperDarkSurface,
    onSurface = HyperColors.HyperWhite,
    surfaceVariant = HyperColors.HyperDarkSurfaceElevated,
    onSurfaceVariant = HyperColors.HyperDarkSecondaryText,
    surfaceContainerLowest = HyperColors.HyperDarkPaneBackground,
    surfaceContainerLow = HyperColors.HyperDarkPaneBackground,
    surfaceContainer = HyperColors.HyperDarkSurface,
    surfaceContainerHigh = HyperColors.HyperDarkSurfaceElevated,
    surfaceContainerHighest = HyperColors.HyperDarkInactiveSurface,
    outline = HyperColors.HyperDarkSecondaryText,
    outlineVariant = HyperColors.HyperDarkDivider,
    inverseSurface = HyperColors.HyperWhite,
    inverseOnSurface = HyperColors.HyperBlack,
    inversePrimary = HyperColors.HyperBlue,
    surfaceTint = HyperColors.HyperBlue
)

@Composable
fun HyperUiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    fontFamilies: HyperFontFamilies = resolveAppFontFamilies(AppFontMode.BUNDLED),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) HyperDarkColorScheme else HyperLightColorScheme
    val hyperColors = if (darkTheme) DarkHyperUiColors else LightHyperUiColors
    val typography = remember(fontFamilies) {
        buildHyperTypography(
            displayFontFamily = fontFamilies.display,
            bodyFontFamily = fontFamilies.body
        )
    }

    val context = LocalContext.current
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (context as? Activity)?.window
            if (window != null) {
                @Suppress("DEPRECATION")
                window.statusBarColor = android.graphics.Color.TRANSPARENT
                @Suppress("DEPRECATION")
                window.navigationBarColor = android.graphics.Color.TRANSPARENT
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    CompositionLocalProvider(
        LocalHyperColors provides hyperColors,
        LocalHyperFontFamilies provides fontFamilies
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = HyperShapes,
            content = content
        )
    }
}

object HyperUiTheme {
    val colors: HyperUiColors
        @Composable
        @ReadOnlyComposable
        get() = LocalHyperColors.current
}
