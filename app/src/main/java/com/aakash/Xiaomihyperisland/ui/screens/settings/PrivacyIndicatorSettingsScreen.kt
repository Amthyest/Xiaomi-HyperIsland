package com.aakash.Xiaomihyperisland.ui.screens.settings

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.data.AppPreferences
import com.aakash.Xiaomihyperisland.models.PrivacyIndicatorStyle
import com.aakash.Xiaomihyperisland.service.privacy.PrivacyIndicatorKind
import com.aakash.Xiaomihyperisland.ui.components.ExpressiveSectionTitle
import com.aakash.Xiaomihyperisland.ui.components.HyperHeaderActionButton
import com.aakash.Xiaomihyperisland.ui.theme.HyperBridgeTheme
import com.aakash.Xiaomihyperisland.ui.theme.HyperColors
import com.aakash.Xiaomihyperisland.ui.theme.HyperIconBadge
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme
import kotlinx.coroutines.launch

@Composable
fun PrivacyIndicatorSettingsScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val preferences = remember { AppPreferences(context) }

    val style by preferences.privacyIndicatorStyleFlow.collectAsState(
        initial = PrivacyIndicatorStyle.ICON
    )
    val showText by preferences.privacyIndicatorShowTextFlow.collectAsState(
        initial = true
    )
    val alwaysShow by preferences.privacyIndicatorIslandAlwaysShowFlow.collectAsState(
        initial = false
    )

    PrivacyIndicatorSettingsContent(
        style = style,
        showText = showText,
        alwaysShow = alwaysShow,
        onStyleChange = { scope.launch { preferences.setPrivacyIndicatorStyle(it) } },
        onShowTextChange = { scope.launch { preferences.setPrivacyIndicatorShowText(it) } },
        onAlwaysShowChange = { scope.launch { preferences.setPrivacyIndicatorIslandAlwaysShow(it) } },
        onBack = onBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyIndicatorSettingsContent(
    style: PrivacyIndicatorStyle,
    showText: Boolean,
    alwaysShow: Boolean,
    onStyleChange: (PrivacyIndicatorStyle) -> Unit,
    onShowTextChange: (Boolean) -> Unit,
    onAlwaysShowChange: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    var showStyleSheet by remember { mutableStateOf(false) }
    var previewKind by remember { mutableStateOf(PrivacyIndicatorKind.MICROPHONE) }
    val hyperColors = HyperUiTheme.colors
    val dividerColor = hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.55f else 0.75f)

    Scaffold(
        containerColor = hyperColors.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.privacy_island_title),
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
                text = stringResource(R.string.preview),
                accentColor = hyperColors.teal
            )

            PrivacyIslandPreview(
                kind = previewKind,
                style = style,
                showText = showText
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Preview Sensor Switcher Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                val isMic = previewKind == PrivacyIndicatorKind.MICROPHONE
                val isCam = previewKind == PrivacyIndicatorKind.CAMERA
                val isBoth = previewKind == PrivacyIndicatorKind.MICROPHONE_AND_CAMERA

                FilterChip(
                    selected = isMic,
                    onClick = { previewKind = PrivacyIndicatorKind.MICROPHONE },
                    label = { Text(stringResource(R.string.privacy_island_mic_in_use)) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = hyperColors.surface,
                        labelColor = hyperColors.secondaryText,
                        selectedContainerColor = hyperColors.orange.copy(alpha = 0.14f),
                        selectedLabelColor = hyperColors.orange
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isMic,
                        borderColor = dividerColor,
                        selectedBorderColor = hyperColors.orange.copy(alpha = 0.45f)
                    )
                )
                Spacer(Modifier.width(8.dp))
                FilterChip(
                    selected = isCam,
                    onClick = { previewKind = PrivacyIndicatorKind.CAMERA },
                    label = { Text(stringResource(R.string.privacy_island_camera_in_use)) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = hyperColors.surface,
                        labelColor = hyperColors.secondaryText,
                        selectedContainerColor = hyperColors.green.copy(alpha = 0.14f),
                        selectedLabelColor = hyperColors.green
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isCam,
                        borderColor = dividerColor,
                        selectedBorderColor = hyperColors.green.copy(alpha = 0.45f)
                    )
                )
                Spacer(Modifier.width(8.dp))
                FilterChip(
                    selected = isBoth,
                    onClick = { previewKind = PrivacyIndicatorKind.MICROPHONE_AND_CAMERA },
                    label = { Text(stringResource(R.string.privacy_island_mic_and_camera)) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = hyperColors.surface,
                        labelColor = hyperColors.secondaryText,
                        selectedContainerColor = hyperColors.teal.copy(alpha = 0.14f),
                        selectedLabelColor = hyperColors.teal
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isBoth,
                        borderColor = dividerColor,
                        selectedBorderColor = hyperColors.teal.copy(alpha = 0.45f)
                    )
                )
            }

            ExpressiveSectionTitle(
                text = stringResource(R.string.group_configuration),
                accentColor = hyperColors.blue
            )

            // Configuration Options Card
            Card(
                colors = CardDefaults.cardColors(containerColor = hyperColors.surface),
                border = BorderStroke(0.8.dp, dividerColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(vertical = 4.dp)) {
                    // Indicator Style Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showStyleSheet = true }
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.privacy_island_indicator_style),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = hyperColors.primaryText
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = when (style) {
                                    PrivacyIndicatorStyle.ICON -> stringResource(R.string.privacy_island_style_icon)
                                    PrivacyIndicatorStyle.DOT -> stringResource(R.string.privacy_island_style_dot)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = hyperColors.teal
                            )
                        }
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

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        color = dividerColor
                    )

                    // Show Text Toggle Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                            Text(
                                text = stringResource(R.string.privacy_island_show_text),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = hyperColors.primaryText
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.privacy_island_show_text_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = hyperColors.secondaryText
                            )
                        }
                        Switch(
                            checked = showText,
                            onCheckedChange = onShowTextChange
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Always Show Card
            Card(
                colors = CardDefaults.cardColors(containerColor = hyperColors.surface),
                border = BorderStroke(0.8.dp, dividerColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HyperIconBadge(
                        icon = HyperIcons.Eye,
                        tint = hyperColors.teal,
                        size = 40.dp,
                        iconSize = 20.dp,
                        cornerRadius = 13.dp
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = stringResource(R.string.privacy_island_always_show),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = hyperColors.primaryText
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.privacy_island_always_show_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = hyperColors.secondaryText
                        )
                    }
                    Switch(
                        checked = alwaysShow,
                        onCheckedChange = onAlwaysShowChange
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (showStyleSheet) {
        ModalBottomSheet(
            onDismissRequest = { showStyleSheet = false },
            sheetState = rememberModalBottomSheetState(),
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
                    text = stringResource(R.string.privacy_island_indicator_style),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = hyperColors.primaryText,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                StyleOptionItem(
                    title = stringResource(R.string.privacy_island_style_icon),
                    subtitle = stringResource(R.string.privacy_island_style_icon_desc),
                    selected = style == PrivacyIndicatorStyle.ICON,
                    onClick = {
                        onStyleChange(PrivacyIndicatorStyle.ICON)
                        showStyleSheet = false
                    }
                )

                Spacer(Modifier.height(8.dp))

                StyleOptionItem(
                    title = stringResource(R.string.privacy_island_style_dot),
                    subtitle = stringResource(R.string.privacy_island_style_dot_desc),
                    selected = style == PrivacyIndicatorStyle.DOT,
                    onClick = {
                        onStyleChange(PrivacyIndicatorStyle.DOT)
                        showStyleSheet = false
                    }
                )
            }
        }
    }
}

@Composable
private fun StyleOptionItem(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val hyperColors = HyperUiTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) hyperColors.teal.copy(alpha = 0.14f) else Color.Transparent,
        border = if (selected) BorderStroke(0.8.dp, hyperColors.teal.copy(alpha = 0.45f)) else null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (selected) hyperColors.teal else hyperColors.primaryText
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = hyperColors.secondaryText
                )
            }
            RadioButton(
                selected = selected,
                onClick = null
            )
        }
    }
}

@Composable
fun PrivacyIslandPreview(
    kind: PrivacyIndicatorKind,
    style: PrivacyIndicatorStyle,
    showText: Boolean
) {
    val hyperColors = HyperUiTheme.colors
    val dividerColor = hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.55f else 0.75f)
    Card(
        colors = CardDefaults.cardColors(containerColor = hyperColors.surface),
        border = BorderStroke(0.8.dp, dividerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 36.dp, horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(HyperColors.IslandSurface)
                    .animateContentSize(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                SymmetricalPrivacyIslandLayout(
                    kind = kind,
                    style = style,
                    showText = showText
                )
            }
        }
    }
}

@Composable
private fun SymmetricalPrivacyIslandLayout(
    kind: PrivacyIndicatorKind,
    style: PrivacyIndicatorStyle,
    showText: Boolean,
    modifier: Modifier = Modifier
) {
    val horizontalPaddingPx = with(LocalDensity.current) { 16.dp.roundToPx() }
    val cameraGapPx = with(LocalDensity.current) { 10.dp.roundToPx() }
    val minSideWidthPx = with(LocalDensity.current) { 16.dp.roundToPx() }
    val pillHeightPx = with(LocalDensity.current) { 44.dp.roundToPx() }

    Layout(
        modifier = modifier,
        content = {
            // Measurable 0: Left Content (Sensor Icon or Dot + optional text)
            Box(contentAlignment = Alignment.CenterStart) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    when (style) {
                        PrivacyIndicatorStyle.ICON -> {
                            when (kind) {
                                PrivacyIndicatorKind.MICROPHONE -> {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_privacy_mic),
                                        contentDescription = null,
                                        tint = HyperColors.HyperOrange,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                PrivacyIndicatorKind.CAMERA -> {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_privacy_camera),
                                        contentDescription = null,
                                        tint = HyperColors.HyperGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                PrivacyIndicatorKind.MICROPHONE_AND_CAMERA -> {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_privacy_mic_camera),
                                        contentDescription = null,
                                        tint = Color.Unspecified,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                        PrivacyIndicatorStyle.DOT -> {
                            when (kind) {
                                PrivacyIndicatorKind.MICROPHONE -> {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(HyperColors.HyperOrange)
                                    )
                                }
                                PrivacyIndicatorKind.CAMERA -> {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(HyperColors.HyperGreen)
                                    )
                                }
                                PrivacyIndicatorKind.MICROPHONE_AND_CAMERA -> {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(HyperColors.HyperOrange)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(HyperColors.HyperGreen)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (showText) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = when (kind) {
                                PrivacyIndicatorKind.MICROPHONE -> stringResource(R.string.privacy_island_mic_in_use)
                                PrivacyIndicatorKind.CAMERA -> stringResource(R.string.privacy_island_camera_in_use)
                                PrivacyIndicatorKind.MICROPHONE_AND_CAMERA -> stringResource(R.string.privacy_island_mic_and_camera)
                            },
                            color = HyperColors.IslandPrimaryContent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }

            // Measurable 1: Camera Cutout (Realistic punch-hole)
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(HyperColors.IslandCard),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(HyperColors.IslandSurface)
                )
            }

            // Measurable 2: Right Content (Empty for privacy island)
            Box(contentAlignment = Alignment.CenterEnd) {
                // Empty slot to maintain symmetry
            }
        }
    ) { measurables, constraints ->
        val unconstrained = constraints.copy(minWidth = 0, minHeight = 0)
        val leftPlaceable = measurables[0].measure(unconstrained)
        val cameraPlaceable = measurables[1].measure(unconstrained)
        val rightPlaceable = measurables[2].measure(unconstrained)

        val sideWidth = maxOf(leftPlaceable.width, rightPlaceable.width, minSideWidthPx)
        val totalWidth = (horizontalPaddingPx * 2) + (sideWidth * 2) + cameraPlaceable.width + (cameraGapPx * 2)
        val totalHeight = pillHeightPx

        layout(totalWidth, totalHeight) {
            leftPlaceable.placeRelative(
                x = horizontalPaddingPx,
                y = (totalHeight - leftPlaceable.height) / 2
            )

            val cameraX = horizontalPaddingPx + sideWidth + cameraGapPx
            cameraPlaceable.placeRelative(
                x = cameraX,
                y = (totalHeight - cameraPlaceable.height) / 2
            )

            val rightX = cameraX + cameraPlaceable.width + cameraGapPx
            rightPlaceable.placeRelative(
                x = rightX,
                y = (totalHeight - rightPlaceable.height) / 2
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PrivacyIndicatorSettingsPreview() {
    HyperBridgeTheme {
        PrivacyIndicatorSettingsContent(
            style = PrivacyIndicatorStyle.ICON,
            showText = true,
            alwaysShow = true,
            onStyleChange = {},
            onShowTextChange = {},
            onAlwaysShowChange = {},
            onBack = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PrivacyIndicatorSettingsDotNoTextPreview() {
    HyperBridgeTheme {
        PrivacyIndicatorSettingsContent(
            style = PrivacyIndicatorStyle.DOT,
            showText = false,
            alwaysShow = false,
            onStyleChange = {},
            onShowTextChange = {},
            onAlwaysShowChange = {},
            onBack = {}
        )
    }
}
