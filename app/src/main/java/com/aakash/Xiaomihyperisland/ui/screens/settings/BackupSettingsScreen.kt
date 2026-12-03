package com.aakash.Xiaomihyperisland.ui.screens.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.data.model.HyperBridgeBackup
import com.aakash.Xiaomihyperisland.ui.components.ExpressiveGroupCard
import com.aakash.Xiaomihyperisland.ui.components.ExpressiveSectionTitle
import com.aakash.Xiaomihyperisland.ui.components.HyperHeaderActionButton
import com.aakash.Xiaomihyperisland.ui.theme.HyperIconBadge
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme
import com.aakash.Xiaomihyperisland.util.BackupManager
import com.aakash.Xiaomihyperisland.util.BackupSelection
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupSettingsScreen(
    onBack: () -> Unit,
    backupManager: BackupManager,
    onBackupFileLoaded: (HyperBridgeBackup) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val hyperColors = HyperUiTheme.colors

    // Export Selection State
    var exportSelection by remember { mutableStateOf(BackupSelection()) }
    var isProcessing by remember { mutableStateOf(false) }

    // --- LAUNCHERS ---
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri != null) {
            isProcessing = true
            scope.launch {
                val result = backupManager.performExport(uri, exportSelection)
                isProcessing = false
                if (result.isSuccess) {
                    snackbarHostState.showSnackbar(context.getString(R.string.export_success))
                } else {
                    snackbarHostState.showSnackbar(context.getString(R.string.export_failed, result.exceptionOrNull()?.message))
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            isProcessing = true
            scope.launch {
                val result = backupManager.readBackupFile(uri)
                isProcessing = false

                result.fold(
                    onSuccess = { backup ->
                        onBackupFileLoaded(backup)
                    },
                    onFailure = { error ->
                        snackbarHostState.showSnackbar(context.getString(R.string.import_failed, error.message))
                    }
                )
            }
        }
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            LargeTopAppBar(
                title = { Text(stringResource(R.string.backup_restore_title), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    Box(modifier = Modifier.padding(start = 8.dp)) {
                        HyperHeaderActionButton(
                            icon = HyperIcons.BackArrow,
                            contentDescription = stringResource(R.string.back),
                            onClick = onBack
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .navigationBarsPadding()
        ) {
            // --- HEADER INFO CARD ---
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(
                    width = 0.8.dp,
                    color = hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.55f else 0.75f)
                ),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HyperIconBadge(
                        icon = HyperIcons.CloudSync,
                        tint = hyperColors.success,
                        size = 48.dp,
                        iconSize = 24.dp,
                        cornerRadius = 15.dp
                    )
                    Spacer(Modifier.width(16.dp))
                    Text(
                        text = stringResource(R.string.backup_options_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // --- OPTIONS SECTION ---
            ExpressiveSectionTitle(stringResource(R.string.backup_section_title), accentColor = hyperColors.blue)

            ExpressiveGroupCard {
                BackupOptionItem(
                    title = stringResource(R.string.option_app_settings),
                    subtitle = stringResource(R.string.option_app_settings_desc),
                    icon = HyperIcons.SettingsGear,
                    tint = hyperColors.blue,
                    checked = exportSelection.includeSettings,
                    onCheckedChange = { exportSelection = exportSelection.copy(includeSettings = it) }
                )

                HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), color = hyperColors.divider.copy(alpha = 0.5f))

                BackupOptionItem(
                    title = stringResource(R.string.option_blocklist),
                    subtitle = stringResource(R.string.option_blocklist_desc),
                    icon = HyperIcons.BlockOff,
                    tint = hyperColors.alert,
                    checked = exportSelection.includeBlocklist,
                    onCheckedChange = { exportSelection = exportSelection.copy(includeBlocklist = it) }
                )

                HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), color = hyperColors.divider.copy(alpha = 0.5f))

                BackupOptionItem(
                    title = stringResource(R.string.option_priorities),
                    subtitle = stringResource(R.string.option_priorities_desc),
                    icon = HyperIcons.LowPriority,
                    tint = hyperColors.purple,
                    checked = exportSelection.includePriorities,
                    onCheckedChange = { exportSelection = exportSelection.copy(includePriorities = it) }
                )

                HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), color = hyperColors.divider.copy(alpha = 0.5f))

                BackupOptionItem(
                    title = stringResource(R.string.option_translators),
                    subtitle = stringResource(R.string.option_translators_desc),
                    icon = HyperIcons.TranslatorRules,
                    tint = hyperColors.teal,
                    checked = exportSelection.includeTranslators,
                    onCheckedChange = { exportSelection = exportSelection.copy(includeTranslators = it) }
                )

                HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), color = hyperColors.divider.copy(alpha = 0.5f))

                BackupOptionItem(
                    title = stringResource(R.string.option_custom_widgets),
                    subtitle = stringResource(R.string.option_custom_widgets_desc),
                    icon = HyperIcons.WidgetBlocks,
                    tint = hyperColors.orange,
                    checked = exportSelection.includeCustomWidgets,
                    onCheckedChange = { exportSelection = exportSelection.copy(includeCustomWidgets = it) }
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // --- LARGE ACTION BUTTONS ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Export Button
                Button(
                    onClick = { exportLauncher.launch(BackupManager.generateFileName()) },
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    enabled = !isProcessing
                ) {
                    if (isProcessing) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = MaterialTheme.colorScheme.onPrimary)
                    } else {
                        Icon(HyperIcons.Upload, null, modifier = Modifier.size(19.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.action_export), fontWeight = FontWeight.SemiBold)
                    }
                }

                // Import Button
                FilledTonalButton(
                    onClick = { importLauncher.launch(arrayOf("*/*")) },
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    enabled = !isProcessing
                ) {
                    if (isProcessing) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp))
                    } else {
                        Icon(HyperIcons.Download, null, modifier = Modifier.size(19.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.action_import), fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun BackupOptionItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HyperIconBadge(
            icon = icon,
            tint = if (checked) tint else HyperUiTheme.colors.secondaryText,
            size = 40.dp,
            iconSize = 20.dp,
            cornerRadius = 13.dp
        )

        Spacer(modifier = Modifier.width(14.dp))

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
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}