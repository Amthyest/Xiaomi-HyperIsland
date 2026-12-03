package com.aakash.Xiaomihyperisland.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.ui.SystemIntegrationId
import com.aakash.Xiaomihyperisland.ui.SystemIntegrationInfo
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme
import com.aakash.Xiaomihyperisland.ui.theme.LocalHyperHaptics

@Composable
fun SystemIntegrationListItem(
    integration: SystemIntegrationInfo,
    onToggle: (Boolean) -> Unit,
    onSettingsClick: (() -> Unit)?
) {
    val colors = HyperUiTheme.colors
    val haptics = LocalHyperHaptics.current
    val settingsAction = if (integration.id.hasSettings) onSettingsClick else null
    val semanticTint = when (integration.id) {
        SystemIntegrationId.SCREEN_RECORDER -> colors.recording
        SystemIntegrationId.SYSTEM_UPDATER -> colors.blue
        SystemIntegrationId.VPN -> colors.connectivityActive
        SystemIntegrationId.CHARGING -> colors.success
        SystemIntegrationId.DEBUGGING -> colors.smartDevice
        SystemIntegrationId.PRIVACY_INDICATORS -> colors.warmHighlight
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(20.dp))
            .then(
                if (settingsAction != null) {
                    Modifier.clickable {
                        haptics.tap()
                        settingsAction()
                    }
                } else Modifier
            ),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            width = 0.8.dp,
            color = if (integration.enabled) {
                semanticTint.copy(alpha = 0.35f)
            } else {
                colors.divider.copy(alpha = if (colors.isDark) 0.45f else 0.85f)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(46.dp),
                shape = RoundedCornerShape(14.dp),
                color = androidx.compose.ui.graphics.Color.Transparent,
                border = BorderStroke(0.8.dp, semanticTint.copy(alpha = 0.25f))
            ) {
                Box(
                    modifier = Modifier.background(
                        Brush.verticalGradient(
                            listOf(
                                semanticTint.copy(alpha = 0.17f),
                                semanticTint.copy(alpha = 0.06f)
                            )
                        )
                    ),
                    contentAlignment = Alignment.Center
                ) {
                    if (integration.icon != null) {
                        Image(
                            bitmap = integration.icon.asImageBitmap(),
                            contentDescription = null,
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                    } else if (
                        integration.id == SystemIntegrationId.VPN ||
                        integration.id == SystemIntegrationId.CHARGING ||
                        integration.id == SystemIntegrationId.DEBUGGING ||
                        integration.id == SystemIntegrationId.PRIVACY_INDICATORS
                    ) {
                        Icon(
                            painter = painterResource(
                                when (integration.id) {
                                    SystemIntegrationId.VPN -> R.drawable.ic_vpn
                                    SystemIntegrationId.DEBUGGING -> R.drawable.ic_debugging_adb
                                    SystemIntegrationId.PRIVACY_INDICATORS -> R.drawable.ic_privacy_indicator
                                    else -> R.drawable.ic_charging_bolt
                                }
                            ),
                            contentDescription = null,
                            modifier = Modifier.size(22.dp),
                            tint = semanticTint
                        )
                    } else {
                        Icon(
                            imageVector = when (integration.id) {
                                SystemIntegrationId.SCREEN_RECORDER -> HyperIcons.Videocam
                                SystemIntegrationId.SYSTEM_UPDATER -> HyperIcons.SystemUpdate
                                else -> HyperIcons.Videocam
                            },
                            contentDescription = null,
                            modifier = Modifier.size(22.dp),
                            tint = semanticTint
                        )
                    }
                }
            }

            Spacer(Modifier.width(14.dp))

            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(
                            when (integration.id) {
                                SystemIntegrationId.SCREEN_RECORDER -> R.string.screen_recording_title
                                SystemIntegrationId.SYSTEM_UPDATER -> R.string.system_updater_title
                                SystemIntegrationId.VPN -> R.string.vpn_title
                                SystemIntegrationId.CHARGING -> R.string.charging_island_title
                                SystemIntegrationId.DEBUGGING -> R.string.debugging_island_title
                                SystemIntegrationId.PRIVACY_INDICATORS -> R.string.privacy_island_title
                            }
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (integration.enabled && integration.available) {
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(semanticTint)
                        )
                    }
                }
                Text(
                    text = when {
                        !integration.available -> stringResource(R.string.system_integration_unavailable)
                        integration.enabled -> stringResource(R.string.system_integration_enabled)
                        else -> stringResource(R.string.system_integration_disabled)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (integration.enabled) semanticTint else colors.secondaryText
                )
            }

            if (settingsAction != null) {
                Spacer(Modifier.width(8.dp))
                Surface(
                    onClick = {
                        haptics.tap()
                        settingsAction()
                    },
                    modifier = Modifier.size(38.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = HyperIcons.Tune,
                            contentDescription = stringResource(R.string.settings),
                            tint = semanticTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.width(10.dp))

            Switch(
                checked = integration.enabled,
                onCheckedChange = {
                    haptics.toggle(it)
                    onToggle(it)
                },
                enabled = integration.available
            )
        }
    }
}
