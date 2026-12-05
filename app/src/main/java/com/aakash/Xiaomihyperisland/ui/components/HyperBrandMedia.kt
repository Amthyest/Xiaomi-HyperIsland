package com.aakash.Xiaomihyperisland.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme

/**
 * Theme-adaptive HyperOS aurora gradient canvas used in brand headers and hero cards.
 * Adapts luminosity and accent glow automatically for both light and dark modes.
 */
@Composable
fun HyperThemeGradientBackground(
    accentColor: Color = HyperUiTheme.colors.blue,
    secondaryColor: Color = HyperUiTheme.colors.purple,
    tertiaryColor: Color = HyperUiTheme.colors.teal,
    modifier: Modifier = Modifier
) {
    val colors = HyperUiTheme.colors
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colors.isDark

    val gradientColors = if (isDark) {
        listOf(
            colorScheme.surfaceContainerHigh,
            accentColor.copy(alpha = 0.28f),
            secondaryColor.copy(alpha = 0.22f)
        )
    } else {
        listOf(
            colorScheme.surfaceContainer,
            accentColor.copy(alpha = 0.16f),
            secondaryColor.copy(alpha = 0.14f)
        )
    }

    Box(
        modifier = modifier
            .background(
                Brush.linearGradient(
                    colors = gradientColors
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = if (isDark) 0.34f else 0.22f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.85f, h * 0.15f),
                    radius = (w.coerceAtLeast(h) * 0.65f).coerceAtLeast(1f)
                ),
                center = Offset(w * 0.85f, h * 0.15f),
                radius = (w.coerceAtLeast(h) * 0.65f).coerceAtLeast(1f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        secondaryColor.copy(alpha = if (isDark) 0.28f else 0.18f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.12f, h * 0.88f),
                    radius = (w.coerceAtLeast(h) * 0.55f).coerceAtLeast(1f)
                ),
                center = Offset(w * 0.12f, h * 0.88f),
                radius = (w.coerceAtLeast(h) * 0.55f).coerceAtLeast(1f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        tertiaryColor.copy(alpha = if (isDark) 0.22f else 0.15f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.52f, h * 0.52f),
                    radius = (w.coerceAtLeast(h) * 0.45f).coerceAtLeast(1f)
                ),
                center = Offset(w * 0.52f, h * 0.52f),
                radius = (w.coerceAtLeast(h) * 0.45f).coerceAtLeast(1f)
            )
        }
    }
}
