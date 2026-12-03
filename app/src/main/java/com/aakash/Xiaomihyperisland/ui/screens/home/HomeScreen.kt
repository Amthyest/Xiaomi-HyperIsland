package com.aakash.Xiaomihyperisland.ui.screens.home

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.ui.AppListViewModel
import com.aakash.Xiaomihyperisland.ui.screens.design.DesignManagerScreen
import com.aakash.Xiaomihyperisland.ui.screens.design.DesignScreen
import com.aakash.Xiaomihyperisland.ui.screens.design.DesignSection
import com.aakash.Xiaomihyperisland.ui.screens.design.SavedAppWidgetsScreen
import com.aakash.Xiaomihyperisland.ui.screens.design.WidgetConfigScreen
import com.aakash.Xiaomihyperisland.ui.screens.design.WidgetPickerScreen
import com.aakash.Xiaomihyperisland.ui.screens.design.studio.StudioDesignScreen
import com.aakash.Xiaomihyperisland.ui.screens.theme.ThemeCreatorScreen
import com.aakash.Xiaomihyperisland.ui.screens.theme.ThemeManagerScreen
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme
import kotlinx.coroutines.launch

private enum class DesignRoute {
    DASHBOARD,
    WIDGET_LIST,
    THEME_MANAGER,
    THEME_CREATOR,
    DESIGN_MANAGER,
    TRANSLATOR_MANAGER,
    TRANSLATOR_EDITOR,
    STUDIO_EDITOR
}

@Composable
fun HomeScreen(
    viewModel: AppListViewModel = viewModel(),
    onSettingsClick: () -> Unit,
    onScreenRecordingConfigClick: () -> Unit = {},
    onSystemUpdateConfigClick: () -> Unit = {},
    onChargingConfigClick: () -> Unit = {},
    onVpnConfigClick: () -> Unit = {},
    onPrivacyIndicatorConfigClick: () -> Unit = {},
    onAppConfigClick: (String) -> Unit = {},
    onNavConfigClick: (String) -> Unit = {},
    onCreateTranslatorForApp: (String) -> Unit = {},
    onEditTranslatorFromApp: (String) -> Unit = {}
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(1) }

    var designRoute by rememberSaveable { mutableStateOf(DesignRoute.DASHBOARD) }
    var editingThemeId by rememberSaveable { mutableStateOf<String?>(null) }
    var editingTranslatorId by rememberSaveable { mutableStateOf<String?>(null) }
    var editingCustomWidgetId by rememberSaveable { mutableStateOf<String?>(null) }
    var newTranslatorPackageName by rememberSaveable { mutableStateOf<String?>(null) }
    var previousTranslatorManagerRoute by rememberSaveable { mutableStateOf(DesignRoute.TRANSLATOR_MANAGER) }
    var previousStudioRoute by rememberSaveable { mutableStateOf(DesignRoute.DESIGN_MANAGER) }

    var showWidgetPicker by rememberSaveable { mutableStateOf(false) }
    var editingWidgetId by rememberSaveable { mutableStateOf<Int?>(null) }
    var settingsHasDetailPane by rememberSaveable { mutableStateOf(false) }

    val activeApps by viewModel.activeAppsState.collectAsState()
    val libraryApps by viewModel.libraryAppsState.collectAsState()
    val systemIntegrations by viewModel.systemIntegrationsState.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    val context = LocalContext.current
    val prefs = remember { com.aakash.Xiaomihyperisland.data.AppPreferences(context) }
    val showWarning by prefs.featuredPermissionWarningFlow.collectAsState(initial = false)
    val scope = rememberCoroutineScope()
    val colors = HyperUiTheme.colors

    if (editingWidgetId != null) BackHandler { editingWidgetId = null }
    if (showWidgetPicker) BackHandler { showWidgetPicker = false }

    if (selectedTab == 0 && designRoute != DesignRoute.DASHBOARD) {
        BackHandler {
            designRoute = when (designRoute) {
                DesignRoute.THEME_CREATOR -> {
                    editingThemeId = null
                    DesignRoute.THEME_MANAGER
                }
                DesignRoute.STUDIO_EDITOR -> {
                    editingCustomWidgetId = null
                    previousStudioRoute
                }
                DesignRoute.TRANSLATOR_EDITOR -> {
                    editingTranslatorId = null
                    newTranslatorPackageName = null
                    previousTranslatorManagerRoute
                }
                else -> DesignRoute.DASHBOARD
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        val openPlayStoreThemes: () -> Unit = {
            val query = "Hyper Bridge Theme"
            try {
                val intent = Intent(
                    Intent.ACTION_VIEW,
                    "market://search?q=$query&c=apps".toUri()
                )
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
            } catch (_: Exception) {
                val intent = Intent(
                    Intent.ACTION_VIEW,
                    "https://play.google.com/store/search?q=$query&c=apps".toUri()
                )
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
            }
        }

        if (useRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                val isFullScreenStudioRoute = selectedTab == 0 && (
                    designRoute == DesignRoute.STUDIO_EDITOR ||
                        designRoute == DesignRoute.TRANSLATOR_EDITOR
                    )

                AnimatedVisibility(
                    visible = !isFullScreenStudioRoute && !showWidgetPicker && editingWidgetId == null,
                    enter = slideInHorizontally { -it } + fadeIn(),
                    exit = slideOutHorizontally { -it } + fadeOut()
                ) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        header = {
                            Spacer(Modifier.height(12.dp))
                            Image(
                                painter = painterResource(id = R.drawable.ic_logo_foreground),
                                contentDescription = stringResource(R.string.app_name),
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    ) {
                        Spacer(modifier = Modifier.weight(1f))

                        val railItemColors = NavigationRailItemDefaults.colors(
                            selectedIconColor = colors.blue,
                            selectedTextColor = colors.blue,
                            indicatorColor = colors.blue.copy(alpha = 0.14f)
                        )

                        NavigationRailItem(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = colors.purple,
                                selectedTextColor = colors.purple,
                                indicatorColor = colors.purple.copy(alpha = 0.14f)
                            ),
                            icon = {
                                Icon(
                                    if (selectedTab == 0) HyperIcons.DesignStudioFilled else HyperIcons.DesignStudio,
                                    contentDescription = null
                                )
                            },
                            label = { Text(stringResource(R.string.design)) }
                        )

                        NavigationRailItem(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            colors = railItemColors,
                            icon = {
                                Icon(
                                    if (selectedTab == 1) HyperIcons.BridgeActiveFilled else HyperIcons.BridgeActive,
                                    contentDescription = null
                                )
                            },
                            label = { Text(stringResource(R.string.tab_active)) }
                        )

                        NavigationRailItem(
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = colors.teal,
                                selectedTextColor = colors.teal,
                                indicatorColor = colors.teal.copy(alpha = 0.14f)
                            ),
                            icon = {
                                Icon(
                                    if (selectedTab == 2) HyperIcons.AppLibraryFilled else HyperIcons.AppLibrary,
                                    contentDescription = null
                                )
                            },
                            label = { Text(stringResource(R.string.tab_library)) }
                        )

                        NavigationRailItem(
                            selected = selectedTab == 3,
                            onClick = { selectedTab = 3 },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = colors.xiaomiOrange,
                                selectedTextColor = colors.xiaomiOrange,
                                indicatorColor = colors.xiaomiOrange.copy(alpha = 0.14f)
                            ),
                            icon = {
                                Icon(
                                    if (selectedTab == 3) HyperIcons.SettingsGearFilled else HyperIcons.SettingsGear,
                                    contentDescription = stringResource(R.string.settings)
                                )
                            },
                            label = { Text(stringResource(R.string.settings)) }
                        )

                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    when (selectedTab) {
                        0 -> {
                            when (designRoute) {
                                DesignRoute.STUDIO_EDITOR -> {
                                    StudioDesignScreen(
                                        widgetId = editingCustomWidgetId,
                                        onBack = {
                                            editingCustomWidgetId = null
                                            designRoute = previousStudioRoute
                                        }
                                    )
                                }

                                DesignRoute.THEME_CREATOR -> {
                                    ThemeCreatorScreen(
                                        editThemeId = editingThemeId,
                                        onBack = {
                                            designRoute = DesignRoute.THEME_MANAGER
                                            editingThemeId = null
                                        },
                                        onThemeCreated = {
                                            designRoute = DesignRoute.THEME_MANAGER
                                            editingThemeId = null
                                        }
                                    )
                                }

                                DesignRoute.TRANSLATOR_EDITOR -> {
                                    com.aakash.Xiaomihyperisland.ui.screens.translators.TranslatorEditorScreen(
                                        translatorId = editingTranslatorId,
                                        initialPackageName = newTranslatorPackageName,
                                        onBack = {
                                            designRoute = previousTranslatorManagerRoute
                                            editingTranslatorId = null
                                            newTranslatorPackageName = null
                                        }
                                    )
                                }

                                else -> {
                                    val selectedSection = when (designRoute) {
                                        DesignRoute.THEME_MANAGER -> DesignSection.THEMES
                                        DesignRoute.WIDGET_LIST -> DesignSection.WIDGETS
                                        DesignRoute.DESIGN_MANAGER -> DesignSection.DESIGNS
                                        DesignRoute.TRANSLATOR_MANAGER -> DesignSection.TRANSLATORS
                                        else -> null
                                    }

                                    var lastDetailRoute by rememberSaveable {
                                        mutableStateOf(DesignRoute.THEME_MANAGER)
                                    }
                                    if (selectedSection != null) {
                                        lastDetailRoute = designRoute
                                    }
                                    val renderedDetailRoute = if (selectedSection != null) designRoute else lastDetailRoute

                                    DesignScreen(
                                        onNavigateToWidgets = {
                                            designRoute = if (designRoute == DesignRoute.WIDGET_LIST) {
                                                DesignRoute.DASHBOARD
                                            } else {
                                                DesignRoute.WIDGET_LIST
                                            }
                                        },
                                        onNavigateToThemes = {
                                            designRoute = if (designRoute == DesignRoute.THEME_MANAGER) {
                                                DesignRoute.DASHBOARD
                                            } else {
                                                DesignRoute.THEME_MANAGER
                                            }
                                        },
                                        onEditTheme = { themeId ->
                                            editingThemeId = themeId
                                            designRoute = DesignRoute.THEME_CREATOR
                                        },
                                        onNavigateToDesigns = {
                                            designRoute = if (designRoute == DesignRoute.DESIGN_MANAGER) {
                                                DesignRoute.DASHBOARD
                                            } else {
                                                DesignRoute.DESIGN_MANAGER
                                            }
                                        },
                                        onNavigateToTranslators = {
                                            designRoute = if (designRoute == DesignRoute.TRANSLATOR_MANAGER) {
                                                DesignRoute.DASHBOARD
                                            } else {
                                                DesignRoute.TRANSLATOR_MANAGER
                                            }
                                        },
                                        onCreateTranslator = {
                                            editingTranslatorId = null
                                            newTranslatorPackageName = null
                                            previousTranslatorManagerRoute = DesignRoute.TRANSLATOR_MANAGER
                                            designRoute = DesignRoute.TRANSLATOR_EDITOR
                                        },
                                        onCreateCustomDesign = {
                                            editingCustomWidgetId = null
                                            previousStudioRoute = DesignRoute.DASHBOARD
                                            designRoute = DesignRoute.STUDIO_EDITOR
                                        },
                                        onLaunchPicker = { showWidgetPicker = true },
                                        onSettingsClick = onSettingsClick,
                                        showSettingsButton = false,
                                        selectedSection = selectedSection,
                                        detailContent = {
                                            AnimatedContent(
                                                targetState = renderedDetailRoute,
                                                transitionSpec = {
                                                    (fadeIn(tween(180)) + slideInHorizontally(
                                                        initialOffsetX = { it / 10 },
                                                        animationSpec = spring(
                                                            dampingRatio = Spring.DampingRatioNoBouncy,
                                                            stiffness = Spring.StiffnessMedium
                                                        )
                                                    )).togetherWith(fadeOut(tween(120)))
                                                },
                                                label = "DesignDetailContentTransition"
                                            ) { targetRoute ->
                                                when (targetRoute) {
                                                    DesignRoute.WIDGET_LIST -> {
                                                        SavedAppWidgetsScreen(
                                                            onBack = { designRoute = DesignRoute.DASHBOARD },
                                                            onEditWidget = { id -> editingWidgetId = id },
                                                            onAddMore = { showWidgetPicker = true },
                                                            isDetailPane = true
                                                        )
                                                    }

                                                    DesignRoute.THEME_MANAGER -> {
                                                        ThemeManagerScreen(
                                                            onBack = { designRoute = DesignRoute.DASHBOARD },
                                                            onFindThemes = openPlayStoreThemes,
                                                            onCreateTheme = {
                                                                editingThemeId = null
                                                                designRoute = DesignRoute.THEME_CREATOR
                                                            },
                                                            onEditTheme = { id ->
                                                                editingThemeId = id
                                                                designRoute = DesignRoute.THEME_CREATOR
                                                            },
                                                            isDetailPane = true
                                                        )
                                                    }

                                                    DesignRoute.DESIGN_MANAGER -> {
                                                        DesignManagerScreen(
                                                            onBack = { designRoute = DesignRoute.DASHBOARD },
                                                            onAddDesign = {
                                                                editingCustomWidgetId = null
                                                                previousStudioRoute = DesignRoute.DESIGN_MANAGER
                                                                designRoute = DesignRoute.STUDIO_EDITOR
                                                            },
                                                            onEditDesign = { id ->
                                                                editingTranslatorId = id
                                                                newTranslatorPackageName = null
                                                                previousTranslatorManagerRoute = DesignRoute.DESIGN_MANAGER
                                                                designRoute = DesignRoute.TRANSLATOR_EDITOR
                                                            },
                                                            onOpenStudio = { widgetId ->
                                                                editingCustomWidgetId = widgetId
                                                                previousStudioRoute = DesignRoute.DESIGN_MANAGER
                                                                designRoute = DesignRoute.STUDIO_EDITOR
                                                            },
                                                            isDetailPane = true
                                                        )
                                                    }

                                                    DesignRoute.TRANSLATOR_MANAGER -> {
                                                        com.aakash.Xiaomihyperisland.ui.screens.translators.TranslatorManagerScreen(
                                                            onBack = { designRoute = DesignRoute.DASHBOARD },
                                                            onCreateTranslator = { pkg ->
                                                                editingTranslatorId = null
                                                                newTranslatorPackageName = pkg
                                                                previousTranslatorManagerRoute = DesignRoute.TRANSLATOR_MANAGER
                                                                designRoute = DesignRoute.TRANSLATOR_EDITOR
                                                            },
                                                            onEditTranslator = { id ->
                                                                editingTranslatorId = id
                                                                newTranslatorPackageName = null
                                                                previousTranslatorManagerRoute = DesignRoute.TRANSLATOR_MANAGER
                                                                designRoute = DesignRoute.TRANSLATOR_EDITOR
                                                            },
                                                            isDetailPane = true
                                                        )
                                                    }

                                                    else -> {}
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        1 -> {
                            AdaptiveAppsPage(
                                isLibraryPage = false,
                                apps = activeApps,
                                isLoading = isLoading,
                                systemIntegrations = systemIntegrations,
                                viewModel = viewModel,
                                showWarning = showWarning,
                                onWarningClick = {
                                    val intent = Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                        putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName)
                                    }
                                    context.startActivity(intent)
                                },
                                onDismissWarning = {
                                    scope.launch { prefs.setFeaturedPermissionWarning(false) }
                                },
                                onNavConfigClick = onNavConfigClick,
                                onCreateTranslator = onCreateTranslatorForApp,
                                onEditTranslator = onEditTranslatorFromApp
                            )
                        }

                        2 -> {
                            AdaptiveAppsPage(
                                isLibraryPage = true,
                                apps = libraryApps,
                                isLoading = isLoading,
                                systemIntegrations = systemIntegrations,
                                viewModel = viewModel,
                                showWarning = false,
                                onNavConfigClick = onNavConfigClick,
                                onCreateTranslator = onCreateTranslatorForApp,
                                onEditTranslator = onEditTranslatorFromApp
                            )
                        }

                        3 -> {
                            com.aakash.Xiaomihyperisland.ui.screens.settings.AdaptiveSettingsScreen(
                                showRootBackButton = false,
                                onExit = { selectedTab = 1 }
                            )
                        }
                    }
                }
            }
        } else {
            val showBottomDock = (
                (selectedTab == 0 && designRoute == DesignRoute.DASHBOARD) ||
                    selectedTab == 1 ||
                    selectedTab == 2 ||
                    (selectedTab == 3 && !settingsHasDetailPane)
                ) &&
                !showWidgetPicker &&
                editingWidgetId == null

            Scaffold(
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                containerColor = MaterialTheme.colorScheme.background
            ) { _ ->
                Box(modifier = Modifier.fillMaxSize()) {
                    when (selectedTab) {
                        0 -> {
                            AnimatedContent(
                                targetState = designRoute,
                                transitionSpec = {
                                    if (targetState.ordinal > initialState.ordinal) {
                                        slideInHorizontally { it } + fadeIn() togetherWith slideOutHorizontally { -it / 3 } + fadeOut()
                                    } else {
                                        slideInHorizontally { -it } + fadeIn() togetherWith slideOutHorizontally { it / 3 } + fadeOut()
                                    }
                                },
                                label = "DesignTabNav"
                            ) { route ->
                                when (route) {
                                    DesignRoute.DASHBOARD -> {
                                        DesignScreen(
                                            onNavigateToWidgets = { designRoute = DesignRoute.WIDGET_LIST },
                                            onNavigateToThemes = { designRoute = DesignRoute.THEME_MANAGER },
                                            onEditTheme = { themeId ->
                                                editingThemeId = themeId
                                                designRoute = DesignRoute.THEME_CREATOR
                                            },
                                            onNavigateToDesigns = { designRoute = DesignRoute.DESIGN_MANAGER },
                                            onNavigateToTranslators = { designRoute = DesignRoute.TRANSLATOR_MANAGER },
                                            onCreateTranslator = {
                                                editingTranslatorId = null
                                                newTranslatorPackageName = null
                                                previousTranslatorManagerRoute = DesignRoute.TRANSLATOR_MANAGER
                                                designRoute = DesignRoute.TRANSLATOR_EDITOR
                                            },
                                            onCreateCustomDesign = {
                                                editingCustomWidgetId = null
                                                previousStudioRoute = DesignRoute.DASHBOARD
                                                designRoute = DesignRoute.STUDIO_EDITOR
                                            },
                                            onLaunchPicker = { showWidgetPicker = true },
                                            onSettingsClick = onSettingsClick,
                                            showSettingsButton = false
                                        )
                                    }

                                    DesignRoute.STUDIO_EDITOR -> {
                                        StudioDesignScreen(
                                            widgetId = editingCustomWidgetId,
                                            onBack = {
                                                editingCustomWidgetId = null
                                                designRoute = previousStudioRoute
                                            }
                                        )
                                    }

                                    DesignRoute.WIDGET_LIST -> {
                                        SavedAppWidgetsScreen(
                                            onBack = { designRoute = DesignRoute.DASHBOARD },
                                            onEditWidget = { id -> editingWidgetId = id },
                                            onAddMore = { showWidgetPicker = true }
                                        )
                                    }

                                    DesignRoute.THEME_MANAGER -> {
                                        ThemeManagerScreen(
                                            onBack = { designRoute = DesignRoute.DASHBOARD },
                                            onFindThemes = openPlayStoreThemes,
                                            onCreateTheme = {
                                                editingThemeId = null
                                                designRoute = DesignRoute.THEME_CREATOR
                                            },
                                            onEditTheme = { id ->
                                                editingThemeId = id
                                                designRoute = DesignRoute.THEME_CREATOR
                                            }
                                        )
                                    }

                                    DesignRoute.THEME_CREATOR -> {
                                        ThemeCreatorScreen(
                                            editThemeId = editingThemeId,
                                            onBack = {
                                                designRoute = DesignRoute.THEME_MANAGER
                                                editingThemeId = null
                                            },
                                            onThemeCreated = {
                                                designRoute = DesignRoute.THEME_MANAGER
                                                editingThemeId = null
                                            }
                                        )
                                    }

                                    DesignRoute.DESIGN_MANAGER -> {
                                        DesignManagerScreen(
                                            onBack = { designRoute = DesignRoute.DASHBOARD },
                                            onAddDesign = {
                                                editingCustomWidgetId = null
                                                previousStudioRoute = DesignRoute.DESIGN_MANAGER
                                                designRoute = DesignRoute.STUDIO_EDITOR
                                            },
                                            onEditDesign = { id ->
                                                editingTranslatorId = id
                                                newTranslatorPackageName = null
                                                previousTranslatorManagerRoute = DesignRoute.DESIGN_MANAGER
                                                designRoute = DesignRoute.TRANSLATOR_EDITOR
                                            },
                                            onOpenStudio = { widgetId ->
                                                editingCustomWidgetId = widgetId
                                                previousStudioRoute = DesignRoute.DESIGN_MANAGER
                                                designRoute = DesignRoute.STUDIO_EDITOR
                                            }
                                        )
                                    }

                                    DesignRoute.TRANSLATOR_MANAGER -> {
                                        com.aakash.Xiaomihyperisland.ui.screens.translators.TranslatorManagerScreen(
                                            onBack = { designRoute = DesignRoute.DASHBOARD },
                                            onCreateTranslator = { pkg ->
                                                editingTranslatorId = null
                                                newTranslatorPackageName = pkg
                                                previousTranslatorManagerRoute = DesignRoute.TRANSLATOR_MANAGER
                                                designRoute = DesignRoute.TRANSLATOR_EDITOR
                                            },
                                            onEditTranslator = { id ->
                                                editingTranslatorId = id
                                                newTranslatorPackageName = null
                                                previousTranslatorManagerRoute = DesignRoute.TRANSLATOR_MANAGER
                                                designRoute = DesignRoute.TRANSLATOR_EDITOR
                                            }
                                        )
                                    }

                                    DesignRoute.TRANSLATOR_EDITOR -> {
                                        com.aakash.Xiaomihyperisland.ui.screens.translators.TranslatorEditorScreen(
                                            translatorId = editingTranslatorId,
                                            initialPackageName = newTranslatorPackageName,
                                            onBack = {
                                                designRoute = previousTranslatorManagerRoute
                                                editingTranslatorId = null
                                                newTranslatorPackageName = null
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        1 -> ActiveAppsPage(
                            apps = activeApps,
                            isLoading = isLoading,
                            systemIntegrations = systemIntegrations,
                            viewModel = viewModel,
                            showWarning = showWarning,
                            onWarningClick = {
                                val intent = Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                    putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName)
                                }
                                context.startActivity(intent)
                            },
                            onDismissWarning = {
                                scope.launch { prefs.setFeaturedPermissionWarning(false) }
                            },
                            onConfig = { onAppConfigClick(it.packageName) },
                            onSystemConfig = { integration ->
                                when (integration.id) {
                                    com.aakash.Xiaomihyperisland.ui.SystemIntegrationId.SCREEN_RECORDER -> onScreenRecordingConfigClick()
                                    com.aakash.Xiaomihyperisland.ui.SystemIntegrationId.SYSTEM_UPDATER -> onSystemUpdateConfigClick()
                                    com.aakash.Xiaomihyperisland.ui.SystemIntegrationId.CHARGING -> onChargingConfigClick()
                                    com.aakash.Xiaomihyperisland.ui.SystemIntegrationId.VPN -> onVpnConfigClick()
                                    com.aakash.Xiaomihyperisland.ui.SystemIntegrationId.PRIVACY_INDICATORS -> onPrivacyIndicatorConfigClick()
                                    com.aakash.Xiaomihyperisland.ui.SystemIntegrationId.DEBUGGING -> {}
                                }
                            },
                            onSettingsClick = onSettingsClick
                        )

                        2 -> LibraryPage(
                            apps = libraryApps,
                            isLoading = isLoading,
                            systemIntegrations = systemIntegrations,
                            viewModel = viewModel,
                            onConfig = { onAppConfigClick(it.packageName) },
                            onSystemConfig = { integration ->
                                when (integration.id) {
                                    com.aakash.Xiaomihyperisland.ui.SystemIntegrationId.SCREEN_RECORDER -> onScreenRecordingConfigClick()
                                    com.aakash.Xiaomihyperisland.ui.SystemIntegrationId.SYSTEM_UPDATER -> onSystemUpdateConfigClick()
                                    com.aakash.Xiaomihyperisland.ui.SystemIntegrationId.CHARGING -> onChargingConfigClick()
                                    com.aakash.Xiaomihyperisland.ui.SystemIntegrationId.VPN -> onVpnConfigClick()
                                    com.aakash.Xiaomihyperisland.ui.SystemIntegrationId.PRIVACY_INDICATORS -> onPrivacyIndicatorConfigClick()
                                    com.aakash.Xiaomihyperisland.ui.SystemIntegrationId.DEBUGGING -> {}
                                }
                            },
                            onSettingsClick = onSettingsClick,
                            showSettingsButton = false
                        )

                        3 -> com.aakash.Xiaomihyperisland.ui.screens.settings.AdaptiveSettingsScreen(
                            showRootBackButton = false,
                            onExit = { selectedTab = 1 },
                            onDetailVisibilityChange = { settingsHasDetailPane = it }
                        )
                    }

                    // Floating HyperOS Island Capsule Navigation Dock
                    AnimatedVisibility(
                        visible = showBottomDock,
                        enter = slideInVertically { it } + fadeIn(),
                        exit = slideOutVertically { it } + fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        HyperFloatingNavDock(
                            selectedTab = selectedTab,
                            onSelectTab = { selectedTab = it }
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showWidgetPicker,
            enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(220)) + fadeIn(tween(180)),
            exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(200)) + fadeOut(tween(140)),
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
        ) {
            WidgetPickerScreen(
                onBack = { showWidgetPicker = false },
                onWidgetSelected = { newId ->
                    showWidgetPicker = false
                    editingWidgetId = newId
                }
            )
        }

        AnimatedVisibility(
            visible = editingWidgetId != null,
            enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(220)) + fadeIn(tween(180)),
            exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(200)) + fadeOut(tween(140)),
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
        ) {
            if (editingWidgetId != null) {
                WidgetConfigScreen(
                    widgetId = editingWidgetId!!,
                    onBack = { editingWidgetId = null }
                )
            }
        }
    }
}

@Composable
private fun HyperFloatingNavDock(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit
) {
    val colors = HyperUiTheme.colors
    Surface(
        shape = RoundedCornerShape(30.dp),
        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.96f),
        border = BorderStroke(
            width = 1.dp,
            color = colors.divider.copy(alpha = if (colors.isDark) 0.7f else 0.9f)
        ),
        shadowElevation = 10.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HyperDockItem(
                label = stringResource(R.string.design),
                icon = HyperIcons.DesignStudio,
                selectedIcon = HyperIcons.DesignStudioFilled,
                selected = selectedTab == 0,
                accentColor = colors.purple,
                onClick = { onSelectTab(0) },
                modifier = Modifier.weight(1f)
            )
            HyperDockItem(
                label = stringResource(R.string.tab_active),
                icon = HyperIcons.BridgeActive,
                selectedIcon = HyperIcons.BridgeActiveFilled,
                selected = selectedTab == 1,
                accentColor = colors.blue,
                onClick = { onSelectTab(1) },
                modifier = Modifier.weight(1f)
            )
            HyperDockItem(
                label = stringResource(R.string.tab_library),
                icon = HyperIcons.AppLibrary,
                selectedIcon = HyperIcons.AppLibraryFilled,
                selected = selectedTab == 2,
                accentColor = colors.teal,
                onClick = { onSelectTab(2) },
                modifier = Modifier.weight(1f)
            )
            HyperDockItem(
                label = stringResource(R.string.settings),
                icon = HyperIcons.SettingsGear,
                selectedIcon = HyperIcons.SettingsGearFilled,
                selected = selectedTab == 3,
                accentColor = colors.xiaomiOrange,
                onClick = { onSelectTab(3) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun HyperDockItem(
    label: String,
    icon: ImageVector,
    selectedIcon: ImageVector,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.14f) else Color.Transparent,
        animationSpec = tween(180),
        label = "DockBg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(180),
        label = "DockFg"
    )

    Box(
        modifier = modifier
            .height(58.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(bgColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (selected) selectedIcon else icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(21.dp)
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
