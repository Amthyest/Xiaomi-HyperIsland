package com.aakash.Xiaomihyperisland.ui.screens.design.studio

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.aakash.Xiaomihyperisland.ui.components.LocalBlurEffectsEnabled
import com.aakash.Xiaomihyperisland.ui.theme.DarkHyperUiColors
import com.aakash.Xiaomihyperisland.ui.theme.HyperDarkColorScheme
import com.aakash.Xiaomihyperisland.ui.theme.HyperLightColorScheme
import com.aakash.Xiaomihyperisland.ui.theme.LightHyperUiColors
import com.aakash.Xiaomihyperisland.ui.theme.LocalHapticsEnabled
import com.aakash.Xiaomihyperisland.ui.theme.LocalHyperColors
import com.aakash.Xiaomihyperisland.ui.theme.LocalHyperHaptics
import com.aakash.Xiaomihyperisland.ui.theme.rememberHyperAppearanceState
import com.aakash.Xiaomihyperisland.ui.theme.rememberHyperHaptics

/**
 * Material Expressive Theme scope applied exclusively to the Studio Design micro-widget builder,
 * backed by the centralized HyperUI colour system.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun StudioExpressiveTheme(
    darkTheme: Boolean? = null,
    content: @Composable () -> Unit
) {
    val appearance = rememberHyperAppearanceState(darkThemeOverride = darkTheme)
    val isDark = appearance.isDarkTheme
    val colorScheme = if (isDark) HyperDarkColorScheme else HyperLightColorScheme
    val hyperColors = if (isDark) DarkHyperUiColors else LightHyperUiColors
    val haptics = rememberHyperHaptics(enabled = appearance.hapticsEnabled)

    CompositionLocalProvider(
        LocalHyperColors provides hyperColors,
        LocalHapticsEnabled provides appearance.hapticsEnabled,
        LocalHyperHaptics provides haptics,
        LocalBlurEffectsEnabled provides appearance.blurEffectsEnabled
    ) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            typography = appearance.typography,
            content = content
        )
    }
}
