package com.aakash.Xiaomihyperisland.ui.components

import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDecay
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme
import com.aakash.Xiaomihyperisland.ui.theme.LocalHyperHaptics
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import kotlin.math.abs
import kotlin.math.roundToInt

val LocalBlurEffectsEnabled = staticCompositionLocalOf { true }

/**
 * Calibrated silky smooth fling physics across scrollable lists and pages.
 * Slightly lower friction keeps momentum natural and fluid while preserving
 * nested scroll / PullToRefresh velocity handoff.
 */
@Composable
fun rememberHyperFlingBehavior(
    frictionMultiplier: Float = 0.84f
): FlingBehavior {
    val decaySpec = remember(frictionMultiplier) {
        exponentialDecay<Float>(frictionMultiplier = frictionMultiplier)
    }
    return remember(decaySpec) {
        object : FlingBehavior {
            override suspend fun ScrollScope.performFling(initialVelocity: Float): Float {
                if (abs(initialVelocity) <= 1f) return initialVelocity
                var velocityLeft = initialVelocity
                var lastValue = 0f
                AnimationState(
                    initialValue = 0f,
                    initialVelocity = initialVelocity
                ).animateDecay(decaySpec) {
                    val delta = value - lastValue
                    val consumed = scrollBy(delta)
                    lastValue = value
                    velocityLeft = this.velocity
                    if (abs(delta - consumed) > 0.5f) {
                        this.cancelAnimation()
                    }
                }
                return velocityLeft
            }
        }
    }
}

/**
 * Glassmorphic Haze blur modifier adapted cleanly for both Light and Dark HyperUI surfaces.
 */
@Composable
fun Modifier.hyperGlassEffect(
    hazeState: HazeState?,
    shape: Shape,
    enabled: Boolean = LocalBlurEffectsEnabled.current,
    blurRadius: Dp = 26.dp,
    tintAlpha: Float? = null,
    accentGlow: Color? = null
): Modifier {
    val colors = HyperUiTheme.colors
    val clipped = this.clip(shape)
    if (!enabled || hazeState == null) return clipped

    val resolvedAlpha = tintAlpha ?: if (colors.isDark) 0.72f else 0.82f
    val baseColor = if (colors.isDark) {
        colors.surface.copy(alpha = resolvedAlpha)
    } else {
        Color(0xFFFFFFFF).copy(alpha = resolvedAlpha)
    }
    val resolvedBlurRadius = if (colors.isDark) blurRadius else maxOf(blurRadius, 30.dp)

    val glassModifier = clipped.hazeEffect(
        state = hazeState,
        style = HazeStyle(
            blurRadius = resolvedBlurRadius,
            backgroundColor = Color.Transparent,
            tint = HazeTint(baseColor),
            noiseFactor = if (colors.isDark) 0.04f else 0f
        )
    )

    return if (accentGlow != null) {
        glassModifier.border(
            BorderStroke(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        accentGlow.copy(alpha = if (colors.isDark) 0.32f else 0.25f),
                        colors.divider.copy(alpha = if (colors.isDark) 0.45f else 0.75f),
                        accentGlow.copy(alpha = if (colors.isDark) 0.18f else 0.14f)
                    )
                )
            ),
            shape = shape
        )
    } else {
        glassModifier
    }
}

/**
 * Adds tactile spring press-scale animation + optional haptic click feedback.
 */
fun Modifier.hyperPressScale(
    pressedScale: Float = 0.965f
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "HyperPressScale"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Clickable modifier with spring press-scale animation and HyperHaptics tap feedback.
 */
fun Modifier.hyperBounceClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.965f,
    onClick: () -> Unit
): Modifier = composed {
    val haptics = LocalHyperHaptics.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "HyperBounceScale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = androidx.compose.material3.ripple(),
            enabled = enabled,
            onClick = {
                haptics.tap()
                onClick()
            }
        )
}

/**
 * Subtle animated iridescent border shimmer for featured hero & brand cards.
 */
@Composable
fun rememberAmbientShimmerBrush(
    primaryColor: Color,
    secondaryColor: Color,
    enabled: Boolean = LocalBlurEffectsEnabled.current
): Brush {
    val colors = HyperUiTheme.colors
    if (!enabled) {
        return Brush.linearGradient(
            colors = listOf(
                primaryColor.copy(alpha = if (colors.isDark) 0.35f else 0.28f),
                secondaryColor.copy(alpha = if (colors.isDark) 0.2f else 0.18f)
            )
        )
    }

    val transition = rememberInfiniteTransition(label = "AmbientShimmer")
    val shift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "AmbientShimmerShift"
    )

    val startX = -150f + shift * 500f
    return Brush.linearGradient(
        colors = listOf(
            primaryColor.copy(alpha = if (colors.isDark) 0.55f else 0.42f),
            secondaryColor.copy(alpha = if (colors.isDark) 0.22f else 0.16f),
            primaryColor.copy(alpha = if (colors.isDark) 0.45f else 0.34f)
        ),
        start = Offset(startX, 0f),
        end = Offset(startX + 420f, 360f)
    )
}

/**
 * Silky-smooth continuous Slider with local drag isolation (never fights async DataStore writes)
 * and crisp tactile tick haptics whenever crossing a step/interval bucket.
 */
@Composable
fun HyperSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    hapticStep: Float = 1f,
    onValueChangeFinished: (() -> Unit)? = null,
    colors: SliderColors = SliderDefaults.colors()
) {
    val haptics = LocalHyperHaptics.current
    var isDragging by remember { mutableStateOf(false) }
    var dragValue by remember { mutableFloatStateOf(value.coerceIn(valueRange.start, valueRange.endInclusive)) }
    var lastHapticBucket by remember {
        mutableIntStateOf(
            if (hapticStep > 0f) (value / hapticStep).roundToInt() else 0
        )
    }

    LaunchedEffect(value) {
        if (!isDragging) {
            val clamped = value.coerceIn(valueRange.start, valueRange.endInclusive)
            dragValue = clamped
            if (hapticStep > 0f) {
                lastHapticBucket = (clamped / hapticStep).roundToInt()
            }
        }
    }

    val animatedSettledValue by animateFloatAsState(
        targetValue = value.coerceIn(valueRange.start, valueRange.endInclusive),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "HyperSliderSettled"
    )

    Slider(
        value = if (isDragging) dragValue else animatedSettledValue,
        onValueChange = { next ->
            isDragging = true
            val clamped = next.coerceIn(valueRange.start, valueRange.endInclusive)
            dragValue = clamped
            if (hapticStep > 0f) {
                val bucket = (clamped / hapticStep).roundToInt()
                if (bucket != lastHapticBucket) {
                    lastHapticBucket = bucket
                    haptics.sliderTick()
                }
            }
            onValueChange(clamped)
        },
        onValueChangeFinished = {
            isDragging = false
            onValueChangeFinished?.invoke()
        },
        valueRange = valueRange,
        enabled = enabled,
        colors = colors,
        modifier = modifier
    )
}

/**
 * Silky-smooth discrete-step Slider: tracks continuous finger position with zero quantization
 * jitter while dragging, triggers crisp tick haptics on each step boundary, and springs smoothly
 * to the exact step detent upon release.
 */
@Composable
fun <T> HyperSteppedSlider(
    values: List<T>,
    selectedValue: T,
    onValueSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    fallbackIndex: Int = 0,
    colors: SliderColors = SliderDefaults.colors()
) {
    if (values.isEmpty()) return
    val haptics = LocalHyperHaptics.current
    val resolvedIndex = values.indexOf(selectedValue).let {
        if (it >= 0) it else fallbackIndex.coerceIn(0, values.lastIndex)
    }
    var isDragging by remember { mutableStateOf(false) }
    var dragIndexFloat by remember { mutableFloatStateOf(resolvedIndex.toFloat()) }
    var lastEmittedIndex by remember { mutableIntStateOf(resolvedIndex) }

    LaunchedEffect(resolvedIndex) {
        if (!isDragging) {
            dragIndexFloat = resolvedIndex.toFloat()
            lastEmittedIndex = resolvedIndex
        }
    }

    val settledIndexFloat by animateFloatAsState(
        targetValue = if (isDragging) dragIndexFloat else resolvedIndex.toFloat(),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "HyperSteppedSliderSettle"
    )

    Slider(
        value = if (isDragging) dragIndexFloat else settledIndexFloat,
        onValueChange = { rawFloat ->
            isDragging = true
            val clamped = rawFloat.coerceIn(0f, values.lastIndex.toFloat())
            dragIndexFloat = clamped
            val nearestIdx = clamped.roundToInt().coerceIn(0, values.lastIndex)
            if (nearestIdx != lastEmittedIndex) {
                lastEmittedIndex = nearestIdx
                haptics.sliderTick()
                onValueSelected(values[nearestIdx])
            }
        },
        onValueChangeFinished = {
            isDragging = false
            val finalIdx = dragIndexFloat.roundToInt().coerceIn(0, values.lastIndex)
            if (finalIdx != lastEmittedIndex) {
                lastEmittedIndex = finalIdx
                haptics.sliderTick()
                onValueSelected(values[finalIdx])
            }
        },
        valueRange = 0f..values.lastIndex.toFloat(),
        enabled = enabled,
        colors = colors,
        modifier = modifier
    )
}

