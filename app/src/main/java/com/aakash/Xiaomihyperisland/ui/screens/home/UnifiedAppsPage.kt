package com.aakash.Xiaomihyperisland.ui.screens.home

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.ui.AppCategory
import com.aakash.Xiaomihyperisland.ui.AppInfo
import com.aakash.Xiaomihyperisland.ui.AppListViewModel
import com.aakash.Xiaomihyperisland.ui.SortOption
import com.aakash.Xiaomihyperisland.ui.SystemIntegrationId
import com.aakash.Xiaomihyperisland.ui.SystemIntegrationInfo
import com.aakash.Xiaomihyperisland.ui.components.AllAppsConfigBottomSheet
import com.aakash.Xiaomihyperisland.ui.components.EmptyState
import com.aakash.Xiaomihyperisland.ui.components.ExpressiveSectionTitle
import com.aakash.Xiaomihyperisland.ui.components.FeaturedNotificationWarningBanner
import com.aakash.Xiaomihyperisland.ui.components.rememberHyperFlingBehavior
import com.aakash.Xiaomihyperisland.ui.screens.settings.AppConfigScreen
import com.aakash.Xiaomihyperisland.ui.screens.settings.ChargingSettingsScreen
import com.aakash.Xiaomihyperisland.ui.screens.settings.ScreenRecordingSettingsScreen
import com.aakash.Xiaomihyperisland.ui.screens.settings.SystemUpdateSettingsScreen
import com.aakash.Xiaomihyperisland.ui.screens.settings.VpnSettingsScreen
import com.aakash.Xiaomihyperisland.ui.theme.HyperIconBadge
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperMonoTextStyle
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme
import com.aakash.Xiaomihyperisland.ui.theme.LocalHyperHaptics

private val SIDE_BY_SIDE_DETAIL_MIN_WIDTH = 720.dp

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AdaptiveAppsPage(
    isLibraryPage: Boolean,
    apps: List<AppInfo>,
    isLoading: Boolean,
    systemIntegrations: List<SystemIntegrationInfo>,
    viewModel: AppListViewModel,
    showWarning: Boolean = false,
    onWarningClick: () -> Unit = {},
    onDismissWarning: () -> Unit = {},
    onNavConfigClick: (String) -> Unit = {},
    onCreateTranslator: (String) -> Unit = {},
    onEditTranslator: (String) -> Unit = {},
    scrollToTopTrigger: Int = 0
) {
    val searchQuery = if (isLibraryPage) viewModel.librarySearch.collectAsState().value else viewModel.activeSearch.collectAsState().value
    val selectedCategory = if (isLibraryPage) viewModel.libraryCategory.collectAsState().value else viewModel.activeCategory.collectAsState().value
    val sortOption = if (isLibraryPage) viewModel.librarySort.collectAsState().value else viewModel.activeSort.collectAsState().value
    val systemSelected = if (isLibraryPage) viewModel.librarySystemSelected.collectAsState().value else viewModel.activeSystemSelected.collectAsState().value

    val areAllAppsBridged by viewModel.areAllLibraryAppsBridged.collectAsState()
    var showAllAppsConfigSheet by remember { mutableStateOf(false) }

    var selectedAppPackage by rememberSaveable(isLibraryPage) { mutableStateOf<String?>(null) }
    var selectedSystemIdName by rememberSaveable(isLibraryPage) { mutableStateOf<String?>(null) }

    var lastRenderedAppPackage by remember(isLibraryPage) { mutableStateOf<String?>(null) }
    var lastRenderedSystemIdName by remember(isLibraryPage) { mutableStateOf<String?>(null) }

    LaunchedEffect(selectedAppPackage, selectedSystemIdName) {
        if (selectedAppPackage != null || selectedSystemIdName != null) {
            lastRenderedAppPackage = selectedAppPackage
            lastRenderedSystemIdName = selectedSystemIdName
        }
    }

    val hasDetailSelection = selectedAppPackage != null || selectedSystemIdName != null

    if (hasDetailSelection) {
        BackHandler {
            selectedAppPackage = null
            selectedSystemIdName = null
        }
    }

    val displayedSystemIntegrations = remember(systemIntegrations, isLibraryPage) {
        if (isLibraryPage) systemIntegrations else systemIntegrations.filter { it.enabled }
    }

    val onSearchQueryChange: (String) -> Unit = { query ->
        if (isLibraryPage) viewModel.librarySearch.value = query else viewModel.activeSearch.value = query
    }
    val onCategoryChange: (AppCategory) -> Unit = { category ->
        if (isLibraryPage) viewModel.selectLibraryAppCategory(category) else viewModel.selectActiveAppCategory(category)
    }
    val onSortChange: (SortOption) -> Unit = { sort ->
        if (isLibraryPage) viewModel.librarySort.value = sort else viewModel.activeSort.value = sort
    }
    val onSystemSelectedChange: (Boolean) -> Unit = { selected ->
        if (isLibraryPage) viewModel.selectLibrarySystem(selected) else viewModel.selectActiveSystem(selected)
    }

    val pageTitle = stringResource(if (isLibraryPage) R.string.tab_library else R.string.tab_active)
    val isRefreshing = isLoading && apps.isNotEmpty()
    val pullState = rememberPullToRefreshState()
    val gridState = rememberLazyGridState()
    val flingBehavior = rememberHyperFlingBehavior()
    val colors = HyperUiTheme.colors

    LaunchedEffect(scrollToTopTrigger) {
        if (scrollToTopTrigger > 0) {
            gridState.animateScrollToItem(0)
        }
    }

    val detailProgress by animateFloatAsState(
        targetValue = if (hasDetailSelection) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium),
        label = "AppsDetailProgress"
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        val canShowSideBySideDetail = maxWidth >= SIDE_BY_SIDE_DETAIL_MIN_WIDTH
        val showInlineSystem = (systemSelected || (selectedCategory == AppCategory.ALL && searchQuery.isBlank())) &&
            displayedSystemIntegrations.isNotEmpty()

        val innerAvailableWidth = (maxWidth - 40.dp).coerceAtLeast(320.dp)
        val splitGap = 20.dp
        val targetLeftSplitWidth = (innerAvailableWidth - splitGap) * 0.45f
        val targetRightSplitWidth = (innerAvailableWidth - splitGap) * 0.55f

        val currentLeftWidth = if (canShowSideBySideDetail) lerp(innerAvailableWidth, targetLeftSplitWidth, detailProgress) else innerAvailableWidth
        val currentGapWidth = if (canShowSideBySideDetail) lerp(0.dp, splitGap, detailProgress) else 0.dp
        val currentRightBoxWidth = if (canShowSideBySideDetail) (innerAvailableWidth - currentLeftWidth - currentGapWidth).coerceAtLeast(0.dp) else innerAvailableWidth

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                if (canShowSideBySideDetail || detailProgress < 0.999f) {
                    Column(
                        modifier = Modifier
                            .width(currentLeftWidth)
                            .fillMaxHeight()
                            .graphicsLayer {
                                if (!canShowSideBySideDetail) {
                                    alpha = 1f - detailProgress
                                    translationX = -detailProgress * size.width * 0.15f
                                }
                            },
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val useInlineHeader = canShowSideBySideDetail && !hasDetailSelection
                        if (useInlineHeader) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = pageTitle,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                CompactInlineSearchBar(
                                    searchQuery = searchQuery,
                                    onSearchChange = onSearchQueryChange,
                                    modifier = Modifier.width(360.dp)
                                )
                            }
                        } else {
                            Text(
                                text = pageTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )

                            CompactInlineSearchBar(
                                searchQuery = searchQuery,
                                onSearchChange = onSearchQueryChange,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        UnifiedAppsFilterRow(
                            selectedCategory = selectedCategory,
                            onCategoryChange = onCategoryChange,
                            sortOption = sortOption,
                            onSortChange = onSortChange,
                            showSystemCategory = true,
                            systemSelected = systemSelected,
                            onSystemSelected = onSystemSelectedChange,
                            isAllAppsMode = isLibraryPage,
                            areAllAppsBridged = areAllAppsBridged,
                            onToggleAllApps = { viewModel.toggleAllLibraryApps(it) },
                            onOpenAllAppsConfig = { showAllAppsConfigSheet = true }
                        )

                        if (showWarning && !isLibraryPage) {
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
                                onRefresh = { viewModel.refreshApps() },
                                state = pullState,
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.TopCenter,
                                indicator = {
                                    PullToRefreshDefaults.LoadingIndicator(
                                        state = pullState,
                                        isRefreshing = isRefreshing,
                                        modifier = Modifier.align(Alignment.TopCenter)
                                    )
                                }
                            ) {
                                if (apps.isEmpty() && !showInlineSystem && isLoading) {
                                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        LoadingIndicator()
                                    }
                                } else if (apps.isEmpty() && !showInlineSystem) {
                                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        EmptyState(
                                            title = stringResource(if (!isLibraryPage) R.string.no_active_bridges else R.string.no_apps_found),
                                            description = if (!isLibraryPage) stringResource(R.string.no_active_bridges_desc) else "",
                                            icon = if (!isLibraryPage) HyperIcons.NotificationsOff else HyperIcons.Search
                                        )
                                    }
                                } else {
                                    LazyVerticalGrid(
                                        state = gridState,
                                        flingBehavior = flingBehavior,
                                        columns = if (hasDetailSelection) GridCells.Fixed(1) else GridCells.Adaptive(minSize = 260.dp),
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                        contentPadding = PaddingValues(bottom = 32.dp)
                                    ) {
                                        if (showInlineSystem) {
                                            item(
                                                key = "inline_system_header",
                                                span = { GridItemSpan(maxLineSpan) },
                                                contentType = "section_header"
                                            ) {
                                                ExpressiveSectionTitle(
                                                    text = stringResource(R.string.system_integrations),
                                                    accentColor = colors.teal
                                                )
                                            }
                                            items(
                                                items = displayedSystemIntegrations,
                                                key = { "inline_sys_${it.id.name}" },
                                                contentType = { "system_card" }
                                            ) { integration ->
                                                ExpressiveSystemIntegrationCard(
                                                    integration = integration,
                                                    isSelected = selectedSystemIdName == integration.id.name,
                                                    onToggle = { viewModel.toggleSystemIntegration(integration.id, it) },
                                                    onSelect = if (integration.available && integration.id.hasSettings) {
                                                        {
                                                            if (selectedSystemIdName == integration.id.name) {
                                                                selectedSystemIdName = null
                                                            } else {
                                                                selectedAppPackage = null
                                                                selectedSystemIdName = integration.id.name
                                                            }
                                                        }
                                                    } else null
                                                )
                                            }
                                        }

                                        if (showInlineSystem && apps.isNotEmpty()) {
                                            item(
                                                key = "inline_apps_header",
                                                span = { GridItemSpan(maxLineSpan) },
                                                contentType = "section_header"
                                            ) {
                                                ExpressiveSectionTitle(
                                                    text = stringResource(R.string.apps_section_header),
                                                    accentColor = colors.blue
                                                )
                                            }
                                        }

                                        items(
                                            items = apps,
                                            key = { it.packageName },
                                            contentType = { "app_card" }
                                        ) { app ->
                                            ExpressiveAppGridCard(
                                                app = app,
                                                isSelected = selectedAppPackage == app.packageName,
                                                onToggle = { enabled -> viewModel.toggleApp(app.packageName, enabled) },
                                                onSelect = {
                                                    if (app.isInstalled) {
                                                        if (selectedAppPackage == app.packageName) {
                                                            selectedAppPackage = null
                                                        } else {
                                                            selectedSystemIdName = null
                                                            selectedAppPackage = app.packageName
                                                        }
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (canShowSideBySideDetail && detailProgress > 0.001f) {
                    Spacer(modifier = Modifier.width(currentGapWidth))

                    Box(
                        modifier = Modifier
                            .width(currentRightBoxWidth)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(28.dp)),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        val baseColorScheme = MaterialTheme.colorScheme
                        val isDark = colors.isDark
                        val detailCardSurface = if (!isDark) baseColorScheme.surfaceContainerLowest else baseColorScheme.surfaceContainer
                        val detailColorScheme = remember(baseColorScheme, isDark) {
                            baseColorScheme.copy(
                                background = baseColorScheme.surfaceContainerLow,
                                surface = baseColorScheme.surfaceContainerLow,
                                surfaceContainer = detailCardSurface,
                                surfaceContainerLow = detailCardSurface
                            )
                        }
                        MaterialTheme(colorScheme = detailColorScheme) {
                            Surface(
                                modifier = Modifier
                                    .requiredWidth(targetRightSplitWidth)
                                    .fillMaxHeight()
                                    .graphicsLayer {
                                        alpha = detailProgress
                                        translationX = (1f - detailProgress) * 48.dp.toPx()
                                    },
                                shape = RoundedCornerShape(28.dp),
                                color = baseColorScheme.surfaceContainerLow
                            ) {
                                val activePkg = selectedAppPackage ?: lastRenderedAppPackage
                                val activeSys = selectedSystemIdName ?: lastRenderedSystemIdName

                                AnimatedContent(
                                    targetState = Pair(activePkg, activeSys),
                                    transitionSpec = {
                                        (fadeIn(tween(140)) + slideInHorizontally(tween(160)) { it / 10 })
                                            .togetherWith(fadeOut(tween(100)))
                                    },
                                    label = "AppDetailSwitchAnimation"
                                ) { (pkg, sysIdName) ->
                                    UnifiedAppsDetailContent(
                                        selectedAppPackage = pkg,
                                        selectedSystemIdName = sysIdName,
                                        viewModel = viewModel,
                                        onClose = {
                                            selectedAppPackage = null
                                            selectedSystemIdName = null
                                        },
                                        onNavConfigClick = onNavConfigClick,
                                        onCreateTranslator = onCreateTranslator,
                                        onEditTranslator = onEditTranslator
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (!canShowSideBySideDetail && detailProgress > 0.001f) {
                val baseColorScheme = MaterialTheme.colorScheme
                val isDark = colors.isDark
                val detailCardSurface = if (!isDark) baseColorScheme.surfaceContainerLowest else baseColorScheme.surfaceContainer
                val detailColorScheme = remember(baseColorScheme, isDark) {
                    baseColorScheme.copy(
                        background = baseColorScheme.surfaceContainerLow,
                        surface = baseColorScheme.surfaceContainerLow,
                        surfaceContainer = detailCardSurface,
                        surfaceContainerLow = detailCardSurface
                    )
                }
                MaterialTheme(colorScheme = detailColorScheme) {
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                alpha = detailProgress
                                translationX = (1f - detailProgress) * size.width * 0.2f
                            }
                            .clip(RoundedCornerShape(28.dp)),
                        shape = RoundedCornerShape(28.dp),
                        color = baseColorScheme.surfaceContainerLow
                    ) {
                        val activePkg = selectedAppPackage ?: lastRenderedAppPackage
                        val activeSys = selectedSystemIdName ?: lastRenderedSystemIdName

                        UnifiedAppsDetailContent(
                            selectedAppPackage = activePkg,
                            selectedSystemIdName = activeSys,
                            viewModel = viewModel,
                            onClose = {
                                selectedAppPackage = null
                                selectedSystemIdName = null
                            },
                            onNavConfigClick = onNavConfigClick,
                            onCreateTranslator = onCreateTranslator,
                            onEditTranslator = onEditTranslator
                        )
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

@Composable
private fun UnifiedAppsDetailContent(
    selectedAppPackage: String?,
    selectedSystemIdName: String?,
    viewModel: AppListViewModel,
    onClose: () -> Unit,
    onNavConfigClick: (String) -> Unit,
    onCreateTranslator: (String) -> Unit,
    onEditTranslator: (String) -> Unit
) {
    if (selectedAppPackage != null) {
        key(selectedAppPackage) {
            AppConfigScreen(
                packageName = selectedAppPackage,
                viewModel = viewModel,
                onBack = onClose,
                onNavConfigClick = onNavConfigClick,
                onCreateTranslator = onCreateTranslator,
                onEditTranslator = onEditTranslator,
                isDetailPane = true
            )
        }
    } else if (selectedSystemIdName != null) {
        val sysId = remember(selectedSystemIdName) {
            runCatching { SystemIntegrationId.valueOf(selectedSystemIdName) }.getOrNull()
        }
        when (sysId) {
            SystemIntegrationId.SCREEN_RECORDER -> ScreenRecordingSettingsScreen(onBack = onClose)
            SystemIntegrationId.SYSTEM_UPDATER -> SystemUpdateSettingsScreen(onBack = onClose)
            SystemIntegrationId.CHARGING -> ChargingSettingsScreen(onBack = onClose)
            SystemIntegrationId.VPN -> VpnSettingsScreen(onBack = onClose)
            else -> {}
        }
    }
}

@Composable
private fun CompactInlineSearchBar(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val colors = HyperUiTheme.colors
    Surface(
        modifier = modifier.height(46.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            0.8.dp,
            if (searchQuery.isNotEmpty()) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
            else colors.divider.copy(alpha = if (colors.isDark) 0.55f else 0.8f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = HyperIcons.Search,
                contentDescription = null,
                tint = if (searchQuery.isNotEmpty()) MaterialTheme.colorScheme.primary else colors.secondaryText,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (searchQuery.isEmpty()) {
                    Text(
                        text = stringResource(R.string.search_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.secondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (searchQuery.isNotEmpty()) {
                IconButton(
                    onClick = { onSearchChange("") },
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = HyperIcons.Close,
                        contentDescription = stringResource(R.string.clear),
                        tint = colors.secondaryText,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun UnifiedAppsFilterRow(
    selectedCategory: AppCategory,
    onCategoryChange: (AppCategory) -> Unit,
    sortOption: SortOption,
    onSortChange: (SortOption) -> Unit,
    showSystemCategory: Boolean,
    systemSelected: Boolean,
    onSystemSelected: (Boolean) -> Unit,
    isAllAppsMode: Boolean,
    areAllAppsBridged: Boolean,
    onToggleAllApps: (Boolean) -> Unit,
    onOpenAllAppsConfig: () -> Unit
) {
    val scrollState = rememberScrollState()
    val categories = AppCategory.entries.toTypedArray()
    val colors = HyperUiTheme.colors
    val haptics = LocalHyperHaptics.current
    val isZa = sortOption == SortOption.NAME_ZA

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            onClick = {
                haptics.tap()
                onSortChange(if (isZa) SortOption.NAME_AZ else SortOption.NAME_ZA)
            },
            modifier = Modifier.size(38.dp),
            shape = RoundedCornerShape(13.dp),
            color = if (isZa) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(
                0.8.dp,
                if (isZa) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                else colors.divider.copy(alpha = if (colors.isDark) 0.55f else 0.8f)
            )
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = HyperIcons.Sort,
                    contentDescription = stringResource(R.string.sort_order),
                    tint = if (isZa) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(18.dp)
                        .graphicsLayer { scaleY = if (isZa) -1f else 1f }
                )
            }
        }

        if (showSystemCategory) {
            UnifiedFilterPill(
                label = stringResource(R.string.system_integrations),
                icon = HyperIcons.AndroidBot,
                selected = systemSelected,
                accentColor = colors.teal,
                onClick = { onSystemSelected(!systemSelected) }
            )
        }

        categories.forEach { category ->
            val isSelected = !systemSelected && selectedCategory == category
            val accent = when (category) {
                AppCategory.ALL -> colors.blue
                AppCategory.MUSIC -> colors.purple
                AppCategory.MAPS -> colors.green
                AppCategory.TIMER -> colors.orange
                AppCategory.OTHER -> colors.teal
            }
            UnifiedFilterPill(
                label = stringResource(getUnifiedCategoryLabelRes(category)),
                icon = getUnifiedCategoryIcon(category, isSelected),
                selected = isSelected,
                accentColor = accent,
                onClick = { onCategoryChange(category) }
            )
        }

        if (isAllAppsMode) {
            Spacer(Modifier.width(4.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(0.8.dp, colors.blue.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .clickable {
                            haptics.toggle(!areAllAppsBridged)
                            onToggleAllApps(!areAllAppsBridged)
                        }
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.bridge_all_apps),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        onClick = {
                            haptics.tap()
                            onOpenAllAppsConfig()
                        },
                        modifier = Modifier.size(30.dp),
                        shape = RoundedCornerShape(9.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = HyperIcons.Tune,
                                contentDescription = stringResource(R.string.auto_add_new_apps_title),
                                tint = colors.blue,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Switch(
                        checked = areAllAppsBridged,
                        onCheckedChange = {
                            haptics.toggle(it)
                            onToggleAllApps(it)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun UnifiedFilterPill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    val colors = HyperUiTheme.colors
    val haptics = LocalHyperHaptics.current
    val containerColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainer,
        animationSpec = tween(180),
        label = "UnifiedPillBg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(180),
        label = "UnifiedPillFg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.45f) else colors.divider.copy(alpha = if (colors.isDark) 0.5f else 0.75f),
        animationSpec = tween(180),
        label = "UnifiedPillBorder"
    )

    Surface(
        modifier = Modifier
            .height(38.dp)
            .clip(RoundedCornerShape(13.dp))
            .clickable {
                haptics.tap()
                onClick()
            }
            .semantics { role = Role.RadioButton },
        shape = RoundedCornerShape(13.dp),
        color = containerColor,
        border = BorderStroke(0.9.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, null, tint = contentColor, modifier = Modifier.size(16.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (selected) accentColor else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ExpressiveAppGridCard(
    app: AppInfo,
    isSelected: Boolean,
    onToggle: (Boolean) -> Unit,
    onSelect: () -> Unit
) {
    val colors = HyperUiTheme.colors
    val haptics = LocalHyperHaptics.current
    val containerColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    } else {
        MaterialTheme.colorScheme.surfaceContainer
    }

    Card(
        onClick = {
            haptics.tap()
            onSelect()
        },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 0.8.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else if (app.isBridged) colors.blue.copy(alpha = 0.35f) else colors.divider.copy(alpha = if (colors.isDark) 0.45f else 0.7f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                if (app.iconBitmap != null) {
                    Image(
                        bitmap = app.iconBitmap,
                        contentDescription = null,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                } else {
                    HyperIconBadge(
                        icon = HyperIcons.AndroidBot,
                        tint = if (app.isBridged) colors.blue else colors.secondaryText,
                        size = 46.dp,
                        iconSize = 24.dp,
                        cornerRadius = 14.dp
                    )
                }
                if (app.isBridged) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(containerColor)
                            .padding(2.dp)
                            .clip(CircleShape)
                            .background(colors.success)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = app.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                        color = if (app.isInstalled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )

                    if (!app.isInstalled) {
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.app_uninstalled_badge),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Text(
                    text = app.packageName,
                    style = HyperMonoTextStyle,
                    color = colors.secondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (app.isInstalled) {
                Surface(
                    onClick = {
                        haptics.tap()
                        onSelect()
                    },
                    modifier = Modifier.size(36.dp),
                    shape = RoundedCornerShape(11.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = HyperIcons.Tune,
                            contentDescription = stringResource(R.string.settings),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
            }

            Switch(
                checked = app.isBridged,
                onCheckedChange = {
                    haptics.toggle(it)
                    onToggle(it)
                }
            )
        }
    }
}

@Composable
private fun ExpressiveSystemIntegrationCard(
    integration: SystemIntegrationInfo,
    isSelected: Boolean,
    onToggle: (Boolean) -> Unit,
    onSelect: (() -> Unit)?
) {
    val colors = HyperUiTheme.colors
    val haptics = LocalHyperHaptics.current
    val settingsAction = if (integration.id.hasSettings) onSelect else null
    val semanticTint = when (integration.id) {
        SystemIntegrationId.SCREEN_RECORDER -> colors.recording
        SystemIntegrationId.SYSTEM_UPDATER -> colors.blue
        SystemIntegrationId.VPN -> colors.connectivityActive
        SystemIntegrationId.CHARGING -> colors.success
        SystemIntegrationId.DEBUGGING -> colors.smartDevice
        SystemIntegrationId.PRIVACY_INDICATORS -> colors.warmHighlight
    }
    val containerColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    } else {
        MaterialTheme.colorScheme.surfaceContainer
    }

    Card(
        onClick = {
            if (settingsAction != null) {
                haptics.tap()
                settingsAction()
            } else {
                val next = !integration.enabled
                haptics.toggle(next)
                onToggle(next)
            }
        },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 0.8.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else if (integration.enabled) semanticTint.copy(alpha = 0.35f) else colors.divider.copy(alpha = if (colors.isDark) 0.45f else 0.7f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(42.dp),
                shape = RoundedCornerShape(13.dp),
                color = Color.Transparent,
                border = BorderStroke(0.8.dp, semanticTint.copy(alpha = 0.25f))
            ) {
                Box(
                    modifier = Modifier.background(
                        Brush.verticalGradient(
                            listOf(semanticTint.copy(alpha = 0.17f), semanticTint.copy(alpha = 0.06f))
                        )
                    ),
                    contentAlignment = Alignment.Center
                ) {
                    if (integration.iconBitmap != null) {
                        Image(
                            bitmap = integration.iconBitmap,
                            contentDescription = null,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(13.dp))
                        )
                    } else if (
                        integration.id == SystemIntegrationId.VPN ||
                        integration.id == SystemIntegrationId.CHARGING ||
                        integration.id == SystemIntegrationId.DEBUGGING ||
                        integration.id == SystemIntegrationId.PRIVACY_INDICATORS
                    ) {
                        Icon(
                            painter = painterResource(
                                when (integration.id) {
                                    SystemIntegrationId.VPN -> R.drawable.ic_vpn
                                    SystemIntegrationId.DEBUGGING -> R.drawable.ic_debugging_adb
                                    SystemIntegrationId.PRIVACY_INDICATORS -> R.drawable.ic_privacy_indicator
                                    else -> R.drawable.ic_charging_bolt
                                }
                            ),
                            contentDescription = null,
                            modifier = Modifier.size(21.dp),
                            tint = semanticTint
                        )
                    } else {
                        Icon(
                            imageVector = when (integration.id) {
                                SystemIntegrationId.SCREEN_RECORDER -> HyperIcons.Videocam
                                SystemIntegrationId.SYSTEM_UPDATER -> HyperIcons.SystemUpdate
                            },
                            contentDescription = null,
                            modifier = Modifier.size(21.dp),
                            tint = semanticTint
                        )
                    }
                }
            }

            Spacer(Modifier.width(10.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(
                        when (integration.id) {
                            SystemIntegrationId.SCREEN_RECORDER -> R.string.screen_recording_title
                            SystemIntegrationId.SYSTEM_UPDATER -> R.string.system_updater_title
                            SystemIntegrationId.VPN -> R.string.vpn_title
                            SystemIntegrationId.CHARGING -> R.string.charging_island_title
                            SystemIntegrationId.DEBUGGING -> R.string.debugging_island_title
                            SystemIntegrationId.PRIVACY_INDICATORS -> R.string.privacy_island_title
                        }
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = when {
                        !integration.available -> stringResource(R.string.system_integration_unavailable)
                        integration.enabled -> stringResource(R.string.system_integration_enabled)
                        else -> stringResource(R.string.system_integration_disabled)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (integration.enabled) semanticTint else colors.secondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (settingsAction != null) {
                Surface(
                    onClick = {
                        haptics.tap()
                        settingsAction()
                    },
                    modifier = Modifier.size(34.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = HyperIcons.Tune,
                            contentDescription = stringResource(R.string.settings),
                            tint = semanticTint,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(Modifier.width(6.dp))
            }

            Switch(
                checked = integration.enabled,
                onCheckedChange = {
                    haptics.toggle(it)
                    onToggle(it)
                },
                enabled = integration.available
            )
        }
    }
}

@StringRes
private fun getUnifiedCategoryLabelRes(category: AppCategory): Int {
    return when (category) {
        AppCategory.ALL -> R.string.all
        AppCategory.MUSIC -> R.string.cat_music
        AppCategory.MAPS -> R.string.cat_nav
        AppCategory.TIMER -> R.string.cat_timer
        AppCategory.OTHER -> R.string.cat_other
    }
}

private fun getUnifiedCategoryIcon(category: AppCategory, isSelected: Boolean): ImageVector {
    return when (category) {
        AppCategory.ALL -> if (isSelected) HyperIcons.AppLibraryFilled else HyperIcons.AppLibrary
        AppCategory.MUSIC -> HyperIcons.MusicNote
        AppCategory.MAPS -> HyperIcons.MapPin
        AppCategory.TIMER -> HyperIcons.TimerWatch
        AppCategory.OTHER -> HyperIcons.CategoryGrid
    }
}
