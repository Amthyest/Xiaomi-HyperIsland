package com.aakash.Xiaomihyperisland.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.models.IslandConfig
import com.aakash.Xiaomihyperisland.models.NotificationType
import com.aakash.Xiaomihyperisland.ui.AppInfo
import com.aakash.Xiaomihyperisland.ui.AppListViewModel
import com.aakash.Xiaomihyperisland.ui.theme.HyperIconBadge
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperMonoTextStyle
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppConfigBottomSheet(
    app: AppInfo,
    viewModel: AppListViewModel,
    onDismiss: () -> Unit,
    onNavConfigClick: () -> Unit
) {
    val colors = HyperUiTheme.colors
    val effectiveConfig by viewModel.getEffectiveAppConfigFlow(app.packageName).collectAsState(initial = null)
    val activeTypes = effectiveConfig?.activeTypes ?: emptySet()
    val activeCallStages = effectiveConfig?.activeCallStages ?: com.aakash.Xiaomihyperisland.models.CallStage.entries.toSet()
    val isManagedByTheme = effectiveConfig?.isManagedByTheme == true

    val appIslandConfig by viewModel.getAppIslandConfig(app.packageName).collectAsState(initial = IslandConfig())
    val globalConfig by viewModel.globalConfigFlow.collectAsState(
        initial = IslandConfig(isFloat = true, isShowShade = true, timeout = 5)
    )
    val blockedTerms by viewModel.getAppBlockedTerms(app.packageName).collectAsState(initial = emptySet())

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val navEditDesc = stringResource(R.string.cd_nav_edit)
    val activeDesc = stringResource(R.string.status_active)
    val inactiveDesc = stringResource(R.string.cd_app_state_inactive)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 20.dp)
                ) {
                    if (app.icon != null) {
                        Image(
                            bitmap = app.icon.asImageBitmap(),
                            contentDescription = null,
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                    } else {
                        HyperIconBadge(
                            icon = HyperIcons.AndroidBot,
                            tint = colors.blue,
                            size = 58.dp,
                            iconSize = 28.dp,
                            cornerRadius = 16.dp
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(app.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text(app.packageName, style = HyperMonoTextStyle, color = colors.secondaryText)
                    }
                }

                HorizontalDivider(color = colors.divider.copy(alpha = 0.35f))
                Spacer(modifier = Modifier.height(18.dp))

                if (isManagedByTheme) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .padding(bottom = 14.dp)
                            .fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                HyperIcons.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = "Behaviors are currently managed by your active Theme.",
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                val activeCount = NotificationType.configurableEntries.count { activeTypes.contains(it.name) }
                val activeSubtitle = stringResource(R.string.active_notifications_subtitle, activeCount)

                ExpandableSettingCard(
                    title = stringResource(R.string.active_notifications_title),
                    icon = HyperIcons.Notifications,
                    iconTint = colors.blue,
                    subtitle = activeSubtitle
                ) {
                    NotificationTypesContent(
                        app = app,
                        activeTypes = activeTypes,
                        activeCallStages = activeCallStages,
                        viewModel = viewModel,
                        onNavConfigClick = { onDismiss(); onNavConfigClick() },
                        navEditDesc = navEditDesc
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                ExpandableSettingCard(
                    title = stringResource(R.string.island_appearance),
                    icon = HyperIcons.ThemePalette,
                    iconTint = colors.purple
                ) {
                    AppearanceSettingsContent(
                        appConfig = appIslandConfig,
                        globalConfig = globalConfig,
                        onUpdate = { viewModel.updateAppIslandConfig(app.packageName, it) },
                        activeDesc = activeDesc,
                        inactiveDesc = inactiveDesc
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                val blockedCount = blockedTerms.size
                val blockedBadge = if (blockedCount > 0) stringResource(R.string.blocked_terms_active_count, blockedCount) else null

                ExpandableSettingCard(
                    title = stringResource(R.string.blocked_terms),
                    icon = HyperIcons.BlockOff,
                    iconTint = colors.alert,
                    subtitle = blockedBadge
                ) {
                    BlocklistEditor(
                        terms = blockedTerms,
                        onUpdate = { newSet -> viewModel.updateAppBlockedTerms(app.packageName, newSet) }
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                val doneInteraction = remember { MutableInteractionSource() }
                Button(
                    onClick = onDismiss,
                    interactionSource = doneInteraction,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                        .height(50.dp)
                        .hyperBouncePress(doneInteraction, pressedScale = 0.96f)
                ) {
                    Text(stringResource(R.string.done), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun NotificationTypesContent(
    app: AppInfo,
    activeTypes: Set<String>,
    activeCallStages: Set<com.aakash.Xiaomihyperisland.models.CallStage>,
    viewModel: AppListViewModel,
    onNavConfigClick: () -> Unit,
    navEditDesc: String
) {
    Column {
        NotificationType.configurableEntries.forEach { type ->
            val isChecked = activeTypes.contains(type.name)
            val typeLabel = stringResource(type.labelRes)
            val switchDesc = if (isChecked) stringResource(R.string.cd_disable_type, typeLabel)
            else stringResource(R.string.cd_enable_type, typeLabel)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.updateAppConfig(app.packageName, type, !isChecked) }
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(typeLabel, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                }

                if (type == NotificationType.NAVIGATION) {
                    IconButton(
                        onClick = onNavConfigClick,
                        modifier = Modifier.semantics { contentDescription = navEditDesc }
                    ) {
                        Icon(HyperIcons.Edit, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    }
                }

                Switch(
                    checked = isChecked,
                    onCheckedChange = { viewModel.updateAppConfig(app.packageName, type, it) },
                    modifier = Modifier.semantics { contentDescription = switchDesc }
                )
            }

            if (type == NotificationType.CALL && isChecked) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, bottom = 8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.call_stage_settings),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.call_stage_settings_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    com.aakash.Xiaomihyperisland.models.CallStage.entries.forEach { stage ->
                        val stageEnabled = stage in activeCallStages
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.updateAppCallStage(app.packageName, stage, !stageEnabled)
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
                                checked = stageEnabled,
                                onCheckedChange = {
                                    viewModel.updateAppCallStage(app.packageName, stage, it)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExpandableSettingCard(
    title: String,
    icon: ImageVector,
    subtitle: String? = null,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    content: @Composable () -> Unit
) {
    val colors = HyperUiTheme.colors
    var expanded by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(if (expanded) 180f else 0f, label = "rotation")
    val actionDesc = if (expanded) "Collapse $title" else "Expand $title"

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(0.8.dp, colors.divider.copy(alpha = if (colors.isDark) 0.55f else 0.75f)),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .hyperBounceClickable(pressedScale = 0.97f) { expanded = !expanded }
            .semantics { contentDescription = actionDesc }
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                HyperIconBadge(
                    icon = icon,
                    tint = iconTint,
                    size = 40.dp,
                    iconSize = 20.dp
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (subtitle.contains("active", true)) iconTint else colors.alert
                        )
                    }
                }
                Surface(
                    modifier = Modifier.size(30.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            HyperIcons.ExpandMore,
                            null,
                            modifier = Modifier
                                .size(18.dp)
                                .rotate(rotation)
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = HyperMotion.bouncyExpandVertically(),
                exit = HyperMotion.bouncyShrinkVertically()
            ) {
                Column(modifier = Modifier.padding(top = 14.dp)) {
                    HorizontalDivider(
                        modifier = Modifier.padding(bottom = 14.dp),
                        color = colors.divider.copy(alpha = 0.4f)
                    )
                    content()
                }
            }
        }
    }
}

@Composable
fun AppearanceSettingsContent(
    appConfig: IslandConfig,
    globalConfig: IslandConfig,
    onUpdate: (IslandConfig) -> Unit,
    activeDesc: String,
    inactiveDesc: String
) {
    val isUsingGlobal = appConfig.isFloat == null

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    if (isUsingGlobal) onUpdate(globalConfig)
                    else onUpdate(IslandConfig(null, null, null))
                }
                .padding(vertical = 8.dp)
                .semantics { stateDescription = if (isUsingGlobal) activeDesc else inactiveDesc },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = isUsingGlobal, onCheckedChange = null)
            Spacer(Modifier.width(12.dp))
            Text(stringResource(R.string.use_global_default), style = MaterialTheme.typography.bodyLarge)
        }

        if (!isUsingGlobal) {
            Spacer(Modifier.height(8.dp))
            IslandSettingsControl(
                config = appConfig,
                onUpdate = onUpdate
            )
        } else {
            Text(
                text = stringResource(R.string.appearance_use_defaults_desc),
                color = HyperUiTheme.colors.secondaryText,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp, start = 8.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllAppsConfigBottomSheet(
    viewModel: AppListViewModel,
    onDismiss: () -> Unit
) {
    val autoAddNewApps by viewModel.autoAddNewApps.collectAsState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colors = HyperUiTheme.colors

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 24.dp)
                .padding(horizontal = 16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                HyperIconBadge(
                    icon = HyperIcons.AppLibraryFilled,
                    tint = colors.blue,
                    size = 46.dp,
                    iconSize = 22.dp,
                    cornerRadius = 14.dp
                )
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    stringResource(R.string.bridge_all_apps),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            HorizontalDivider(color = colors.divider.copy(alpha = 0.35f))

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.setAutoAddNewApps(!autoAddNewApps) }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.auto_add_new_apps_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = stringResource(R.string.auto_add_new_apps_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Switch(
                    checked = autoAddNewApps,
                    onCheckedChange = { viewModel.setAutoAddNewApps(it) }
                )
            }
        }
    }
}