package com.aakash.Xiaomihyperisland.ui.components

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.IntOffset

object HyperMotion {
    val PageEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

    val BounceSpring = spring<Float>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMediumLow
    )

    val SoftBounceSpring = spring<Float>(
        dampingRatio = 0.62f,
        stiffness = Spring.StiffnessMediumLow
    )

    val SnappyBounceSpring = spring<Float>(
        dampingRatio = 0.56f,
        stiffness = Spring.StiffnessMedium
    )

    fun pageEnter(forward: Boolean = true, durationMillis: Int = 360): EnterTransition {
        return slideInHorizontally(
            initialOffsetX = { fullWidth -> if (forward) (fullWidth * 0.28f).toInt() else -(fullWidth * 0.22f).toInt() },
            animationSpec = tween(durationMillis = durationMillis, easing = PageEasing)
        ) + fadeIn(
            animationSpec = tween(durationMillis = (durationMillis * 0.72f).toInt(), easing = PageEasing)
        ) + scaleIn(
            initialScale = if (forward) 0.96f else 0.98f,
            animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)
        )
    }

    fun pageExit(forward: Boolean = true, durationMillis: Int = 300): ExitTransition {
        return slideOutHorizontally(
            targetOffsetX = { fullWidth -> if (forward) -(fullWidth * 0.18f).toInt() else (fullWidth * 0.28f).toInt() },
            animationSpec = tween(durationMillis = durationMillis, easing = PageEasing)
        ) + fadeOut(
            animationSpec = tween(durationMillis = (durationMillis * 0.6f).toInt(), easing = PageEasing)
        ) + scaleOut(
            targetScale = 0.96f,
            animationSpec = tween(durationMillis = durationMillis, easing = PageEasing)
        )
    }

    fun pageTransition(forward: Boolean = true): ContentTransform {
        return pageEnter(forward) togetherWith pageExit(forward)
    }

    fun tabTransition(forward: Boolean = true): ContentTransform {
        val enter = slideInHorizontally(
            initialOffsetX = { fullWidth -> if (forward) (fullWidth * 0.22f).toInt() else -(fullWidth * 0.22f).toInt() },
            animationSpec = spring<IntOffset>(dampingRatio = 0.84f, stiffness = 340f)
        ) + fadeIn(
            animationSpec = tween(durationMillis = 280, easing = PageEasing)
        ) + scaleIn(
            initialScale = 0.98f,
            animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow)
        )
        val exit = slideOutHorizontally(
            targetOffsetX = { fullWidth -> if (forward) -(fullWidth * 0.16f).toInt() else (fullWidth * 0.16f).toInt() },
            animationSpec = tween(durationMillis = 240, easing = PageEasing)
        ) + fadeOut(
            animationSpec = tween(durationMillis = 190, easing = PageEasing)
        )
        return ContentTransform(
            targetContentEnter = enter,
            initialContentExit = exit,
            sizeTransform = SizeTransform(clip = false)
        )
    }

    fun bouncyDockEnter(): EnterTransition =
        slideInVertically(
            initialOffsetY = { it },
            animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow)
        ) + fadeIn(tween(220)) + scaleIn(
            initialScale = 0.9f,
            animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow)
        )

    fun bouncyDockExit(): ExitTransition =
        slideOutVertically(
            targetOffsetY = { it },
            animationSpec = tween(220, easing = PageEasing)
        ) + fadeOut(tween(180)) + scaleOut(
            targetScale = 0.92f,
            animationSpec = tween(200)
        )

    fun bouncyExpandVertically(): EnterTransition =
        expandVertically(
            animationSpec = spring(dampingRatio = 0.66f, stiffness = Spring.StiffnessMediumLow)
        ) + fadeIn(tween(220))

    fun bouncyShrinkVertically(): ExitTransition =
        shrinkVertically(
            animationSpec = tween(200, easing = PageEasing)
        ) + fadeOut(tween(150))
}

@Composable
fun rememberPressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.95f
): Float {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = HyperMotion.SnappyBounceSpring,
        label = "HyperBouncePress"
    )
    return scale
}

fun Modifier.hyperBouncePress(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.955f
): Modifier = composed {
    val scale = rememberPressScale(
        interactionSource = interactionSource,
        pressedScale = pressedScale
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

fun Modifier.hyperBounceClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.955f,
    role: Role? = null,
    onClick: () -> Unit
): Modifier = composed {
    val haptics = com.aakash.Xiaomihyperisland.ui.theme.LocalHyperHaptics.current
    val interactionSource = remember { MutableInteractionSource() }
    val scale = rememberPressScale(
        interactionSource = interactionSource,
        pressedScale = pressedScale
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            enabled = enabled,
            role = role,
            onClick = {
                haptics.tap()
                onClick()
            }
        )
}
