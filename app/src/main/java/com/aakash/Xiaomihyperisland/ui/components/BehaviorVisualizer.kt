package com.aakash.Xiaomihyperisland.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.aakash.Xiaomihyperisland.models.IslandLimitMode
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme

@Composable
fun BehaviorVisualizer(mode: IslandLimitMode) {
    val color = MaterialTheme.colorScheme.primary
    val colors = HyperUiTheme.colors

    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        when (mode) {
            IslandLimitMode.FIRST_COME -> {
                PillNode(color); Spacer(Modifier.width(4.dp))
                PillNode(color); Spacer(Modifier.width(4.dp))
                Icon(HyperIcons.BlockOff, null, tint = colors.alert, modifier = Modifier.size(18.dp))
            }
            IslandLimitMode.MOST_RECENT -> {
                PillNode(color.copy(0.35f)); Spacer(Modifier.width(4.dp))
                PillNode(color.copy(0.65f)); Spacer(Modifier.width(4.dp))
                Icon(HyperIcons.History, null, tint = color, modifier = Modifier.size(18.dp))
            }
            IslandLimitMode.PRIORITY -> {
                Icon(HyperIcons.LowPriority, null, tint = color, modifier = Modifier.size(26.dp))
            }
        }
    }
}

@Composable
private fun PillNode(color: Color) {
    Box(
        modifier = Modifier
            .size(width = 16.dp, height = 10.dp)
            .background(color, RoundedCornerShape(5.dp))
    )
}