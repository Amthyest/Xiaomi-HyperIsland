package com.aakash.Xiaomihyperisland.ui.screens.design.studio

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import com.aakash.Xiaomihyperisland.ui.theme.DarkHyperUiColors
import com.aakash.Xiaomihyperisland.ui.theme.HyperDarkColorScheme
import com.aakash.Xiaomihyperisland.ui.theme.HyperLightColorScheme
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme
import com.aakash.Xiaomihyperisland.ui.theme.LightHyperUiColors
import com.aakash.Xiaomihyperisland.ui.theme.LocalHyperColors
import com.aakash.Xiaomihyperisland.ui.theme.LocalHyperFontFamilies
import com.aakash.Xiaomihyperisland.ui.theme.buildHyperTypography

/**
 * Material Expressive Theme scope applied exclusively to the Studio Design micro-widget builder,
 * backed by the centralized HyperUI colour system.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun StudioExpressiveTheme(
    darkTheme: Boolean = HyperUiTheme.colors.isDark,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) HyperDarkColorScheme else HyperLightColorScheme
    val hyperColors = if (darkTheme) DarkHyperUiColors else LightHyperUiColors
    val fontFamilies = LocalHyperFontFamilies.current
    val typography = remember(fontFamilies) {
        buildHyperTypography(
            displayFontFamily = fontFamilies.display,
            bodyFontFamily = fontFamilies.body
        )
    }

    CompositionLocalProvider(LocalHyperColors provides hyperColors) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
