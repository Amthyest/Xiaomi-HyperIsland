package com.aakash.Xiaomihyperisland.ui.screens.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.ui.components.ExpressiveSectionTitle
import com.aakash.Xiaomihyperisland.ui.components.HyperAppLogo
import com.aakash.Xiaomihyperisland.ui.components.HyperCoverImage
import com.aakash.Xiaomihyperisland.ui.components.HyperHeaderActionButton
import com.aakash.Xiaomihyperisland.ui.components.rememberHyperFlingBehavior
import com.aakash.Xiaomihyperisland.ui.theme.HyperBridgeTheme
import com.aakash.Xiaomihyperisland.ui.theme.HyperIconBadge
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperMonoTextStyle
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme
import com.aakash.Xiaomihyperisland.ui.theme.LocalHyperHaptics
import com.aakash.Xiaomihyperisland.util.DocumentationUrls
import com.aakash.Xiaomihyperisland.util.parseBold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoScreen(
    onBack: () -> Unit = {},
    onSetupClick: () -> Unit = {},
    onBehaviorClick: () -> Unit = {},
    onAppearanceClick: () -> Unit = {},
    onGlobalSettingsClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onBlocklistClick: () -> Unit = {},
    onBackupClick: () -> Unit = {},
    onBugReportClick: () -> Unit = {},
    onFloatingSetupClick: () -> Unit = {},
    onDiagnosticsClick: () -> Unit = {},
    showBackButton: Boolean = true,
    selectedItemKey: String? = null,
    bottomContentPadding: androidx.compose.ui.unit.Dp = 32.dp,
    scrollToTopTrigger: Int = 0
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val hyperColors = HyperUiTheme.colors
    val scrollState = rememberScrollState()
    val flingBehavior = rememberHyperFlingBehavior()

    LaunchedEffect(scrollToTopTrigger) {
        if (scrollToTopTrigger > 0) {
            scrollState.animateScrollTo(0)
        }
    }

    var showLanguageDialog by remember { mutableStateOf(false) }

    val appVersion = remember {
        try { context.packageManager?.getPackageInfo(context.packageName, 0)?.versionName ?: "1.0.0" }
        catch (_: Throwable) { "1.0.0" }
    }

    Scaffold(
        modifier = if (showBackButton) {
            Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
        } else {
            Modifier
        },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (showBackButton) {
                MediumFlexibleTopAppBar(
                    title = { Text(stringResource(R.string.settings), fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        Box(modifier = Modifier.padding(start = 8.dp)) {
                            HyperHeaderActionButton(
                                icon = HyperIcons.BackArrow,
                                contentDescription = stringResource(R.string.back),
                                onClick = onBack
                            )
                        }
                    },
                    scrollBehavior = scrollBehavior,
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
                    )
                )
            } else {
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
                                text = stringResource(R.string.settings),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState, flingBehavior = flingBehavior)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // --- HYPEROS BRAND HERO HEADER ---
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Black),
                border = BorderStroke(
                    width = 0.8.dp,
                    color = hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.45f else 0.35f)
                )
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    HyperCoverImage(
                        modifier = Modifier.matchParentSize(),
                        contentScale = ContentScale.Crop
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        HyperAppLogo(
                            size = 76.dp,
                            cornerRadius = 22.dp,
                            contentDescription = stringResource(R.string.logo_desc)
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                shadow = Shadow(
                                    color = Color.Black.copy(alpha = 0.55f),
                                    offset = Offset(0f, 2f),
                                    blurRadius = 6f
                                )
                            ),
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.Black.copy(alpha = 0.45f),
                                border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.18f))
                            ) {
                                Text(
                                    text = stringResource(R.string.developer_credit),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.Black.copy(alpha = 0.45f),
                                border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.18f))
                            ) {
                                Text(
                                    text = stringResource(R.string.version_template, appVersion),
                                    style = HyperMonoTextStyle,
                                    color = Color.White.copy(alpha = 0.9f),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // --- CONFIGURATION GROUP ---
            SettingsSection(
                title = stringResource(R.string.group_configuration),
                accentColor = hyperColors.blue,
                selectedKey = selectedItemKey,
                items = listOf(
                    SettingsItemData(HyperIcons.ThemePalette, stringResource(R.string.appearance_title), stringResource(R.string.appearance_subtitle), key = "APPEARANCE", tint = hyperColors.purple, onClick = onAppearanceClick),
                    SettingsItemData(HyperIcons.Tune, stringResource(R.string.global_settings), stringResource(R.string.global_settings_desc), key = "GLOBAL_SETTINGS", tint = hyperColors.blue, onClick = onGlobalSettingsClick),
                    SettingsItemData(HyperIcons.IslandPill, stringResource(R.string.floating_setup_title), stringResource(R.string.floating_setup_settings_subtitle), key = "FLOATING_SETUP", tint = hyperColors.teal, onClick = onFloatingSetupClick),
                    SettingsItemData(HyperIcons.LowPriority, stringResource(R.string.limit_strategy), stringResource(R.string.limit_desc), key = "BEHAVIOR", tint = hyperColors.purple, onClick = onBehaviorClick),
                    SettingsItemData(HyperIcons.BlockOff, stringResource(R.string.blocked_terms), stringResource(R.string.spoiler_subtitle), key = "GLOBAL_BLOCKLIST", tint = hyperColors.alert, onClick = onBlocklistClick),
                    SettingsItemData(HyperIcons.Backup, stringResource(R.string.backup_restore_title), stringResource(R.string.backup_section_title), key = "BACKUP", tint = hyperColors.success, onClick = onBackupClick)
                )
            )

            // --- GUIDES GROUP ---
            SettingsSection(
                title = stringResource(R.string.group_guides),
                accentColor = hyperColors.teal,
                selectedKey = selectedItemKey,
                items = listOf(
                    SettingsItemData(
                        HyperIcons.ShieldCheck,
                        stringResource(R.string.system_setup),
                        stringResource(R.string.system_setup_subtitle),
                        key = "SETUP_HEALTH",
                        tint = hyperColors.success,
                        onClick = onSetupClick
                    ),
                    SettingsItemData(
                        HyperIcons.MenuBook,
                        stringResource(R.string.documentation_title),
                        stringResource(R.string.documentation_subtitle),
                        tint = hyperColors.blue
                    ) {
                        uriHandler.openUri(DocumentationUrls.DOCS)
                    },
                    SettingsItemData(
                        HyperIcons.Diagnostics,
                        stringResource(R.string.diagnostics_title),
                        stringResource(R.string.diagnostics_subtitle),
                        key = "DIAGNOSTICS",
                        tint = hyperColors.teal,
                        onClick = onDiagnosticsClick
                    ),
                    SettingsItemData(
                        HyperIcons.Bug,
                        stringResource(R.string.bug_report_title),
                        stringResource(R.string.bug_report_entry_subtitle),
                        key = "BUG_REPORT",
                        tint = hyperColors.orange,
                        onClick = onBugReportClick
                    )
                )
            )

            // --- ABOUT GROUP ---
            SettingsSection(
                title = stringResource(R.string.group_about),
                accentColor = hyperColors.purple,
                selectedKey = selectedItemKey,
                items = listOf(
                    SettingsItemData(HyperIcons.Globe, stringResource(R.string.language), stringResource(R.string.language_desc), tint = hyperColors.blue) { showLanguageDialog = true },
                    SettingsItemData(HyperIcons.History, stringResource(R.string.version_history), "0.1.0 - $appVersion", key = "HISTORY", tint = hyperColors.purple, onClick = onHistoryClick)
                )
            )

            // --- SPECIAL THANKS ---
            SettingsSection(
                title = stringResource(R.string.special_thanks_section),
                accentColor = hyperColors.orange,
                selectedKey = selectedItemKey,
                items = listOf(
                    SettingsItemData(
                        icon = HyperIcons.Favorite,
                        title = stringResource(R.string.special_thanks_hyprbridge_title),
                        subtitle = stringResource(R.string.special_thanks_hyprbridge_desc),
                        key = "SPECIAL_THANKS_HYPRBRIDGE",
                        tint = hyperColors.orange,
                        trailingIcon = HyperIcons.OpenExternal,
                        onClick = { uriHandler.openUri("https://github.com/D4vidDf/HyperBridge") }
                    )
                )
            )

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = stringResource(R.string.footer_made_with_love).parseBold(),
                style = MaterialTheme.typography.labelMedium,
                color = hyperColors.secondaryText
            )
            Spacer(modifier = Modifier.height(bottomContentPadding))
        }
    }

    if (showLanguageDialog) {
        LanguageSelectorDialog(onDismiss = { showLanguageDialog = false })
    }
}

// --- COMPONENTS ---

data class SettingsItemData(
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val key: String? = null,
    val tint: Color? = null,
    val trailingIcon: ImageVector = HyperIcons.ChevronRight,
    val onClick: () -> Unit
)

@Composable
fun SettingsSection(
    title: String,
    items: List<SettingsItemData>,
    selectedKey: String? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        ExpressiveSectionTitle(text = title, accentColor = accentColor)

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            items.forEachIndexed { index, item ->
                val shape = getSettingsShape(items.size, index)
                val isSelected = item.key != null && item.key == selectedKey
                SettingsOptionCard(item, shape, isSelected = isSelected, fallbackTint = accentColor)
            }
        }
    }
}

@Composable
fun SettingsOptionCard(
    item: SettingsItemData,
    shape: Shape,
    isSelected: Boolean = false,
    fallbackTint: Color = MaterialTheme.colorScheme.primary
) {
    val colors = HyperUiTheme.colors
    val haptics = LocalHyperHaptics.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.974f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "SettingsOptionScale"
    )
    val chevronOffset by animateDpAsState(
        targetValue = if (pressed || isSelected) 2.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "SettingsChevronShift"
    )
    val iconTint = item.tint ?: fallbackTint
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        animationSpec = tween(durationMillis = 220),
        label = "SettingsOptionBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primary
        } else {
            colors.divider.copy(alpha = if (colors.isDark) 0.5f else 0.85f)
        },
        animationSpec = tween(durationMillis = 220),
        label = "SettingsOptionBorder"
    )
    val resolvedIconTint by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else iconTint,
        animationSpec = tween(durationMillis = 220),
        label = "SettingsOptionIconTint"
    )

    Card(
        onClick = {
            haptics.tap()
            item.onClick()
        },
        interactionSource = interactionSource,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 0.8.dp,
            color = borderColor
        ),
        shape = shape,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 72.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (item.key != null) Modifier.testTag("settings_option_${item.key.lowercase()}") else Modifier
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HyperIconBadge(
                icon = item.icon,
                tint = resolvedIconTint,
                size = 42.dp,
                iconSize = 20.dp,
                cornerRadius = 13.dp
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            Surface(
                modifier = Modifier.size(28.dp),
                shape = RoundedCornerShape(9.dp),
                color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = item.trailingIcon,
                        contentDescription = null,
                        modifier = Modifier
                            .size(16.dp)
                            .graphicsLayer { translationX = chevronOffset.toPx() },
                        tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// --- SHAPE LOGIC (Copied from ThemeCreator) ---

fun getSettingsShape(groupSize: Int, index: Int): Shape {
    if (groupSize <= 1) return RoundedCornerShape(24.dp)
    val large = 24.dp
    val small = 6.dp
    return when (index) {
        0 -> RoundedCornerShape(topStart = large, topEnd = large, bottomEnd = small, bottomStart = small)
        groupSize - 1 -> RoundedCornerShape(topStart = small, topEnd = small, bottomEnd = large, bottomStart = large)
        else -> RoundedCornerShape(small)
    }
}

// --- DIALOGS ---

@Composable
fun LanguageSelectorDialog(onDismiss: () -> Unit) {
    val haptics = LocalHyperHaptics.current
    val languages = mapOf(
        stringResource(R.string.system_default) to "",
        "العربية" to "ar",
        "Bahasa Indonesia" to "id",
        "Čeština" to "cs",
        "Deutsch" to "de",
        "English" to "en",
        "Español" to "es",
        "Français" to "fr",
        "Italiano" to "it",
        "Magyar" to "hu",
        "日本語" to "ja",
        "Português (BR)" to "pt-BR",
        "Polski" to "pl",
        "Slovenčina" to "sk",
        "தமிழ்" to "ta",
        "繁體中文 (TW)" to "zh-TW",
        "Korean" to "ko",
        "Русский" to "ru",
        "Türkçe" to "tr",
        "Українська" to "uk"
    )
    val currentAppLocales = AppCompatDelegate.getApplicationLocales()
    val initialTag = if (!currentAppLocales.isEmpty) currentAppLocales.toLanguageTags().split(",")[0] else ""
    val bestMatchKey = languages.entries.find { (_, tag) -> tag.isNotEmpty() && initialTag.startsWith(tag) }?.value ?: ""
    var selectedTag by remember { mutableStateOf(bestMatchKey) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { HyperIconBadge(icon = HyperIcons.Globe, tint = HyperUiTheme.colors.blue, size = 44.dp, iconSize = 22.dp) },
        title = { Text(stringResource(R.string.language), fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.fillMaxWidth()) {
                HorizontalDivider(color = HyperUiTheme.colors.divider)
                Column(
                    modifier = Modifier
                        .heightIn(max = 300.dp)
                        .verticalScroll(rememberScrollState())
                        .selectableGroup()
                ) {
                    languages.forEach { (name, tag) ->
                        val isSelected = (tag == selectedTag)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .selectable(
                                    selected = isSelected,
                                    onClick = {
                                        haptics.tap()
                                        selectedTag = tag
                                    },
                                    role = Role.RadioButton
                                )
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = isSelected, onClick = null)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = name,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
                HorizontalDivider(color = HyperUiTheme.colors.divider)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    haptics.confirm()
                    val appLocale = if (selectedTag.isEmpty()) LocaleListCompat.getEmptyLocaleList() else LocaleListCompat.forLanguageTags(selectedTag)
                    AppCompatDelegate.setApplicationLocales(appLocale)
                    onDismiss()
                }
            ) { Text(stringResource(R.string.save)) }
        },
        dismissButton = {
            TextButton(onClick = {
                haptics.tap()
                onDismiss()
            }) { Text(stringResource(android.R.string.cancel)) }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun InfoScreenPreview() {
    HyperBridgeTheme {
        InfoScreen(
            onBack = {},
            onSetupClick = {},
            onBehaviorClick = {},
            onGlobalSettingsClick = {},
            onHistoryClick = {},
            onBlocklistClick = {},
            onBackupClick = {},
            onBugReportClick = {},
            onFloatingSetupClick = {},
            onDiagnosticsClick = {}
        )
    }
}