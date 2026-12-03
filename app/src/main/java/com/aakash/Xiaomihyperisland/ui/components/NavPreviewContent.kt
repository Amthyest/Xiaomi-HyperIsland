package com.aakash.Xiaomihyperisland.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.models.NavContent
import com.aakash.Xiaomihyperisland.ui.theme.HyperColors
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme

@Composable
fun NavPreview(left: NavContent, right: NavContent) {
    val colors = HyperUiTheme.colors
    val leftLabel = stringResource(getNavContentLabelRes(left))
    val rightLabel = stringResource(getNavContentLabelRes(right))
    val cd = stringResource(R.string.cd_nav_preview, leftLabel, rightLabel)

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        border = BorderStroke(0.8.dp, colors.divider.copy(alpha = if (colors.isDark) 0.55f else 0.75f)),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { contentDescription = cd }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 36.dp, horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(HyperColors.IslandSurface)
                    .animateContentSize(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                SymmetricalNavIslandLayout(left = left, right = right)
            }
        }
    }
}

@Composable
private fun SymmetricalNavIslandLayout(
    left: NavContent,
    right: NavContent,
    modifier: Modifier = Modifier
) {
    val horizontalPaddingPx = with(LocalDensity.current) { 16.dp.roundToPx() }
    val cameraGapPx = with(LocalDensity.current) { 10.dp.roundToPx() }
    val minSideWidthPx = with(LocalDensity.current) { 16.dp.roundToPx() }
    val pillHeightPx = with(LocalDensity.current) { 44.dp.roundToPx() }

    Layout(
        modifier = modifier,
        content = {
            Box(contentAlignment = Alignment.CenterStart) {
                if (left != NavContent.NONE) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Icon(
                            imageVector = HyperIcons.TurnRight,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = HyperColors.IslandPrimaryContent
                        )
                        Spacer(Modifier.width(6.dp))
                        NavContentRenderer(left, Alignment.Start)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(HyperColors.IslandCard),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(HyperColors.IslandSurface)
                )
            }

            Box(contentAlignment = Alignment.CenterEnd) {
                NavContentRenderer(right, Alignment.End)
            }
        }
    ) { measurables, constraints ->
        val unconstrained = constraints.copy(minWidth = 0, minHeight = 0)
        val leftPlaceable = measurables[0].measure(unconstrained)
        val cameraPlaceable = measurables[1].measure(unconstrained)
        val rightPlaceable = measurables[2].measure(unconstrained)

        val sideWidth = maxOf(leftPlaceable.width, rightPlaceable.width, minSideWidthPx)
        val totalWidth = (horizontalPaddingPx * 2) + (sideWidth * 2) + cameraPlaceable.width + (cameraGapPx * 2)
        val totalHeight = pillHeightPx

        layout(totalWidth, totalHeight) {
            leftPlaceable.placeRelative(
                x = horizontalPaddingPx,
                y = (totalHeight - leftPlaceable.height) / 2
            )
            val cameraX = horizontalPaddingPx + sideWidth + cameraGapPx
            cameraPlaceable.placeRelative(
                x = cameraX,
                y = (totalHeight - cameraPlaceable.height) / 2
            )
            val rightX = totalWidth - horizontalPaddingPx - rightPlaceable.width
            rightPlaceable.placeRelative(
                x = rightX,
                y = (totalHeight - rightPlaceable.height) / 2
            )
        }
    }
}

@Composable
fun NavContentRenderer(type: NavContent, align: Alignment.Horizontal) {
    val fadeBrush = if (type == NavContent.INSTRUCTION) {
        if (align == Alignment.Start) {
            Brush.horizontalGradient(0.85f to HyperColors.IslandPrimaryContent, 1.0f to Color.Transparent)
        } else {
            Brush.horizontalGradient(0.0f to Color.Transparent, 0.15f to HyperColors.IslandPrimaryContent)
        }
    } else null

    val textStyle = if (fadeBrush != null) {
        TextStyle(brush = fadeBrush, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    } else {
        TextStyle(color = HyperColors.IslandPrimaryContent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }

    val timeStyle = TextStyle(color = HyperColors.IslandPrimaryContent, fontWeight = FontWeight.Normal, fontSize = 14.sp)

    when (type) {
        NavContent.INSTRUCTION -> {
            Text(
                text = stringResource(R.string.nav_preview_instruction),
                style = textStyle,
                maxLines = 1,
                overflow = TextOverflow.Clip
            )
        }
        NavContent.DISTANCE -> {
            Text(text = stringResource(R.string.nav_preview_distance), style = textStyle)
        }
        NavContent.ETA -> {
            Text(text = stringResource(R.string.nav_preview_time), style = timeStyle)
        }
        NavContent.DISTANCE_ETA -> {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.nav_preview_distance), style = textStyle.copy(fontSize = 13.sp))
                Spacer(Modifier.width(4.dp))
                Text("•", color = HyperColors.IslandSecondaryContent, fontSize = 12.sp)
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.nav_preview_time), style = timeStyle.copy(fontSize = 13.sp))
            }
        }
        NavContent.NONE -> {}
    }
}

fun getNavContentLabelRes(content: NavContent): Int {
    return when (content) {
        NavContent.INSTRUCTION -> R.string.nav_content_instruction
        NavContent.DISTANCE -> R.string.nav_content_distance
        NavContent.ETA -> R.string.nav_content_eta
        NavContent.DISTANCE_ETA -> R.string.nav_content_distance_eta
        NavContent.NONE -> R.string.nav_content_none
    }
}