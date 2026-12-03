package com.aakash.Xiaomihyperisland.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.aakash.Xiaomihyperisland.data.AppFontMode
import com.aakash.Xiaomihyperisland.data.AppPreferences
import com.aakash.Xiaomihyperisland.data.AppThemeMode
import com.aakash.Xiaomihyperisland.models.widget.CustomFontRepository
import com.aakash.Xiaomihyperisland.ui.components.LocalBlurEffectsEnabled

val HyperLightColorScheme: ColorScheme = lightColorScheme(
    primary = HyperColors.LightHyperBlue,
    onPrimary = HyperColors.HyperWhite,
    primaryContainer = HyperColors.LightBlueContainer,
    onPrimaryContainer = HyperColors.LightOnBlueContainer,
    secondary = HyperColors.LightHyperTeal,
    onSecondary = HyperColors.HyperWhite,
    secondaryContainer = HyperColors.LightTealContainer,
    onSecondaryContainer = HyperColors.LightOnTealContainer,
    tertiary = HyperColors.LightHyperPurple,
    onTertiary = HyperColors.HyperWhite,
    tertiaryContainer = HyperColors.LightPurpleContainer,
    onTertiaryContainer = HyperColors.LightOnPurpleContainer,
    error = HyperColors.LightHyperRed,
    onError = HyperColors.HyperWhite,
    errorContainer = HyperColors.LightRedContainer,
    onErrorContainer = HyperColors.LightOnRedContainer,
    background = HyperColors.HyperLightBackground,
    onBackground = HyperColors.HyperBlack,
    surface = HyperColors.HyperWhite,
    onSurface = HyperColors.HyperBlack,
    surfaceVariant = HyperColors.HyperLightSurfaceElevated,
    onSurfaceVariant = HyperColors.HyperLightSecondaryText,
    surfaceContainerLowest = HyperColors.HyperWhite,
    surfaceContainerLow = HyperColors.HyperLightPaneBackground,
    surfaceContainer = HyperColors.HyperWhite,
    surfaceContainerHigh = HyperColors.HyperLightSurfaceElevated,
    surfaceContainerHighest = HyperColors.HyperLightInactiveSurface,
    outline = HyperColors.HyperLightOutline,
    outlineVariant = HyperColors.HyperDivider,
    inverseSurface = HyperColors.HyperDarkSurface,
    inverseOnSurface = HyperColors.HyperWhite,
    inversePrimary = HyperColors.HyperBlue,
    surfaceTint = HyperColors.LightHyperBlue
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

@Immutable
data class HyperAppearanceState(
    val isDarkTheme: Boolean,
    val typography: Typography,
    val hapticsEnabled: Boolean,
    val blurEffectsEnabled: Boolean
)

@Composable
fun rememberHyperAppearanceState(darkThemeOverride: Boolean? = null): HyperAppearanceState {
    val systemDark = isSystemInDarkTheme()
    val view = LocalView.current
    if (view.isInEditMode) {
        return HyperAppearanceState(
            isDarkTheme = darkThemeOverride ?: systemDark,
            typography = Typography,
            hapticsEnabled = true,
            blurEffectsEnabled = true
        )
    }

    val context = LocalContext.current
    val appContext = context.applicationContext
    val preferences = remember(appContext) { AppPreferences(appContext) }
    val fontRepo = remember(appContext) { CustomFontRepository(appContext) }

    val themeMode by preferences.appThemeModeFlow.collectAsState(initial = AppThemeMode.SYSTEM)
    val fontMode by preferences.appFontModeFlow.collectAsState(initial = AppFontMode.HYPER_DEFAULT)
    val customFontFile by preferences.appCustomFontFileFlow.collectAsState(initial = null)
    val hapticsEnabled by preferences.hapticFeedbackEnabledFlow.collectAsState(initial = true)
    val blurEffectsEnabled by preferences.blurEffectsEnabledFlow.collectAsState(initial = true)

    val resolvedDark = darkThemeOverride ?: when (themeMode) {
        AppThemeMode.SYSTEM -> systemDark
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val customFontFamily = remember(fontMode, customFontFile) {
        if (fontMode == AppFontMode.CUSTOM) fontRepo.resolveComposeFontFamily(customFontFile) else null
    }
    val typography = remember(fontMode, customFontFamily) {
        buildHyperTypography(fontMode = fontMode, customFontFamily = customFontFamily)
    }

    return HyperAppearanceState(
        isDarkTheme = resolvedDark,
        typography = typography,
        hapticsEnabled = hapticsEnabled,
        blurEffectsEnabled = blurEffectsEnabled
    )
}

@Composable
fun HyperUiTheme(
    darkTheme: Boolean? = null,
    content: @Composable () -> Unit
) {
    val appearance = rememberHyperAppearanceState(darkThemeOverride = darkTheme)
    val isDark = appearance.isDarkTheme
    val colorScheme = if (isDark) HyperDarkColorScheme else HyperLightColorScheme
    val hyperColors = if (isDark) DarkHyperUiColors else LightHyperUiColors
    val haptics = rememberHyperHaptics(enabled = appearance.hapticsEnabled)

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
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    window.isNavigationBarContrastEnforced = false
                    window.isStatusBarContrastEnforced = false
                }
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !isDark
                    isAppearanceLightNavigationBars = !isDark
                }
            }
        }
    }

    CompositionLocalProvider(
        LocalHyperColors provides hyperColors,
        LocalHapticsEnabled provides appearance.hapticsEnabled,
        LocalHyperHaptics provides haptics,
        LocalBlurEffectsEnabled provides appearance.blurEffectsEnabled
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = appearance.typography,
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
