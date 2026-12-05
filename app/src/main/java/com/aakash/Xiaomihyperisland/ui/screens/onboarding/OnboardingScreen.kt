package com.aakash.Xiaomihyperisland.ui.screens.onboarding

import android.Manifest
import android.annotation.SuppressLint
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.interaction.MutableInteractionSource
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.aakash.Xiaomihyperisland.BuildConfig
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.data.AppPreferences
import com.aakash.Xiaomihyperisland.models.IslandConfig
import com.aakash.Xiaomihyperisland.models.IslandLimitMode
import com.aakash.Xiaomihyperisland.models.NotificationType
import com.aakash.Xiaomihyperisland.ui.components.EngineOptionCard
import com.aakash.Xiaomihyperisland.ui.components.EnginePreview
import com.aakash.Xiaomihyperisland.ui.components.HyperAppLogo
import com.aakash.Xiaomihyperisland.ui.components.HyperMotion
import com.aakash.Xiaomihyperisland.ui.components.HyperSlider
import com.aakash.Xiaomihyperisland.ui.components.HyperSteppedSlider
import com.aakash.Xiaomihyperisland.ui.components.HyperThemeGradientBackground
import com.aakash.Xiaomihyperisland.ui.components.PermanentIslandPreview
import com.aakash.Xiaomihyperisland.ui.components.hyperBouncePress
import com.aakash.Xiaomihyperisland.ui.components.formatSeconds
import com.aakash.Xiaomihyperisland.ui.components.timeoutSteps
import com.aakash.Xiaomihyperisland.ui.theme.HyperBridgeTheme
import com.aakash.Xiaomihyperisland.ui.theme.HyperColors
import com.aakash.Xiaomihyperisland.ui.theme.HyperIconBadge
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme
import com.aakash.Xiaomihyperisland.ui.theme.LocalHyperHaptics
import com.aakash.Xiaomihyperisland.util.DeviceUtils
import com.aakash.Xiaomihyperisland.util.isNotificationServiceEnabled
import com.aakash.Xiaomihyperisland.util.isPostNotificationsEnabled
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val isCN = remember { DeviceUtils.isCNRom }
    val isXiaomi = remember { DeviceUtils.isXiaomi }
    val isCompatibleOS = remember { DeviceUtils.isCompatibleOS() }
    val canProceedCompat = isXiaomi && isCompatibleOS
    
    val context = LocalContext.current
    val prefs = remember { AppPreferences(context) }
    val useNativeLiveUpdates by prefs.useNativeLiveUpdates.collectAsState(initial = false)
    val needsShizuku = !useNativeLiveUpdates && isCN

    val isShizukuWorkaroundEnabled by prefs.isShizukuWorkaroundEnabled.collectAsState(initial = false)
    val isShizukuPermissionGranted by com.aakash.Xiaomihyperisland.util.ShizukuManager.isPermissionGranted.collectAsState()

    val totalPages = if (needsShizuku) 18 else 17
    val pagerState = rememberPagerState(pageCount = { totalPages })
    val scope = rememberCoroutineScope()

    // Handle Hardware Back Button
    BackHandler(enabled = pagerState.currentPage > 1) {
        scope.launch {
            pagerState.animateScrollToPage(
                page = pagerState.currentPage - 1,
                animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)
            )
        }
    }

    // --- Permissions State ---
    var isListenerGranted by remember { mutableStateOf(isNotificationServiceEnabled(context)) }
    var isPostGranted by remember { mutableStateOf(isPostNotificationsEnabled(context)) }
    var isOverlayGranted by remember { mutableStateOf(Settings.canDrawOverlays(context)) }

    // --- Compatibility Logic ---
    // Moved up

    // --- Permission Launcher ---
    val postPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted -> isPostGranted = isGranted }
    )

    // --- Lifecycle Observer ---
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isListenerGranted = isNotificationServiceEnabled(context)
                isPostGranted = isPostNotificationsEnabled(context)
                isOverlayGranted = Settings.canDrawOverlays(context)
                if (isListenerGranted) {
                    com.aakash.Xiaomihyperisland.service.ListenerWatchdog.ensureBound(context)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val hyperColors = HyperUiTheme.colors
    val haptics = LocalHyperHaptics.current
    var showSetupCompleteOverlay by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = hyperColors.background,
            topBar = {
                if (pagerState.currentPage > 0) {
                    val animatedProgress by animateFloatAsState(
                        targetValue = pagerState.currentPage.toFloat() / (totalPages - 1).coerceAtLeast(1).toFloat(),
                        animationSpec = HyperMotion.SoftBounceSpring,
                        label = "OnboardingProgress"
                    )
                    val progressBarColor = lerpColor(
                        hyperColors.brand,
                        hyperColors.success,
                        animatedProgress.coerceIn(0f, 1f)
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 24.dp, vertical = 12.dp)
                    ) {
                        LinearProgressIndicator(
                            progress = { animatedProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(CircleShape)
                                .testTag("onboarding_progress_bar"),
                            color = progressBarColor,
                            trackColor = hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.45f else 0.78f),
                            strokeCap = StrokeCap.Round
                        )
                    }
                }
            },
            bottomBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .navigationBarsPadding(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val currentPage = pagerState.currentPage
                    val isLastPage = currentPage == totalPages - 1

                    if (currentPage == 0) {
                        val startInteraction = remember { MutableInteractionSource() }
                        Button(
                            onClick = {
                                haptics.tap()
                                scope.launch {
                                    pagerState.animateScrollToPage(
                                        page = 1,
                                        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)
                                    )
                                }
                            },
                            interactionSource = startInteraction,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("onboarding_get_started_button")
                                .hyperBouncePress(startInteraction, pressedScale = 0.96f),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = hyperColors.brand,
                                contentColor = HyperColors.HyperWhite
                            )
                        ) {
                            Text(
                                stringResource(R.string.get_started),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                    val canProceed = if (needsShizuku) {
                        when (currentPage) {
                            1 -> canProceedCompat || BuildConfig.DEBUG
                            2 -> isPostGranted
                            3 -> isListenerGranted
                            4 -> isOverlayGranted
                            12 -> {
                                // If they turn the workaround off, they can proceed without permission
                                !isShizukuWorkaroundEnabled || isShizukuPermissionGranted || BuildConfig.DEBUG
                            }
                            else -> true
                        }
                    } else {
                        when (currentPage) {
                            1 -> canProceedCompat || BuildConfig.DEBUG
                            2 -> isPostGranted
                            3 -> isListenerGranted
                            4 -> isOverlayGranted
                            else -> true
                        }
                    }

                    if (currentPage > 1) {
                        val backInteraction = remember { MutableInteractionSource() }
                        OutlinedButton(
                            onClick = {
                                haptics.tap()
                                scope.launch {
                                    pagerState.animateScrollToPage(
                                        page = currentPage - 1,
                                        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)
                                    )
                                }
                            },
                            interactionSource = backInteraction,
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .testTag("onboarding_back_button")
                                .hyperBouncePress(backInteraction, pressedScale = 0.95f),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, hyperColors.divider),
                            contentPadding = PaddingValues(0.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.back),
                                style = MaterialTheme.typography.labelLarge,
                                fontSize = 16.sp,
                                color = hyperColors.primaryText
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    val nextInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = {
                            if (isLastPage) {
                                showSetupCompleteOverlay = true
                            } else {
                                haptics.tap()
                                scope.launch {
                                    pagerState.animateScrollToPage(
                                        page = currentPage + 1,
                                        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)
                                    )
                                }
                            }
                        },
                        interactionSource = nextInteraction,
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .testTag(if (isLastPage) "onboarding_finish_button" else "onboarding_next_button")
                            .hyperBouncePress(nextInteraction, pressedScale = 0.95f),
                        enabled = canProceed && !showSetupCompleteOverlay,
                        shape = RoundedCornerShape(18.dp),
                        contentPadding = PaddingValues(0.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isLastPage) hyperColors.success else hyperColors.blue,
                            contentColor = HyperColors.HyperWhite
                        )
                    ) {
                        Text(
                            text = stringResource(if (isLastPage) R.string.finish else R.string.next),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    ) { padding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            userScrollEnabled = false
        ) { page ->
            val adjustedPage = if (needsShizuku && page > 12) page - 1 else page
            
            if (needsShizuku && page == 12) {
                ShizukuPage(prefs)
            } else {
                when (adjustedPage) {
                    0 -> WelcomePage()
                    1 -> CompatibilityPage()
                    2 -> PostPermissionPage(
                        isGranted = isPostGranted,
                        onRequest = {
                            postPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    )
                    3 -> ListenerPermissionPage(context, isListenerGranted)
                    4 -> OverlayPermissionPage(context, isOverlayGranted)
                    5 -> FeaturedNotificationCheckPage(context)
                    6 -> OptimizationPage(context)
                    7 -> ExplanationPage()
                    8 -> PrivacyPage()
                    9 -> CustomizationPage()
                    10 -> TriggersConfigPage(prefs)
                    11 -> EngineConfigPage(prefs)
                    12 -> PriorityEducationPage(prefs)
                    13 -> BehaviorConfigPage(prefs)
                    14 -> DndConfigPage(prefs)
                    15 -> AutoHideConfigPage(prefs)
                    16 -> PermanentIslandConfigPage(prefs)
                }
            }
        }
    }

        AnimatedVisibility(
            visible = showSetupCompleteOverlay,
            enter = fadeIn(tween(240)),
            exit = fadeOut(tween(220))
        ) {
            SetupCompleteCelebrationOverlay(
                onContinue = onFinish
            )
        }
    }
}

@Composable
private fun SetupCompleteCelebrationOverlay(
    onContinue: () -> Unit
) {
    val hyperColors = HyperUiTheme.colors
    val haptics = LocalHyperHaptics.current
    var revealed by remember { mutableStateOf(false) }

    val badgeScale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.35f,
        animationSpec = spring(
            dampingRatio = 0.48f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "SetupCompleteBadgeScale"
    )
    val ringScale by animateFloatAsState(
        targetValue = if (revealed) 1.65f else 0.7f,
        animationSpec = tween(durationMillis = 850),
        label = "SetupCompleteRingScale"
    )
    val ringAlpha by animateFloatAsState(
        targetValue = if (revealed) 0f else 0.45f,
        animationSpec = tween(durationMillis = 850),
        label = "SetupCompleteRingAlpha"
    )

    LaunchedEffect(Unit) {
        revealed = true
        haptics.confirm()
        delay(1450L)
        onContinue()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(hyperColors.background.copy(alpha = 0.97f))
            .padding(28.dp)
            .testTag("setup_complete_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .graphicsLayer {
                            scaleX = ringScale
                            scaleY = ringScale
                            alpha = ringAlpha
                        }
                        .border(width = 3.dp, color = hyperColors.success, shape = CircleShape)
                )
                Surface(
                    shape = CircleShape,
                    color = hyperColors.success.copy(alpha = 0.14f),
                    border = BorderStroke(2.dp, hyperColors.success.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .size(104.dp)
                        .graphicsLayer {
                            scaleX = badgeScale
                            scaleY = badgeScale
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = HyperIcons.CheckCircle,
                            contentDescription = stringResource(R.string.setup_complete_title),
                            tint = hyperColors.success,
                            modifier = Modifier.size(54.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            AnimatedVisibility(
                visible = revealed,
                enter = slideInVertically(initialOffsetY = { it / 2 }, animationSpec = tween(360)) +
                    fadeIn(tween(320)) +
                    scaleIn(initialScale = 0.92f)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.setup_complete_title),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = hyperColors.primaryText,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.setup_complete_subtitle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = hyperColors.secondaryText,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun DndConfigPage(prefs: AppPreferences) {
    val hyperColors = HyperUiTheme.colors
    val autoDetect by prefs.autoDetectDndFlow.collectAsState(initial = false)
    val isDndEnabled by prefs.isDndModeEnabledFlow.collectAsState(initial = false)
    val scope = rememberCoroutineScope()

    OnboardingPageLayout(
        title = stringResource(R.string.dnd_mode_title),
        description = stringResource(R.string.dnd_mode_desc),
        icon = HyperIcons.DndMoon,
        iconColor = hyperColors.purple
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            ListOptionCard(
                title = stringResource(R.string.dnd_auto_detect),
                subtitle = stringResource(R.string.dnd_auto_detect_desc),
                icon = HyperIcons.SettingsGear,
                iconTint = hyperColors.blue,
                shape = RoundedCornerShape(24.dp, 24.dp, 4.dp, 4.dp),
                onClick = { scope.launch { prefs.setAutoDetectDnd(!autoDetect) } },
                trailingContent = {
                    Switch(checked = autoDetect, onCheckedChange = { scope.launch { prefs.setAutoDetectDnd(it) } })
                }
            )

            ListOptionCard(
                title = stringResource(R.string.dnd_manual_toggle),
                subtitle = stringResource(R.string.dnd_manual_toggle_desc),
                icon = HyperIcons.Notifications,
                iconTint = hyperColors.purple,
                shape = RoundedCornerShape(4.dp, 4.dp, 24.dp, 24.dp),
                onClick = { scope.launch { prefs.setDndModeEnabled(!isDndEnabled) } },
                trailingContent = {
                    Switch(checked = isDndEnabled, onCheckedChange = { scope.launch { prefs.setDndModeEnabled(it) } })
                }
            )
        }
    }
}

// ==========================================
//              PAGE COMPOSABLES
// ==========================================

@Composable
fun WelcomePage() {
    val hyperColors = HyperUiTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.weight(0.6f))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, hyperColors.brand.copy(alpha = 0.25f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                HyperThemeGradientBackground(
                    accentColor = hyperColors.blue,
                    secondaryColor = hyperColors.purple,
                    tertiaryColor = hyperColors.xiaomiOrange,
                    modifier = Modifier.fillMaxSize()
                )
                HyperAppLogo(
                    size = 88.dp,
                    cornerRadius = 24.dp,
                    contentDescription = stringResource(R.string.logo_desc)
                )
            }
        }

        Spacer(modifier = Modifier.height(36.dp))

        Text(
            text = stringResource(R.string.welcome_title),
            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
            color = hyperColors.primaryText,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = stringResource(R.string.welcome_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = hyperColors.secondaryText,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
fun ExplanationPage() {
    val hyperColors = HyperUiTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(0.5f))

        Text(
            text = stringResource(R.string.how_it_works),
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            textAlign = TextAlign.Center,
            color = hyperColors.primaryText
        )

        Spacer(modifier = Modifier.height(24.dp))

        EnginePreview(isNative = false)

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = stringResource(R.string.how_it_works_desc),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = hyperColors.secondaryText,
            lineHeight = 24.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = hyperColors.surface),
            border = BorderStroke(0.8.dp, hyperColors.blue.copy(alpha = 0.35f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HyperIconBadge(
                    icon = HyperIcons.Notifications,
                    tint = hyperColors.blue,
                    size = 42.dp,
                    iconSize = 20.dp,
                    cornerRadius = 13.dp
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        stringResource(R.string.floating_setup_onboarding_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = hyperColors.primaryText
                    )
                    Text(
                        stringResource(R.string.floating_setup_onboarding_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = hyperColors.secondaryText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = hyperColors.surface),
            border = BorderStroke(0.8.dp, hyperColors.orange.copy(alpha = 0.35f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HyperIconBadge(
                    icon = HyperIcons.Tune,
                    tint = hyperColors.orange,
                    size = 42.dp,
                    iconSize = 20.dp,
                    cornerRadius = 13.dp
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    stringResource(R.string.beta_warning),
                    style = MaterialTheme.typography.bodyMedium,
                    color = hyperColors.primaryText
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TriggersConfigPage(prefs: AppPreferences) {
    val hyperColors = HyperUiTheme.colors
    val activeTypes by prefs.globalNotificationTypesFlow.collectAsState(initial = emptySet())
    val scope = rememberCoroutineScope()
    var showSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    OnboardingPageLayout(
        title = stringResource(R.string.active_triggers),
        description = stringResource(R.string.active_triggers_global_desc),
        icon = HyperIcons.Notifications,
        iconColor = hyperColors.blue
    ) {
        Button(
            onClick = { showSheet = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = hyperColors.blue,
                contentColor = HyperColors.HyperWhite
            )
        ) {
            Icon(HyperIcons.SettingsGear, null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Text(stringResource(R.string.configure), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.onboarding_can_be_changed),
            style = MaterialTheme.typography.bodySmall,
            color = hyperColors.secondaryText,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        if (showSheet) {
            ModalBottomSheet(
                onDismissRequest = { showSheet = false },
                sheetState = sheetState,
                containerColor = hyperColors.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        stringResource(R.string.active_triggers),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = hyperColors.primaryText,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    NotificationType.configurableEntries.forEach { type ->
                        val isEnabled = activeTypes.contains(type.name)
                        Card(
                            onClick = {
                                scope.launch { prefs.updateGlobalNotificationType(type, !isEnabled) }
                            },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isEnabled) hyperColors.blue.copy(alpha = 0.08f) else hyperColors.surface
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (isEnabled) hyperColors.blue.copy(alpha = 0.45f)
                                else hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.5f else 0.7f)
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = isEnabled, onCheckedChange = null)
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        stringResource(type.labelRes),
                                        fontWeight = FontWeight.Bold,
                                        color = hyperColors.primaryText
                                    )
                                    val descRes = when (type) {
                                        NotificationType.STANDARD -> R.string.type_standard_desc
                                        NotificationType.PROGRESS -> R.string.type_progress_desc
                                        NotificationType.DOWNLOAD -> R.string.type_download_desc
                                        NotificationType.MEDIA -> R.string.type_media_desc
                                        NotificationType.NAVIGATION -> R.string.type_nav_desc
                                        NotificationType.CALL -> R.string.type_call_desc
                                        NotificationType.TIMER -> R.string.type_timer_desc
                                        NotificationType.MESSAGE -> R.string.type_message_desc
                                        NotificationType.SCREEN_RECORDING -> R.string.type_screen_recording_desc
                                    }
                                    Text(
                                        stringResource(descRes),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = hyperColors.secondaryText
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PriorityEducationPage(prefs: AppPreferences) {
    val hyperColors = HyperUiTheme.colors
    val currentMode by prefs.limitModeFlow.collectAsState(initial = IslandLimitMode.MOST_RECENT)
    val scope = rememberCoroutineScope()
    var showSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    OnboardingPageLayout(
        title = stringResource(R.string.priority_edu_title),
        description = stringResource(R.string.priority_edu_desc),
        icon = HyperIcons.LowPriority,
        iconColor = hyperColors.teal
    ) {
        Button(
            onClick = { showSheet = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = hyperColors.teal,
                contentColor = HyperColors.HyperWhite
            )
        ) {
            Icon(HyperIcons.SettingsGear, null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Text(stringResource(R.string.configure), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.onboarding_can_be_changed),
            style = MaterialTheme.typography.bodySmall,
            color = hyperColors.secondaryText,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        if (showSheet) {
            ModalBottomSheet(
                onDismissRequest = { showSheet = false },
                sheetState = sheetState,
                containerColor = hyperColors.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        stringResource(R.string.island_behavior_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = hyperColors.primaryText,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    IslandLimitMode.entries.forEach { mode ->
                        BehaviorOptionCard(
                            mode = mode,
                            isSelected = currentMode == mode,
                            onClick = {
                                scope.launch {
                                    prefs.setLimitMode(mode)
                                    prefs.setPriorityEduShown(true)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BehaviorOptionCard(
    mode: IslandLimitMode,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val hyperColors = HyperUiTheme.colors
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = hyperColors.surface),
        border = BorderStroke(0.8.dp, hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.55f else 0.75f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(selected = isSelected, onClick = null)
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    stringResource(mode.titleRes),
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = hyperColors.primaryText
                )
                Text(
                    stringResource(mode.descRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = hyperColors.secondaryText
                )
            }
        }
    }
}

@Composable
fun BehaviorConfigPage(prefs: AppPreferences) {
    val hyperColors = HyperUiTheme.colors
    val config by prefs.globalConfigFlow.collectAsState(initial = IslandConfig())
    val scope = rememberCoroutineScope()

    OnboardingPageLayout(
        title = stringResource(R.string.island_behavior_title),
        description = stringResource(R.string.behavior_desc_glob_config),
        icon = HyperIcons.SettingsGear,
        iconColor = hyperColors.blue
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            val removeOriginalOn = config.removeOriginalNotification == true

            ListOptionCard(
                title = stringResource(R.string.remove_original_notification),
                subtitle = stringResource(R.string.remove_original_notification_desc),
                icon = HyperIcons.Notifications,
                iconTint = hyperColors.blue,
                shape = RoundedCornerShape(24.dp, 24.dp, 4.dp, 4.dp),
                onClick = {
                    scope.launch {
                        prefs.updateGlobalConfig(config.copy(removeOriginalNotification = !(config.removeOriginalNotification ?: false)))
                    }
                },
                trailingContent = {
                    Checkbox(checked = config.removeOriginalNotification ?: false, onCheckedChange = null)
                }
            )

            AnimatedVisibility(
                visible = removeOriginalOn,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Text(
                    text = stringResource(R.string.remove_original_notification_hidden_warning),
                    style = MaterialTheme.typography.bodySmall,
                    color = hyperColors.alert,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            AnimatedVisibility(
                visible = !removeOriginalOn,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    ListOptionCard(
                        title = stringResource(R.string.dismiss_with_original),
                        subtitle = stringResource(R.string.dismiss_with_original_desc),
                        icon = HyperIcons.DeleteSweep,
                        iconTint = hyperColors.orange,
                        shape = RoundedCornerShape(4.dp),
                        onClick = {
                            scope.launch {
                                prefs.updateGlobalConfig(config.copy(dismissWithOriginal = !(config.dismissWithOriginal ?: false)))
                            }
                        },
                        trailingContent = {
                            Checkbox(
                                checked = config.dismissWithOriginal ?: false,
                                onCheckedChange = null
                            )
                        }
                    )

                    ListOptionCard(
                        title = stringResource(R.string.enable_inline_reply),
                        subtitle = stringResource(R.string.enable_inline_reply_desc),
                        icon = HyperIcons.ReplyArrow,
                        iconTint = hyperColors.green,
                        shape = RoundedCornerShape(4.dp),
                        onClick = {
                            scope.launch {
                                prefs.updateGlobalConfig(config.copy(enableInlineReply = !(config.enableInlineReply ?: true)))
                            }
                        },
                        trailingContent = {
                            Checkbox(
                                checked = config.enableInlineReply ?: true,
                                onCheckedChange = null
                            )
                        }
                    )
                }
            }

            ListOptionCard(
                title = stringResource(R.string.config_shade_title),
                subtitle = stringResource(R.string.config_shade_desc),
                icon = HyperIcons.Info,
                iconTint = hyperColors.teal,
                shape = RoundedCornerShape(4.dp, 4.dp, 24.dp, 24.dp),
                onClick = {
                    scope.launch {
                        prefs.updateGlobalConfig(config.copy(isShowShade = !(config.isShowShade ?: false)))
                    }
                },
                trailingContent = {
                    Checkbox(checked = config.isShowShade ?: false, onCheckedChange = null)
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.onboarding_can_be_changed),
                style = MaterialTheme.typography.bodySmall,
                color = hyperColors.secondaryText,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

@Composable
fun AutoHideConfigPage(prefs: AppPreferences) {
    val hyperColors = HyperUiTheme.colors
    val config by prefs.globalConfigFlow.collectAsState(initial = IslandConfig())
    val scope = rememberCoroutineScope()
    // Timeout is "Enabled" if it's > 0
    val currentTimeout = config.timeout ?: 10
    val isTimeoutEnabled = currentTimeout > 0

    OnboardingPageLayout(
        title = stringResource(R.string.island_behavior_title),
        description = stringResource(R.string.behavior_desc_hide_long),
        icon = HyperIcons.TimerWatch,
        iconColor = hyperColors.orange
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = hyperColors.surface),
            border = BorderStroke(0.8.dp, hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.55f else 0.75f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                // Header with Switch
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HyperIconBadge(
                        icon = HyperIcons.Clock,
                        tint = hyperColors.orange,
                        size = 40.dp,
                        iconSize = 20.dp,
                        cornerRadius = 12.dp
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            stringResource(R.string.auto_hide_island),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium,
                            color = hyperColors.primaryText
                        )
                        Text(
                            text = if (isTimeoutEnabled) stringResource(R.string.hides_after_a_set_time) else stringResource(
                                R.string.behavior_hide_desc
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = hyperColors.secondaryText
                        )
                    }
                    Switch(
                        checked = isTimeoutEnabled,
                        onCheckedChange = { enabled ->
                            // When changing this, we also ensure isFloat is set to track the override
                            val newTimeout = if (enabled) 5 else 0
                            val currentIsFloat = config.isFloat ?: true
                            scope.launch { prefs.updateGlobalConfig(config.copy(timeout = newTimeout, isFloat = currentIsFloat)) }
                        }
                    )
                }

                // Expandable Slider Section
                AnimatedVisibility(
                    visible = isTimeoutEnabled,
                    enter = expandVertically(),
                    exit = shrinkVertically()
                ) {
                    Column {
                        Spacer(Modifier.height(16.dp))

                        // Time Display Label
                        Text(
                            text = formatSeconds(currentTimeout),
                            style = MaterialTheme.typography.titleMedium,
                            color = hyperColors.orange,
                            fontWeight = FontWeight.Bold
                        )

                        // Slider mapping to our steps list
                        HyperSteppedSlider(
                            values = timeoutSteps,
                            selectedValue = currentTimeout,
                            onValueSelected = { selectedSeconds ->
                                val currentIsFloat = config.isFloat ?: true
                                scope.launch { prefs.updateGlobalConfig(config.copy(timeout = selectedSeconds, isFloat = currentIsFloat)) }
                            },
                            modifier = Modifier.testTag("onboarding_autohide_slider")
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CustomizationPage() {
    val hyperColors = HyperUiTheme.colors
    OnboardingPageLayout(
        title = stringResource(R.string.design),
        description = stringResource(R.string.onboard_design_desc),
        icon = HyperIcons.ThemePalette,
        iconColor = hyperColors.purple
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            ListOptionCard(
                title = stringResource(R.string.design_section_themes),
                subtitle = stringResource(R.string.onboard_theme_desc),
                icon = HyperIcons.ThemePalette,
                iconTint = hyperColors.purple,
                shape = RoundedCornerShape(24.dp, 24.dp, 4.dp, 4.dp),
                onClick = {},
                trailingContent = {}
            )
            ListOptionCard(
                title = stringResource(R.string.design_section_widgets),
                subtitle = stringResource(R.string.onboarding_widget_desc),
                icon = HyperIcons.WidgetBlocks,
                iconTint = hyperColors.blue,
                shape = RoundedCornerShape(4.dp, 4.dp, 24.dp, 24.dp),
                onClick = {},
                trailingContent = {}
            )
        }
    }
}

// Shared Layout
@Composable
fun OnboardingPageLayout(
    title: String,
    description: String,
    icon: ImageVector? = null,
    iconColor: Color = HyperUiTheme.colors.blue,
    content: @Composable ColumnScope.() -> Unit
) {
    val hyperColors = HyperUiTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(0.5f))

        // HyperOS Squircle Icon Badge
        if (icon != null) {
            HyperIconBadge(
                icon = icon,
                tint = iconColor,
                size = 104.dp,
                iconSize = 48.dp,
                cornerRadius = 30.dp
            )
            Spacer(modifier = Modifier.height(36.dp))
        }

        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            textAlign = TextAlign.Center,
            color = hyperColors.primaryText
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = description,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = hyperColors.secondaryText,
            lineHeight = 24.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Content Area
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }

        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
fun EngineConfigPage(prefs: AppPreferences) {
    val useNative by prefs.useNativeLiveUpdates.collectAsState(initial = false)
    val scope = rememberCoroutineScope()

    OnboardingPageLayout(
        title = stringResource(R.string.engine_config_title),
        description = stringResource(R.string.engine_desc)
    ) {
        EnginePreview(isNative = useNative)

        Spacer(modifier = Modifier.height(24.dp))

        EngineOptionCard(
            title = stringResource(R.string.engine_xiaomi_title),
            description = stringResource(R.string.engine_xiaomi_desc),
            isSelected = !useNative,
            onClick = { scope.launch { prefs.setUseNativeLiveUpdates(false) } }
        )

        Spacer(modifier = Modifier.height(12.dp))

        EngineOptionCard(
            title = stringResource(R.string.engine_native_title),
            description = stringResource(R.string.engine_native_desc),
            isSelected = useNative,
            onClick = { scope.launch { prefs.setUseNativeLiveUpdates(true) } }
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.onboarding_can_be_changed),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

@Composable
fun PrivacyPage() {
    val hyperColors = HyperUiTheme.colors
    OnboardingPageLayout(
        title = stringResource(R.string.privacy_title),
        description = stringResource(R.string.privacy_desc),
        icon = HyperIcons.ShieldCheck,
        iconColor = hyperColors.green
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = hyperColors.surface),
            border = BorderStroke(0.8.dp, hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.55f else 0.75f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HyperIconBadge(
                    icon = HyperIcons.WifiOff,
                    tint = hyperColors.teal,
                    size = 42.dp,
                    iconSize = 20.dp,
                    cornerRadius = 13.dp
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        stringResource(R.string.privacy_card_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = hyperColors.primaryText
                    )
                    Text(
                        stringResource(R.string.privacy_card_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = hyperColors.secondaryText
                    )
                }
            }
        }
    }
}

@Composable
fun CompatibilityPage() {
    val hyperColors = HyperUiTheme.colors
    val isXiaomi = DeviceUtils.isXiaomi
    val isCompatibleOS = DeviceUtils.isCompatibleOS()
    val isCN = DeviceUtils.isCNRom
    val osVersion = DeviceUtils.getHyperOSVersion()
    val deviceName = DeviceUtils.getDeviceMarketName()

    val (icon, color, titleRes, descRes) = when {
        !isXiaomi -> Quad(HyperIcons.PhoneDevice, hyperColors.alert, R.string.unsupported_device, R.string.req_xiaomi)
        !isCompatibleOS -> Quad(HyperIcons.PhoneDevice, hyperColors.alert, R.string.unsupported_device, R.string.req_hyperos)
        else -> Quad(HyperIcons.PhoneDevice, hyperColors.success, R.string.device_compatible, R.string.compatible_msg)
    }

    OnboardingPageLayout(
        title = stringResource(titleRes),
        description = stringResource(descRes),
        icon = icon,
        iconColor = color
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            ListOptionCard(
                title = Build.MANUFACTURER.uppercase(),
                subtitle = deviceName,
                icon = HyperIcons.Smartphone,
                iconTint = color,
                shape = RoundedCornerShape(24.dp, 24.dp, 4.dp, 4.dp),
                onClick = {},
                trailingContent = {}
            )
            ListOptionCard(
                title = stringResource(R.string.system_version),
                subtitle = osVersion,
                icon = HyperIcons.Info,
                iconTint = hyperColors.blue,
                shape = RoundedCornerShape(4.dp, 4.dp, 24.dp, 24.dp),
                onClick = {},
                trailingContent = {}
            )

            if (isCN && isXiaomi) {
                Spacer(modifier = Modifier.height(10.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = hyperColors.alertContainer),
                    border = BorderStroke(0.8.dp, hyperColors.alert.copy(alpha = 0.35f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(HyperIcons.Warning, null, tint = hyperColors.alert)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            stringResource(R.string.warning_cn_rom_title),
                            style = MaterialTheme.typography.bodySmall,
                            color = hyperColors.primaryText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ShizukuPage(prefs: AppPreferences) {
    val context = LocalContext.current
    val hyperColors = HyperUiTheme.colors
    val scope = rememberCoroutineScope()

    val isShizukuInstalled = remember { com.aakash.Xiaomihyperisland.util.ShizukuManager.isShizukuInstalled(context) }
    val isShizukuRunning by com.aakash.Xiaomihyperisland.util.ShizukuManager.isShizukuRunning.collectAsState()
    val isPermissionGranted by com.aakash.Xiaomihyperisland.util.ShizukuManager.isPermissionGranted.collectAsState()
    val isWorkaroundEnabled by prefs.isShizukuWorkaroundEnabled.collectAsState(initial = false)

    OnboardingPageLayout(
        title = stringResource(R.string.shizuku_workaround_title),
        description = stringResource(R.string.shizuku_workaround_desc),
        icon = HyperIcons.Tune,
        iconColor = hyperColors.orange
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.shizuku_enable_workaround),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = hyperColors.primaryText
            )
            Switch(
                checked = isWorkaroundEnabled,
                onCheckedChange = { scope.launch { prefs.setShizukuWorkaroundEnabled(it) } },
                enabled = isShizukuInstalled
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (!isShizukuInstalled) {
            Card(
                colors = CardDefaults.cardColors(containerColor = hyperColors.alertContainer),
                border = BorderStroke(0.8.dp, hyperColors.alert.copy(alpha = 0.35f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(HyperIcons.Warning, null, tint = hyperColors.alert)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        stringResource(R.string.shizuku_not_installed),
                        style = MaterialTheme.typography.bodyMedium,
                        color = hyperColors.primaryText
                    )
                }
            }
        } else if (isWorkaroundEnabled) {
            ListOptionCard(
                title = stringResource(if (isPermissionGranted) R.string.perm_granted else R.string.shizuku_status_running),
                subtitle = stringResource(if (isPermissionGranted) R.string.shizuku_status_running else R.string.shizuku_permission_denied),
                icon = if (isPermissionGranted) HyperIcons.ShieldCheck else HyperIcons.Warning,
                iconTint = if (isPermissionGranted) hyperColors.success else hyperColors.alert,
                shape = RoundedCornerShape(24.dp),
                onClick = {},
                trailingContent = {}
            )
        }

        if (isShizukuInstalled && isWorkaroundEnabled) {
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    if (!isPermissionGranted) {
                        com.aakash.Xiaomihyperisland.util.ShizukuManager.requestPermission(context, 1)
                    }
                },
                enabled = !isPermissionGranted,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = hyperColors.blue,
                    contentColor = HyperColors.HyperWhite
                )
            ) {
                Text(
                    stringResource(if (isPermissionGranted) R.string.perm_granted else R.string.shizuku_request_permission),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
fun ListOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    shape: Shape,
    onClick: () -> Unit,
    iconTint: Color = HyperUiTheme.colors.blue,
    trailingContent: (@Composable () -> Unit)? = null
) {
    val hyperColors = HyperUiTheme.colors
    val haptics = LocalHyperHaptics.current
    val interactionSource = remember { MutableInteractionSource() }
    Card(
        onClick = {
            haptics.tap()
            onClick()
        },
        interactionSource = interactionSource,
        colors = CardDefaults.cardColors(containerColor = hyperColors.surface),
        border = BorderStroke(0.8.dp, hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.55f else 0.75f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = shape,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 84.dp)
            .hyperBouncePress(interactionSource, pressedScale = 0.965f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HyperIconBadge(
                icon = icon,
                tint = iconTint,
                size = 40.dp,
                iconSize = 20.dp,
                cornerRadius = 12.dp
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium, color = hyperColors.primaryText)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = hyperColors.secondaryText)
            }
            if (trailingContent != null) {
                Spacer(Modifier.width(8.dp))
                trailingContent()
            }
        }
    }
}

// Helper
data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

// --- 5. POST PERMISSION PAGE ---
@Composable
fun PostPermissionPage(isGranted: Boolean, onRequest: () -> Unit) {
    val hyperColors = HyperUiTheme.colors
    OnboardingPageLayout(
        title = stringResource(R.string.show_island),
        description = stringResource(R.string.perm_post_desc),
        icon = HyperIcons.Notifications,
        iconColor = if (isGranted) hyperColors.success else hyperColors.blue
    ) {
        // FIX: Standard Button, Disabled when granted, Text changes, No Icon
        Button(
            onClick = { if (!isGranted) onRequest() },
            enabled = !isGranted,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = hyperColors.blue,
                contentColor = HyperColors.HyperWhite
            )
        ) {
            Text(
                stringResource(if (isGranted) R.string.perm_granted else R.string.allow_notifications),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

// --- 6. LISTENER PERMISSION PAGE ---
@Composable
fun ListenerPermissionPage(context: Context, isGranted: Boolean) {
    val hyperColors = HyperUiTheme.colors
    OnboardingPageLayout(
        title = stringResource(R.string.read_data),
        description = stringResource(R.string.perm_listener_desc),
        icon = HyperIcons.Notifications,
        iconColor = if (isGranted) hyperColors.success else hyperColors.purple
    ) {
        // FIX: Standard Button, Disabled when granted, Text changes, No Icon
        Button(
            onClick = {
                if (!isGranted) {
                    context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                }
            },
            enabled = !isGranted,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = hyperColors.purple,
                contentColor = HyperColors.HyperWhite
            )
        ) {
            Text(
                stringResource(if (isGranted) R.string.perm_granted else R.string.open_settings),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
fun FeaturedNotificationCheckPage(context: Context) {
    val hyperColors = HyperUiTheme.colors
    val isSupported = remember { com.aakash.Xiaomihyperisland.util.XiaomiNotificationHelper.isSupportIsland() }

    // We want to re-check when returning to this page, so we use a LaunchedEffect
    var isGranted by remember { mutableStateOf(false) }

    androidx.compose.runtime.LaunchedEffect(isSupported) {
        if (!isSupported) return@LaunchedEffect
        while (true) {
            isGranted = com.aakash.Xiaomihyperisland.util.XiaomiNotificationHelper.hasFocusPermission(context)
            kotlinx.coroutines.delay(1000L)
        }
    }

    OnboardingPageLayout(
        title = stringResource(R.string.featured_notifications_check),
        description = stringResource(R.string.featured_notifications_check_desc),
        icon = HyperIcons.Info,
        iconColor = if (isGranted) hyperColors.success else hyperColors.teal
    ) {
        if (!isSupported) {
            Text(
                stringResource(R.string.featured_notifications_not_supported),
                color = hyperColors.secondaryText,
                style = MaterialTheme.typography.titleMedium
            )
        } else {
            Button(
                onClick = {
                    if (!isGranted) {
                        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        }
                        context.startActivity(intent)
                    }
                },
                enabled = !isGranted,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = hyperColors.teal,
                    contentColor = HyperColors.HyperWhite
                )
            ) {
                Text(
                    stringResource(if (isGranted) R.string.system_integration_enabled else R.string.featured_notifications_open_settings),
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (!isGranted) {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = hyperColors.surface),
                    border = BorderStroke(0.8.dp, hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.55f else 0.75f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(HyperIcons.WidgetBlocks, contentDescription = null, tint = hyperColors.blue, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                stringResource(R.string.featured_notifications_shizuku_alternative),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = hyperColors.primaryText
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            stringResource(R.string.featured_notifications_shizuku_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = hyperColors.secondaryText
                        )
                    }
                }
            }
        }
    }
}

// --- 7. OPTIMIZATION PAGE ---
@SuppressLint("BatteryLife")
@Composable
fun OptimizationPage(context: Context) {
    val hyperColors = HyperUiTheme.colors
    OnboardingPageLayout(
        title = stringResource(R.string.device_optimization),
        description = stringResource(R.string.optimization_desc),
        icon = HyperIcons.BatteryAlert,
        iconColor = hyperColors.batteryWarning
    ) {
        Button(
            onClick = {
                try {
                    val intent = Intent()
                    intent.component = android.content.ComponentName(
                        "com.miui.securitycenter",
                        "com.miui.permcenter.autostart.AutoStartManagementActivity"
                    )
                    context.startActivity(intent)
                } catch (_: Exception) { }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = hyperColors.blue,
                contentColor = HyperColors.HyperWhite
            )
        ) {
            Text(stringResource(R.string.enable_autostart), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = {
                try {
                    val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                        data = "package:${context.packageName}".toUri()
                    }
                    context.startActivity(intent)
                } catch (_: Exception) { }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, hyperColors.divider)
        ) {
            Text(
                stringResource(R.string.set_battery_no_restrictions),
                style = MaterialTheme.typography.bodyLarge,
                color = hyperColors.primaryText
            )
        }
    }
}

@Preview(showBackground = true, apiLevel = 36)
@Composable
fun OnboardingScreenPreview() {
    HyperBridgeTheme {
        OnboardingScreen(onFinish = {})
    }
}

@Preview(showBackground = true, apiLevel = 36)
@Composable
fun WelcomePagePreview() {
    HyperBridgeTheme {
        WelcomePage()
    }
}

@Preview(showBackground = true, apiLevel = 36)
@Composable
fun ExplanationPagePreview() {
    HyperBridgeTheme {
        ExplanationPage()
    }
}

@Preview(showBackground = true, apiLevel = 36)
@Composable
fun PrivacyPagePreview() {
    HyperBridgeTheme {
        PrivacyPage()
    }
}

@Preview(showBackground = true, apiLevel = 36)
@Composable
fun CompatibilityPagePreview() {
    HyperBridgeTheme {
        CompatibilityPage()
    }
}

@Preview(showBackground = true, apiLevel = 36)
@Composable
fun PostPermissionPagePreview() {
    HyperBridgeTheme {
        PostPermissionPage(isGranted = false, onRequest = {})
    }
}

@Preview(showBackground = true, apiLevel = 36)
@Composable
fun ListenerPermissionPagePreview() {
    HyperBridgeTheme {
        ListenerPermissionPage(context = LocalContext.current, isGranted = false)
    }
}

@Preview(showBackground = true, apiLevel = 36)
@Composable
fun TriggersConfigPagePreview() {
    HyperBridgeTheme {
        TriggersConfigPage(prefs = AppPreferences(LocalContext.current))
    }
}

@Preview(showBackground = true, apiLevel = 36)
@Composable
fun PriorityEducationPagePreview() {
    HyperBridgeTheme {
        PriorityEducationPage(prefs = AppPreferences(LocalContext.current))
    }
}

@Preview(showBackground = true, apiLevel = 36)
@Composable
fun BehaviorConfigPagePreview() {
    HyperBridgeTheme {
        BehaviorConfigPage(prefs = AppPreferences(LocalContext.current))
    }
}

@Preview(showBackground = true, apiLevel = 36)
@Composable
fun CustomizationPagePreview() {
    HyperBridgeTheme {
        CustomizationPage()
    }
}

@Preview(showBackground = true, apiLevel = 36)
@Composable
fun EngineConfigPagePreview() {
    HyperBridgeTheme {
        EngineConfigPage(prefs = AppPreferences(LocalContext.current))
    }
}

@Preview(showBackground = true, apiLevel = 36)
@Composable
fun OptimizationPagePreview() {
    HyperBridgeTheme {
        OptimizationPage(context = LocalContext.current)
    }
}

@Preview(showBackground = true, apiLevel = 36)
@Composable
fun AutoHidePagePreview(){
    HyperBridgeTheme {
        AutoHideConfigPage(prefs = AppPreferences(LocalContext.current))
    }
}

@Composable
fun PermanentIslandConfigPage(prefs: AppPreferences) {
    val hyperColors = HyperUiTheme.colors
    val isEnabled by prefs.isPermanentIslandEnabledFlow.collectAsState(initial = false)
    val islandWidth by prefs.permanentIslandWidthFlow.collectAsState(initial = 0)

    var sliderValue by androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    var isDragging by androidx.compose.runtime.remember { mutableStateOf(false) }

    androidx.compose.runtime.LaunchedEffect(islandWidth) {
        if (!isDragging) {
            sliderValue = islandWidth.toFloat()
        }
    }

    val scope = rememberCoroutineScope()

    OnboardingPageLayout(
        title = stringResource(R.string.permanent_island_title),
        description = stringResource(R.string.permanent_island_desc),
        iconColor = hyperColors.blue
    ) {
        PermanentIslandPreview(islandWidthValue = if (isDragging) sliderValue.toInt() else islandWidth)

        Spacer(Modifier.height(24.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = hyperColors.surface),
            border = BorderStroke(0.8.dp, hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.55f else 0.75f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            stringResource(R.string.permanent_island_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium,
                            color = hyperColors.primaryText
                        )
                    }
                    Switch(
                        checked = isEnabled,
                        onCheckedChange = { checked ->
                            scope.launch { prefs.setPermanentIslandEnabled(checked) }
                        }
                    )
                }

                if (isEnabled) {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.permanent_island_width),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium,
                        color = hyperColors.primaryText
                    )
                    HyperSlider(
                        value = sliderValue,
                        onValueChange = { value ->
                            isDragging = true
                            sliderValue = value
                            scope.launch {
                                prefs.setPermanentIslandWidth(value.toInt())
                            }
                        },
                        onValueChangeFinished = {
                            isDragging = false
                        },
                        valueRange = 0f..20f,
                        hapticStep = 1f,
                        modifier = Modifier.testTag("onboarding_permanent_width_slider")
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, apiLevel = 36)
@Composable
fun PermanentIslandConfigPagePreview() {
    HyperBridgeTheme {
        PermanentIslandConfigPage(prefs = AppPreferences(LocalContext.current))
    }
}

// --- 8. OVERLAY PERMISSION PAGE ---
@Composable
fun OverlayPermissionPage(context: Context, isGranted: Boolean) {
    val hyperColors = HyperUiTheme.colors
    OnboardingPageLayout(
        title = stringResource(R.string.perm_display_title),
        description = stringResource(R.string.perm_display_onboard_desc),
        icon = HyperIcons.Layers,
        iconColor = if (isGranted) hyperColors.success else hyperColors.blue
    ) {
        Button(
            onClick = {
                if (!isGranted) {
                    val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION).apply {
                        data = "package:${context.packageName}".toUri()
                    }
                    context.startActivity(intent)
                }
            },
            enabled = !isGranted,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = hyperColors.blue,
                contentColor = HyperColors.HyperWhite
            )
        ) {
            Text(
                stringResource(if (isGranted) R.string.perm_granted else R.string.open_settings),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}