package com.aakash.Xiaomihyperisland.ui.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.ui.components.HyperHeaderActionButton
import com.aakash.Xiaomihyperisland.ui.components.ListOptionCard
import com.aakash.Xiaomihyperisland.ui.screens.theme.ShapeStyle
import com.aakash.Xiaomihyperisland.ui.screens.theme.getExpressiveShape
import com.aakash.Xiaomihyperisland.ui.theme.HyperBridgeTheme
import com.aakash.Xiaomihyperisland.ui.theme.HyperIconBadge
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.LocalHyperHaptics

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalSettingsScreen(
    onBack: () -> Unit,
    onNavSettingsClick: () -> Unit,
    onInlineReplyClick: () -> Unit,
    onIslandSettingsClick: () -> Unit,
    onEngineSettingsClick: () -> Unit,
    onDndSettingsClick: () -> Unit,
    onPermanentIslandClick: () -> Unit,
    onSmartActionsClick: () -> Unit,
    onDiscountKeywordsClick: () -> Unit = {},
    selectedItemKey: String? = null
) {

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.global_settings), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    Box(modifier = Modifier.padding(start = 8.dp)) {
                        HyperHeaderActionButton(
                            icon = HyperIcons.BackArrow,
                            contentDescription = stringResource(R.string.back),
                            onClick = onBack
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
        ) {
            Spacer(Modifier.height(8.dp))
            // Group 1: Engine, Island Behaviour, Do Not Disturb
            ListOptionCard(
                title = stringResource(R.string.engine),
                subtitle = stringResource(R.string.engine_desc),
                icon = HyperIcons.Bolt,
                shape = getExpressiveShape(3, 0, ShapeStyle.Large),
                isSelected = selectedItemKey == "ENGINE_SETTINGS",
                onClick = onEngineSettingsClick
            )
            Spacer(Modifier.height(2.dp))
            ListOptionCard(
                title = stringResource(R.string.island_behavior_title),
                subtitle = stringResource(R.string.island_behavior_desc),
                icon = HyperIcons.IslandPill,
                shape = getExpressiveShape(3, 1, ShapeStyle.Large),
                isSelected = selectedItemKey == "ISLAND_SETTINGS",
                onClick = onIslandSettingsClick
            )
            Spacer(Modifier.height(2.dp))
            ListOptionCard(
                title = stringResource(R.string.dnd_mode_title),
                subtitle = stringResource(R.string.dnd_mode_desc),
                icon = HyperIcons.DndMoon,
                shape = getExpressiveShape(3, 2, ShapeStyle.Large),
                isSelected = selectedItemKey == "DND_SETTINGS",
                onClick = onDndSettingsClick
            )
            Spacer(Modifier.height(16.dp))

            // Group 2: Permanent Island, Smart Actions and discount keywords
            ListOptionCard(
                title = stringResource(R.string.permanent_island_title),
                subtitle = stringResource(R.string.permanent_island_desc),
                icon = HyperIcons.PinPush,
                shape = getExpressiveShape(3, 0, ShapeStyle.Large),
                isSelected = selectedItemKey == "PERMANENT_ISLAND",
                onClick = onPermanentIslandClick
            )
            Spacer(Modifier.height(2.dp))
            ListOptionCard(
                title = stringResource(R.string.smart_actions_title),
                subtitle = stringResource(R.string.smart_actions_desc),
                icon = HyperIcons.SmartSpark,
                shape = getExpressiveShape(3, 1, ShapeStyle.Large),
                isSelected = selectedItemKey == "SMART_ACTIONS",
                onClick = onSmartActionsClick
            )
            Spacer(Modifier.height(2.dp))
            ListOptionCard(
                title = stringResource(R.string.discount_keywords_title),
                subtitle = stringResource(R.string.discount_keywords_desc),
                icon = HyperIcons.SellTag,
                shape = getExpressiveShape(3, 2, ShapeStyle.Large),
                isSelected = selectedItemKey == "DISCOUNT_KEYWORDS",
                onClick = onDiscountKeywordsClick
            )
            Spacer(Modifier.height(16.dp))

            // Group 3: Navigation Design and Inline Reply
            ListOptionCard(
                title = stringResource(R.string.nav_layout_title),
                subtitle = stringResource(R.string.nav_layout_desc),
                icon = HyperIcons.NavigationArrow,
                shape = getExpressiveShape(2, 0, ShapeStyle.Large),
                isSelected = selectedItemKey == "NAV_CUSTOMIZATION",
                onClick = onNavSettingsClick
            )
            Spacer(Modifier.height(2.dp))
            ListOptionCard(
                title = stringResource(R.string.inline_reply_title),
                subtitle = stringResource(R.string.customize_inline_reply),
                icon = HyperIcons.ReplyArrow,
                shape = getExpressiveShape(2, 1, ShapeStyle.Large),
                isSelected = selectedItemKey == "REPLY_CUSTOMIZATION",
                onClick = onInlineReplyClick
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun SettingsSwitchItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tint: Color = MaterialTheme.colorScheme.primary
) {
    val haptics = LocalHyperHaptics.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                val next = !checked
                haptics.toggle(next)
                onCheckedChange(next)
            }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HyperIconBadge(
            icon = icon,
            tint = if (checked) tint else MaterialTheme.colorScheme.onSurfaceVariant,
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
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = { next ->
                haptics.toggle(next)
                onCheckedChange(next)
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun GlobalSettingsScreenPreview() {
    HyperBridgeTheme {
        GlobalSettingsScreen(
            onBack = {},
            onNavSettingsClick = {},
            onInlineReplyClick = {},
            onIslandSettingsClick = {},
            onEngineSettingsClick = {},
            onDndSettingsClick = {},
            onPermanentIslandClick = {},
            onSmartActionsClick = {}
        )
    }
}
