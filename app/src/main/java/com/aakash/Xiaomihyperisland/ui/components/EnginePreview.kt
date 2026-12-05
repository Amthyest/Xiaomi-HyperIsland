package com.aakash.Xiaomihyperisland.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseInOutQuart
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aakash.Xiaomihyperisland.ui.theme.HyperColors
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme
import kotlinx.coroutines.delay

@Composable
fun EnginePreview(isNative: Boolean) {
    var isExpanded by remember { mutableStateOf(false) }
    val colors = HyperUiTheme.colors

    LaunchedEffect(isNative) {
        while (true) {
            isExpanded = false
            delay(2500)
            isExpanded = true
            delay(4500)
        }
    }

    val topPadding by animateDpAsState(
        targetValue = if (isExpanded) 42.dp else 10.dp,
        animationSpec = tween(500, easing = EaseInOutQuart),
        label = "yOffset"
    )

    val height by animateDpAsState(
        targetValue = if (isExpanded && isNative) 130.dp else if (isExpanded && !isNative) 80.dp else 26.dp,
        animationSpec = spring(0.8f, Spring.StiffnessLow),
        label = "height"
    )

    val width by animateDpAsState(
        targetValue = if (isExpanded) 340.dp else if (isNative) 120.dp else 200.dp,
        animationSpec = spring(0.8f, Spring.StiffnessLow),
        label = "width"
    )

    val containerColor by animateColorAsState(
        if (isNative && isExpanded) HyperColors.IslandCard else HyperColors.IslandSurface,
        label = "color"
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        border = BorderStroke(0.8.dp, colors.divider.copy(alpha = if (colors.isDark) 0.55f else 0.75f)),
        shape = RoundedCornerShape(28.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("12:00", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(HyperIcons.Signal, null, modifier = Modifier.size(14.dp))
                    Icon(HyperIcons.Battery, null, modifier = Modifier.size(14.dp))
                }
            }

            Box(
                modifier = Modifier
                    .padding(top = topPadding)
                    .width(width)
                    .height(height)
                    .clip(RoundedCornerShape(if (isExpanded) 24.dp else 50.dp))
                    .background(containerColor),
                contentAlignment = Alignment.Center
            ) {
                if (!isExpanded) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(HyperIcons.GroupUsers, null, tint = HyperColors.IslandPrimaryContent, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isNative) "" else "Alice",
                            color = HyperColors.IslandPrimaryContent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.weight(1f))
                        Box(
                            Modifier
                                .size(14.dp)
                                .background(HyperColors.IslandElevatedCard, CircleShape)
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = if (isNative) "Alice" else "Incoming",
                            color = HyperColors.IslandPrimaryContent,
                            fontSize = 10.sp
                        )
                    }
                } else {
                    if (isNative) {
                        Column(
                            Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier
                                        .size(16.dp)
                                        .background(HyperColors.HyperGreen, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(HyperIcons.CallPhone, null, tint = HyperColors.IslandSurface, modifier = Modifier.size(11.dp))
                                }
                                Spacer(Modifier.width(8.dp))
                                Text("Hyper Bridge • now", color = HyperColors.IslandPrimaryContent.copy(0.6f), fontSize = 10.sp)
                            }
                            Spacer(Modifier.height(4.dp))
                            Column(Modifier.padding(start = 24.dp)) {
                                Text("Alice", color = HyperColors.IslandPrimaryContent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("Incoming Call", color = HyperColors.IslandPrimaryContent.copy(0.7f), fontSize = 12.sp)
                                Spacer(Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                    Text("Reject", color = HyperColors.HyperGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text("Answer", color = HyperColors.HyperGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        Row(
                            Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(HyperIcons.GroupUsers, null, tint = HyperColors.IslandPrimaryContent, modifier = Modifier.size(30.dp))
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Alice", color = HyperColors.IslandPrimaryContent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Text("Incoming Call", color = HyperColors.IslandPrimaryContent.copy(0.7f), fontSize = 12.sp)
                            }
                            Box(
                                Modifier
                                    .size(44.dp)
                                    .background(HyperColors.HyperRed, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(HyperIcons.CallEnd, null, tint = HyperColors.IslandPrimaryContent, modifier = Modifier.size(24.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Box(
                                Modifier
                                    .size(44.dp)
                                    .background(HyperColors.HyperGreen, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(HyperIcons.CallPhone, null, tint = HyperColors.IslandPrimaryContent, modifier = Modifier.size(24.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EngineOptionCard(title: String, description: String, isSelected: Boolean, onClick: () -> Unit) {
    val colors = HyperUiTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    Card(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(0.4f) else MaterialTheme.colorScheme.surfaceContainer
        ),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 0.8.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else colors.divider.copy(alpha = if (colors.isDark) 0.55f else 0.75f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .hyperBouncePress(interactionSource, pressedScale = 0.965f)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = isSelected, onClick = null)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold)
                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}