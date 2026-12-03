package com.aakash.Xiaomihyperisland.ui.screens.settings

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.data.AppPreferences
import com.aakash.Xiaomihyperisland.service.vpn.VpnDetectionMode
import com.aakash.Xiaomihyperisland.service.vpn.VpnProviderRegistry
import com.aakash.Xiaomihyperisland.ui.components.ExpressiveSectionTitle
import com.aakash.Xiaomihyperisland.ui.components.HyperHeaderActionButton
import com.aakash.Xiaomihyperisland.ui.theme.HyperIconBadge
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class VpnProviderItemInfo(
    val name: String,
    val packageName: String,
    val enabled: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VpnSettingsScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val preferences = remember { AppPreferences(context) }
    val registry = remember { VpnProviderRegistry(context) }
    val hyperColors = HyperUiTheme.colors
    val dividerColor = hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.55f else 0.75f)

    val detectionMode by preferences.vpnDetectionModeFlow.collectAsState(
        initial = VpnDetectionMode.AUTO
    )
    val disabledProviders by preferences.vpnDisabledProvidersFlow.collectAsState(
        initial = emptySet()
    )
    val priorityOrder by preferences.vpnProviderPriorityFlow.collectAsState(
        initial = emptyList()
    )

    val providerItems = remember { mutableStateListOf<VpnProviderItemInfo>() }
    var isLoaded by remember { mutableStateOf(false) }
    var showModeSheet by remember { mutableStateOf(false) }

    LaunchedEffect(disabledProviders, priorityOrder) {
        withContext(Dispatchers.IO) {
            val installedPackages = registry.providerPackages(refresh = true)
            val ordered = priorityOrder.filter { it in installedPackages }
            val remaining = installedPackages
                .filter { it !in ordered }
                .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { registry.appLabel(it) })
            val finalOrder = ordered + remaining

            val list = finalOrder.map { pkg ->
                VpnProviderItemInfo(
                    name = registry.appLabel(pkg),
                    packageName = pkg,
                    enabled = pkg !in disabledProviders
                )
            }

            withContext(Dispatchers.Main) {
                providerItems.clear()
                providerItems.addAll(list)
                isLoaded = true
            }
        }
    }

    Scaffold(
        containerColor = hyperColors.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.vpn_customization_title),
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
            ExpressiveSectionTitle(
                text = stringResource(R.string.group_configuration),
                accentColor = hyperColors.green
            )

            // Detection Mode Card
            Card(
                colors = CardDefaults.cardColors(containerColor = hyperColors.surface),
                border = BorderStroke(0.8.dp, dividerColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showModeSheet = true }
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HyperIconBadge(
                        icon = HyperIcons.VpnKey,
                        tint = hyperColors.green,
                        size = 42.dp,
                        iconSize = 20.dp,
                        cornerRadius = 13.dp
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.vpn_detection_mode_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = hyperColors.primaryText
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = when (detectionMode) {
                                VpnDetectionMode.AUTO -> stringResource(R.string.vpn_detection_mode_auto)
                                VpnDetectionMode.SYSTEM_ONLY -> stringResource(R.string.vpn_detection_mode_system_only)
                                VpnDetectionMode.NOTIFICATIONS_ONLY -> stringResource(R.string.vpn_detection_mode_notifications_only)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = hyperColors.green
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = when (detectionMode) {
                                VpnDetectionMode.AUTO -> stringResource(R.string.vpn_detection_mode_auto_desc)
                                VpnDetectionMode.SYSTEM_ONLY -> stringResource(R.string.vpn_detection_mode_system_only_desc)
                                VpnDetectionMode.NOTIFICATIONS_ONLY -> stringResource(R.string.vpn_detection_mode_notifications_only_desc)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = hyperColors.secondaryText
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Surface(
                        modifier = Modifier.size(28.dp),
                        shape = RoundedCornerShape(9.dp),
                        color = hyperColors.background
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = HyperIcons.ChevronRight,
                                contentDescription = null,
                                tint = hyperColors.secondaryText,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            ExpressiveSectionTitle(
                text = stringResource(R.string.vpn_providers_section_title),
                accentColor = hyperColors.blue
            )
            Text(
                stringResource(R.string.vpn_providers_section_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = hyperColors.secondaryText
            )
            Spacer(modifier = Modifier.height(14.dp))

            if (!isLoaded) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = hyperColors.green)
                }
            } else if (providerItems.isEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = hyperColors.surface),
                    border = BorderStroke(0.8.dp, dividerColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.vpn_no_providers_installed),
                        style = MaterialTheme.typography.bodyMedium,
                        color = hyperColors.secondaryText,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    providerItems.forEachIndexed { index, item ->
                        VpnProviderPriorityRow(
                            rank = index + 1,
                            item = item,
                            isFirst = index == 0,
                            isLast = index == providerItems.lastIndex,
                            onMoveUp = {
                                if (index > 0) {
                                    providerItems.add(index - 1, providerItems.removeAt(index))
                                    scope.launch {
                                        preferences.setVpnProviderPriority(providerItems.map { it.packageName })
                                    }
                                }
                            },
                            onMoveDown = {
                                if (index < providerItems.lastIndex) {
                                    providerItems.add(index + 1, providerItems.removeAt(index))
                                    scope.launch {
                                        preferences.setVpnProviderPriority(providerItems.map { it.packageName })
                                    }
                                }
                            },
                            onToggle = { enabled ->
                                providerItems[index] = item.copy(enabled = enabled)
                                scope.launch {
                                    preferences.setVpnProviderEnabled(item.packageName, enabled)
                                }
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (showModeSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showModeSheet = false },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            containerColor = hyperColors.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp)
            ) {
                Text(
                    text = stringResource(R.string.vpn_detection_mode_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = hyperColors.primaryText
                )
                Spacer(modifier = Modifier.height(16.dp))

                VpnDetectionMode.entries.forEach { mode ->
                    val isSelected = mode == detectionMode
                    Surface(
                        onClick = {
                            scope.launch { preferences.setVpnDetectionMode(mode) }
                            showModeSheet = false
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) {
                            hyperColors.green.copy(alpha = 0.14f)
                        } else {
                            Color.Transparent
                        },
                        border = if (isSelected) BorderStroke(0.8.dp, hyperColors.green.copy(alpha = 0.45f)) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when (mode) {
                                        VpnDetectionMode.AUTO -> stringResource(R.string.vpn_detection_mode_auto)
                                        VpnDetectionMode.SYSTEM_ONLY -> stringResource(R.string.vpn_detection_mode_system_only)
                                        VpnDetectionMode.NOTIFICATIONS_ONLY -> stringResource(R.string.vpn_detection_mode_notifications_only)
                                    },
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (isSelected) hyperColors.green else hyperColors.primaryText
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = when (mode) {
                                        VpnDetectionMode.AUTO -> stringResource(R.string.vpn_detection_mode_auto_desc)
                                        VpnDetectionMode.SYSTEM_ONLY -> stringResource(R.string.vpn_detection_mode_system_only_desc)
                                        VpnDetectionMode.NOTIFICATIONS_ONLY -> stringResource(R.string.vpn_detection_mode_notifications_only_desc)
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = hyperColors.secondaryText
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            RadioButton(
                                selected = isSelected,
                                onClick = null
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VpnProviderPriorityRow(
    rank: Int,
    item: VpnProviderItemInfo,
    isFirst: Boolean,
    isLast: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onToggle: (Boolean) -> Unit
) {
    val moveUpLabel = stringResource(R.string.cd_move_up)
    val moveDownLabel = stringResource(R.string.cd_move_down)
    val appIconDesc = stringResource(R.string.cd_app_icon, item.name)
    val hyperColors = HyperUiTheme.colors
    val dividerColor = hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.55f else 0.75f)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = hyperColors.surface),
        border = BorderStroke(
            width = 0.8.dp,
            color = if (item.enabled) hyperColors.green.copy(alpha = 0.35f) else dividerColor
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "#$rank",
                style = MaterialTheme.typography.titleMedium,
                color = hyperColors.blue,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.width(34.dp)
            )

            AppIconLoader(packageName = item.packageName, contentDescription = appIconDesc)

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = hyperColors.primaryText
                )
                Text(
                    text = item.packageName,
                    style = MaterialTheme.typography.bodySmall,
                    color = hyperColors.secondaryText
                )
            }

            IconButton(
                onClick = onMoveUp,
                modifier = Modifier.size(34.dp),
                enabled = !isFirst
            ) {
                if (!isFirst) {
                    Icon(
                        HyperIcons.ArrowUp,
                        contentDescription = moveUpLabel,
                        tint = hyperColors.blue,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            IconButton(
                onClick = onMoveDown,
                modifier = Modifier.size(34.dp),
                enabled = !isLast
            ) {
                if (!isLast) {
                    Icon(
                        HyperIcons.ArrowDown,
                        contentDescription = moveDownLabel,
                        tint = hyperColors.blue,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.width(4.dp))

            Switch(
                checked = item.enabled,
                onCheckedChange = onToggle
            )
        }
    }
}
