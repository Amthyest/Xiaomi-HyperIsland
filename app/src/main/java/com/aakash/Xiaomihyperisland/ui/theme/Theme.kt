package com.aakash.Xiaomihyperisland.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable

@Composable
fun HyperBridgeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    HyperUiTheme(
        darkTheme = darkTheme,
        content = content
    )
}