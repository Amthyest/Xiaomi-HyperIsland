package com.aakash.Xiaomihyperisland.ui.screens.settings

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.data.AppFontMode
import com.aakash.Xiaomihyperisland.data.AppPreferences
import com.aakash.Xiaomihyperisland.data.AppThemeMode
import com.aakash.Xiaomihyperisland.models.widget.CustomFontEntry
import com.aakash.Xiaomihyperisland.models.widget.CustomFontRepository
import com.aakash.Xiaomihyperisland.ui.components.ExpressiveGroupCard
import com.aakash.Xiaomihyperisland.ui.components.ExpressiveSectionTitle
import com.aakash.Xiaomihyperisland.ui.components.HyperHeaderActionButton
import com.aakash.Xiaomihyperisland.ui.components.rememberHyperFlingBehavior
import com.aakash.Xiaomihyperisland.ui.theme.HyperIconBadge
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme
import com.aakash.Xiaomihyperisland.ui.theme.LocalHyperHaptics
import com.aakash.Xiaomihyperisland.ui.theme.PlusJakartaSansFontFamily
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppearanceSettingsScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val preferences = remember(appContext) { AppPreferences(appContext) }
    val fontRepo = remember(appContext) { CustomFontRepository(appContext) }
    val scope = rememberCoroutineScope()
    val colors = HyperUiTheme.colors
    val haptics = LocalHyperHaptics.current

    val themeMode by preferences.appThemeModeFlow.collectAsState(initial = AppThemeMode.SYSTEM)
    val fontMode by preferences.appFontModeFlow.collectAsState(initial = AppFontMode.HYPER_DEFAULT)
    val selectedCustomFontFile by preferences.appCustomFontFileFlow.collectAsState(initial = null)
    val hapticsEnabled by preferences.hapticFeedbackEnabledFlow.collectAsState(initial = true)
    val blurEnabled by preferences.blurEffectsEnabledFlow.collectAsState(initial = true)

    var customFonts by remember { mutableStateOf<List<CustomFontEntry>>(emptyList()) }
    LaunchedEffect(Unit) {
        customFonts = fontRepo.getInstalledFonts()
    }

    val importFailedMsg = stringResource(R.string.appearance_font_import_failed)
    val importSuccessFmt = stringResource(R.string.appearance_font_import_success)

    val fontPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val result = fontRepo.importFontFromUri(uri)
                result.onSuccess { entry ->
                    customFonts = fontRepo.getInstalledFonts()
                    preferences.setAppCustomFontFile(entry.fileName)
                    preferences.setAppFontMode(AppFontMode.CUSTOM)
                    haptics.confirm()
                    Toast.makeText(
                        context,
                        String.format(importSuccessFmt, entry.displayName),
                        Toast.LENGTH_SHORT
                    ).show()
                }.onFailure {
                    Toast.makeText(context, importFailedMsg, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.appearance_title),
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    Box(modifier = Modifier.padding(start = 8.dp)) {
                        HyperHeaderActionButton(
                            icon = HyperIcons.BackArrow,
                            contentDescription = stringResource(R.string.back),
                            onClick = onBack,
                            modifier = Modifier.testTag("appearance_back_button")
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        val scrollState = rememberScrollState()
        val flingBehavior = rememberHyperFlingBehavior()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(scrollState, flingBehavior = flingBehavior)
                .navigationBarsPadding()
        ) {
            // --- THEME MODE ---
            ExpressiveSectionTitle(
                text = stringResource(R.string.appearance_theme_section),
                accentColor = colors.purple
            )

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                ThemeModeOptionCard(
                    title = stringResource(R.string.appearance_theme_system),
                    subtitle = stringResource(R.string.appearance_theme_system_desc),
                    icon = HyperIcons.Tune,
                    selected = themeMode == AppThemeMode.SYSTEM,
                    shape = getSettingsShape(3, 0),
                    accentColor = colors.purple,
                    modifier = Modifier.testTag("theme_mode_system"),
                    onClick = {
                        haptics.toggle(true)
                        scope.launch { preferences.setAppThemeMode(AppThemeMode.SYSTEM) }
                    }
                )
                ThemeModeOptionCard(
                    title = stringResource(R.string.appearance_theme_light),
                    subtitle = stringResource(R.string.appearance_theme_light_desc),
                    icon = HyperIcons.SmartSpark,
                    selected = themeMode == AppThemeMode.LIGHT,
                    shape = getSettingsShape(3, 1),
                    accentColor = colors.orange,
                    modifier = Modifier.testTag("theme_mode_light"),
                    onClick = {
                        haptics.toggle(true)
                        scope.launch { preferences.setAppThemeMode(AppThemeMode.LIGHT) }
                    }
                )
                ThemeModeOptionCard(
                    title = stringResource(R.string.appearance_theme_dark),
                    subtitle = stringResource(R.string.appearance_theme_dark_desc),
                    icon = HyperIcons.DndMoon,
                    selected = themeMode == AppThemeMode.DARK,
                    shape = getSettingsShape(3, 2),
                    accentColor = colors.blue,
                    modifier = Modifier.testTag("theme_mode_dark"),
                    onClick = {
                        haptics.toggle(true)
                        scope.launch { preferences.setAppThemeMode(AppThemeMode.DARK) }
                    }
                )
            }

            // --- APP TYPOGRAPHY & CUSTOM FONTS ---
            ExpressiveSectionTitle(
                text = stringResource(R.string.appearance_font_section),
                accentColor = colors.blue
            )

            val totalFontRows = 2 + customFonts.size
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                FontOptionCard(
                    title = stringResource(R.string.appearance_font_hyper),
                    subtitle = stringResource(R.string.appearance_font_hyper_desc),
                    sampleFontFamily = PlusJakartaSansFontFamily,
                    selected = fontMode == AppFontMode.HYPER_DEFAULT,
                    shape = getSettingsShape(totalFontRows, 0),
                    modifier = Modifier.testTag("font_mode_hyper"),
                    onClick = {
                        haptics.toggle(true)
                        scope.launch { preferences.setAppFontMode(AppFontMode.HYPER_DEFAULT) }
                    }
                )

                FontOptionCard(
                    title = stringResource(R.string.appearance_font_system),
                    subtitle = stringResource(R.string.appearance_font_system_desc),
                    sampleFontFamily = FontFamily.Default,
                    selected = fontMode == AppFontMode.SYSTEM_DEFAULT,
                    shape = getSettingsShape(totalFontRows, 1),
                    modifier = Modifier.testTag("font_mode_system"),
                    onClick = {
                        haptics.toggle(true)
                        scope.launch { preferences.setAppFontMode(AppFontMode.SYSTEM_DEFAULT) }
                    }
                )

                customFonts.forEachIndexed { idx, entry ->
                    val entryFontFamily = remember(entry.fileName) {
                        fontRepo.resolveComposeFontFamily(entry.fileName) ?: FontFamily.Default
                    }
                    val isSelected = fontMode == AppFontMode.CUSTOM && selectedCustomFontFile == entry.fileName
                    FontOptionCard(
                        title = entry.displayName,
                        subtitle = entry.fileName,
                        sampleFontFamily = entryFontFamily,
                        selected = isSelected,
                        shape = getSettingsShape(totalFontRows, 2 + idx),
                        modifier = Modifier.testTag("font_mode_custom_${entry.fileName}"),
                        onClick = {
                            haptics.toggle(true)
                            scope.launch {
                                preferences.setAppCustomFontFile(entry.fileName)
                                preferences.setAppFontMode(AppFontMode.CUSTOM)
                            }
                        },
                        onDelete = {
                            haptics.tap()
                            scope.launch {
                                fontRepo.deleteFont(entry.fileName)
                                customFonts = fontRepo.getInstalledFonts()
                                if (selectedCustomFontFile == entry.fileName) {
                                    preferences.setAppCustomFontFile(null)
                                    preferences.setAppFontMode(AppFontMode.HYPER_DEFAULT)
                                }
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    haptics.tap()
                    fontPickerLauncher.launch(
                        arrayOf(
                            "font/ttf",
                            "font/otf",
                            "font/*",
                            "application/x-font-ttf",
                            "application/x-font-truetype",
                            "application/x-font-opentype",
                            "application/octet-stream"
                        )
                    )
                },
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
                    .testTag("upload_custom_font_button")
            ) {
                Icon(
                    imageVector = HyperIcons.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.appearance_font_upload_btn),
                    fontWeight = FontWeight.SemiBold
                )
            }

            // --- HAPTICS & VISUAL EFFECTS ---
            ExpressiveSectionTitle(
                text = stringResource(R.string.appearance_effects_section),
                accentColor = colors.teal
            )

            ExpressiveGroupCard {
                SettingsSwitchItem(
                    icon = HyperIcons.Bolt,
                    title = stringResource(R.string.appearance_haptics_title),
                    subtitle = stringResource(R.string.appearance_haptics_desc),
                    checked = hapticsEnabled,
                    tint = colors.xiaomiOrange,
                    onCheckedChange = { enabled ->
                        scope.launch { preferences.setHapticFeedbackEnabled(enabled) }
                    }
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = colors.divider.copy(alpha = 0.6f)
                )
                SettingsSwitchItem(
                    icon = HyperIcons.SmartSpark,
                    title = stringResource(R.string.appearance_blur_title),
                    subtitle = stringResource(R.string.appearance_blur_desc),
                    checked = blurEnabled,
                    tint = colors.teal,
                    onCheckedChange = { enabled ->
                        scope.launch { preferences.setBlurEffectsEnabled(enabled) }
                    }
                )
            }

            Spacer(modifier = Modifier.height(36.dp))
        }
    }
}

@Composable
private fun ThemeModeOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    shape: Shape,
    accentColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = HyperUiTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.976f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "ThemeOptionScale"
    )
    val containerColor by animateColorAsState(
        targetValue = if (selected) {
            accentColor.copy(alpha = if (colors.isDark) 0.18f else 0.12f)
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        animationSpec = tween(220),
        label = "ThemeOptionBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            accentColor
        } else {
            colors.divider.copy(alpha = if (colors.isDark) 0.5f else 0.85f)
        },
        animationSpec = tween(220),
        label = "ThemeOptionBorder"
    )
    Card(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 0.8.dp,
            color = borderColor
        ),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 68.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HyperIconBadge(
                icon = icon,
                tint = if (selected) accentColor else colors.secondaryText,
                size = 40.dp,
                iconSize = 20.dp,
                cornerRadius = 13.dp
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            RadioButton(selected = selected, onClick = null)
        }
    }
}

@Composable
private fun FontOptionCard(
    title: String,
    subtitle: String,
    sampleFontFamily: FontFamily,
    selected: Boolean,
    shape: Shape,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val colors = HyperUiTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.976f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "FontOptionScale"
    )
    val containerColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        animationSpec = tween(220),
        label = "FontOptionBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            colors.divider.copy(alpha = if (colors.isDark) 0.5f else 0.85f)
        },
        animationSpec = tween(220),
        label = "FontOptionBorder"
    )
    Card(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 0.8.dp,
            color = borderColor
        ),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 76.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(selected = selected, onClick = null)
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = sampleFontFamily),
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Text(
                        text = stringResource(R.string.appearance_font_preview_sample),
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = sampleFontFamily),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            if (onDelete != null) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = HyperIcons.Delete,
                        contentDescription = stringResource(R.string.appearance_font_delete_cd),
                        tint = colors.alert,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
