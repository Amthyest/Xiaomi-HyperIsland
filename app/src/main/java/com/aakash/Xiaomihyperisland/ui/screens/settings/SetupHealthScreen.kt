@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.aakash.Xiaomihyperisland.ui.screens.settings

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import com.aakash.Xiaomihyperisland.ui.theme.LocalHyperHaptics
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.ui.components.HyperHeaderActionButton
import com.aakash.Xiaomihyperisland.ui.screens.theme.ShapeStyle
import com.aakash.Xiaomihyperisland.ui.screens.theme.getExpressiveShape
import com.aakash.Xiaomihyperisland.ui.theme.HyperBridgeTheme
import com.aakash.Xiaomihyperisland.ui.theme.HyperIconBadge
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme
import com.aakash.Xiaomihyperisland.util.DeviceUtils
import com.aakash.Xiaomihyperisland.util.XiaomiNotificationHelper
import com.aakash.Xiaomihyperisland.util.isNotificationServiceEnabled
import com.aakash.Xiaomihyperisland.util.isPostNotificationsEnabled
import com.aakash.Xiaomihyperisland.util.isRestrictedSettingsAllowed
import com.aakash.Xiaomihyperisland.util.openAutoStartSettings
import com.aakash.Xiaomihyperisland.util.openBatterySettings

@Composable
fun SetupHealthScreen(
    onBack: () -> Unit,
    onNavigateToBugReport: () -> Unit = {}
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val hasRestricted = true
    val scrollState = rememberScrollState()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    // --- PERMISSION & SYSTEM STATES ---
    var isListenerGranted by remember {
        mutableStateOf(if (isPreview) true else isNotificationServiceEnabled(context))
    }
    var isPostGranted by remember {
        mutableStateOf(if (isPreview) true else isPostNotificationsEnabled(context))
    }
    var isOverlayGranted by remember {
        mutableStateOf(if (isPreview) false else try { Settings.canDrawOverlays(context) } catch (_: Throwable) { false })
    }
    var isRestrictedAllowed by remember {
        mutableStateOf(if (isPreview) true else isRestrictedSettingsAllowed(context))
    }
    var isBatteryOptimized by remember {
        mutableStateOf(if (isPreview) true else isIgnoringBatteryOptimizations(context))
    }
    var isFeaturedGranted by remember {
        mutableStateOf(if (isPreview) false else try { XiaomiNotificationHelper.hasFocusPermission(context) } catch (_: Throwable) { false })
    }
    var showAutostartDialog by remember { mutableStateOf(false) }

    if (!isPreview) {
        val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
        DisposableEffect(lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    isListenerGranted = isNotificationServiceEnabled(context)
                    isPostGranted = isPostNotificationsEnabled(context)
                    isOverlayGranted = try { Settings.canDrawOverlays(context) } catch (_: Throwable) { false }
                    isRestrictedAllowed = isRestrictedSettingsAllowed(context)
                    isBatteryOptimized = isIgnoringBatteryOptimizations(context)
                    isFeaturedGranted = try { XiaomiNotificationHelper.hasFocusPermission(context) } catch (_: Throwable) { false }
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }
    }

    // --- DEVICE CHECKS ---
    val isXiaomi = if (isPreview) true else DeviceUtils.isXiaomi
    val isCompatibleOS = if (isPreview) true else DeviceUtils.isCompatibleOS()
    val osVersionString = if (isPreview) "HyperOS 2.0" else DeviceUtils.getHyperOSVersion()
    val isCN = if (isPreview) false else DeviceUtils.isCNRom
    val deviceCommercialName = remember { if (isPreview) "Xiaomi 14" else DeviceUtils.getDeviceMarketName() }
    val isSupported = if (isPreview) true else XiaomiNotificationHelper.isSupportIsland()

    val totalRequired = listOfNotNull(
        true, // Notification Listener
        true, // Show Island
        true, // Display over other apps
        if (hasRestricted) true else null, // Restricted settings
        true, // Battery optimization
        if (isXiaomi && isSupported) true else null // Xiaomi Featured
    ).count { it }

    val grantedCount = listOfNotNull(
        isListenerGranted,
        isPostGranted,
        isOverlayGranted,
        if (hasRestricted) isRestrictedAllowed else null,
        isBatteryOptimized,
        if (isXiaomi && isSupported) isFeaturedGranted else null
    ).count { it }

    val hyperColors = HyperUiTheme.colors

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = hyperColors.background,
        topBar = {
            MediumFlexibleTopAppBar(
                title = { Text(stringResource(R.string.system_setup), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    HyperHeaderActionButton(
                        icon = HyperIcons.BackArrow,
                        contentDescription = stringResource(R.string.back),
                        onClick = onBack
                    )
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = hyperColors.background,
                    scrolledContainerColor = hyperColors.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .navigationBarsPadding()
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // --- HERO STATUS BANNER ---
            SystemHealthHeroBanner(
                grantedCount = grantedCount,
                totalCount = totalRequired
            )

            Spacer(modifier = Modifier.height(24.dp))

            // --- 1. SYSTEM COMPATIBILITY ---
            HealthSectionTitle(stringResource(R.string.setup_health_title))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                StatusOptionCard(
                    title = android.os.Build.MANUFACTURER.uppercase(),
                    subtitle = deviceCommercialName,
                    isSuccess = isXiaomi,
                    icon = HyperIcons.Smartphone,
                    shape = getExpressiveShape(2, 0, ShapeStyle.Large)
                )
                StatusOptionCard(
                    title = stringResource(R.string.system_version),
                    subtitle = osVersionString,
                    isSuccess = isCompatibleOS,
                    icon = if (isCompatibleOS) HyperIcons.CheckCircle else HyperIcons.Warning,
                    shape = getExpressiveShape(2, 1, ShapeStyle.Large)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- 2. REQUIRED PERMISSIONS ---
            HealthSectionTitle(stringResource(R.string.req_permissions))
            val permissionCount = 3 + (if (hasRestricted) 1 else 0) + (if (isXiaomi && isSupported) 1 else 0)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                // 1. Notification Access
                HealthOptionCard(
                    title = stringResource(R.string.notif_access),
                    subtitle = stringResource(R.string.notif_access_desc),
                    icon = HyperIcons.Notifications,
                    isGranted = isListenerGranted,
                    shape = getExpressiveShape(permissionCount, 0, ShapeStyle.Large),
                    onClick = { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }
                )

                // 2. Show Island (Post Notifications)
                HealthOptionCard(
                    title = stringResource(R.string.show_island),
                    subtitle = stringResource(R.string.perm_post_desc),
                    icon = HyperIcons.Eye,
                    isGranted = isPostGranted,
                    shape = getExpressiveShape(permissionCount, 1, ShapeStyle.Large),
                    onClick = {
                        try {
                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = "package:${context.packageName}".toUri()
                            }
                            context.startActivity(intent)
                        } catch (_: Exception) { }
                    }
                )

                // 3. Display Over Other Apps (Overlay)
                HealthOptionCard(
                    title = stringResource(R.string.perm_display_title),
                    subtitle = stringResource(R.string.perm_display_onboard_desc),
                    icon = HyperIcons.Layers,
                    isGranted = isOverlayGranted,
                    shape = getExpressiveShape(permissionCount, 2, ShapeStyle.Large),
                    onClick = {
                        try {
                            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION).apply {
                                data = "package:${context.packageName}".toUri()
                            }
                            context.startActivity(intent)
                        } catch (_: Exception) { }
                    }
                )

                // 4. Restricted Permissions (Android 13+)
                if (hasRestricted) {
                    val restrictedIndex = 3
                    HealthOptionCard(
                        title = stringResource(R.string.restricted_permissions_title),
                        subtitle = stringResource(R.string.restricted_permissions_desc),
                        icon = HyperIcons.Lock,
                        isGranted = isRestrictedAllowed,
                        shape = getExpressiveShape(permissionCount, restrictedIndex, ShapeStyle.Large),
                        onClick = {
                            try {
                                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = "package:${context.packageName}".toUri()
                                }
                                context.startActivity(intent)
                            } catch (_: Exception) { }
                        }
                    )
                }

                // 5. Xiaomi Featured Notifications (Optional)
                if (isXiaomi && isSupported) {
                    val featuredIndex = if (hasRestricted) 4 else 3
                    HealthOptionCard(
                        title = stringResource(R.string.xiaomi_featured_notifications),
                        subtitle = stringResource(R.string.featured_notifications_open_settings),
                        icon = HyperIcons.Smartphone,
                        isGranted = isFeaturedGranted,
                        shape = getExpressiveShape(permissionCount, featuredIndex, ShapeStyle.Large),
                        onClick = {
                            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                            }
                            context.startActivity(intent)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- 3. DEVICE OPTIMIZATION ---
            HealthSectionTitle(stringResource(R.string.device_optimization))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                // Autostart
                HealthOptionCard(
                    title = stringResource(R.string.xiaomi_autostart),
                    subtitle = null,
                    icon = HyperIcons.Restart,
                    isGranted = false,
                    forceAction = true,
                    actionLabel = stringResource(R.string.setup_action_check),
                    shape = getExpressiveShape(2, 0, ShapeStyle.Large),
                    onClick = { openAutoStartSettings(context) },
                    onInfoClick = { showAutostartDialog = true }
                )

                // Battery Unrestricted
                HealthOptionCard(
                    title = stringResource(R.string.battery_unrestricted),
                    subtitle = stringResource(R.string.battery_desc),
                    icon = HyperIcons.BatteryAlert,
                    isGranted = isBatteryOptimized,
                    actionLabel = stringResource(R.string.setup_action_grant),
                    shape = getExpressiveShape(2, 1, ShapeStyle.Large),
                    onClick = { openBatterySettings(context) }
                )
            }

            // --- 4. CHINA ROM WARNING ---
            if (isCN && isXiaomi) {
                Spacer(Modifier.height(24.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = hyperColors.alertContainer
                    ),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(0.8.dp, hyperColors.alert.copy(alpha = 0.35f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        HyperIconBadge(
                            icon = HyperIcons.Warning,
                            tint = hyperColors.alert,
                            size = 44.dp,
                            iconSize = 22.dp,
                            cornerRadius = 14.dp
                        )
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.warning_cn_rom_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = hyperColors.onAlertContainer
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.warning_cn_rom_desc),
                                style = MaterialTheme.typography.bodyMedium,
                                color = hyperColors.onAlertContainer.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }

            // --- RECENTS NOTE ---
            Spacer(modifier = Modifier.height(16.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = hyperColors.surface,
                border = BorderStroke(
                    width = 0.8.dp,
                    color = hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.55f else 0.75f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = HyperIcons.Lock,
                        contentDescription = null,
                        tint = hyperColors.secondaryText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.recents_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = hyperColors.secondaryText
                    )
                }
            }

            // --- 5. BUG REPORT / NEED HELP ---
            Spacer(modifier = Modifier.height(24.dp))
            Card(
                onClick = onNavigateToBugReport,
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = hyperColors.surface),
                border = BorderStroke(
                    width = 0.8.dp,
                    color = hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.55f else 0.75f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 72.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HyperIconBadge(
                        icon = HyperIcons.Bug,
                        tint = hyperColors.orange,
                        size = 42.dp,
                        iconSize = 20.dp
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.bug_report_need_help),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = hyperColors.primaryText
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.bug_report_entry_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = hyperColors.secondaryText
                        )
                    }
                    Icon(
                        imageVector = HyperIcons.ChevronRight,
                        contentDescription = null,
                        tint = hyperColors.secondaryText,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }

    if (showAutostartDialog) {
        AlertDialog(
            onDismissRequest = { showAutostartDialog = false },
            containerColor = hyperColors.surface,
            icon = {
                HyperIconBadge(
                    icon = HyperIcons.Info,
                    tint = hyperColors.blue,
                    size = 42.dp,
                    iconSize = 20.dp
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.xiaomi_autostart),
                    fontWeight = FontWeight.Bold,
                    color = hyperColors.primaryText
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.autostart_manual_check),
                    style = MaterialTheme.typography.bodyMedium,
                    color = hyperColors.secondaryText
                )
            },
            confirmButton = {
                TextButton(onClick = { showAutostartDialog = false }) {
                    Text(stringResource(android.R.string.ok))
                }
            }
        )
    }
}

// --- EXPRESSIVE HERO BANNER ---

@Composable
fun SystemHealthHeroBanner(
    grantedCount: Int,
    totalCount: Int,
    modifier: Modifier = Modifier
) {
    val hyperColors = HyperUiTheme.colors
    val haptics = LocalHyperHaptics.current
    val isAllPassed = grantedCount >= totalCount && totalCount > 0
    val progress = if (totalCount > 0) grantedCount.toFloat() / totalCount.toFloat() else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "heroProgress"
    )
    val midLimeGreen = remember { Color(0xFF9CCC65) }
    val targetBarColor = remember(progress, hyperColors) {
        if (progress < 0.5f) {
            lerp(hyperColors.batteryWarning, midLimeGreen, (progress / 0.5f).coerceIn(0f, 1f))
        } else {
            lerp(midLimeGreen, hyperColors.success, ((progress - 0.5f) / 0.5f).coerceIn(0f, 1f))
        }
    }
    val accentColor by animateColorAsState(
        targetValue = targetBarColor,
        animationSpec = tween(durationMillis = 760, easing = FastOutSlowInEasing),
        label = "heroBarGreenShift"
    )
    val doneScale = remember { Animatable(1f) }
    androidx.compose.runtime.LaunchedEffect(isAllPassed) {
        if (isAllPassed) {
            haptics.confirm()
            doneScale.animateTo(
                targetValue = 1.18f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            doneScale.animateTo(1f, animationSpec = tween(220))
        }
    }
    val containerColor by animateColorAsState(
        targetValue = if (isAllPassed) {
            hyperColors.successContainer.copy(alpha = if (hyperColors.isDark) 0.45f else 0.7f)
        } else {
            hyperColors.surface
        },
        label = "heroContainerColor"
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(
            width = 0.8.dp,
            color = if (isAllPassed) hyperColors.success.copy(alpha = 0.35f)
            else hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.55f else 0.75f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HyperIconBadge(
                    icon = if (isAllPassed) HyperIcons.CheckCircle else HyperIcons.Warning,
                    tint = accentColor,
                    size = 48.dp,
                    iconSize = 24.dp,
                    cornerRadius = 15.dp,
                    modifier = Modifier.graphicsLayer {
                        scaleX = doneScale.value
                        scaleY = doneScale.value
                    }
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(
                            if (isAllPassed) R.string.setup_status_ready
                            else R.string.setup_status_action_required
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = hyperColors.primaryText
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(
                            if (isAllPassed) R.string.setup_status_ready_desc
                            else R.string.setup_status_action_desc
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = hyperColors.secondaryText
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Progress bar and pill count
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(CircleShape),
                    color = accentColor,
                    trackColor = hyperColors.inactiveSurface
                )

                Spacer(modifier = Modifier.width(12.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isAllPassed) hyperColors.successContainer else hyperColors.batteryWarningContainer
                ) {
                    Text(
                        text = stringResource(R.string.setup_status_progress, grantedCount, totalCount),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isAllPassed) hyperColors.onSuccessContainer else hyperColors.onBatteryWarningContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

// --- EXPRESSIVE SECTION COMPONENTS ---

@Composable
fun HealthSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = HyperUiTheme.colors.blue,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, bottom = 8.dp)
            .semantics { heading() }
    )
}

@Composable
fun StatusOptionCard(
    title: String,
    subtitle: String,
    isSuccess: Boolean,
    icon: ImageVector,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    val hyperColors = HyperUiTheme.colors
    val stateColor = if (isSuccess) hyperColors.success else hyperColors.alert

    Card(
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = hyperColors.surface),
        border = BorderStroke(
            width = 0.8.dp,
            color = hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.55f else 0.75f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 72.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HyperIconBadge(
                icon = icon,
                tint = stateColor,
                size = 42.dp,
                iconSize = 20.dp
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = hyperColors.primaryText
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = hyperColors.secondaryText
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = stateColor.copy(alpha = 0.14f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isSuccess) HyperIcons.Check else HyperIcons.Warning,
                        contentDescription = null,
                        tint = stateColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isSuccess) stringResource(R.string.setup_compatible)
                        else stringResource(R.string.warning_cn_rom_title),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = stateColor
                    )
                }
            }
        }
    }
}

@Composable
fun HealthOptionCard(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    isGranted: Boolean,
    forceAction: Boolean = false,
    actionLabel: String = stringResource(R.string.setup_action_grant),
    shape: Shape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onInfoClick: (() -> Unit)? = null
) {
    val hyperColors = HyperUiTheme.colors
    val isActionable = !isGranted || forceAction
    val badgeTint = if (isGranted && !forceAction) hyperColors.success else hyperColors.blue

    Card(
        onClick = onClick,
        enabled = isActionable,
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = hyperColors.surface,
            disabledContainerColor = hyperColors.surface,
            contentColor = hyperColors.primaryText,
            disabledContentColor = hyperColors.primaryText
        ),
        border = BorderStroke(
            width = 0.8.dp,
            color = hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.55f else 0.75f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 72.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HyperIconBadge(
                icon = icon,
                tint = badgeTint,
                size = 42.dp,
                iconSize = 20.dp
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = hyperColors.primaryText
                    )
                    if (onInfoClick != null) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .clickable(
                                    role = Role.Button,
                                    onClick = onInfoClick
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = HyperIcons.Info,
                                contentDescription = null,
                                tint = hyperColors.secondaryText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                val desc = if (isGranted && !forceAction) stringResource(R.string.status_active) else subtitle
                if (!desc.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isGranted && !forceAction) hyperColors.success else hyperColors.secondaryText
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            if (isGranted && !forceAction) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = hyperColors.successContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = HyperIcons.Check,
                            contentDescription = null,
                            tint = hyperColors.onSuccessContainer,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.status_active),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = hyperColors.onSuccessContainer
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = hyperColors.blue.copy(alpha = 0.14f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = actionLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = hyperColors.blue
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = HyperIcons.ChevronRight,
                            contentDescription = null,
                            tint = hyperColors.blue,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

fun isIgnoringBatteryOptimizations(context: Context): Boolean {
    return try {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        pm?.isIgnoringBatteryOptimizations(context.packageName) ?: false
    } catch (_: Throwable) {
        false
    }
}

@Preview(showBackground = true, name = "1. Setup Health Screen (Light)")
@Composable
fun SetupHealthScreenPreview() {
    HyperBridgeTheme {
        SetupHealthScreen(
            onBack = {},
            onNavigateToBugReport = {}
        )
    }
}

@Preview(
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    name = "2. Setup Health Screen (Dark)"
)
@Composable
fun SetupHealthScreenDarkPreview() {
    HyperBridgeTheme {
        SetupHealthScreen(
            onBack = {},
            onNavigateToBugReport = {}
        )
    }
}

@Preview(showBackground = true, name = "Hero Banner Preview")
@Composable
fun SystemHealthHeroBannerPreview() {
    HyperBridgeTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            SystemHealthHeroBanner(grantedCount = 4, totalCount = 4)
            Spacer(modifier = Modifier.height(16.dp))
            SystemHealthHeroBanner(grantedCount = 2, totalCount = 4)
        }
    }
}