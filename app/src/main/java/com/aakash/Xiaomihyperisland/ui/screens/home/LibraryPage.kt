package com.aakash.Xiaomihyperisland.ui.screens.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.ui.AppCategory
import com.aakash.Xiaomihyperisland.ui.AppInfo
import com.aakash.Xiaomihyperisland.ui.AppListViewModel
import com.aakash.Xiaomihyperisland.ui.SystemIntegrationInfo
import com.aakash.Xiaomihyperisland.ui.components.AllAppsConfigBottomSheet
import com.aakash.Xiaomihyperisland.ui.components.AppListFilterSection
import com.aakash.Xiaomihyperisland.ui.components.AppListItem
import com.aakash.Xiaomihyperisland.ui.components.HyperAppLogo
import com.aakash.Xiaomihyperisland.ui.components.EmptyState
import com.aakash.Xiaomihyperisland.ui.components.ExpressiveSectionTitle
import com.aakash.Xiaomihyperisland.ui.components.HyperHeaderActionButton
import com.aakash.Xiaomihyperisland.ui.components.SystemIntegrationListItem
import com.aakash.Xiaomihyperisland.ui.components.rememberHyperFlingBehavior
import com.aakash.Xiaomihyperisland.ui.theme.HyperIconBadge
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme
import com.aakash.Xiaomihyperisland.ui.theme.LocalHyperHaptics

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LibraryPage(
    apps: List<AppInfo>,
    isLoading: Boolean,
    systemIntegrations: List<SystemIntegrationInfo>,
    viewModel: AppListViewModel,
    onConfig: (AppInfo) -> Unit,
    onSystemConfig: (SystemIntegrationInfo) -> Unit,
    onSettingsClick: () -> Unit = {},
    showSettingsButton: Boolean = false,
    scrollToTopTrigger: Int = 0
) {
    val colors = HyperUiTheme.colors
    val haptics = LocalHyperHaptics.current
    val searchQuery = viewModel.librarySearch.collectAsState().value
    val selectedCategory = viewModel.libraryCategory.collectAsState().value
    val sortOption = viewModel.librarySort.collectAsState().value
    val systemSelected = viewModel.librarySystemSelected.collectAsState().value
    val showSystem = systemSelected || (selectedCategory == AppCategory.ALL && searchQuery.isBlank())
    val hasSystemContent = showSystem && systemIntegrations.isNotEmpty()

    val isRefreshing = isLoading && apps.isNotEmpty()
    val pullState = rememberPullToRefreshState()
    val listState = rememberLazyListState()
    val flingBehavior = rememberHyperFlingBehavior()

    LaunchedEffect(scrollToTopTrigger) {
        if (scrollToTopTrigger > 0) {
            listState.animateScrollToItem(0)
        }
    }

    var showAllAppsConfigSheet by remember { mutableStateOf(false) }
    val areAllAppsBridged by viewModel.areAllLibraryAppsBridged.collectAsState()

    Scaffold(
        contentWindowInsets = WindowInsets.statusBars,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HyperAppLogo(
                            size = 34.dp,
                            cornerRadius = 10.dp
                        )
                        Text(
                            text = stringResource(R.string.tab_library),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                actions = {
                    if (apps.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.blue.copy(alpha = 0.14f),
                            border = BorderStroke(0.8.dp, colors.blue.copy(alpha = 0.3f)),
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Text(
                                text = "${apps.size}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.blue,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                    if (showSettingsButton) {
                        HyperHeaderActionButton(
                            icon = HyperIcons.SettingsGear,
                            contentDescription = stringResource(R.string.settings),
                            onClick = onSettingsClick,
                            modifier = Modifier.padding(end = 12.dp)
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
                .fillMaxSize()
        ) {
            AppListFilterSection(
                searchQuery = searchQuery,
                onSearchChange = { viewModel.librarySearch.value = it },
                selectedCategory = selectedCategory,
                onCategoryChange = viewModel::selectLibraryAppCategory,
                sortOption = sortOption,
                onSortChange = { viewModel.librarySort.value = it },
                showSystemCategory = true,
                systemSelected = systemSelected,
                onSystemSelected = viewModel::selectLibrarySystem
            )

            AnimatedVisibility(
                visible = listState.canScrollBackward,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                HorizontalDivider(
                    thickness = 0.8.dp,
                    color = colors.divider.copy(alpha = if (colors.isDark) 0.4f else 0.7f)
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = { viewModel.refreshApps() },
                    state = pullState,
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                    indicator = {
                        PullToRefreshDefaults.LoadingIndicator(
                            state = pullState,
                            isRefreshing = isRefreshing,
                            modifier = Modifier.align(Alignment.TopCenter),
                        )
                    }
                ) {
                    if (apps.isEmpty() && !hasSystemContent && isLoading) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            LoadingIndicator()
                        }
                    } else if (apps.isEmpty() && !hasSystemContent) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .navigationBarsPadding()
                                .padding(bottom = 80.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            EmptyState(
                                title = stringResource(R.string.no_apps_found),
                                description = "",
                                icon = HyperIcons.Search
                            )
                        }
                    } else {
                        val itemPlacementSpec = remember {
                            spring<androidx.compose.ui.unit.IntOffset>(
                                stiffness = Spring.StiffnessMediumLow,
                                dampingRatio = Spring.DampingRatioNoBouncy
                            )
                        }
                        LazyColumn(
                            state = listState,
                            flingBehavior = flingBehavior,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 128.dp)
                        ) {
                            if (apps.isNotEmpty()) {
                                item(key = "toggle_all_apps", contentType = "toggle_all") {
                                    Surface(
                                        modifier = Modifier
                                            .animateItem(placementSpec = itemPlacementSpec)
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 6.dp)
                                            .clip(RoundedCornerShape(22.dp))
                                            .clickable {
                                                val next = !areAllAppsBridged
                                                haptics.toggle(next)
                                                viewModel.toggleAllLibraryApps(next)
                                            },
                                        shape = RoundedCornerShape(22.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                        border = BorderStroke(0.9.dp, colors.blue.copy(alpha = 0.35f))
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            HyperIconBadge(
                                                icon = HyperIcons.AppLibraryFilled,
                                                tint = colors.blue,
                                                size = 46.dp,
                                                iconSize = 22.dp,
                                                cornerRadius = 14.dp
                                            )

                                            Spacer(modifier = Modifier.width(14.dp))

                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = stringResource(R.string.bridge_all_apps),
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = stringResource(
                                                        if (areAllAppsBridged) R.string.bridge_all_apps_enabled_desc
                                                        else R.string.bridge_all_apps_desc
                                                    ),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }

                                            Surface(
                                                onClick = {
                                                    haptics.tap()
                                                    showAllAppsConfigSheet = true
                                                },
                                                modifier = Modifier.size(38.dp),
                                                shape = RoundedCornerShape(12.dp),
                                                color = MaterialTheme.colorScheme.surfaceContainerHigh
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = HyperIcons.Tune,
                                                        contentDescription = stringResource(R.string.auto_add_new_apps_title),
                                                        tint = colors.blue,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }

                                            Spacer(Modifier.width(10.dp))

                                            Switch(
                                                checked = areAllAppsBridged,
                                                onCheckedChange = { isChecked ->
                                                    haptics.toggle(isChecked)
                                                    viewModel.toggleAllLibraryApps(isChecked)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                            if (hasSystemContent) {
                                item(key = "system_header", contentType = "section_header") {
                                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                        ExpressiveSectionTitle(
                                            text = stringResource(R.string.system_integrations),
                                            accentColor = colors.teal
                                        )
                                    }
                                }
                                items(
                                    items = systemIntegrations,
                                    key = { "system_${it.id.name}" },
                                    contentType = { "system_item" }
                                ) { integration ->
                                    Box(modifier = Modifier.animateItem(placementSpec = itemPlacementSpec)) {
                                        SystemIntegrationListItem(
                                            integration = integration,
                                            onToggle = { viewModel.toggleSystemIntegration(integration.id, it) },
                                            onSettingsClick = if (integration.available && integration.id.hasSettings) {
                                                { onSystemConfig(integration) }
                                            } else null
                                        )
                                    }
                                }
                            }
                            if (hasSystemContent && apps.isNotEmpty()) {
                                item(key = "apps_header", contentType = "section_header") {
                                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                        ExpressiveSectionTitle(
                                            text = stringResource(R.string.apps_section_header),
                                            accentColor = colors.blue
                                        )
                                    }
                                }
                            }
                            items(
                                items = apps,
                                key = { it.packageName },
                                contentType = { "app_item" }
                            ) { app ->
                                Box(modifier = Modifier.animateItem(placementSpec = itemPlacementSpec)) {
                                    AppListItem(
                                        app = app,
                                        onToggle = { viewModel.toggleApp(app.packageName, it) },
                                        onSettingsClick = { onConfig(app) },
                                    )
                                }
                            }

                            if (isLoading) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 24.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        LoadingIndicator(modifier = Modifier.width(40.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAllAppsConfigSheet) {
        AllAppsConfigBottomSheet(
            viewModel = viewModel,
            onDismiss = { showAllAppsConfigSheet = false }
        )
    }
}