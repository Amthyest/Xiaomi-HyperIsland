package com.aakash.Xiaomihyperisland.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.ui.AppCategory
import com.aakash.Xiaomihyperisland.ui.AppInfo
import com.aakash.Xiaomihyperisland.ui.AppListViewModel
import com.aakash.Xiaomihyperisland.ui.SortOption
import com.aakash.Xiaomihyperisland.ui.SystemIntegrationId
import com.aakash.Xiaomihyperisland.ui.SystemIntegrationInfo
import com.aakash.Xiaomihyperisland.ui.components.AppListFilterSection
import com.aakash.Xiaomihyperisland.ui.components.AppListItem
import com.aakash.Xiaomihyperisland.ui.components.EmptyState
import com.aakash.Xiaomihyperisland.ui.components.ExpressiveSectionTitle
import com.aakash.Xiaomihyperisland.ui.components.FeaturedNotificationWarningBanner
import com.aakash.Xiaomihyperisland.ui.components.HyperHeaderActionButton
import com.aakash.Xiaomihyperisland.ui.components.SystemIntegrationListItem
import com.aakash.Xiaomihyperisland.ui.theme.HyperBridgeTheme
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ActiveAppsPage(
    apps: List<AppInfo>,
    isLoading: Boolean,
    systemIntegrations: List<SystemIntegrationInfo>,
    viewModel: AppListViewModel,
    showWarning: Boolean = false,
    onWarningClick: () -> Unit = {},
    onDismissWarning: () -> Unit = {},
    onConfig: (AppInfo) -> Unit,
    onSystemConfig: (SystemIntegrationInfo) -> Unit,
    onSettingsClick: () -> Unit = {},
    showSettingsButton: Boolean = false
) {
    val searchQuery = viewModel.activeSearch.collectAsState().value
    val selectedCategory = viewModel.activeCategory.collectAsState().value
    val sortOption = viewModel.activeSort.collectAsState().value
    val systemSelected = viewModel.activeSystemSelected.collectAsState().value

    ActiveAppsPageContent(
        apps = apps,
        isLoading = isLoading,
        systemIntegrations = systemIntegrations,
        searchQuery = searchQuery,
        onSearchQueryChange = { viewModel.activeSearch.value = it },
        selectedCategory = selectedCategory,
        onCategoryChange = viewModel::selectActiveAppCategory,
        sortOption = sortOption,
        onSortChange = { viewModel.activeSort.value = it },
        systemSelected = systemSelected,
        onSystemSelected = viewModel::selectActiveSystem,
        onRefresh = { viewModel.refreshApps() },
        onToggleSystem = { id, enabled -> viewModel.toggleSystemIntegration(id, enabled) },
        onToggleApp = { pkg -> viewModel.toggleApp(pkg, false) },
        showWarning = showWarning,
        onWarningClick = onWarningClick,
        onDismissWarning = onDismissWarning,
        onConfig = onConfig,
        onSystemConfig = onSystemConfig,
        onSettingsClick = onSettingsClick,
        showSettingsButton = showSettingsButton
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ActiveAppsPageContent(
    apps: List<AppInfo>,
    isLoading: Boolean,
    systemIntegrations: List<SystemIntegrationInfo>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedCategory: AppCategory,
    onCategoryChange: (AppCategory) -> Unit,
    sortOption: SortOption,
    onSortChange: (SortOption) -> Unit,
    systemSelected: Boolean,
    onSystemSelected: (Boolean) -> Unit,
    onRefresh: () -> Unit,
    onToggleSystem: (SystemIntegrationId, Boolean) -> Unit,
    onToggleApp: (String) -> Unit,
    showWarning: Boolean = false,
    onWarningClick: () -> Unit = {},
    onDismissWarning: () -> Unit = {},
    onConfig: (AppInfo) -> Unit = {},
    onSystemConfig: (SystemIntegrationInfo) -> Unit = {},
    onSettingsClick: () -> Unit = {},
    showSettingsButton: Boolean = false
) {
    val colors = HyperUiTheme.colors
    val activeSystemIntegrations = remember(systemIntegrations) {
        systemIntegrations.filter { it.enabled }
    }
    val showSystem = systemSelected || (selectedCategory == AppCategory.ALL && searchQuery.isBlank())
    val hasSystemContent = showSystem && activeSystemIntegrations.isNotEmpty()
    val totalActiveCount = apps.size + activeSystemIntegrations.size

    val isRefreshing = isLoading && apps.isNotEmpty()
    val pullState = rememberPullToRefreshState()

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
                        Image(
                            painter = painterResource(id = R.drawable.ic_logo_foreground),
                            contentDescription = null,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                actions = {
                    if (totalActiveCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.successContainer,
                            border = BorderStroke(0.8.dp, colors.success.copy(alpha = 0.35f)),
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(colors.success)
                                )
                                Text(
                                    text = "$totalActiveCount",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.onSuccessContainer
                                )
                            }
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
                onSearchChange = onSearchQueryChange,
                selectedCategory = selectedCategory,
                onCategoryChange = onCategoryChange,
                sortOption = sortOption,
                onSortChange = onSortChange,
                showSystemCategory = true,
                systemSelected = systemSelected,
                onSystemSelected = onSystemSelected
            )

            if (showWarning) {
                FeaturedNotificationWarningBanner(
                    onOpenSettings = onWarningClick,
                    onDismiss = onDismissWarning
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = onRefresh,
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
                                title = stringResource(R.string.no_active_bridges),
                                description = stringResource(R.string.no_active_bridges_desc),
                                icon = HyperIcons.NotificationsOff
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 112.dp)
                        ) {
                            if (hasSystemContent) {
                                item(key = "system_header") {
                                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                        ExpressiveSectionTitle(
                                            text = stringResource(R.string.system_integrations),
                                            accentColor = colors.teal
                                        )
                                    }
                                }
                                items(activeSystemIntegrations, key = { "system_${it.id.name}" }) { integration ->
                                    Box(modifier = Modifier.animateItem()) {
                                        SystemIntegrationListItem(
                                            integration = integration,
                                            onToggle = { onToggleSystem(integration.id, it) },
                                            onSettingsClick = if (integration.available && integration.id.hasSettings) {
                                                { onSystemConfig(integration) }
                                            } else null
                                        )
                                    }
                                }
                            }
                            if (hasSystemContent && apps.isNotEmpty()) {
                                item(key = "apps_header") {
                                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                        ExpressiveSectionTitle(
                                            text = stringResource(R.string.apps_section_header),
                                            accentColor = colors.blue
                                        )
                                    }
                                }
                            }
                            items(apps, key = { it.packageName }) { app ->
                                Box(modifier = Modifier.animateItem()) {
                                    AppListItem(
                                        app = app,
                                        onToggle = { onToggleApp(app.packageName) },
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
}

@Preview(showBackground = true)
@Composable
fun ActiveAppsPageWarningPreview() {
    HyperBridgeTheme {
        ActiveAppsPageContent(
            apps = listOf(AppInfo(name = "Spotify", packageName = "com.spotify.music", icon = null, isBridged = true)),
            isLoading = false,
            systemIntegrations = emptyList(),
            searchQuery = "",
            onSearchQueryChange = {},
            selectedCategory = AppCategory.ALL,
            onCategoryChange = {},
            sortOption = SortOption.NAME_AZ,
            onSortChange = {},
            systemSelected = false,
            onSystemSelected = {},
            onRefresh = {},
            onToggleSystem = { _, _ -> },
            onToggleApp = {},
            showWarning = true,
            onWarningClick = {},
            onDismissWarning = {}
        )
    }
}