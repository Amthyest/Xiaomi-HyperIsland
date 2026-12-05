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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme

/**
 * Theme-adaptive HyperOS aurora gradient canvas used in brand headers, hero cards,
 * and onboarding covers instead of static cover images.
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
                        accentColor.copy(alpha = if (isDark) 0.36f else 0.24f),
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
                        secondaryColor.copy(alpha = if (isDark) 0.30f else 0.19f),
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
                        tertiaryColor.copy(alpha = if (isDark) 0.24f else 0.16f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.52f, h * 0.52f),
                    radius = (w.coerceAtLeast(h) * 0.45f).coerceAtLeast(1f)
                ),
                center = Offset(w * 0.52f, h * 0.52f),
                radius = (w.coerceAtLeast(h) * 0.45f).coerceAtLeast(1f)
            )

            // Subtle flowing ribbon wave for editorial depth
            val wavePath = Path().apply {
                moveTo(0f, h * 0.68f)
                cubicTo(
                    w * 0.28f, h * 0.38f,
                    w * 0.66f, h * 0.92f,
                    w, h * 0.42f
                )
            }
            drawPath(
                path = wavePath,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        accentColor.copy(alpha = if (isDark) 0.22f else 0.16f),
                        secondaryColor.copy(alpha = if (isDark) 0.18f else 0.14f),
                        Color.Transparent
                    )
                ),
                style = Stroke(width = 2.5f)
            )
        }
    }
}
