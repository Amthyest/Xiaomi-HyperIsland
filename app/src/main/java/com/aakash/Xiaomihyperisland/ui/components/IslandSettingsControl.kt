package com.aakash.Xiaomihyperisland.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.models.IslandConfig
import com.aakash.Xiaomihyperisland.ui.theme.HyperBridgeTheme
import com.aakash.Xiaomihyperisland.ui.theme.HyperIconBadge
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme
import com.aakash.Xiaomihyperisland.ui.theme.LocalHyperHaptics

val timeoutSteps = listOf(
    1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 20, 30, 45,
    60, 300, 900, 1800, 3600
)
private val timePopUpSteps = listOf(
    1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 20, 30
)

@Composable
fun IslandSettingsControl(
    config: IslandConfig,
    defaultConfig: IslandConfig? = null,
    onUpdate: (IslandConfig) -> Unit
) {
    val colors = HyperUiTheme.colors
    val haptics = LocalHyperHaptics.current
    val isOverridden = config.isFloat != null
    val displayConfig = if (isOverridden) config else (defaultConfig ?: config)

    val currentTimeout = displayConfig.timeout ?: 10
    val isTimeoutEnabled = currentTimeout > 0

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {

        ExpressiveSectionTitle(
            text = stringResource(R.string.global_behavior),
            accentColor = colors.blue
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = BorderStroke(0.8.dp, colors.divider.copy(alpha = if (colors.isDark) 0.55f else 0.75f)),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HyperIconBadge(
                        icon = HyperIcons.Clock,
                        tint = if (isTimeoutEnabled) colors.blue else colors.secondaryText,
                        size = 40.dp,
                        iconSize = 20.dp
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.auto_hide_island), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = if (isTimeoutEnabled) stringResource(R.string.hides_after_a_set_time) else stringResource(R.string.behavior_hide_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Switch(
                        checked = isTimeoutEnabled,
                        onCheckedChange = { enabled ->
                            haptics.toggle(enabled)
                            val newTimeout = if (enabled) 5 else 0
                            val currentIsFloat = config.isFloat ?: defaultConfig?.isFloat ?: true
                            onUpdate(config.copy(timeout = newTimeout, isFloat = currentIsFloat))
                        }
                    )
                }

                AnimatedVisibility(
                    visible = isTimeoutEnabled,
                    enter = expandVertically(),
                    exit = shrinkVertically()
                ) {
                    Column {
                        Spacer(Modifier.height(14.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colors.blue.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = formatSeconds(currentTimeout),
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.blue,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        HyperSteppedSlider(
                            values = timeoutSteps,
                            selectedValue = currentTimeout,
                            fallbackIndex = 0,
                            onValueSelected = { selectedSeconds ->
                                val currentIsFloat = config.isFloat ?: defaultConfig?.isFloat ?: true
                                onUpdate(config.copy(timeout = selectedSeconds, isFloat = currentIsFloat))
                            }
                        )

                        Text(
                            text = stringResource(R.string.behavior_desc_hide_long),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }

        ExpressiveSectionTitle(
            text = stringResource(R.string.xiaomi_featured_notifications),
            accentColor = colors.xiaomiOrange
        )

        val isFloatEnabled = displayConfig.isFloat ?: true
        val currentFloatTimeout = displayConfig.floatTimeout ?: 10

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = BorderStroke(0.8.dp, colors.divider.copy(alpha = if (colors.isDark) 0.55f else 0.75f)),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 8.dp, bottomEnd = 8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HyperIconBadge(
                        icon = HyperIcons.Eye,
                        tint = if (isFloatEnabled) colors.xiaomiOrange else colors.secondaryText,
                        size = 40.dp,
                        iconSize = 20.dp
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.setting_float), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(stringResource(R.string.setting_float_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.width(12.dp))
                    Switch(
                        checked = isFloatEnabled,
                        onCheckedChange = {
                            haptics.toggle(it)
                            onUpdate(config.copy(isFloat = it))
                        }
                    )
                }

                AnimatedVisibility(
                    visible = isFloatEnabled,
                    enter = expandVertically(),
                    exit = shrinkVertically()
                ) {
                    Column {
                        Spacer(Modifier.height(14.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colors.xiaomiOrange.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = stringResource(R.string.seconds_suffix, currentFloatTimeout),
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.xiaomiOrange,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        HyperSteppedSlider(
                            values = timePopUpSteps,
                            selectedValue = currentFloatTimeout,
                            fallbackIndex = 1,
                            onValueSelected = { selectedSeconds ->
                                onUpdate(config.copy(floatTimeout = selectedSeconds))
                            }
                        )
                        Text(
                            text = stringResource(R.string.setting_float_timeout_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = isFloatEnabled,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            SettingsToggleCard(
                title = stringResource(R.string.setting_no_float_landscape),
                subtitle = stringResource(R.string.setting_no_float_landscape_desc),
                icon = HyperIcons.ScreenRotation,
                checked = displayConfig.noFloatInLandscape ?: false,
                onCheckedChange = {
                    val currentIsFloat = config.isFloat ?: defaultConfig?.isFloat ?: true
                    onUpdate(config.copy(noFloatInLandscape = it, isFloat = currentIsFloat))
                },
                shape = RoundedCornerShape(8.dp)
            )
        }

        SettingsToggleCard(
            title = stringResource(R.string.setting_shade),
            subtitle = stringResource(R.string.setting_shade_desc),
            icon = HyperIcons.Layers,
            checked = displayConfig.isShowShade ?: false,
            onCheckedChange = {
                val currentIsFloat = config.isFloat ?: defaultConfig?.isFloat ?: true
                onUpdate(config.copy(isShowShade = it, isFloat = currentIsFloat))
            },
            shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 24.dp, bottomEnd = 24.dp)
        )

        ExpressiveSectionTitle(
            text = stringResource(R.string.notification_management),
            accentColor = colors.purple
        )

        val removeOriginalOn = displayConfig.removeOriginalNotification == true

        SettingsToggleCard(
            title = stringResource(R.string.remove_original_notification),
            subtitle = stringResource(R.string.remove_original_notification_desc),
            icon = HyperIcons.DeleteSweep,
            checked = removeOriginalOn,
            onCheckedChange = {
                val currentIsFloat = config.isFloat ?: defaultConfig?.isFloat ?: true
                onUpdate(config.copy(removeOriginalNotification = it, isFloat = currentIsFloat))
            },
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 8.dp, bottomEnd = 8.dp)
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            SettingsToggleCard(
                title = stringResource(R.string.dismiss_with_original),
                subtitle = stringResource(R.string.dismiss_with_original_desc),
                icon = HyperIcons.DeleteSweep,
                checked = displayConfig.dismissWithOriginal ?: false,
                enabled = !removeOriginalOn,
                onCheckedChange = {
                    val currentIsFloat = config.isFloat ?: defaultConfig?.isFloat ?: true
                    onUpdate(config.copy(dismissWithOriginal = it, isFloat = currentIsFloat))
                },
                shape = RoundedCornerShape(8.dp)
            )

            SettingsToggleCard(
                title = stringResource(R.string.enable_inline_reply),
                subtitle = stringResource(R.string.enable_inline_reply_desc),
                icon = HyperIcons.ReplyArrow,
                checked = displayConfig.enableInlineReply ?: true,
                enabled = !removeOriginalOn,
                onCheckedChange = {
                    val currentIsFloat = config.isFloat ?: defaultConfig?.isFloat ?: true
                    onUpdate(config.copy(enableInlineReply = it, isFloat = currentIsFloat))
                },
                shape = RoundedCornerShape(
                    topStart = 8.dp,
                    topEnd = 8.dp,
                    bottomStart = if (removeOriginalOn) 8.dp else 24.dp,
                    bottomEnd = if (removeOriginalOn) 8.dp else 24.dp
                )
            )

            AnimatedVisibility(
                visible = removeOriginalOn,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Text(
                    text = stringResource(R.string.remove_original_notification_hidden_warning),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.alert,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 12.dp)
                )
            }
        }
    }
}

fun formatSeconds(seconds: Int): String {
    return when {
        seconds < 60 -> "${seconds}s"
        seconds < 3600 -> "${seconds / 60}m"
        else -> "${seconds / 3600}h"
    }
}

@Composable
fun SettingsToggleCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    enabled: Boolean = true,
    shape: Shape,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = HyperUiTheme.colors
    val haptics = LocalHyperHaptics.current
    val tint = if (checked && enabled) MaterialTheme.colorScheme.primary else colors.secondaryText
    Card(
        onClick = {
            if (enabled) {
                haptics.toggle(!checked)
                onCheckedChange(!checked)
            }
        },
        enabled = enabled,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(0.8.dp, colors.divider.copy(alpha = if (colors.isDark) 0.55f else 0.75f)),
        shape = shape,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HyperIconBadge(
                icon = icon,
                tint = tint,
                size = 40.dp,
                iconSize = 20.dp
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.width(12.dp))
            Switch(
                checked = checked,
                enabled = enabled,
                onCheckedChange = { next ->
                    haptics.toggle(next)
                    onCheckedChange(next)
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun IslandSettingsControlPreview() {
    HyperBridgeTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            IslandSettingsControl(
                config = IslandConfig(
                    isFloat = true,
                    timeout = 5,
                    floatTimeout = 5,
                    isShowShade = true,
                    removeOriginalNotification = false,
                    dismissWithOriginal = false
                ),
                onUpdate = {}
            )
        }
    }
}
