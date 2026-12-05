package com.aakash.Xiaomihyperisland.ui.screens.settings

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.data.AppPreferences
import com.aakash.Xiaomihyperisland.models.widget.CustomFontEntry
import com.aakash.Xiaomihyperisland.models.widget.CustomFontRepository
import com.aakash.Xiaomihyperisland.ui.components.ExpressiveSectionTitle
import com.aakash.Xiaomihyperisland.ui.components.HyperHeaderActionButton
import com.aakash.Xiaomihyperisland.ui.components.HyperThemeGradientBackground
import com.aakash.Xiaomihyperisland.ui.components.hyperBouncePress
import com.aakash.Xiaomihyperisland.ui.theme.AppFontMode
import com.aakash.Xiaomihyperisland.ui.theme.HyperBridgeTheme
import com.aakash.Xiaomihyperisland.ui.theme.HyperIconBadge
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperMonoTextStyle
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme
import com.aakash.Xiaomihyperisland.ui.theme.PlusJakartaSansFontFamily
import com.aakash.Xiaomihyperisland.util.DocumentationUrls
import com.aakash.Xiaomihyperisland.util.parseBold
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoScreen(
    onBack: () -> Unit = {},
    onSetupClick: () -> Unit = {},
    onBehaviorClick: () -> Unit = {},
    onGlobalSettingsClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onBlocklistClick: () -> Unit = {},
    onBackupClick: () -> Unit = {},
    onBugReportClick: () -> Unit = {},
    onFloatingSetupClick: () -> Unit = {},
    onDiagnosticsClick: () -> Unit = {},
    showBackButton: Boolean = true,
    selectedItemKey: String? = null,
    bottomContentPadding: androidx.compose.ui.unit.Dp = 32.dp
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val hyperColors = HyperUiTheme.colors
    val preferences = remember(context) { AppPreferences(context) }
    val fontMode by preferences.appFontModeFlow.collectAsState(initial = AppFontMode.BUNDLED)
    val customFontFile by preferences.appCustomFontFileFlow.collectAsState(initial = null)
    val fontSubtitle = when (fontMode) {
        AppFontMode.BUNDLED -> stringResource(R.string.font_active_summary_bundled)
        AppFontMode.SYSTEM_DEFAULT -> stringResource(R.string.font_active_summary_system)
        AppFontMode.CUSTOM -> {
            if (!customFontFile.isNullOrBlank()) {
                stringResource(
                    R.string.font_active_summary_custom,
                    CustomFontRepository.formatDisplayName(customFontFile!!)
                )
            } else {
                stringResource(R.string.font_active_summary_bundled)
            }
        }
    }

    var showLanguageDialog by remember { mutableStateOf(false) }
    var showFontDialog by remember { mutableStateOf(false) }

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
                            Image(
                                painter = painterResource(id = R.drawable.ic_logo_foreground),
                                contentDescription = null,
                                modifier = Modifier.size(34.dp)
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
                .verticalScroll(rememberScrollState())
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
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(
                    width = 0.8.dp,
                    color = hyperColors.blue.copy(alpha = if (hyperColors.isDark) 0.35f else 0.25f)
                )
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    HyperThemeGradientBackground(
                        accentColor = hyperColors.blue,
                        secondaryColor = hyperColors.purple,
                        tertiaryColor = hyperColors.teal,
                        modifier = Modifier.matchParentSize()
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_logo_foreground),
                            contentDescription = stringResource(R.string.logo_desc),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(76.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.78f),
                                border = BorderStroke(0.6.dp, hyperColors.divider.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = stringResource(R.string.developer_credit),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.78f),
                                border = BorderStroke(0.6.dp, hyperColors.divider.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = stringResource(R.string.version_template, appVersion),
                                    style = HyperMonoTextStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                    SettingsItemData(
                        icon = HyperIcons.Globe,
                        title = stringResource(R.string.language),
                        subtitle = stringResource(R.string.language_desc),
                        tint = hyperColors.blue,
                        testTag = "settings_language_card"
                    ) { showLanguageDialog = true },
                    SettingsItemData(
                        icon = HyperIcons.TextFields,
                        title = stringResource(R.string.font_title),
                        subtitle = fontSubtitle,
                        tint = hyperColors.teal,
                        testTag = "settings_app_font_card"
                    ) { showFontDialog = true },
                    SettingsItemData(
                        icon = HyperIcons.History,
                        title = stringResource(R.string.version_history),
                        subtitle = "0.1.0 - $appVersion",
                        key = "HISTORY",
                        tint = hyperColors.purple,
                        onClick = onHistoryClick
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

    if (showFontDialog) {
        FontSelectorDialog(
            preferences = preferences,
            currentMode = fontMode,
            currentCustomFontFile = customFontFile,
            onDismiss = { showFontDialog = false }
        )
    }
}

// --- COMPONENTS ---

data class SettingsItemData(
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val key: String? = null,
    val tint: Color? = null,
    val testTag: String? = null,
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
    val iconTint = item.tint ?: fallbackTint
    val interactionSource = remember { MutableInteractionSource() }
    val containerColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    } else {
        MaterialTheme.colorScheme.surfaceContainer
    }
    Card(
        onClick = item.onClick,
        interactionSource = interactionSource,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 0.8.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else colors.divider.copy(alpha = if (colors.isDark) 0.5f else 0.85f)
        ),
        shape = shape,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 72.dp)
            .let { mod -> if (item.testTag != null) mod.testTag(item.testTag) else mod }
            .hyperBouncePress(interactionSource, pressedScale = 0.97f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HyperIconBadge(
                icon = item.icon,
                tint = if (isSelected) MaterialTheme.colorScheme.primary else iconTint,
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
                        imageVector = HyperIcons.ChevronRight,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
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
                        val rowInteraction = remember { MutableInteractionSource() }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .selectable(
                                    selected = isSelected,
                                    onClick = { selectedTag = tag },
                                    role = Role.RadioButton,
                                    interactionSource = rowInteraction,
                                    indication = androidx.compose.material3.ripple()
                                )
                                .hyperBouncePress(rowInteraction, pressedScale = 0.97f)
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
            val saveInteraction = remember { MutableInteractionSource() }
            Button(
                interactionSource = saveInteraction,
                modifier = Modifier.hyperBouncePress(saveInteraction, pressedScale = 0.94f),
                onClick = {
                    val appLocale = if (selectedTag.isEmpty()) LocaleListCompat.getEmptyLocaleList() else LocaleListCompat.forLanguageTags(selectedTag)
                    AppCompatDelegate.setApplicationLocales(appLocale)
                    onDismiss()
                }
            ) { Text(stringResource(R.string.save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(android.R.string.cancel)) }
        }
    )
}

@Composable
fun FontSelectorDialog(
    preferences: AppPreferences,
    currentMode: AppFontMode,
    currentCustomFontFile: String?,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val colors = HyperUiTheme.colors
    val fontRepository = remember(context) { CustomFontRepository(context) }

    var installedFonts by remember { mutableStateOf<List<CustomFontEntry>>(emptyList()) }
    var selectedMode by remember { mutableStateOf(currentMode) }
    var selectedCustomFile by remember { mutableStateOf(currentCustomFontFile) }

    LaunchedEffect(Unit) {
        installedFonts = fontRepository.getInstalledFonts()
    }

    val fontPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val result = fontRepository.importFontFromUri(uri)
                result.onSuccess { entry ->
                    installedFonts = fontRepository.getInstalledFonts()
                    selectedMode = AppFontMode.CUSTOM
                    selectedCustomFile = entry.fileName
                    Toast.makeText(
                        context,
                        context.getString(R.string.font_import_success, entry.displayName),
                        Toast.LENGTH_SHORT
                    ).show()
                }.onFailure {
                    Toast.makeText(
                        context,
                        context.getString(R.string.font_import_failed),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    val previewFontFamily = remember(selectedMode, selectedCustomFile) {
        when (selectedMode) {
            AppFontMode.BUNDLED -> PlusJakartaSansFontFamily
            AppFontMode.SYSTEM_DEFAULT -> FontFamily.Default
            AppFontMode.CUSTOM -> fontRepository.resolveComposeFontFamily(selectedCustomFile) ?: PlusJakartaSansFontFamily
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { HyperIconBadge(icon = HyperIcons.TextFields, tint = colors.teal, size = 44.dp, iconSize = 22.dp) },
        title = { Text(stringResource(R.string.font_title), fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(0.8.dp, colors.divider)
                ) {
                    Text(
                        text = stringResource(R.string.font_preview_sample),
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = previewFontFamily),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    )
                }

                HorizontalDivider(color = colors.divider)

                Column(
                    modifier = Modifier
                        .heightIn(max = 260.dp)
                        .verticalScroll(rememberScrollState())
                        .selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FontOptionRow(
                        title = stringResource(R.string.font_option_bundled),
                        subtitle = stringResource(R.string.font_option_bundled_desc),
                        previewFamily = PlusJakartaSansFontFamily,
                        selected = selectedMode == AppFontMode.BUNDLED,
                        testTag = "font_option_bundled",
                        onClick = { selectedMode = AppFontMode.BUNDLED }
                    )

                    FontOptionRow(
                        title = stringResource(R.string.font_option_system),
                        subtitle = stringResource(R.string.font_option_system_desc),
                        previewFamily = FontFamily.Default,
                        selected = selectedMode == AppFontMode.SYSTEM_DEFAULT,
                        testTag = "font_option_system",
                        onClick = { selectedMode = AppFontMode.SYSTEM_DEFAULT }
                    )

                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.font_section_custom),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.teal,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )

                    if (installedFonts.isEmpty()) {
                        Text(
                            text = stringResource(R.string.font_upload_empty),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                        )
                    } else {
                        installedFonts.forEach { entry ->
                            val isSelected = selectedMode == AppFontMode.CUSTOM && selectedCustomFile == entry.fileName
                            val entryFamily = remember(entry.fileName) {
                                fontRepository.resolveComposeFontFamily(entry.fileName) ?: FontFamily.Default
                            }
                            FontOptionRow(
                                title = entry.displayName,
                                subtitle = entry.fileName,
                                previewFamily = entryFamily,
                                selected = isSelected,
                                testTag = "font_option_custom_${entry.fileName}",
                                onClick = {
                                    selectedMode = AppFontMode.CUSTOM
                                    selectedCustomFile = entry.fileName
                                },
                                onDelete = {
                                    scope.launch {
                                        fontRepository.deleteFont(entry.fileName)
                                        installedFonts = fontRepository.getInstalledFonts()
                                        if (selectedCustomFile == entry.fileName) {
                                            selectedCustomFile = installedFonts.firstOrNull()?.fileName
                                            if (selectedCustomFile == null && selectedMode == AppFontMode.CUSTOM) {
                                                selectedMode = AppFontMode.BUNDLED
                                            }
                                        }
                                    }
                                }
                            )
                        }
                    }
                }

                val uploadInteraction = remember { MutableInteractionSource() }
                OutlinedButton(
                    onClick = {
                        fontPickerLauncher.launch(
                            arrayOf(
                                "font/ttf",
                                "font/otf",
                                "application/x-font-ttf",
                                "application/x-font-opentype",
                                "application/octet-stream",
                                "*/*"
                            )
                        )
                    },
                    interactionSource = uploadInteraction,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("upload_custom_font_button")
                        .hyperBouncePress(uploadInteraction, pressedScale = 0.96f)
                ) {
                    Icon(
                        imageVector = HyperIcons.Upload,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.font_upload_button))
                }

                HorizontalDivider(color = colors.divider)
            }
        },
        confirmButton = {
            val saveInteraction = remember { MutableInteractionSource() }
            Button(
                interactionSource = saveInteraction,
                modifier = Modifier
                    .testTag("save_font_button")
                    .hyperBouncePress(saveInteraction, pressedScale = 0.94f),
                onClick = {
                    scope.launch {
                        val effectiveMode = if (selectedMode == AppFontMode.CUSTOM && selectedCustomFile.isNullOrBlank()) {
                            AppFontMode.BUNDLED
                        } else {
                            selectedMode
                        }
                        preferences.setAppCustomFontFile(selectedCustomFile)
                        preferences.setAppFontMode(effectiveMode)
                        onDismiss()
                    }
                }
            ) { Text(stringResource(R.string.save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(android.R.string.cancel)) }
        }
    )
}

@Composable
private fun FontOptionRow(
    title: String,
    subtitle: String,
    previewFamily: FontFamily,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val rowInteraction = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clip(RoundedCornerShape(14.dp))
            .testTag(testTag)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton,
                interactionSource = rowInteraction,
                indication = androidx.compose.material3.ripple()
            )
            .hyperBouncePress(rowInteraction, pressedScale = 0.97f)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontFamily = previewFamily),
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = previewFamily),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (onDelete != null) {
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = HyperIcons.Delete,
                    contentDescription = stringResource(R.string.font_delete_cd),
                    tint = HyperUiTheme.colors.alert,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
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