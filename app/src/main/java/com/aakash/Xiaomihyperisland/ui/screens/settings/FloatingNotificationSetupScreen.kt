package com.aakash.Xiaomihyperisland.ui.screens.settings

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.data.AppPreferences
import com.aakash.Xiaomihyperisland.service.floating.FloatingNotificationSetup
import com.aakash.Xiaomihyperisland.service.floating.FloatingSetupStatus
import com.aakash.Xiaomihyperisland.ui.components.HyperHeaderActionButton
import com.aakash.Xiaomihyperisland.ui.screens.theme.ShapeStyle
import com.aakash.Xiaomihyperisland.ui.screens.theme.getExpressiveShape
import com.aakash.Xiaomihyperisland.ui.theme.HyperBridgeTheme
import com.aakash.Xiaomihyperisland.ui.theme.HyperIconBadge
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme
import com.aakash.Xiaomihyperisland.util.DeviceUtils
import com.aakash.Xiaomihyperisland.util.NotificationSettingsNavigator
import com.aakash.Xiaomihyperisland.util.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class FloatingSetupAppItem(
    val packageName: String,
    val label: String,
    val status: FloatingSetupStatus,
    val isConfirmed: Boolean,
    val previewIcon: ImageBitmap? = null
)

enum class FloatingFilterOption {
    ALL,
    NEEDS_REVIEW,
    CONFIRMED
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FloatingNotificationSetupScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val preferences = remember { AppPreferences(context.applicationContext) }
    val selectedPackages by preferences.allowedPackagesFlow.collectAsState(initial = emptySet())
    val confirmedPackages by preferences.floatingSetupConfirmedPackagesFlow.collectAsState(initial = emptySet())
    val scope = rememberCoroutineScope()
    val requiresManualSetup = remember { DeviceUtils.isXiaomi && DeviceUtils.isCompatibleOS() }

    LaunchedEffect(Unit) {
        preferences.setFloatingSetupNoticePending(false)
    }

    val appItems = remember(selectedPackages, confirmedPackages, requiresManualSetup) {
        selectedPackages.sorted().map { packageName ->
            val label = try {
                val info = context.packageManager.getApplicationInfo(packageName, 0)
                context.packageManager.getApplicationLabel(info).toString()
            } catch (_: Exception) {
                packageName
            }
            val status = FloatingNotificationSetup.status(
                isSelected = true,
                userConfirmedDisabled = packageName in confirmedPackages,
                requiresManualSetup = requiresManualSetup
            )
            FloatingSetupAppItem(
                packageName = packageName,
                label = label,
                status = status,
                isConfirmed = packageName in confirmedPackages
            )
        }
    }

    FloatingNotificationSetupContent(
        apps = appItems,
        requiresManualSetup = requiresManualSetup,
        onBack = onBack,
        onOpenSettings = { packageName ->
            if (!NotificationSettingsNavigator.openForApp(context, packageName)) {
                Toast.makeText(context, R.string.settings_not_available, Toast.LENGTH_SHORT).show()
            }
        },
        onConfirmedChange = { packageName, confirmed ->
            scope.launch { preferences.setFloatingSetupConfirmed(packageName, confirmed) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FloatingNotificationSetupContent(
    apps: List<FloatingSetupAppItem>,
    requiresManualSetup: Boolean,
    onBack: () -> Unit,
    onOpenSettings: (packageName: String) -> Unit,
    onConfirmedChange: (packageName: String, confirmed: Boolean) -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val hyperColors = HyperUiTheme.colors
    val dividerColor = hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.55f else 0.75f)

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedFilter by rememberSaveable { mutableStateOf(FloatingFilterOption.ALL) }
    var isInfoExpanded by rememberSaveable { mutableStateOf(false) }

    val totalCount = apps.size
    val confirmedCount = apps.count { it.isConfirmed }
    val needsReviewCount = apps.count { it.status == FloatingSetupStatus.NEEDS_REVIEW }

    val filteredApps = remember(apps, searchQuery, selectedFilter) {
        apps.filter { app ->
            val matchesSearch = searchQuery.isBlank() ||
                app.label.contains(searchQuery, ignoreCase = true) ||
                app.packageName.contains(searchQuery, ignoreCase = true)
            val matchesFilter = when (selectedFilter) {
                FloatingFilterOption.ALL -> true
                FloatingFilterOption.NEEDS_REVIEW -> app.status == FloatingSetupStatus.NEEDS_REVIEW
                FloatingFilterOption.CONFIRMED -> app.isConfirmed
            }
            matchesSearch && matchesFilter
        }
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = hyperColors.background,
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.floating_setup_title),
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
                ),
                scrollBehavior = scrollBehavior
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // --- HERO STATUS & INFO CARD ---
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = hyperColors.surface),
                        border = BorderStroke(0.8.dp, dividerColor),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Title + Icon Row
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                HyperIconBadge(
                                    icon = HyperIcons.Notifications,
                                    tint = hyperColors.blue,
                                    size = 48.dp,
                                    iconSize = 24.dp,
                                    cornerRadius = 15.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.floating_setup_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = hyperColors.primaryText
                                    )
                                    Text(
                                        text = stringResource(R.string.floating_setup_settings_subtitle),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = hyperColors.secondaryText
                                    )
                                }
                            }

                            // Progress Indicator & Status Pill (when apps exist)
                            if (totalCount > 0) {
                                val isAllConfirmed = confirmedCount == totalCount
                                val progress = confirmedCount.toFloat() / totalCount.toFloat()
                                val animatedProgress by animateFloatAsState(
                                    targetValue = progress,
                                    animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
                                    label = "floatingProgress"
                                )
                                val midTeal = remember { Color(0xFF4DB6AC) }
                                val targetBarColor = remember(progress, hyperColors) {
                                    if (progress < 0.5f) {
                                        lerp(hyperColors.blue, midTeal, (progress / 0.5f).coerceIn(0f, 1f))
                                    } else {
                                        lerp(midTeal, hyperColors.success, ((progress - 0.5f) / 0.5f).coerceIn(0f, 1f))
                                    }
                                }
                                val animatedBarColor by animateColorAsState(
                                    targetValue = targetBarColor,
                                    animationSpec = tween(durationMillis = 760, easing = FastOutSlowInEasing),
                                    label = "floatingProgressGreenShift"
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    LinearProgressIndicator(
                                        progress = { animatedProgress },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                        color = animatedBarColor,
                                        trackColor = hyperColors.inactiveSurface
                                    )

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isAllConfirmed) {
                                            hyperColors.success.copy(alpha = 0.14f)
                                        } else {
                                            hyperColors.blue.copy(alpha = 0.14f)
                                        }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            if (isAllConfirmed) {
                                                Icon(
                                                    imageVector = HyperIcons.CheckCircle,
                                                    contentDescription = null,
                                                    tint = hyperColors.success,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                            Text(
                                                text = if (isAllConfirmed) {
                                                    stringResource(R.string.floating_setup_completed_all)
                                                } else {
                                                    stringResource(R.string.floating_setup_progress_summary, confirmedCount, totalCount)
                                                },
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (isAllConfirmed) hyperColors.success else hyperColors.blue
                                            )
                                        }
                                    }
                                }
                            }

                            // Collapsible Information & Alternatives
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = hyperColors.background,
                                border = BorderStroke(0.8.dp, dividerColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { isInfoExpanded = !isInfoExpanded }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = HyperIcons.Info,
                                        contentDescription = null,
                                        tint = hyperColors.blue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = stringResource(R.string.floating_setup_info_toggle),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Medium,
                                        color = hyperColors.primaryText,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = if (isInfoExpanded) HyperIcons.ExpandLess else HyperIcons.ExpandMore,
                                        contentDescription = null,
                                        tint = hyperColors.secondaryText
                                    )
                                }
                            }

                            AnimatedVisibility(
                                visible = isInfoExpanded,
                                enter = fadeIn(tween(200)) + expandVertically(tween(250)),
                                exit = fadeOut(tween(150)) + shrinkVertically(tween(200))
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.floating_setup_intro),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = hyperColors.primaryText
                                    )

                                    Text(
                                        text = stringResource(R.string.floating_setup_limitation),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = hyperColors.secondaryText
                                    )

                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = hyperColors.purple.copy(alpha = 0.12f),
                                        border = BorderStroke(0.8.dp, hyperColors.purple.copy(alpha = 0.3f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.Top,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            HyperIconBadge(
                                                icon = HyperIcons.Tune,
                                                tint = hyperColors.purple,
                                                size = 34.dp,
                                                iconSize = 18.dp,
                                                cornerRadius = 11.dp
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = stringResource(R.string.floating_setup_alternative_title),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = hyperColors.primaryText
                                                )
                                                Spacer(Modifier.height(4.dp))
                                                Text(
                                                    text = stringResource(R.string.floating_setup_alternative_desc),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = hyperColors.secondaryText
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // --- EMPTY APPS STATE ---
            if (apps.isEmpty()) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = hyperColors.surface),
                            border = BorderStroke(0.8.dp, dividerColor),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                HyperIconBadge(
                                    icon = HyperIcons.NotificationsOff,
                                    tint = hyperColors.secondaryText,
                                    size = 64.dp,
                                    iconSize = 30.dp,
                                    cornerRadius = 20.dp
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = stringResource(R.string.floating_setup_no_apps_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = hyperColors.primaryText
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = stringResource(R.string.floating_setup_no_apps),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = hyperColors.secondaryText,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            } else {
                // --- SEARCH BAR ---
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.search_hint),
                                    color = hyperColors.secondaryText
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = HyperIcons.Search,
                                    contentDescription = null,
                                    tint = hyperColors.secondaryText,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(
                                            imageVector = HyperIcons.Close,
                                            contentDescription = stringResource(R.string.clear),
                                            tint = hyperColors.secondaryText,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = hyperColors.surface,
                                unfocusedContainerColor = hyperColors.surface,
                                focusedBorderColor = hyperColors.blue,
                                unfocusedBorderColor = dividerColor,
                                focusedTextColor = hyperColors.primaryText,
                                unfocusedTextColor = hyperColors.primaryText,
                                cursorColor = hyperColors.blue
                            )
                        )
                    }
                }

                // --- FILTER CHIPS ROW ---
                item {
                    val chipColors = FilterChipDefaults.filterChipColors(
                        containerColor = hyperColors.surface,
                        labelColor = hyperColors.secondaryText,
                        iconColor = hyperColors.secondaryText,
                        selectedContainerColor = hyperColors.blue.copy(alpha = 0.14f),
                        selectedLabelColor = hyperColors.blue,
                        selectedLeadingIconColor = hyperColors.blue
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val isAllSelected = selectedFilter == FloatingFilterOption.ALL
                        FilterChip(
                            selected = isAllSelected,
                            onClick = { selectedFilter = FloatingFilterOption.ALL },
                            label = { Text(stringResource(R.string.floating_filter_all, totalCount)) },
                            leadingIcon = if (isAllSelected) {
                                { Icon(HyperIcons.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            shape = RoundedCornerShape(12.dp),
                            colors = chipColors,
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isAllSelected,
                                borderColor = dividerColor,
                                selectedBorderColor = hyperColors.blue.copy(alpha = 0.45f)
                            )
                        )

                        val isReviewSelected = selectedFilter == FloatingFilterOption.NEEDS_REVIEW
                        FilterChip(
                            selected = isReviewSelected,
                            onClick = { selectedFilter = FloatingFilterOption.NEEDS_REVIEW },
                            label = { Text(stringResource(R.string.floating_filter_needs_review, needsReviewCount)) },
                            leadingIcon = if (isReviewSelected) {
                                { Icon(HyperIcons.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            shape = RoundedCornerShape(12.dp),
                            colors = chipColors,
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isReviewSelected,
                                borderColor = dividerColor,
                                selectedBorderColor = hyperColors.blue.copy(alpha = 0.45f)
                            )
                        )

                        val isConfirmedSelected = selectedFilter == FloatingFilterOption.CONFIRMED
                        FilterChip(
                            selected = isConfirmedSelected,
                            onClick = { selectedFilter = FloatingFilterOption.CONFIRMED },
                            label = { Text(stringResource(R.string.floating_filter_confirmed, confirmedCount)) },
                            leadingIcon = if (isConfirmedSelected) {
                                { Icon(HyperIcons.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            shape = RoundedCornerShape(12.dp),
                            colors = chipColors,
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isConfirmedSelected,
                                borderColor = dividerColor,
                                selectedBorderColor = hyperColors.blue.copy(alpha = 0.45f)
                            )
                        )
                    }
                }

                // --- SEARCH / FILTER EMPTY STATE ---
                if (filteredApps.isEmpty()) {
                    item {
                        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = hyperColors.surface),
                                border = BorderStroke(0.8.dp, dividerColor),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    HyperIconBadge(
                                        icon = HyperIcons.Search,
                                        tint = hyperColors.blue,
                                        size = 48.dp,
                                        iconSize = 22.dp,
                                        cornerRadius = 15.dp
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = stringResource(R.string.floating_setup_search_empty),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = hyperColors.secondaryText,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                // --- EXPRESSIVE APP LIST ITEMS ---
                itemsIndexed(filteredApps, key = { _, app -> app.packageName }) { index, app ->
                    val shape = getExpressiveShape(filteredApps.size, index, ShapeStyle.Large)
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        FloatingSetupAppCard(
                            app = app,
                            shape = shape,
                            requiresManualSetup = requiresManualSetup,
                            onOpenSettings = onOpenSettings,
                            onConfirmedChange = onConfirmedChange
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingSetupAppCard(
    app: FloatingSetupAppItem,
    shape: Shape,
    requiresManualSetup: Boolean,
    onOpenSettings: (packageName: String) -> Unit,
    onConfirmedChange: (packageName: String, confirmed: Boolean) -> Unit
) {
    val hyperColors = HyperUiTheme.colors
    val dividerColor = hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.55f else 0.75f)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = hyperColors.surface),
        border = BorderStroke(0.8.dp, dividerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Row: App Icon + App details + Open settings button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppIconImage(
                    packageName = app.packageName,
                    previewBitmap = app.previewIcon,
                    modifier = Modifier.size(46.dp)
                )

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.label,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = hyperColors.primaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = app.packageName,
                        style = MaterialTheme.typography.bodySmall,
                        color = hyperColors.secondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    StatusBadge(status = app.status)
                }

                Spacer(Modifier.width(8.dp))

                HyperHeaderActionButton(
                    icon = HyperIcons.OpenExternal,
                    contentDescription = stringResource(R.string.open_notification_settings),
                    onClick = { onOpenSettings(app.packageName) },
                    tint = hyperColors.blue,
                    containerColor = hyperColors.background
                )
            }

            // Bottom Confirmation Switch Row (when device requires manual setup)
            if (requiresManualSetup) {
                HorizontalDivider(color = dividerColor)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onConfirmedChange(app.packageName, !app.isConfirmed) }
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.floating_disabled_confirmation),
                        style = MaterialTheme.typography.bodyMedium,
                        color = hyperColors.primaryText,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Switch(
                        checked = app.isConfirmed,
                        onCheckedChange = { onConfirmedChange(app.packageName, it) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(status: FloatingSetupStatus) {
    val hyperColors = HyperUiTheme.colors
    val icon = when (status) {
        FloatingSetupStatus.USER_CONFIRMED, FloatingSetupStatus.NOT_REQUIRED -> HyperIcons.CheckCircle
        FloatingSetupStatus.NEEDS_REVIEW -> HyperIcons.Warning
    }
    val labelRes = when (status) {
        FloatingSetupStatus.USER_CONFIRMED -> R.string.floating_status_user_confirmed
        FloatingSetupStatus.NEEDS_REVIEW -> R.string.floating_status_needs_review
        FloatingSetupStatus.NOT_REQUIRED -> R.string.floating_status_not_required
    }
    val containerColor = when (status) {
        FloatingSetupStatus.USER_CONFIRMED -> hyperColors.success.copy(alpha = 0.14f)
        FloatingSetupStatus.NEEDS_REVIEW -> hyperColors.batteryWarning.copy(alpha = 0.18f)
        FloatingSetupStatus.NOT_REQUIRED -> hyperColors.inactiveSurface
    }
    val contentColor = when (status) {
        FloatingSetupStatus.USER_CONFIRMED -> hyperColors.success
        FloatingSetupStatus.NEEDS_REVIEW -> hyperColors.batteryWarning
        FloatingSetupStatus.NOT_REQUIRED -> hyperColors.secondaryText
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = containerColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = stringResource(labelRes),
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun AppIconImage(
    packageName: String,
    modifier: Modifier = Modifier,
    previewBitmap: ImageBitmap? = null
) {
    val context = LocalContext.current
    val hyperColors = HyperUiTheme.colors
    val iconBitmap by produceState<ImageBitmap?>(initialValue = previewBitmap, packageName) {
        if (previewBitmap != null) {
            value = previewBitmap
            return@produceState
        }
        value = withContext(Dispatchers.IO) {
            try {
                val drawable = context.packageManager.getApplicationIcon(packageName)
                drawable.toBitmap().asImageBitmap()
            } catch (_: Exception) {
                null
            }
        }
    }

    val currentBitmap = iconBitmap
    if (currentBitmap != null) {
        Image(
            bitmap = currentBitmap,
            contentDescription = null,
            modifier = modifier.clip(RoundedCornerShape(12.dp))
        )
    } else {
        HyperIconBadge(
            icon = HyperIcons.AndroidBot,
            tint = hyperColors.blue,
            size = 46.dp,
            iconSize = 22.dp,
            cornerRadius = 12.dp,
            modifier = modifier
        )
    }
}

@Preview(showBackground = true)
@Composable
fun FloatingNotificationSetupScreenPreview() {
    HyperBridgeTheme {
        FloatingNotificationSetupContent(
            apps = listOf(
                FloatingSetupAppItem(
                    packageName = "com.whatsapp",
                    label = "WhatsApp",
                    status = FloatingSetupStatus.NEEDS_REVIEW,
                    isConfirmed = false
                ),
                FloatingSetupAppItem(
                    packageName = "org.telegram.messenger",
                    label = "Telegram",
                    status = FloatingSetupStatus.USER_CONFIRMED,
                    isConfirmed = true
                ),
                FloatingSetupAppItem(
                    packageName = "com.google.android.gm",
                    label = "Gmail",
                    status = FloatingSetupStatus.NOT_REQUIRED,
                    isConfirmed = false
                )
            ),
            requiresManualSetup = true,
            onBack = {},
            onOpenSettings = {},
            onConfirmedChange = { _, _ -> }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun FloatingNotificationSetupScreenEmptyPreview() {
    HyperBridgeTheme {
        FloatingNotificationSetupContent(
            apps = emptyList(),
            requiresManualSetup = true,
            onBack = {},
            onOpenSettings = {},
            onConfirmedChange = { _, _ -> }
        )
    }
}
