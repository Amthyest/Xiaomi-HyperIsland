package com.aakash.Xiaomihyperisland.ui.screens.home

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.ui.AppListViewModel
import com.aakash.Xiaomihyperisland.ui.components.HyperAppLogo
import com.aakash.Xiaomihyperisland.ui.components.HyperMotion
import com.aakash.Xiaomihyperisland.ui.components.LocalBlurEffectsEnabled
import com.aakash.Xiaomihyperisland.ui.components.rememberPressScale
import com.aakash.Xiaomihyperisland.ui.components.splashLogoTarget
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
import com.aakash.Xiaomihyperisland.ui.theme.LocalHyperHaptics
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt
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
                            HyperAppLogo(
                                size = 40.dp,
                                cornerRadius = 12.dp,
                                contentDescription = stringResource(R.string.app_name),
                                modifier = Modifier.splashLogoTarget(cornerRadiusDp = 12f)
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
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = {
                            HyperMotion.tabTransition(forward = targetState > initialState)
                        },
                        label = "RailTabTransition"
                    ) { currentTab ->
                        when (currentTab) {
                            0 -> {
                                AnimatedContent(
                                    targetState = designRoute,
                                    transitionSpec = {
                                        HyperMotion.pageTransition(forward = targetState.ordinal >= initialState.ordinal)
                                    },
                                    label = "RailDesignRouteTransition"
                                ) { currentRoute ->
                                    when (currentRoute) {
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
                                                    HyperMotion.tabTransition(forward = targetState.ordinal >= initialState.ordinal)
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

            val hazeState = remember { HazeState() }

            Scaffold(
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                containerColor = MaterialTheme.colorScheme.background
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .hazeSource(state = hazeState)
                    ) {
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = {
                            HyperMotion.tabTransition(forward = targetState > initialState)
                        },
                        label = "CompactTabTransition"
                    ) { currentTab ->
                        when (currentTab) {
                            0 -> {
                                AnimatedContent(
                                    targetState = designRoute,
                                    transitionSpec = {
                                        HyperMotion.pageTransition(forward = targetState.ordinal > initialState.ordinal)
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
                    }
                    }

                    // Floating HyperOS Island Capsule Navigation Dock with frosted glass blur
                    AnimatedVisibility(
                        visible = showBottomDock,
                        enter = HyperMotion.bouncyDockEnter(),
                        exit = HyperMotion.bouncyDockExit(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        HyperFloatingNavDock(
                            selectedTab = selectedTab,
                            onSelectTab = { selectedTab = it },
                            hazeState = hazeState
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

@Immutable
private data class HyperDockTab(
    val index: Int,
    val tag: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    val accentColor: Color
)

@Composable
private fun HyperFloatingNavDock(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    hazeState: HazeState
) {
    val colors = HyperUiTheme.colors
    val blurEnabled = LocalBlurEffectsEnabled.current
    val density = LocalDensity.current
    val haptics = LocalHyperHaptics.current
    val scope = rememberCoroutineScope()

    val tabs = listOf(
        HyperDockTab(
            index = 0,
            tag = "design",
            label = stringResource(R.string.design),
            icon = HyperIcons.DesignStudio,
            selectedIcon = HyperIcons.DesignStudioFilled,
            accentColor = colors.purple
        ),
        HyperDockTab(
            index = 1,
            tag = "active",
            label = stringResource(R.string.tab_active),
            icon = HyperIcons.BridgeActive,
            selectedIcon = HyperIcons.BridgeActiveFilled,
            accentColor = colors.blue
        ),
        HyperDockTab(
            index = 2,
            tag = "library",
            label = stringResource(R.string.tab_library),
            icon = HyperIcons.AppLibrary,
            selectedIcon = HyperIcons.AppLibraryFilled,
            accentColor = colors.teal
        ),
        HyperDockTab(
            index = 3,
            tag = "settings",
            label = stringResource(R.string.settings),
            icon = HyperIcons.SettingsGear,
            selectedIcon = HyperIcons.SettingsGearFilled,
            accentColor = colors.xiaomiOrange
        )
    )

    val pillPosition = remember { Animatable(selectedTab.toFloat()) }
    var isDragging by remember { mutableStateOf(false) }
    val currentSelectedTab by rememberUpdatedState(selectedTab)
    val currentOnSelectTab by rememberUpdatedState(onSelectTab)
    val fluidSpring = remember {
        spring<Float>(
            dampingRatio = 0.62f,
            stiffness = 290f
        )
    }

    LaunchedEffect(selectedTab, isDragging) {
        if (!isDragging) {
            pillPosition.animateTo(
                targetValue = selectedTab.toFloat(),
                animationSpec = fluidSpring
            )
        }
    }

    val dockScale by animateFloatAsState(
        targetValue = if (isDragging) 1.016f else 1f,
        animationSpec = spring(
            dampingRatio = 0.65f,
            stiffness = 360f
        ),
        label = "DockBreathScale"
    )

    val dockBorderBrush = Brush.verticalGradient(
        colors = if (colors.isDark) {
            listOf(
                Color.White.copy(alpha = if (blurEnabled) 0.24f else 0.14f),
                colors.divider.copy(alpha = 0.52f)
            )
        } else {
            listOf(
                if (blurEnabled) Color.White.copy(alpha = 0.95f) else colors.divider.copy(alpha = 0.72f),
                colors.divider.copy(alpha = if (blurEnabled) 0.65f else 0.96f)
            )
        }
    )

    val glassSurfaceModifier = if (blurEnabled) {
        val hazeStyle = if (colors.isDark) {
            HazeStyle(
                blurRadius = 30.dp,
                backgroundColor = colors.background,
                tint = HazeTint(colors.surfaceElevated.copy(alpha = 0.72f)),
                noiseFactor = 0.03f
            )
        } else {
            HazeStyle(
                blurRadius = 30.dp,
                backgroundColor = colors.background,
                tint = HazeTint(Color.White.copy(alpha = 0.68f)),
                noiseFactor = 0f
            )
        }
        Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = dockScale
                scaleY = dockScale
            }
            .clip(CircleShape)
            .hazeEffect(state = hazeState, style = hazeStyle)
            .border(BorderStroke(width = 1.dp, brush = dockBorderBrush), shape = CircleShape)
            .testTag("floating_nav_dock")
    } else {
        Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = dockScale
                scaleY = dockScale
            }
            .testTag("floating_nav_dock")
    }

    val dockContent: @Composable () -> Unit = {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            val totalWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
            val slotWidthPx = totalWidthPx / tabs.size.toFloat()

            val currentPos = pillPosition.value.coerceIn(0f, tabs.lastIndex.toFloat())
            val velocityStretch = (abs(pillPosition.velocity) * 0.028f).coerceIn(0f, 0.30f)
            val dragStretch = if (isDragging) 0.08f else 0f
            val stretch = (velocityStretch + dragStretch).coerceIn(0f, 0.34f)

            val pillWidthPx = slotWidthPx * (1f + stretch)
            val centerX = (currentPos + 0.5f) * slotWidthPx
            val pillLeftPx = (centerX - pillWidthPx / 2f)
                .coerceIn(0f, (totalWidthPx - pillWidthPx).coerceAtLeast(0f))
            val pillScaleY = 1f - (stretch * 0.16f)

            val lowIdx = floor(currentPos).toInt().coerceIn(0, tabs.lastIndex)
            val highIdx = ceil(currentPos).toInt().coerceIn(0, tabs.lastIndex)
            val frac = (currentPos - lowIdx).coerceIn(0f, 1f)
            val activePillAccent = lerpColor(
                tabs[lowIdx].accentColor,
                tabs[highIdx].accentColor,
                frac
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(tabs.size, totalWidthPx) {
                        val velocityTracker = VelocityTracker()
                        detectHorizontalDragGestures(
                            onDragStart = {
                                velocityTracker.resetTracking()
                                isDragging = true
                            },
                            onDragEnd = {
                                val velocitySlotsPerSec = (velocityTracker.calculateVelocity().x / slotWidthPx)
                                    .coerceIn(-8f, 8f)
                                val projected = (pillPosition.value + velocitySlotsPerSec * 0.08f)
                                val target = projected
                                    .roundToInt()
                                    .coerceIn(0, tabs.lastIndex)
                                if (target != currentSelectedTab) {
                                    haptics.tap()
                                    currentOnSelectTab(target)
                                }
                                isDragging = false
                                scope.launch {
                                    pillPosition.animateTo(
                                        targetValue = target.toFloat(),
                                        animationSpec = fluidSpring,
                                        initialVelocity = velocitySlotsPerSec
                                    )
                                }
                            },
                            onDragCancel = {
                                isDragging = false
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                velocityTracker.addPosition(change.uptimeMillis, change.position)
                                val nextPos = (pillPosition.value + dragAmount / slotWidthPx)
                                    .coerceIn(0f, tabs.lastIndex.toFloat())
                                scope.launch {
                                    pillPosition.snapTo(nextPos)
                                }
                                val hovered = nextPos.roundToInt().coerceIn(0, tabs.lastIndex)
                                if (hovered != currentSelectedTab) {
                                    haptics.tap()
                                    currentOnSelectTab(hovered)
                                }
                            }
                        )
                    }
            ) {
                // Single continuous liquid-glass sliding & stretching capsule indicator
                val pillFillBrush = Brush.verticalGradient(
                    colors = if (colors.isDark) {
                        listOf(
                            activePillAccent.copy(alpha = 0.28f),
                            activePillAccent.copy(alpha = 0.16f)
                        )
                    } else {
                        listOf(
                            activePillAccent.copy(alpha = 0.19f),
                            activePillAccent.copy(alpha = 0.11f)
                        )
                    }
                )
                val pillRimBrush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (colors.isDark) 0.20f else 0.65f),
                        activePillAccent.copy(alpha = if (colors.isDark) 0.28f else 0.22f)
                    )
                )
                Box(
                    modifier = Modifier
                        .offset { IntOffset(pillLeftPx.roundToInt(), 0) }
                        .width(with(density) { pillWidthPx.toDp() })
                        .height(58.dp)
                        .graphicsLayer { scaleY = pillScaleY }
                        .clip(CircleShape)
                        .background(pillFillBrush)
                        .border(BorderStroke(0.8.dp, pillRimBrush), shape = CircleShape)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEach { tab ->
                        val proximity = (1f - abs(currentPos - tab.index)).coerceIn(0f, 1f)
                        HyperDockItem(
                            tab = tab,
                            proximity = proximity,
                            selected = selectedTab == tab.index,
                            onClick = {
                                haptics.tap()
                                if (selectedTab != tab.index) {
                                    onSelectTab(tab.index)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    if (blurEnabled) {
        Box(modifier = glassSurfaceModifier) {
            dockContent()
        }
    } else {
        Surface(
            shape = CircleShape,
            color = if (colors.isDark) colors.surfaceElevated else Color.White,
            border = BorderStroke(width = 1.dp, brush = dockBorderBrush),
            shadowElevation = 6.dp,
            tonalElevation = 0.dp,
            modifier = glassSurfaceModifier
        ) {
            dockContent()
        }
    }
}

@Composable
private fun HyperDockItem(
    tab: HyperDockTab,
    proximity: Float,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressScale = rememberPressScale(
        interactionSource = interactionSource,
        pressedScale = 0.90f
    )
    val contentColor = lerpColor(
        MaterialTheme.colorScheme.onSurfaceVariant,
        tab.accentColor,
        proximity
    )
    val iconScale = lerp(1f, 1.14f, proximity)
    val iconLiftPx = with(density) { lerp(0f, -1.5.dp.toPx(), proximity) }
    val labelAlpha = lerp(0.76f, 1f, proximity)

    Box(
        modifier = modifier
            .height(58.dp)
            .clip(CircleShape)
            .testTag("nav_tab_${tab.tag}")
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (proximity > 0.5f || selected) tab.selectedIcon else tab.icon,
                contentDescription = tab.label,
                tint = contentColor,
                modifier = Modifier
                    .size(21.dp)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                        translationY = iconLiftPx
                    }
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = tab.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (proximity > 0.5f || selected) FontWeight.Bold else FontWeight.SemiBold,
                color = contentColor.copy(alpha = labelAlpha),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
