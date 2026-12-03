package com.aakash.Xiaomihyperisland.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.data.db.SettingsKeys
import com.aakash.Xiaomihyperisland.data.model.HyperBridgeBackup
import com.aakash.Xiaomihyperisland.ui.components.ExpressiveGroupCard
import com.aakash.Xiaomihyperisland.ui.components.ExpressiveSectionTitle
import com.aakash.Xiaomihyperisland.ui.components.HyperHeaderActionButton
import com.aakash.Xiaomihyperisland.ui.theme.HyperColors
import com.aakash.Xiaomihyperisland.ui.theme.HyperIconBadge
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme
import com.aakash.Xiaomihyperisland.util.BackupSelection
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportPreviewScreen(
    backupData: HyperBridgeBackup,
    onBack: () -> Unit,
    onConfirmRestore: (BackupSelection) -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val hyperColors = HyperUiTheme.colors
    val dividerColor = hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.55f else 0.75f)

    // Analyze content
    val settingsList = backupData.settings

    val hasBlocklist = settingsList.any { it.key == SettingsKeys.GLOBAL_BLOCKED_TERMS || it.key.endsWith("_blocked") }
    val hasPriorities = settingsList.any { it.key == SettingsKeys.PRIORITY_ORDER }
    val hasSettings = settingsList.any {
        it.key != SettingsKeys.GLOBAL_BLOCKED_TERMS &&
                !it.key.endsWith("_blocked") &&
                it.key != SettingsKeys.PRIORITY_ORDER
    }
    val hasTranslators = !backupData.translators.isNullOrEmpty()
    val hasCustomWidgets = !backupData.widgets.isNullOrEmpty()

    val formattedDate = remember {
        SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date(backupData.metadata.timestamp))
    }

    var selection by remember {
        mutableStateOf(
            BackupSelection(
                includeSettings = hasSettings,
                includeBlocklist = hasBlocklist,
                includePriorities = hasPriorities,
                includeTranslators = hasTranslators,
                includeCustomWidgets = hasCustomWidgets
            )
        )
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = hyperColors.background,
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.backup_restore_title),
                        fontWeight = FontWeight.Bold,
                        color = hyperColors.primaryText
                    )
                },
                navigationIcon = {
                    HyperHeaderActionButton(
                        icon = HyperIcons.BackArrow,
                        contentDescription = stringResource(R.string.back),
                        onClick = onBack,
                        modifier = Modifier.padding(start = 8.dp),
                        tint = hyperColors.primaryText,
                        containerColor = hyperColors.surface
                    )
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = hyperColors.background,
                    scrolledContainerColor = hyperColors.background
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            // METADATA CARD
            Card(
                colors = CardDefaults.cardColors(containerColor = hyperColors.surface),
                border = BorderStroke(0.8.dp, hyperColors.blue.copy(alpha = 0.35f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            ) {
                Column(Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HyperIconBadge(
                            icon = HyperIcons.Backup,
                            tint = hyperColors.blue,
                            size = 40.dp,
                            iconSize = 20.dp,
                            cornerRadius = 13.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.backup_info_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = hyperColors.primaryText
                        )
                    }
                    Spacer(Modifier.height(14.dp))

                    MetadataRow(stringResource(R.string.backup_meta_date), formattedDate)
                    MetadataRow(stringResource(R.string.backup_meta_device), backupData.metadata.deviceModel)
                    MetadataRow(stringResource(R.string.backup_meta_version), "${backupData.metadata.versionName} (${backupData.metadata.versionCode})")
                    MetadataRow(stringResource(R.string.backup_meta_keys), "${settingsList.size}")
                }
            }

            ExpressiveSectionTitle(
                text = stringResource(R.string.backup_options_subtitle),
                accentColor = hyperColors.blue
            )

            // SELECTION LIST
            ExpressiveGroupCard {
                // Settings
                if (hasSettings) {
                    PreviewCheckboxItem(
                        title = stringResource(R.string.option_app_settings),
                        subtitle = stringResource(R.string.option_app_settings_desc),
                        icon = HyperIcons.SettingsGear,
                        iconTint = hyperColors.blue,
                        checked = selection.includeSettings,
                        onCheckedChange = { selection = selection.copy(includeSettings = it) }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), color = dividerColor)
                }

                // Blocklist
                if (hasBlocklist) {
                    PreviewCheckboxItem(
                        title = stringResource(R.string.option_blocklist),
                        subtitle = stringResource(R.string.option_blocklist_desc),
                        icon = HyperIcons.BlockOff,
                        iconTint = hyperColors.alert,
                        checked = selection.includeBlocklist,
                        onCheckedChange = { selection = selection.copy(includeBlocklist = it) }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), color = dividerColor)
                } else {
                    DisabledPreviewItem(stringResource(R.string.option_blocklist) + stringResource(R.string.backup_empty_suffix))
                }

                // Priorities
                if (hasPriorities) {
                    PreviewCheckboxItem(
                        title = stringResource(R.string.option_priorities),
                        subtitle = stringResource(R.string.option_priorities_desc),
                        icon = HyperIcons.LowPriority,
                        iconTint = hyperColors.teal,
                        checked = selection.includePriorities,
                        onCheckedChange = { selection = selection.copy(includePriorities = it) }
                    )
                } else {
                    DisabledPreviewItem(stringResource(R.string.option_priorities) + stringResource(R.string.backup_empty_suffix))
                }

                HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), color = dividerColor)

                // Translators
                if (hasTranslators) {
                    val count = backupData.translators.size
                    PreviewCheckboxItem(
                        title = stringResource(R.string.option_translators),
                        subtitle = "$count ${stringResource(R.string.option_translators_count_suffix)}",
                        icon = HyperIcons.CodeBraces,
                        iconTint = hyperColors.purple,
                        checked = selection.includeTranslators,
                        onCheckedChange = { selection = selection.copy(includeTranslators = it) }
                    )
                } else {
                    DisabledPreviewItem(stringResource(R.string.option_translators) + stringResource(R.string.backup_empty_suffix))
                }

                HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), color = dividerColor)

                // Custom Widgets & Designs
                if (hasCustomWidgets) {
                    val count = backupData.widgets.size
                    PreviewCheckboxItem(
                        title = stringResource(R.string.option_custom_widgets),
                        subtitle = "$count ${stringResource(R.string.option_custom_widgets_count_suffix)}",
                        icon = HyperIcons.WidgetBlocks,
                        iconTint = hyperColors.orange,
                        checked = selection.includeCustomWidgets,
                        onCheckedChange = { selection = selection.copy(includeCustomWidgets = it) }
                    )
                } else {
                    DisabledPreviewItem(stringResource(R.string.option_custom_widgets) + stringResource(R.string.backup_empty_suffix))
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // RESTORE BUTTON
            Button(
                onClick = { onConfirmRestore(selection) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = hyperColors.brand,
                    contentColor = HyperColors.HyperWhite
                ),
                enabled = selection.includeSettings || selection.includeBlocklist || selection.includePriorities || selection.includeTranslators || selection.includeCustomWidgets
            ) {
                Icon(HyperIcons.Refresh, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.action_restore_selected))
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun MetadataRow(label: String, value: String) {
    val hyperColors = HyperUiTheme.colors
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = hyperColors.secondaryText,
            modifier = Modifier.width(104.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = hyperColors.primaryText
        )
    }
}

@Composable
fun PreviewCheckboxItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    iconTint: Color = HyperUiTheme.colors.blue
) {
    val hyperColors = HyperUiTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HyperIconBadge(
            icon = icon,
            tint = iconTint,
            size = 40.dp,
            iconSize = 20.dp,
            cornerRadius = 13.dp
        )

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = hyperColors.primaryText
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = hyperColors.secondaryText
            )
        }
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun DisabledPreviewItem(title: String) {
    val hyperColors = HyperUiTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HyperIconBadge(
            icon = HyperIcons.Check,
            tint = hyperColors.secondaryText,
            size = 40.dp,
            iconSize = 18.dp,
            cornerRadius = 13.dp
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = hyperColors.secondaryText.copy(alpha = 0.6f),
            modifier = Modifier.weight(1f)
        )
    }
}