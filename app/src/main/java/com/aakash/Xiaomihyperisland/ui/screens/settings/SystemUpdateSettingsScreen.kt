package com.aakash.Xiaomihyperisland.ui.screens.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.createBitmap
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.data.AppPreferences
import com.aakash.Xiaomihyperisland.models.SystemUpdateLeftDesign
import com.aakash.Xiaomihyperisland.models.SystemUpdateRightDesign
import com.aakash.Xiaomihyperisland.ui.components.ExpressiveSectionTitle
import com.aakash.Xiaomihyperisland.ui.components.HyperHeaderActionButton
import com.aakash.Xiaomihyperisland.ui.components.formatSeconds
import com.aakash.Xiaomihyperisland.ui.components.timeoutSteps
import com.aakash.Xiaomihyperisland.ui.theme.HyperBridgeTheme
import com.aakash.Xiaomihyperisland.ui.theme.HyperColors
import com.aakash.Xiaomihyperisland.ui.theme.HyperIconBadge
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme
import kotlinx.coroutines.launch

@Composable
fun SystemUpdateSettingsScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val preferences = remember { AppPreferences(context) }

    val leftDesign by preferences.systemUpdateLeftDesignFlow.collectAsState(
        initial = SystemUpdateLeftDesign.ICON_AND_TEXT
    )
    val rightDesign by preferences.systemUpdateRightDesignFlow.collectAsState(
        initial = SystemUpdateRightDesign.PERCENTAGE
    )
    val iconSource by preferences.systemUpdateIconSourceFlow.collectAsState(
        initial = com.aakash.Xiaomihyperisland.models.SystemUpdateIconSource.NOTIFICATION_ICON
    )
    val savedTimeout by preferences.systemUpdateTimeoutFlow.collectAsState(
        initial = AppPreferences.SYSTEM_ISLAND_DEFAULT_TIMEOUT
    )

    SystemUpdateSettingsContent(
        leftDesign = leftDesign,
        rightDesign = rightDesign,
        iconSource = iconSource,
        savedTimeout = savedTimeout,
        onLeftDesignChange = { scope.launch { preferences.setSystemUpdateLeftDesign(it) } },
        onRightDesignChange = { scope.launch { preferences.setSystemUpdateRightDesign(it) } },
        onIconSourceChange = { scope.launch { preferences.setSystemUpdateIconSource(it) } },
        onSavedTimeoutChange = { scope.launch { preferences.setSystemUpdateTimeout(it) } },
        onBack = onBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SystemUpdateSettingsContent(
    leftDesign: SystemUpdateLeftDesign,
    rightDesign: SystemUpdateRightDesign,
    iconSource: com.aakash.Xiaomihyperisland.models.SystemUpdateIconSource,
    savedTimeout: Int,
    onLeftDesignChange: (SystemUpdateLeftDesign) -> Unit,
    onRightDesignChange: (SystemUpdateRightDesign) -> Unit,
    onIconSourceChange: (com.aakash.Xiaomihyperisland.models.SystemUpdateIconSource) -> Unit,
    onSavedTimeoutChange: (Int) -> Unit,
    onBack: () -> Unit
) {
    val hyperColors = HyperUiTheme.colors
    var showLeftSheet by remember { mutableStateOf(false) }
    var showRightSheet by remember { mutableStateOf(false) }
    var showIconSheet by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = hyperColors.background,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.system_updater_customization_title), fontWeight = FontWeight.Bold) },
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
        Column(
            modifier = Modifier
                .padding(padding)
                .navigationBarsPadding()
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            ExpressiveSectionTitle(
                text = stringResource(R.string.preview),
                accentColor = hyperColors.blue
            )

            SystemUpdateIslandPreview(
                left = leftDesign,
                right = rightDesign,
                iconSource = iconSource
            )

            Spacer(modifier = Modifier.height(28.dp))

            ExpressiveSectionTitle(
                text = stringResource(R.string.group_configuration),
                accentColor = hyperColors.blue
            )

            // Configuration Options Card
            Card(
                colors = CardDefaults.cardColors(containerColor = hyperColors.surface),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(
                    width = 0.8.dp,
                    color = hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.55f else 0.75f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(vertical = 4.dp)) {
                    // Left Content Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showLeftSheet = true }
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.left_content),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = hyperColors.primaryText
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = when (leftDesign) {
                                    SystemUpdateLeftDesign.ICON_AND_TEXT -> stringResource(R.string.system_updater_left_option_icon_and_text)
                                    SystemUpdateLeftDesign.ICON_ONLY -> stringResource(R.string.screen_recording_left_option_icon_only)
                                    SystemUpdateLeftDesign.TEXT_ONLY -> stringResource(R.string.system_updater_left_option_text_only)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = hyperColors.blue,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Icon(
                            imageVector = HyperIcons.ChevronRight,
                            contentDescription = null,
                            tint = hyperColors.secondaryText
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        color = hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.45f else 0.7f)
                    )

                    // Right Content Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showRightSheet = true }
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.right_content),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = hyperColors.primaryText
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = when (rightDesign) {
                                    SystemUpdateRightDesign.PERCENTAGE -> stringResource(R.string.system_updater_right_option_percentage)
                                    SystemUpdateRightDesign.PROGRESS_CIRCLE -> stringResource(R.string.system_updater_right_option_progress_circle)
                                    SystemUpdateRightDesign.NONE -> stringResource(R.string.screen_recording_right_option_none)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = hyperColors.blue,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Icon(
                            imageVector = HyperIcons.ChevronRight,
                            contentDescription = null,
                            tint = hyperColors.secondaryText
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        color = hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.45f else 0.7f)
                    )

                    // Icon Selection Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showIconSheet = true }
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.system_updater_icon_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = hyperColors.primaryText
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = when (iconSource) {
                                    com.aakash.Xiaomihyperisland.models.SystemUpdateIconSource.NOTIFICATION_ICON -> stringResource(R.string.system_updater_icon_option_notification)
                                    com.aakash.Xiaomihyperisland.models.SystemUpdateIconSource.APP_PACKAGE_ICON -> stringResource(R.string.system_updater_icon_option_package)
                                    com.aakash.Xiaomihyperisland.models.SystemUpdateIconSource.PROVIDED_SYSTEM_UPDATE -> stringResource(R.string.system_updater_icon_option_system_update)
                                    com.aakash.Xiaomihyperisland.models.SystemUpdateIconSource.PROVIDED_DOWNLOAD -> stringResource(R.string.system_updater_icon_option_download)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = hyperColors.blue,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Icon(
                            imageVector = HyperIcons.ChevronRight,
                            contentDescription = null,
                            tint = hyperColors.secondaryText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Completion Auto-Hide Timeout Section
            val isTimeoutEnabled = savedTimeout > 0
            Card(
                colors = CardDefaults.cardColors(containerColor = hyperColors.surface),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(
                    width = 0.8.dp,
                    color = hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.55f else 0.75f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HyperIconBadge(
                            icon = HyperIcons.Clock,
                            tint = hyperColors.blue
                        )
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.auto_hide_island),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = hyperColors.primaryText
                            )
                            Text(
                                text = stringResource(R.string.system_updater_saved_auto_hide_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = hyperColors.secondaryText
                            )
                        }
                        Switch(
                            checked = isTimeoutEnabled,
                            onCheckedChange = { checked ->
                                onSavedTimeoutChange(if (checked) AppPreferences.SYSTEM_ISLAND_DEFAULT_TIMEOUT else 0)
                            }
                        )
                    }

                    AnimatedVisibility(
                        visible = isTimeoutEnabled,
                        enter = expandVertically(),
                        exit = shrinkVertically()
                    ) {
                        Column {
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = formatSeconds(savedTimeout),
                                style = MaterialTheme.typography.titleMedium,
                                color = hyperColors.blue,
                                fontWeight = FontWeight.Bold
                            )

                            val currentIndex = timeoutSteps.indexOf(savedTimeout).coerceAtLeast(0).toFloat()
                            Slider(
                                value = currentIndex,
                                onValueChange = { index ->
                                    val selectedSeconds = timeoutSteps[index.toInt()]
                                    onSavedTimeoutChange(selectedSeconds)
                                },
                                valueRange = 0f..(timeoutSteps.size - 1).toFloat(),
                                steps = timeoutSteps.size - 2
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showLeftSheet) {
        SystemUpdateOptionBottomSheet(
            title = stringResource(R.string.left_content),
            options = SystemUpdateLeftDesign.entries,
            selected = leftDesign,
            labelFor = { option ->
                when (option) {
                    SystemUpdateLeftDesign.ICON_AND_TEXT -> stringResource(R.string.system_updater_left_option_icon_and_text)
                    SystemUpdateLeftDesign.ICON_ONLY -> stringResource(R.string.screen_recording_left_option_icon_only)
                    SystemUpdateLeftDesign.TEXT_ONLY -> stringResource(R.string.system_updater_left_option_text_only)
                }
            },
            onSelect = {
                onLeftDesignChange(it)
                showLeftSheet = false
            },
            onDismiss = { showLeftSheet = false }
        )
    }

    if (showRightSheet) {
        SystemUpdateOptionBottomSheet(
            title = stringResource(R.string.right_content),
            options = SystemUpdateRightDesign.entries,
            selected = rightDesign,
            labelFor = { option ->
                when (option) {
                    SystemUpdateRightDesign.PERCENTAGE -> stringResource(R.string.system_updater_right_option_percentage)
                    SystemUpdateRightDesign.PROGRESS_CIRCLE -> stringResource(R.string.system_updater_right_option_progress_circle)
                    SystemUpdateRightDesign.NONE -> stringResource(R.string.screen_recording_right_option_none)
                }
            },
            onSelect = {
                onRightDesignChange(it)
                showRightSheet = false
            },
            onDismiss = { showRightSheet = false }
        )
    }

    if (showIconSheet) {
        SystemUpdateOptionBottomSheet(
            title = stringResource(R.string.system_updater_icon_title),
            options = com.aakash.Xiaomihyperisland.models.SystemUpdateIconSource.entries,
            selected = iconSource,
            labelFor = { option ->
                when (option) {
                    com.aakash.Xiaomihyperisland.models.SystemUpdateIconSource.NOTIFICATION_ICON -> stringResource(R.string.system_updater_icon_option_notification)
                    com.aakash.Xiaomihyperisland.models.SystemUpdateIconSource.APP_PACKAGE_ICON -> stringResource(R.string.system_updater_icon_option_package)
                    com.aakash.Xiaomihyperisland.models.SystemUpdateIconSource.PROVIDED_SYSTEM_UPDATE -> stringResource(R.string.system_updater_icon_option_system_update)
                    com.aakash.Xiaomihyperisland.models.SystemUpdateIconSource.PROVIDED_DOWNLOAD -> stringResource(R.string.system_updater_icon_option_download)
                }
            },
            onSelect = {
                onIconSourceChange(it)
                showIconSheet = false
            },
            onDismiss = { showIconSheet = false }
        )
    }
}

@Composable
private fun SystemUpdateIslandPreview(
    left: SystemUpdateLeftDesign,
    right: SystemUpdateRightDesign,
    iconSource: com.aakash.Xiaomihyperisland.models.SystemUpdateIconSource,
    modifier: Modifier = Modifier
) {
    val hyperColors = HyperUiTheme.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = hyperColors.surface,
        border = BorderStroke(
            width = 0.8.dp,
            color = hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.55f else 0.75f)
        )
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
                SymmetricalUpdateIslandLayout(
                    left = left,
                    right = right,
                    iconSource = iconSource
                )
            }
        }
    }
}

@Composable
private fun SymmetricalUpdateIslandLayout(
    left: SystemUpdateLeftDesign,
    right: SystemUpdateRightDesign,
    iconSource: com.aakash.Xiaomihyperisland.models.SystemUpdateIconSource,
    modifier: Modifier = Modifier
) {
    val horizontalPaddingPx = with(LocalDensity.current) { 16.dp.roundToPx() }
    val cameraGapPx = with(LocalDensity.current) { 10.dp.roundToPx() }
    val minSideWidthPx = with(LocalDensity.current) { 16.dp.roundToPx() }
    val pillHeightPx = with(LocalDensity.current) { 44.dp.roundToPx() }

    Layout(
        modifier = modifier,
        content = {
            // Measurable 0: Left Content
            Box(contentAlignment = Alignment.CenterStart) {
                when (left) {
                    SystemUpdateLeftDesign.ICON_ONLY -> {
                        SystemUpdateIconDisplay(iconSource = iconSource)
                    }
                    SystemUpdateLeftDesign.ICON_AND_TEXT -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SystemUpdateIconDisplay(iconSource = iconSource)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "3.0.304.0",
                                color = HyperColors.IslandPrimaryContent,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                    SystemUpdateLeftDesign.TEXT_ONLY -> {
                        Text(
                            text = "3.0.304.0",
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

            // Measurable 2: Right Content
            Box(contentAlignment = Alignment.CenterEnd) {
                when (right) {
                    SystemUpdateRightDesign.PERCENTAGE -> {
                        Text(
                            text = "17%",
                            color = HyperColors.IslandPrimaryContent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Normal,
                            maxLines = 1
                        )
                    }
                    SystemUpdateRightDesign.PROGRESS_CIRCLE -> {
                        CircularProgressIndicator(
                            progress = { 0.17f },
                            modifier = Modifier.size(16.dp),
                            color = HyperColors.HyperBlue,
                            trackColor = HyperColors.IslandTrack,
                            strokeWidth = 2.dp
                        )
                    }
                    SystemUpdateRightDesign.NONE -> {
                        // Empty slot
                    }
                }
            }
        }
    ) { measurables, constraints ->
        val unconstrained = constraints.copy(minWidth = 0, minHeight = 0)
        val leftPlaceable = measurables[0].measure(unconstrained)
        val cameraPlaceable = measurables[1].measure(unconstrained)
        val rightPlaceable = measurables[2].measure(unconstrained)

        // Symmetrical layout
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

            val rightX = totalWidth - horizontalPaddingPx - rightPlaceable.width
            rightPlaceable.placeRelative(
                x = rightX,
                y = (totalHeight - rightPlaceable.height) / 2
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> SystemUpdateOptionBottomSheet(
    title: String,
    options: List<T>,
    selected: T,
    labelFor: @Composable (T) -> String,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit
) {
    val hyperColors = HyperUiTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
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
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(16.dp))

            options.forEach { option ->
                val isSelected = option == selected
                Surface(
                    onClick = {
                        onSelect(option)
                        onDismiss()
                    },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    } else {
                        Color.Transparent
                    },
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
                        Text(
                            text = labelFor(option),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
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

@Composable
private fun SystemUpdateIconDisplay(
    iconSource: com.aakash.Xiaomihyperisland.models.SystemUpdateIconSource,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    when (iconSource) {
        com.aakash.Xiaomihyperisland.models.SystemUpdateIconSource.NOTIFICATION_ICON -> {
            Icon(
                painter = painterResource(R.drawable.ic_system_update_arrow),
                contentDescription = null,
                tint = HyperColors.IslandPrimaryContent,
                modifier = modifier.size(16.dp)
            )
        }
        com.aakash.Xiaomihyperisland.models.SystemUpdateIconSource.APP_PACKAGE_ICON -> {
            val appIconBitmap = remember(context) {
                try {
                    val drawable = context.packageManager.getApplicationIcon(com.aakash.Xiaomihyperisland.service.updater.SystemUpdaterClassifier.PACKAGE_NAME)
                    val w = drawable.intrinsicWidth.takeIf { it > 0 } ?: 96
                    val h = drawable.intrinsicHeight.takeIf { it > 0 } ?: 96
                    val bmp = createBitmap(w, h)
                    val canvas = android.graphics.Canvas(bmp)
                    drawable.setBounds(0, 0, w, h)
                    drawable.draw(canvas)
                    bmp
                } catch (_: Exception) {
                    null
                }
            }
            if (appIconBitmap != null) {
                androidx.compose.foundation.Image(
                    bitmap = appIconBitmap.asImageBitmap(),
                    contentDescription = null,
                    modifier = modifier
                        .size(16.dp)
                        .clip(CircleShape)
                )
            } else {
                Icon(
                    imageVector = HyperIcons.SystemUpdate,
                    contentDescription = null,
                    tint = HyperColors.HyperBlue,
                    modifier = modifier.size(16.dp)
                )
            }
        }
        com.aakash.Xiaomihyperisland.models.SystemUpdateIconSource.PROVIDED_SYSTEM_UPDATE -> {
            Icon(
                painter = painterResource(R.drawable.ic_system_update_arrow),
                contentDescription = null,
                tint = HyperColors.HyperBlue,
                modifier = modifier.size(16.dp)
            )
        }
        com.aakash.Xiaomihyperisland.models.SystemUpdateIconSource.PROVIDED_DOWNLOAD -> {
            Icon(
                painter = painterResource(R.drawable.ic_system_update_download),
                contentDescription = null,
                tint = HyperColors.HyperBlue,
                modifier = modifier.size(16.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SystemUpdateSettingsPreview() {
    HyperBridgeTheme {
        SystemUpdateSettingsContent(
            leftDesign = SystemUpdateLeftDesign.ICON_AND_TEXT,
            rightDesign = SystemUpdateRightDesign.PERCENTAGE,
            iconSource = com.aakash.Xiaomihyperisland.models.SystemUpdateIconSource.NOTIFICATION_ICON,
            savedTimeout = 5,
            onLeftDesignChange = {},
            onRightDesignChange = {},
            onIconSourceChange = {},
            onSavedTimeoutChange = {},
            onBack = {}
        )
    }
}
