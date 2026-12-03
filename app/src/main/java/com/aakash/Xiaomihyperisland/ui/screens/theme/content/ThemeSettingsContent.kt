package com.aakash.Xiaomihyperisland.ui.screens.theme.content

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.data.AppPreferences
import com.aakash.Xiaomihyperisland.models.IslandConfig
import com.aakash.Xiaomihyperisland.models.NotificationType
import com.aakash.Xiaomihyperisland.ui.components.IslandSettingsControl
import com.aakash.Xiaomihyperisland.ui.screens.theme.CreatorOptionCard
import com.aakash.Xiaomihyperisland.ui.screens.theme.CreatorRoute
import com.aakash.Xiaomihyperisland.ui.screens.theme.ShapeStyle
import com.aakash.Xiaomihyperisland.ui.screens.theme.getExpressiveShape
import com.aakash.Xiaomihyperisland.ui.theme.HyperIconBadge
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme
import kotlinx.coroutines.launch

@Composable
fun BehaviourMenuContent(
    selectedRoute: CreatorRoute? = null,
    onNavigate: (CreatorRoute) -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        val engineSelected = selectedRoute == CreatorRoute.BEHAVIOR_ENGINE || selectedRoute == CreatorRoute.APP_BEHAVIOR_ENGINE
        CreatorOptionCard(
            title = stringResource(R.string.engine),
            subtitle = stringResource(R.string.engine_desc),
            icon = HyperIcons.Bolt,
            shape = if (engineSelected) RoundedCornerShape(20.dp) else getExpressiveShape(3, 0, ShapeStyle.Large),
            selected = engineSelected,
            onClick = { onNavigate(CreatorRoute.BEHAVIOR_ENGINE) }
        )
        Spacer(Modifier.height(2.dp))
        val islandSelected = selectedRoute == CreatorRoute.BEHAVIOR_ISLAND || selectedRoute == CreatorRoute.APP_BEHAVIOR_ISLAND
        CreatorOptionCard(
            title = stringResource(R.string.island_behavior_title),
            subtitle = stringResource(R.string.island_behavior_desc),
            icon = HyperIcons.Tune,
            shape = if (islandSelected) RoundedCornerShape(20.dp) else getExpressiveShape(3, 1, ShapeStyle.Large),
            selected = islandSelected,
            onClick = { onNavigate(CreatorRoute.BEHAVIOR_ISLAND) }
        )
        Spacer(Modifier.height(2.dp))
        val typesSelected = selectedRoute == CreatorRoute.BEHAVIOR_TYPES || selectedRoute == CreatorRoute.APP_BEHAVIOR_TYPES
        CreatorOptionCard(
            title = stringResource(R.string.active_notifications_title),
            subtitle = stringResource(R.string.select_triggered_events),
            icon = HyperIcons.Notifications,
            shape = if (typesSelected) RoundedCornerShape(20.dp) else getExpressiveShape(3, 2, ShapeStyle.Large),
            selected = typesSelected,
            onClick = { onNavigate(CreatorRoute.BEHAVIOR_TYPES) }
        )
    }
}

@Composable
fun ThemeBehaviourContent() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val preferences = remember { AppPreferences(context) }

    val globalConfig by preferences.globalConfigFlow.collectAsState(initial = IslandConfig(
        isFloat = false,
        isShowShade = false,
        timeout = 10
    ))

    Column(
        modifier = Modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        IslandSettingsControl(
            config = globalConfig,
            onUpdate = { newConfig ->
                scope.launch { preferences.updateGlobalConfig(newConfig) }
            }
        )
    }
}

@Composable
fun NotificationTypesContent() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val preferences = remember { AppPreferences(context) }

    // Read global states, defaulting to everything enabled
    val enabledTypesStr by preferences.globalNotificationTypesFlow.collectAsState(
        initial = NotificationType.configurableEntries.map { it.name }.toSet()
    )
    val enabledCallStages by preferences.globalCallStagesFlow.collectAsState(
        initial = com.aakash.Xiaomihyperisland.models.CallStage.entries.toSet()
    )

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(stringResource(R.string.active_triggers), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.active_triggers_global_desc), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))

        // We map and render each category
        val configurableTypes = NotificationType.configurableEntries
        configurableTypes.forEachIndexed { index, type ->
            val (icon, subtitle) = when (type) {
                NotificationType.STANDARD -> HyperIcons.MessageChat to stringResource(R.string.type_standard_desc)
                NotificationType.PROGRESS -> HyperIcons.Hourglass to stringResource(R.string.type_progress_desc)
                NotificationType.DOWNLOAD -> HyperIcons.CloudDownload to stringResource(R.string.type_download_desc)
                NotificationType.MEDIA -> HyperIcons.MusicNote to stringResource(R.string.type_media_desc)
                NotificationType.NAVIGATION -> HyperIcons.MapGrid to stringResource(R.string.type_nav_desc)
                NotificationType.CALL -> HyperIcons.CallPhone to stringResource(R.string.type_call_desc)
                NotificationType.TIMER -> HyperIcons.TimerWatch to stringResource(R.string.type_timer_desc)
                NotificationType.MESSAGE -> HyperIcons.MessageChat to stringResource(R.string.type_message_desc)
                else -> HyperIcons.Videocam to ""
            }

            // Calculate expressive rounded corners to group them beautifully
            val shape = when {
                configurableTypes.size == 1 -> RoundedCornerShape(24.dp)
                index == 0 -> RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
                index == configurableTypes.size - 1 -> RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 24.dp, bottomEnd = 24.dp)
                else -> RoundedCornerShape(4.dp)
            }

            SettingsToggleCard(
                title = stringResource(type.labelRes),
                subtitle = subtitle,
                icon = icon,
                checked = enabledTypesStr.contains(type.name),
                onCheckedChange = { isChecked ->
                    scope.launch {
                        preferences.updateGlobalNotificationType(type, isChecked)
                    }
                },
                shape = shape
            )

            if (type == NotificationType.CALL && enabledTypesStr.contains(type.name)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, top = 8.dp, bottom = 8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.call_stage_settings),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.call_stage_settings_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    com.aakash.Xiaomihyperisland.models.CallStage.entries.forEach { stage ->
                        val checked = stage in enabledCallStages
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    scope.launch { preferences.updateGlobalCallStage(stage, !checked) }
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(stage.labelRes),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = stringResource(stage.descriptionRes),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Switch(
                                checked = checked,
                                onCheckedChange = { enabled ->
                                    scope.launch { preferences.updateGlobalCallStage(stage, enabled) }
                                }
                            )
                        }
                    }
                }
            }

            // Add a small spacer between cards to make the 4dp corners distinct
            if (index < configurableTypes.size - 1) {
                Spacer(modifier = Modifier.height(2.dp))
            }
        }

        Spacer(Modifier.height(48.dp))
    }
}

// Replaced SettingsSwitchRow with your requested SettingsToggleCard implementation
@Composable
fun SettingsToggleCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    shape: Shape
) {
    val colors = HyperUiTheme.colors
    Card(
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        border = BorderStroke(0.8.dp, colors.divider.copy(alpha = if (colors.isDark) 0.55f else 0.75f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onCheckedChange(!checked) }
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.Top
        ) {
            HyperIconBadge(
                icon = icon,
                tint = MaterialTheme.colorScheme.primary,
                size = 40.dp,
                iconSize = 22.dp
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}