package com.aakash.Xiaomihyperisland.ui.screens.design

import android.annotation.SuppressLint
import android.graphics.BitmapFactory
import android.graphics.drawable.Drawable
import android.widget.Toast
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.lerp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.carousel.HorizontalCenteredHeroCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.data.AppPreferences
import com.aakash.Xiaomihyperisland.data.theme.ThemeRepository
import com.aakash.Xiaomihyperisland.data.widget.WidgetManager
import com.aakash.Xiaomihyperisland.models.theme.CallModule
import com.aakash.Xiaomihyperisland.models.theme.GlobalConfig
import com.aakash.Xiaomihyperisland.models.theme.HyperTheme
import com.aakash.Xiaomihyperisland.models.theme.ResourceType
import com.aakash.Xiaomihyperisland.models.theme.ThemeMetadata
import com.aakash.Xiaomihyperisland.ui.components.HyperAppLogo
import com.aakash.Xiaomihyperisland.ui.components.HyperHeaderActionButton
import com.aakash.Xiaomihyperisland.ui.components.HyperMotion
import com.aakash.Xiaomihyperisland.ui.components.HyperThemeGradientBackground
import com.aakash.Xiaomihyperisland.ui.components.hyperBouncePress
import com.aakash.Xiaomihyperisland.ui.components.rememberHyperFlingBehavior
import com.aakash.Xiaomihyperisland.ui.components.splashLogoTarget
import com.aakash.Xiaomihyperisland.ui.theme.HyperIconBadge
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme
import com.aakash.Xiaomihyperisland.ui.theme.LocalHyperHaptics
import com.aakash.Xiaomihyperisland.util.DocumentationUrls
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

enum class DesignSection {
    THEMES,
    WIDGETS,
    DESIGNS,
    TRANSLATORS
}

private val SIDE_BY_SIDE_DETAIL_MIN_WIDTH = 720.dp

// --- 1. STATEFUL COMPOSABLE (Logic Layer) ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DesignScreen(
    onNavigateToWidgets: () -> Unit,
    onNavigateToThemes: () -> Unit,
    onEditTheme: (String) -> Unit,
    onNavigateToDesigns: () -> Unit = {},
    onNavigateToTranslators: () -> Unit = {},
    onCreateTranslator: () -> Unit = {},
    onCreateCustomDesign: () -> Unit = {},
    onLaunchPicker: () -> Unit,
    onSettingsClick: () -> Unit = {},
    showSettingsButton: Boolean = false,
    selectedSection: DesignSection? = null,
    detailContent: (@Composable () -> Unit)? = null
) {
    val context = LocalContext.current
    val preferences = remember { AppPreferences(context.applicationContext) }
    val themeRepo = remember { ThemeRepository(context.applicationContext) }
    val translatorViewModel: com.aakash.Xiaomihyperisland.ui.screens.translators.TranslatorViewModel =
        androidx.lifecycle.viewmodel.compose.viewModel()

    val activeThemeId by preferences.activeThemeIdFlow.collectAsState(initial = null)
    val savedWidgetIds by preferences.savedWidgetIdsFlow.collectAsState(initial = emptyList())
    val allTranslators by translatorViewModel.allTranslators.collectAsState()

    var availableThemes by remember { mutableStateOf<List<HyperTheme>>(emptyList()) }
    var widgetIcons by remember { mutableStateOf<List<Drawable>>(emptyList()) }
    var themeIcons by remember { mutableStateOf<Map<String, ImageBitmap?>>(emptyMap()) }

    var showBottomSheet by remember { mutableStateOf(false) }
    var showAddDesign by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    val designs = allTranslators.filter {
        it.presentation.mode == com.aakash.Xiaomihyperisland.models.translator.PresentationMode.TEMPLATE ||
            it.presentation.mode == com.aakash.Xiaomihyperisland.models.translator.PresentationMode.WIDGET
    }

    LaunchedEffect(Unit) {
        val themes = themeRepo.getAvailableThemes()
        availableThemes = themes

        withContext(Dispatchers.IO) {
            val iconMap = mutableMapOf<String, ImageBitmap?>()
            themes.forEach { theme ->
                val iconRes = theme.meta.customIcon
                if (iconRes != null && iconRes.type == ResourceType.LOCAL_FILE) {
                    try {
                        val file = File(themeRepo.getThemesDir(), "${theme.id}/${iconRes.value}")
                        if (file.exists()) {
                            val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                            if (bitmap != null) {
                                iconMap[theme.id] = bitmap.asImageBitmap()
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
            themeIcons = iconMap
        }
    }

    LaunchedEffect(savedWidgetIds) {
        if (savedWidgetIds.isNotEmpty()) {
            withContext(Dispatchers.IO) {
                val icons = savedWidgetIds.take(5).mapNotNull { id ->
                    val info = WidgetManager.getWidgetInfo(context, id)
                    try {
                        val pkg = info?.provider?.packageName
                        if (pkg != null) context.packageManager.getApplicationIcon(pkg) else null
                    } catch (_: Exception) {
                        null
                    }
                }
                widgetIcons = icons
            }
        } else {
            widgetIcons = emptyList()
        }
    }

    DesignScreenContent(
        activeThemeId = activeThemeId,
        availableThemes = availableThemes,
        savedWidgetCount = savedWidgetIds.size,
        translators = allTranslators,
        designs = designs,
        onAddDesign = { showAddDesign = true },
        onNavigateToDesigns = onNavigateToDesigns,
        onNavigateToWidgets = onNavigateToWidgets,
        onNavigateToThemes = onNavigateToThemes,
        onEditTheme = onEditTheme,
        onNavigateToTranslators = onNavigateToTranslators,
        onCreateTranslator = onCreateTranslator,
        onFabClick = { showBottomSheet = true },
        onSettingsClick = onSettingsClick,
        showSettingsButton = showSettingsButton,
        selectedSection = selectedSection,
        detailContent = detailContent
    )

    if (showAddDesign) {
        AddDesignFlow(
            onDismiss = { showAddDesign = false },
            onDesignCreated = { design ->
                showAddDesign = false
                translatorViewModel.saveTranslator(design)
                Toast.makeText(context, R.string.design_design_created, Toast.LENGTH_SHORT).show()
            },
            onCustomDesign = {
                showAddDesign = false
                onCreateCustomDesign()
            }
        )
    }

    if (showBottomSheet) {
        val colors = HyperUiTheme.colors
        ModalBottomSheet(
            onDismissRequest = { showBottomSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(top = 8.dp, bottom = 40.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HyperIconBadge(
                        icon = HyperIcons.SmartSpark,
                        tint = colors.xiaomiOrange,
                        size = 46.dp,
                        iconSize = 24.dp,
                        cornerRadius = 15.dp
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.design_add_sheet_title),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.design_add_sheet_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider(color = colors.divider.copy(alpha = 0.6f))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AddIslandOptionCard(
                        title = stringResource(R.string.custom_design_title),
                        description = stringResource(R.string.design_add_opt_design_desc),
                        icon = HyperIcons.DesignStudio,
                        accentColor = colors.xiaomiOrange,
                        onClick = {
                            showBottomSheet = false
                            showAddDesign = true
                        }
                    )

                    AddIslandOptionCard(
                        title = stringResource(R.string.design_add_opt_widget_title),
                        description = stringResource(R.string.design_add_opt_widget_desc),
                        icon = HyperIcons.WidgetBlocks,
                        accentColor = colors.blue,
                        onClick = {
                            showBottomSheet = false
                            onLaunchPicker()
                        }
                    )

                    AddIslandOptionCard(
                        title = stringResource(R.string.design_add_opt_theme_title),
                        description = stringResource(R.string.design_add_opt_theme_desc),
                        icon = HyperIcons.ThemePalette,
                        accentColor = colors.purple,
                        onClick = {
                            showBottomSheet = false
                            onNavigateToThemes()
                        }
                    )

                    AddIslandOptionCard(
                        title = stringResource(R.string.design_add_opt_translator_title),
                        description = stringResource(R.string.design_add_opt_translator_desc),
                        icon = HyperIcons.TranslatorRules,
                        accentColor = colors.teal,
                        onClick = {
                            showBottomSheet = false
                            onCreateTranslator()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AddIslandOptionCard(
    title: String,
    description: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit
) {
    val colors = HyperUiTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    Card(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(0.8.dp, colors.divider.copy(alpha = if (colors.isDark) 0.55f else 0.75f)),
        modifier = Modifier
            .fillMaxWidth()
            .hyperBouncePress(interactionSource, pressedScale = 0.96f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HyperIconBadge(
                icon = icon,
                tint = accentColor,
                size = 46.dp,
                iconSize = 22.dp,
                cornerRadius = 14.dp
            )

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.width(8.dp))

            Icon(
                imageVector = HyperIcons.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

// --- 2. STATELESS COMPOSABLE (UI Layer - Previewable) ---
@Composable
fun DesignScreenContent(
    activeThemeId: String?,
    availableThemes: List<HyperTheme>,
    savedWidgetCount: Int,
    translators: List<com.aakash.Xiaomihyperisland.models.translator.CustomTranslator> = emptyList(),
    designs: List<com.aakash.Xiaomihyperisland.models.translator.CustomTranslator> = emptyList(),
    onAddDesign: () -> Unit = {},
    onNavigateToDesigns: () -> Unit = {},
    onNavigateToWidgets: () -> Unit,
    onNavigateToThemes: () -> Unit,
    onEditTheme: (String) -> Unit,
    onNavigateToTranslators: () -> Unit = {},
    onCreateTranslator: () -> Unit = {},
    onFabClick: () -> Unit,
    onSettingsClick: () -> Unit = {},
    showSettingsButton: Boolean = false,
    selectedSection: DesignSection? = null,
    detailContent: (@Composable () -> Unit)? = null
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 600.dp
        val canShowSideBySideDetail = maxWidth >= SIDE_BY_SIDE_DETAIL_MIN_WIDTH
        val useMultiColumnHero = maxWidth >= 840.dp
        val hasDetailPane = selectedSection != null && detailContent != null

        if (isExpanded) {
            val detailProgress by animateFloatAsState(
                targetValue = if (hasDetailPane) 1f else 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "DesignDetailProgress"
            )

            val horizPad = lerp(0.dp, 20.dp, detailProgress)
            val vertPad = lerp(0.dp, 12.dp, detailProgress)
            val innerAvailableWidth = (maxWidth - horizPad * 2).coerceAtLeast(320.dp)
            val splitGap = 20.dp
            val targetLeftSplitWidth = (innerAvailableWidth - splitGap) * 0.46f
            val targetRightSplitWidth = (innerAvailableWidth - splitGap) * 0.54f

            val currentLeftWidth = if (canShowSideBySideDetail) {
                lerp(innerAvailableWidth, targetLeftSplitWidth, detailProgress)
            } else {
                innerAvailableWidth
            }
            val currentGapWidth = if (canShowSideBySideDetail) {
                lerp(0.dp, splitGap, detailProgress)
            } else {
                0.dp
            }
            val currentRightBoxWidth = if (canShowSideBySideDetail) {
                (innerAvailableWidth - currentLeftWidth - currentGapWidth).coerceAtLeast(0.dp)
            } else {
                innerAvailableWidth
            }

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.statusBars,
                floatingActionButton = {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = !hasDetailPane,
                        enter = androidx.compose.animation.scaleIn(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        ) + androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(180)),
                        exit = androidx.compose.animation.scaleOut(
                            animationSpec = androidx.compose.animation.core.tween(150)
                        ) + androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(150))
                    ) {
                        val fabInteraction = remember { MutableInteractionSource() }
                        FloatingActionButton(
                            onClick = onFabClick,
                            interactionSource = fabInteraction,
                            shape = RoundedCornerShape(18.dp),
                            containerColor = HyperUiTheme.colors.xiaomiOrange,
                            contentColor = Color.White,
                            modifier = Modifier.hyperBouncePress(fabInteraction, pressedScale = 0.91f)
                        ) {
                            Icon(HyperIcons.Add, contentDescription = stringResource(R.string.design_add_design))
                        }
                    }
                }
            ) { padding ->
                Box(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                        .padding(horizontal = horizPad, vertical = vertPad)
                ) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        // Persistent Left / Main Overview Pane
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
                                    }
                                    .verticalScroll(
                                        rememberScrollState(),
                                        flingBehavior = rememberHyperFlingBehavior()
                                    ),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            horizontal = if (hasDetailPane) 4.dp else 16.dp,
                                            vertical = if (hasDetailPane) 0.dp else 12.dp
                                        ),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        HyperAppLogo(
                                            size = 34.dp,
                                            cornerRadius = 10.dp,
                                            contentDescription = null,
                                            modifier = Modifier.splashLogoTarget(cornerRadiusDp = 10f)
                                        )
                                        Text(
                                            text = stringResource(R.string.app_name),
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    if (showSettingsButton) {
                                        HyperHeaderActionButton(
                                            icon = HyperIcons.SettingsGear,
                                            contentDescription = stringResource(R.string.settings),
                                            onClick = onSettingsClick
                                        )
                                    }
                                }

                                HeroSection(useMultiColumnRow = useMultiColumnHero && !hasDetailPane)

                                DesignVariantBento(
                                    modifier = Modifier.fillMaxWidth(),
                                    availableThemes = availableThemes,
                                    activeThemeId = activeThemeId,
                                    savedWidgetCount = savedWidgetCount,
                                    designs = designs,
                                    translators = translators,
                                    useSingleRowBento = canShowSideBySideDetail && !hasDetailPane,
                                    useSplitBottomSection = !hasDetailPane,
                                    selectedSection = selectedSection,
                                    onNavigateToThemes = onNavigateToThemes,
                                    onCreateTheme = { onEditTheme("") },
                                    onNavigateToWidgets = onNavigateToWidgets,
                                    onAddWidget = onFabClick,
                                    onNavigateToDesigns = onNavigateToDesigns,
                                    onAddDesign = onAddDesign,
                                    onNavigateToTranslators = onNavigateToTranslators,
                                    onCreateTranslator = onCreateTranslator
                                )
                            }
                        }

                        if (canShowSideBySideDetail && detailProgress > 0.001f) {
                            Spacer(modifier = Modifier.width(currentGapWidth))

                            // Synchronized Single-Stage Detail Panel (Right side on >= 720.dp)
                            Box(
                                modifier = Modifier
                                    .width(currentRightBoxWidth)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(28.dp)),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .requiredWidth(targetRightSplitWidth)
                                        .fillMaxHeight()
                                        .graphicsLayer {
                                            alpha = detailProgress
                                            translationX = (1f - detailProgress) * 48.dp.toPx()
                                        },
                                    shape = RoundedCornerShape(28.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow
                                ) {
                                    detailContent?.invoke()
                                }
                            }
                        }
                    }

                    // Full-width Detail Panel overlay for narrower screens (< 720.dp)
                    if (!canShowSideBySideDetail && detailProgress > 0.001f) {
                        Surface(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    alpha = detailProgress
                                    translationX = (1f - detailProgress) * size.width * 0.2f
                                }
                                .clip(RoundedCornerShape(28.dp)),
                            shape = RoundedCornerShape(28.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            detailContent?.invoke()
                        }
                    }
                }
            }
        } else {
            // PHONE COMPACT LAYOUT
            val colors = HyperUiTheme.colors
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.statusBars,
                topBar = {
                    TopAppBar(
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                HyperAppLogo(
                                    size = 34.dp,
                                    cornerRadius = 10.dp,
                                    contentDescription = null,
                                    modifier = Modifier.splashLogoTarget(cornerRadiusDp = 10f)
                                )
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        actions = {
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
                },
                floatingActionButton = {
                    val fabInteraction = remember { MutableInteractionSource() }
                    FloatingActionButton(
                        onClick = onFabClick,
                        interactionSource = fabInteraction,
                        shape = RoundedCornerShape(18.dp),
                        containerColor = colors.xiaomiOrange,
                        contentColor = Color.White,
                        modifier = Modifier
                            .navigationBarsPadding()
                            .padding(bottom = 78.dp)
                            .hyperBouncePress(fabInteraction, pressedScale = 0.91f)
                    ) {
                        Icon(HyperIcons.Add, contentDescription = stringResource(R.string.design_add_design))
                    }
                }
            ) { padding ->
                Column(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                        .verticalScroll(
                            rememberScrollState(),
                            flingBehavior = rememberHyperFlingBehavior()
                        )
                ) {
                    HeroSection(useMultiColumnRow = false)

                    Spacer(Modifier.height(16.dp))

                    DesignVariantBento(
                        modifier = Modifier.fillMaxWidth(),
                        availableThemes = availableThemes,
                        activeThemeId = activeThemeId,
                        savedWidgetCount = savedWidgetCount,
                        designs = designs,
                        translators = translators,
                        useSingleRowBento = false,
                        useSplitBottomSection = false,
                        bottomContentPadding = 160.dp,
                        selectedSection = selectedSection,
                        onNavigateToThemes = onNavigateToThemes,
                        onCreateTheme = { onEditTheme("") },
                        onNavigateToWidgets = onNavigateToWidgets,
                        onAddWidget = onFabClick,
                        onNavigateToDesigns = onNavigateToDesigns,
                        onAddDesign = onAddDesign,
                        onNavigateToTranslators = onNavigateToTranslators,
                        onCreateTranslator = onCreateTranslator
                    )
                }
            }
        }
    }
}

// --- SECTIONS ---

@Composable
fun HeroSection(useMultiColumnRow: Boolean = false) {
    val uriHandler = LocalUriHandler.current
    val colors = HyperUiTheme.colors
    val items = listOf(
        HeroItem(
            title = stringResource(R.string.design_hero_customization_title),
            subtitle = stringResource(R.string.design_hero_customization_subtitle),
            color = colors.green,
            icon = HyperIcons.Tune,
            useBannerArt = true
        ) {
            uriHandler.openUri(DocumentationUrls.CUSTOMIZATION_DOCS)
        },
        HeroItem(
            title = stringResource(R.string.design_hero_pro_title),
            subtitle = stringResource(R.string.design_hero_pro_subtitle),
            color = colors.blue,
            icon = HyperIcons.ThemePalette,
            useBannerArt = false
        ) {
            uriHandler.openUri(DocumentationUrls.THEME_CREATOR_DOCS)
        },
        HeroItem(
            title = stringResource(R.string.design_hero_community_title),
            subtitle = stringResource(R.string.design_hero_community_subtitle),
            color = colors.purple,
            icon = HyperIcons.SmartSpark,
            useBannerArt = false
        ) {
            uriHandler.openUri("https://github.com/D4vidDf/HyperBridge/discussions")
        }
    )

    if (useMultiColumnRow) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items.forEach { item ->
                HeroCard(
                    item = item,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(26.dp))
                )
            }
        }
    } else {
        val itemCount = items.size
        val state = rememberCarouselState(itemCount = remember(itemCount) { { itemCount } })

        HorizontalCenteredHeroCarousel(
            modifier = Modifier.fillMaxWidth(),
            state = state,
            itemSpacing = 10.dp,
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) { i ->
            val item = items[i]
            HeroCard(
                item,
                Modifier.maskClip(RoundedCornerShape(26.dp))
            )
        }
    }
}


// --- BENTO GRID LAYOUT ---

@Composable
fun DesignVariantBento(
    modifier: Modifier = Modifier,
    availableThemes: List<HyperTheme>,
    activeThemeId: String?,
    savedWidgetCount: Int,
    designs: List<com.aakash.Xiaomihyperisland.models.translator.CustomTranslator>,
    translators: List<com.aakash.Xiaomihyperisland.models.translator.CustomTranslator>,
    useSingleRowBento: Boolean = false,
    useSplitBottomSection: Boolean = false,
    bottomContentPadding: androidx.compose.ui.unit.Dp = 48.dp,
    selectedSection: DesignSection? = null,
    onNavigateToThemes: () -> Unit,
    onCreateTheme: () -> Unit,
    onNavigateToWidgets: () -> Unit,
    onAddWidget: () -> Unit,
    onNavigateToDesigns: () -> Unit,
    onAddDesign: () -> Unit,
    onNavigateToTranslators: () -> Unit,
    onCreateTranslator: () -> Unit
) {
    val colors = HyperUiTheme.colors
    val activeThemeName = availableThemes.find { it.id == activeThemeId }?.meta?.name
    val activeDesignsCount = designs.count { it.isEnabled }
    val activeTranslatorsCount = translators.count { it.isEnabled }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = bottomContentPadding),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            if (useSingleRowBento) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BentoCell(
                        modifier = Modifier.weight(1f),
                        title = stringResource(R.string.design_section_themes),
                        status = activeThemeName ?: stringResource(R.string.design_card_themes_active_default),
                        icon = HyperIcons.ThemePalette,
                        accentColor = colors.purple,
                        isSelected = selectedSection == DesignSection.THEMES,
                        onCardClick = onNavigateToThemes,
                        onActionClick = onCreateTheme
                    )

                    BentoCell(
                        modifier = Modifier.weight(1f),
                        title = stringResource(R.string.design_section_widgets),
                        status = if (savedWidgetCount > 0) stringResource(R.string.design_card_widgets_saved, savedWidgetCount) else stringResource(R.string.design_card_widgets_empty),
                        icon = HyperIcons.WidgetBlocks,
                        accentColor = colors.blue,
                        isSelected = selectedSection == DesignSection.WIDGETS,
                        onCardClick = onNavigateToWidgets,
                        onActionClick = onAddWidget
                    )

                    BentoCell(
                        modifier = Modifier.weight(1f),
                        title = stringResource(R.string.design_section_designs),
                        status = stringResource(R.string.design_status_active, activeDesignsCount),
                        icon = HyperIcons.DesignStudio,
                        accentColor = colors.xiaomiOrange,
                        isSelected = selectedSection == DesignSection.DESIGNS,
                        onCardClick = onNavigateToDesigns,
                        onActionClick = onAddDesign
                    )

                    BentoCell(
                        modifier = Modifier.weight(1f),
                        title = stringResource(R.string.design_section_translators),
                        status = stringResource(R.string.design_status_active, activeTranslatorsCount),
                        icon = HyperIcons.TranslatorRules,
                        accentColor = colors.teal,
                        isSelected = selectedSection == DesignSection.TRANSLATORS,
                        onCardClick = onNavigateToTranslators,
                        onActionClick = onCreateTranslator
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BentoCell(
                        modifier = Modifier.weight(1f),
                        title = stringResource(R.string.design_section_themes),
                        status = activeThemeName ?: stringResource(R.string.design_card_themes_active_default),
                        icon = HyperIcons.ThemePalette,
                        accentColor = colors.purple,
                        isSelected = selectedSection == DesignSection.THEMES,
                        onCardClick = onNavigateToThemes,
                        onActionClick = onCreateTheme
                    )

                    BentoCell(
                        modifier = Modifier.weight(1f),
                        title = stringResource(R.string.design_section_widgets),
                        status = if (savedWidgetCount > 0) stringResource(R.string.design_card_widgets_saved, savedWidgetCount) else stringResource(R.string.design_card_widgets_empty),
                        icon = HyperIcons.WidgetBlocks,
                        accentColor = colors.blue,
                        isSelected = selectedSection == DesignSection.WIDGETS,
                        onCardClick = onNavigateToWidgets,
                        onActionClick = onAddWidget
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BentoCell(
                        modifier = Modifier.weight(1f),
                        title = stringResource(R.string.design_section_designs),
                        status = stringResource(R.string.design_status_active, activeDesignsCount),
                        icon = HyperIcons.DesignStudio,
                        accentColor = colors.xiaomiOrange,
                        isSelected = selectedSection == DesignSection.DESIGNS,
                        onCardClick = onNavigateToDesigns,
                        onActionClick = onAddDesign
                    )

                    BentoCell(
                        modifier = Modifier.weight(1f),
                        title = stringResource(R.string.design_section_translators),
                        status = stringResource(R.string.design_status_active, activeTranslatorsCount),
                        icon = HyperIcons.TranslatorRules,
                        accentColor = colors.teal,
                        isSelected = selectedSection == DesignSection.TRANSLATORS,
                        onCardClick = onNavigateToTranslators,
                        onActionClick = onCreateTranslator
                    )
                }
            }

            FeaturedSection()
        }
    }
}

data class FeaturedCarouselItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accentColor: Color,
    val onClick: () -> Unit
)

@Composable
private fun FeaturedSection(
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current
    val colors = HyperUiTheme.colors
    val featuredItems = listOf(
        FeaturedCarouselItem(
            title = stringResource(R.string.design_featured_showcase_title),
            subtitle = stringResource(R.string.design_featured_showcase_subtitle),
            icon = HyperIcons.SmartSpark,
            accentColor = colors.xiaomiOrange,
            onClick = { uriHandler.openUri(DocumentationUrls.SHOWCASE) }
        ),
        FeaturedCarouselItem(
            title = stringResource(R.string.design_featured_themes_title),
            subtitle = stringResource(R.string.design_featured_themes_subtitle),
            icon = HyperIcons.ThemePalette,
            accentColor = colors.purple,
            onClick = { uriHandler.openUri(DocumentationUrls.SHOWCASE_THEMES) }
        ),
        FeaturedCarouselItem(
            title = stringResource(R.string.design_featured_designs_title),
            subtitle = stringResource(R.string.design_featured_designs_subtitle),
            icon = HyperIcons.DesignStudio,
            accentColor = colors.blue,
            onClick = { uriHandler.openUri(DocumentationUrls.SHOWCASE_DESIGNS) }
        ),
        FeaturedCarouselItem(
            title = stringResource(R.string.design_featured_translators_title),
            subtitle = stringResource(R.string.design_featured_translators_subtitle),
            icon = HyperIcons.TranslatorRules,
            accentColor = colors.teal,
            onClick = { uriHandler.openUri(DocumentationUrls.SHOWCASE_TRANSLATORS) }
        ),
        FeaturedCarouselItem(
            title = stringResource(R.string.design_featured_schemes_title),
            subtitle = stringResource(R.string.design_featured_schemes_subtitle),
            icon = HyperIcons.IslandPillFilled,
            accentColor = colors.green,
            onClick = { uriHandler.openUri(DocumentationUrls.SHOWCASE_SCHEMES) }
        )
    )

    val featuredCount = featuredItems.size
    val carouselState = rememberCarouselState(itemCount = remember(featuredCount) { { featuredCount } })

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(R.string.design_section_featured),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        HorizontalCenteredHeroCarousel(
            modifier = Modifier.fillMaxWidth(),
            state = carouselState,
            itemSpacing = 10.dp,
            contentPadding = PaddingValues(horizontal = 0.dp)
        ) { page ->
            val item = featuredItems[page]
            val cardInteraction = remember { MutableInteractionSource() }
            Card(
                onClick = item.onClick,
                interactionSource = cardInteraction,
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(0.8.dp, item.accentColor.copy(alpha = 0.3f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
                    .maskClip(RoundedCornerShape(24.dp))
                    .hyperBouncePress(cardInteraction, pressedScale = 0.96f)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    item.accentColor.copy(alpha = 0.14f),
                                    Color.Transparent
                                )
                            )
                        )
                        .padding(16.dp)
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = item.accentColor.copy(alpha = 0.14f),
                        modifier = Modifier
                            .size(82.dp)
                            .align(Alignment.BottomEnd)
                            .offset(x = 12.dp, y = 12.dp)
                    )

                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HyperIconBadge(
                                icon = item.icon,
                                tint = item.accentColor,
                                size = 38.dp,
                                iconSize = 19.dp,
                                cornerRadius = 12.dp
                            )

                            Icon(
                                imageVector = HyperIcons.OpenExternal,
                                contentDescription = null,
                                tint = item.accentColor.copy(alpha = 0.75f),
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Column {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = item.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BentoCell(
    modifier: Modifier = Modifier,
    title: String,
    status: String,
    icon: ImageVector,
    accentColor: Color,
    isSelected: Boolean = false,
    onCardClick: () -> Unit,
    onActionClick: () -> Unit
) {
    val colors = HyperUiTheme.colors
    val cardInteraction = remember { MutableInteractionSource() }
    val chipInteraction = remember { MutableInteractionSource() }
    val selectedScale by animateFloatAsState(
        targetValue = if (isSelected) 1.02f else 1f,
        animationSpec = HyperMotion.BounceSpring,
        label = "BentoSelectScale"
    )
    Card(
        onClick = onCardClick,
        interactionSource = cardInteraction,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                accentColor.copy(alpha = if (colors.isDark) 0.2f else 0.12f)
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            }
        ),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 0.8.dp,
            color = if (isSelected) accentColor else colors.divider.copy(alpha = if (colors.isDark) 0.55f else 0.75f)
        ),
        modifier = modifier
            .height(166.dp)
            .graphicsLayer {
                scaleX = selectedScale
                scaleY = selectedScale
            }
            .hyperBouncePress(cardInteraction, pressedScale = 0.95f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    HyperIconBadge(
                        icon = icon,
                        tint = accentColor,
                        size = 40.dp,
                        iconSize = 20.dp,
                        cornerRadius = 13.dp
                    )

                    Surface(
                        modifier = Modifier
                            .size(34.dp)
                            .hyperBouncePress(chipInteraction, pressedScale = 0.88f),
                        shape = RoundedCornerShape(11.dp),
                        color = accentColor.copy(alpha = 0.14f),
                        border = BorderStroke(0.8.dp, accentColor.copy(alpha = 0.25f)),
                        interactionSource = chipInteraction,
                        onClick = onActionClick
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = HyperIcons.Add,
                                contentDescription = title,
                                modifier = Modifier.size(16.dp),
                                tint = accentColor
                            )
                        }
                    }
                }

                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = status,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

// --- CARDS & COMPONENTS ---

data class HeroItem(
    val title: String,
    val subtitle: String,
    val color: Color,
    val icon: ImageVector = HyperIcons.SmartSpark,
    val useBannerArt: Boolean = false,
    val onClick: () -> Unit
)

@Composable
fun HeroCard(item: HeroItem, modifier: Modifier = Modifier) {
    val colors = HyperUiTheme.colors
    val haptics = LocalHyperHaptics.current
    val interactionSource = remember { MutableInteractionSource() }
    Card(
        modifier = modifier
            .height(190.dp)
            .fillMaxWidth()
            .hyperBouncePress(interactionSource, pressedScale = 0.965f),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(0.8.dp, item.color.copy(alpha = 0.35f)),
        interactionSource = interactionSource,
        onClick = {
            haptics.tap()
            item.onClick()
        }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            HyperThemeGradientBackground(
                accentColor = item.color,
                secondaryColor = if (item.useBannerArt) colors.blue else colors.teal,
                tertiaryColor = if (item.useBannerArt) colors.purple else colors.orange,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 24.dp, y = (-20).dp)
                    .size(130.dp)
                    .clip(CircleShape)
                    .background(item.color.copy(alpha = if (item.useBannerArt) 0.18f else 0.15f))
            )
            Icon(
                imageVector = item.icon,
                contentDescription = null,
                tint = item.color.copy(alpha = if (item.useBannerArt) 0.28f else 0.22f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(18.dp)
                    .size(44.dp)
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (colors.isDark) {
                        item.color.copy(alpha = 0.22f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.88f)
                    },
                    border = BorderStroke(0.7.dp, item.color.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = item.color,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "HYPERSTUDIO",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (colors.isDark) item.color else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// --- 3. PREVIEWS ---

@SuppressLint("UseKtx")
@Preview(showBackground = true)
@Composable
private fun DesignScreenPreview() {
    val mockThemes = listOf(
        HyperTheme(
            id = "1",
            meta = ThemeMetadata("Neon City", "David", 1),
            global = GlobalConfig(
                highlightColor = "#00FF00",
                backgroundColor = "#000000",
                textColor = "#FFFFFF",
                useAppColors = false,
                iconShapeId = "circle",
                iconPaddingPercent = 10
            ),
            callConfig = CallModule(null, null, "#00FF00", "#FF0000")
        ),
        HyperTheme(
            id = "2",
            meta = ThemeMetadata("Sunset", "Alice", 1),
            global = GlobalConfig(
                highlightColor = "#FF5722",
                backgroundColor = "#202124",
                textColor = "#FFFFFF",
                useAppColors = false,
                iconShapeId = "square",
                iconPaddingPercent = 15
            ),
            callConfig = CallModule(null, null, "#00FF00", "#FF0000")
        )
    )

    HyperUiTheme {
        DesignScreenContent(
            activeThemeId = "1",
            availableThemes = mockThemes,
            savedWidgetCount = 2,
            onNavigateToWidgets = {},
            onNavigateToThemes = {},
            onEditTheme = {},
            onFabClick = {},
            onSettingsClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DesignScreenEmptyPreview() {
    HyperUiTheme {
        DesignScreenContent(
            activeThemeId = null,
            availableThemes = emptyList(),
            savedWidgetCount = 0,
            onNavigateToWidgets = {},
            onNavigateToThemes = {},
            onEditTheme = {},
            onFabClick = {},
            onSettingsClick = {}
        )
    }
}

@Preview(name = "Bento Grid", showBackground = true)
@Composable
private fun DesignVariantBentoPreview() {
    val mockThemes = listOf(
        HyperTheme(
            id = "1",
            meta = ThemeMetadata("Sunset Glow", "Alice", 1),
            global = GlobalConfig(highlightColor = "#FF5722", backgroundColor = "#202124", textColor = "#FFFFFF", useAppColors = false, iconShapeId = "square", iconPaddingPercent = 15),
            callConfig = CallModule(null, null, "#FF5722", "#D32F2F")
        )
    )
    HyperUiTheme {
        DesignVariantBento(
            availableThemes = mockThemes,
            activeThemeId = "1",
            savedWidgetCount = 4,
            designs = emptyList(),
            translators = emptyList(),
            onNavigateToThemes = {},
            onCreateTheme = {},
            onNavigateToWidgets = {},
            onAddWidget = {},
            onNavigateToDesigns = {},
            onAddDesign = {},
            onNavigateToTranslators = {},
            onCreateTranslator = {}
        )
    }
}
