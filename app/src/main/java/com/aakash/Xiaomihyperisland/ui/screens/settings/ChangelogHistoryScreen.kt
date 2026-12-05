package com.aakash.Xiaomihyperisland.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.ui.components.HyperHeaderActionButton
import com.aakash.Xiaomihyperisland.ui.components.hyperBouncePress
import com.aakash.Xiaomihyperisland.ui.theme.HyperIconBadge
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperMonoTextStyle
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme
import com.aakash.Xiaomihyperisland.util.DocumentationUrls

data class VersionLog(val version: String, val titleRes: Int, val isLatest: Boolean = false)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangelogHistoryScreen(onBack: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    val hyperColors = HyperUiTheme.colors

    // Define history here (Newest first)
    val history = listOf(
        VersionLog("0.5.7", R.string.title_0_5_7, isLatest = true),
        VersionLog("0.5.6", R.string.title_0_5_6),
        VersionLog("0.5.5", R.string.title_0_5_5),
        VersionLog("0.5.2", R.string.title_0_5_2),
        VersionLog("0.5.1", R.string.title_0_5_1),
        VersionLog("0.5.0", R.string.title_0_5_0),
        VersionLog("0.4.2", R.string.title_0_4_2),
        VersionLog("0.4.0", R.string.title_0_4_0),
        VersionLog("0.3.1", R.string.title_0_3_1),
        VersionLog("0.3.0", R.string.title_0_3_0),
        VersionLog("0.2.0", R.string.title_0_2_0),
        VersionLog("0.1.0", R.string.title_0_1_0)
    )

    Scaffold(
        containerColor = hyperColors.background,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.version_history), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    HyperHeaderActionButton(
                        icon = HyperIcons.BackArrow,
                        contentDescription = stringResource(R.string.back),
                        onClick = onBack
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = hyperColors.background)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = hyperColors.surface),
                    border = BorderStroke(
                        width = 0.8.dp,
                        color = hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.55f else 0.75f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HyperIconBadge(
                            icon = HyperIcons.Globe,
                            tint = hyperColors.blue,
                            size = 38.dp,
                            iconSize = 18.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.changelog_notice),
                            style = MaterialTheme.typography.bodyMedium,
                            color = hyperColors.secondaryText
                        )
                    }
                }
            }

            items(history) { log ->
                ChangelogItem(
                    log = log,
                    onClick = {
                        uriHandler.openUri(DocumentationUrls.getChangelogUrl())
                    }
                )
            }
        }
    }
}

@Composable
fun ChangelogItem(log: VersionLog, onClick: () -> Unit) {
    val hyperColors = HyperUiTheme.colors
    val borderColor = if (log.isLatest) {
        hyperColors.brand.copy(alpha = 0.45f)
    } else {
        hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.55f else 0.75f)
    }
    val cardColor = if (log.isLatest) {
        hyperColors.brand.copy(alpha = if (hyperColors.isDark) 0.14f else 0.08f)
    } else {
        hyperColors.surface
    }

    val interactionSource = remember { MutableInteractionSource() }
    Card(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = Modifier
            .fillMaxWidth()
            .hyperBouncePress(interactionSource, pressedScale = 0.965f),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        border = BorderStroke(0.8.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Version Bubble
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (log.isLatest) hyperColors.brand.copy(alpha = 0.16f)
                        else hyperColors.inactiveSurface
                    )
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "v${log.version}",
                    style = HyperMonoTextStyle,
                    fontWeight = FontWeight.Bold,
                    color = if (log.isLatest) hyperColors.brand else hyperColors.primaryText
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Title
            Text(
                text = stringResource(log.titleRes),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = hyperColors.primaryText,
                modifier = Modifier.weight(1f)
            )

            // "NEW" Badge
            if (log.isLatest) {
                Surface(
                    color = hyperColors.brand,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.badge_new),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Icon(
                imageVector = HyperIcons.OpenExternal,
                contentDescription = stringResource(R.string.view_full_changelog),
                tint = if (log.isLatest) hyperColors.brand else hyperColors.secondaryText,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}