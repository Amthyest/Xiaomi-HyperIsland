package com.aakash.Xiaomihyperisland.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.roundToInt

@Stable
class SplashTransitionState {
    var targetBounds by mutableStateOf<Rect?>(null)
    var targetCornerDp by mutableStateOf(10f)
    var hideDestinationLogo by mutableStateOf(true)

    fun reportLogoBounds(bounds: Rect, cornerDp: Float) {
        if (!bounds.isEmpty && bounds.width > 0f && bounds.height > 0f) {
            targetBounds = bounds
            targetCornerDp = cornerDp
        }
    }
}

val LocalSplashTransitionState = staticCompositionLocalOf<SplashTransitionState?> { null }

/**
 * Unmodified app icon tile rendered consistently across headers, cards, rail, and launch splash.
 */
@Composable
fun HyperAppLogo(
    size: Dp,
    cornerRadius: Dp = (size.value * 0.28f).dp,
    contentDescription: String? = null,
    modifier: Modifier = Modifier
) {
    val hyperColors = HyperUiTheme.colors
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .size(size)
            .clip(shape),
        shape = shape,
        color = Color.White,
        border = BorderStroke(
            width = 0.6.dp,
            color = hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.18f else 0.55f)
        ),
        shadowElevation = 0.dp
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_logo_foreground),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/**
 * Marks the destination top-left app icon so the launch splash icon flies directly into it.
 */
fun Modifier.splashLogoTarget(
    enabled: Boolean = true,
    cornerRadiusDp: Float = 10f
): Modifier = composed {
    if (!enabled) return@composed this
    val splashState = LocalSplashTransitionState.current ?: return@composed this
    this
        .onGloballyPositioned { coords ->
            if (coords.isAttached) {
                splashState.reportLogoBounds(coords.boundsInRoot(), cornerRadiusDp)
            }
        }
        .graphicsLayer {
            alpha = if (splashState.hideDestinationLogo) 0f else 1f
        }
}

/**
 * Full-screen launch splash that holds the unmodified app icon with a pulse effect
 * for at least 2 seconds, then flies it cleanly into the destination page's top-left icon.
 */
@Composable
fun HyperLaunchSplashOverlay(
    isMinTimeElapsed: Boolean,
    isDestinationReady: Boolean,
    splashState: SplashTransitionState,
    onFinished: () -> Unit
) {
    val hyperColors = HyperUiTheme.colors
    val density = LocalDensity.current
    val statusBarTopPx = WindowInsets.statusBars.getTop(density).toFloat()

    var rootPosition by remember { mutableStateOf(Offset.Zero) }
    val moveProgress = remember { Animatable(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "SplashPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.11f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "SplashIconScale"
    )
    val halo1Progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "SplashHalo1"
    )
    val halo2Progress by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "SplashHalo2"
    )

    LaunchedEffect(isMinTimeElapsed, isDestinationReady) {
        if (isMinTimeElapsed && isDestinationReady) {
            // Wait up to a brief moment for the destination top-left icon to measure its bounds
            if (splashState.targetBounds == null) {
                withTimeoutOrNull(180L) {
                    while (splashState.targetBounds == null) {
                        delay(16L)
                    }
                }
            }
            moveProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = 680,
                    easing = FastOutSlowInEasing
                )
            )
            splashState.hideDestinationLogo = false
            onFinished()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                if (coords.isAttached) {
                    rootPosition = coords.positionInRoot()
                }
            }
    ) {
        val containerWidthPx = with(density) { maxWidth.toPx() }
        val containerHeightPx = with(density) { maxHeight.toPx() }
        val startSizePx = with(density) { 96.dp.toPx() }
        val startCornerDp = 26f

        val startLeft = (containerWidthPx - startSizePx) / 2f
        val startTop = (containerHeightPx - startSizePx) / 2f

        val fallbackLeft = with(density) { 16.dp.toPx() }
        val fallbackTop = statusBarTopPx + with(density) { 15.dp.toPx() }
        val fallbackSize = with(density) { 34.dp.toPx() }

        val measuredTarget = splashState.targetBounds
        val endLeft = if (measuredTarget != null) measuredTarget.left - rootPosition.x else fallbackLeft
        val endTop = if (measuredTarget != null) measuredTarget.top - rootPosition.y else fallbackTop
        val endSizePx = measuredTarget?.width ?: fallbackSize
        val endCornerDp = if (measuredTarget != null) splashState.targetCornerDp else 10f

        val t = moveProgress.value
        val currentLeft = startLeft + (endLeft - startLeft) * t
        val currentTop = startTop + (endTop - startTop) * t
        val currentSizePx = startSizePx + (endSizePx - startSizePx) * t
        val currentSizeDp = with(density) { currentSizePx.toDp() }
        val currentCornerDp = (startCornerDp + (endCornerDp - startCornerDp) * t).dp

        val backdropAlpha = (1f - t * 1.15f).coerceIn(0f, 1f)
        val pulseWeight = (1f - t * 2.8f).coerceIn(0f, 1f)
        val effectiveScale = 1f + (pulseScale - 1f) * pulseWeight

        // Background veil that reveals the destination screen underneath during the flight
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background.copy(alpha = backdropAlpha))
        )

        // Pulse rings centered at launch icon while waiting (>= 2s)
        if (pulseWeight > 0.01f) {
            val haloContainerSize = 180.dp
            val haloContainerPx = with(density) { haloContainerSize.toPx() }
            val centerX = startLeft + startSizePx / 2f - haloContainerPx / 2f
            val centerY = startTop + startSizePx / 2f - haloContainerPx / 2f

            Box(
                modifier = Modifier
                    .offset { IntOffset(centerX.roundToInt(), centerY.roundToInt()) }
                    .size(haloContainerSize),
                contentAlignment = Alignment.Center
            ) {
                listOf(halo1Progress % 1f, halo2Progress % 1f).forEach { progress ->
                    val ringScale = 0.56f + progress * 0.48f
                    val ringAlpha = (1f - progress) * 0.36f * pulseWeight
                    val ringShape = RoundedCornerShape((26f + progress * 14f).dp)
                    Box(
                        modifier = Modifier
                            .size(haloContainerSize)
                            .graphicsLayer {
                                scaleX = ringScale
                                scaleY = ringScale
                                alpha = ringAlpha
                            }
                            .border(
                                width = 2.dp,
                                color = hyperColors.brand,
                                shape = ringShape
                            )
                    )
                }
            }
        }

        // Flying unmodified app icon that smoothly moves from center to top-left
        HyperAppLogo(
            size = currentSizeDp,
            cornerRadius = currentCornerDp,
            contentDescription = null,
            modifier = Modifier
                .offset { IntOffset(currentLeft.roundToInt(), currentTop.roundToInt()) }
                .graphicsLayer {
                    scaleX = effectiveScale
                    scaleY = effectiveScale
                }
        )
    }
}
