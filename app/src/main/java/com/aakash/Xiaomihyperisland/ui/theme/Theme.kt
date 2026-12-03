package com.aakash.Xiaomihyperisland.ui.theme

import androidx.compose.runtime.Composable

@Composable
fun HyperBridgeTheme(
    darkTheme: Boolean? = null,
    content: @Composable () -> Unit
) {
    HyperUiTheme(
        darkTheme = darkTheme,
        content = content
    )
}