package com.aakash.Xiaomihyperisland

import android.content.Context
import android.os.Bundle
import androidx.activity.BackEventCompat
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation3.ui.NavDisplay
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import com.aakash.Xiaomihyperisland.data.AppPreferences
import com.aakash.Xiaomihyperisland.data.AppThemeMode
import com.aakash.Xiaomihyperisland.data.db.AppDatabase
import com.aakash.Xiaomihyperisland.service.ListenerWatchdog
import com.aakash.Xiaomihyperisland.service.ServiceHealthNotifier
import com.aakash.Xiaomihyperisland.ui.components.ChangelogSheet
import com.aakash.Xiaomihyperisland.ui.components.HyperLaunchSplashOverlay
import com.aakash.Xiaomihyperisland.ui.components.HyperMotion
import com.aakash.Xiaomihyperisland.ui.components.LocalBlurEffectsEnabled
import com.aakash.Xiaomihyperisland.ui.components.LocalSplashTransitionState
import com.aakash.Xiaomihyperisland.ui.components.SplashTransitionState
import com.aakash.Xiaomihyperisland.ui.navigation.Navigator
import com.aakash.Xiaomihyperisland.ui.navigation.Screen
import com.aakash.Xiaomihyperisland.ui.navigation.mainNavGraph
import com.aakash.Xiaomihyperisland.ui.navigation.rememberNavigationState
import com.aakash.Xiaomihyperisland.models.widget.CustomFontRepository
import com.aakash.Xiaomihyperisland.ui.navigation.toEntries
import com.aakash.Xiaomihyperisland.ui.theme.AppFontMode
import com.aakash.Xiaomihyperisland.ui.theme.HyperBridgeTheme
import com.aakash.Xiaomihyperisland.ui.theme.LocalHapticsEnabled
import com.aakash.Xiaomihyperisland.ui.theme.LocalHyperHaptics
import com.aakash.Xiaomihyperisland.ui.theme.rememberHyperHaptics
import com.aakash.Xiaomihyperisland.ui.theme.resolveAppFontFamilies
import com.aakash.Xiaomihyperisland.util.BackupManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

import androidx.activity.enableEdgeToEdge

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val prefs = remember { AppPreferences(this) }
            val fontRepository = remember { CustomFontRepository(this) }
            val themeMode by prefs.appThemeModeFlow.collectAsState(initial = AppThemeMode.LIGHT)
            val hapticsEnabled by prefs.hapticFeedbackEnabledFlow.collectAsState(initial = true)
            val blurEffectsEnabled by prefs.blurEffectsEnabledFlow.collectAsState(initial = true)
            val fontMode by prefs.appFontModeFlow.collectAsState(initial = AppFontMode.BUNDLED)
            val customFontFile by prefs.appCustomFontFileFlow.collectAsState(initial = null)
            val customFontFamily = remember(fontMode, customFontFile) {
                if (fontMode == AppFontMode.CUSTOM) {
                    fontRepository.resolveComposeFontFamily(customFontFile)
                } else null
            }
            val effectiveFontMode = if (fontMode == AppFontMode.CUSTOM && customFontFamily == null) {
                AppFontMode.BUNDLED
            } else {
                fontMode
            }
            val fontFamilies = remember(effectiveFontMode, customFontFamily) {
                resolveAppFontFamilies(effectiveFontMode, customFontFamily)
            }
            val darkTheme = when (themeMode) {
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }
            val hyperHaptics = rememberHyperHaptics(enabled = hapticsEnabled)

            var showLaunchSplash by rememberSaveable { mutableStateOf(true) }
            var isSplashMinTimeElapsed by remember { mutableStateOf(false) }
            var isDestinationReady by remember { mutableStateOf(false) }
            val splashState = remember {
                SplashTransitionState().apply {
                    hideDestinationLogo = showLaunchSplash
                }
            }

            LaunchedEffect(Unit) {
                delay(2100L)
                isSplashMinTimeElapsed = true
            }

            HyperBridgeTheme(
                darkTheme = darkTheme,
                fontFamilies = fontFamilies
            ) {
                CompositionLocalProvider(
                    LocalHapticsEnabled provides hapticsEnabled,
                    LocalHyperHaptics provides hyperHaptics,
                    LocalBlurEffectsEnabled provides blurEffectsEnabled,
                    LocalSplashTransitionState provides splashState
                ) {
                    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            MainRootNavigation(
                                onDestinationReady = { isDestinationReady = true },
                                onExit = { finish() }
                            )
                            if (showLaunchSplash) {
                                HyperLaunchSplashOverlay(
                                    isMinTimeElapsed = isSplashMinTimeElapsed,
                                    isDestinationReady = isDestinationReady,
                                    splashState = splashState,
                                    onFinished = { showLaunchSplash = false }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Access granted but listener not bound (process restarted, listener never rebound): ask once.
        ListenerWatchdog.ensureBound(this)
    }
}

@Composable
fun MainRootNavigation(
    onDestinationReady: () -> Unit = {},
    onExit: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val preferences = remember { AppPreferences(context) }

    // Let's use lazy delegates
    val database by remember { lazy { AppDatabase.getDatabase(context) } }
    val backupManager by remember { lazy { BackupManager(context, preferences, database) } }

    val packageInfo by androidx.compose.runtime.produceState<android.content.pm.PackageInfo?>(initialValue = null) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try { context.packageManager.getPackageInfo(context.packageName, 0) } catch (_: Exception) { null }
        }
    }
    @Suppress("DEPRECATION")
    val currentVersionCode = packageInfo?.longVersionCode?.toInt() ?: 0
    val currentVersionName = packageInfo?.versionName ?: "0.5.0"

    var isSetupComplete by rememberSaveable { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(Unit) {
        preferences.isSetupComplete.collect { isSetupComplete = it }
    }
    LaunchedEffect(isSetupComplete) {
        if (isSetupComplete != null) {
            onDestinationReady()
        }
    }

    if (isSetupComplete == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {
        androidx.compose.runtime.key(isSetupComplete) {
            MainNavigationContent(
                isSetupComplete = isSetupComplete!!,
                context = context,
                scope = scope,
                preferences = preferences,
                backupManager = backupManager,
                currentVersionCode = currentVersionCode,
                currentVersionName = currentVersionName,
                onExit = onExit
            )
        }
    }
}

@Composable
private fun MainNavigationContent(
    isSetupComplete: Boolean,
    context: Context,
    scope: CoroutineScope,
    preferences: AppPreferences,
    backupManager: BackupManager,
    currentVersionCode: Int,
    currentVersionName: String,
    onExit: () -> Unit
) {
    val isInitiallySetup = remember { isSetupComplete }
    val lastSeenVersion by preferences.lastSeenVersion.collectAsState(initial = -1)

    var showChangelog by rememberSaveable { mutableStateOf(false) }
    
    // Check for Troubleshoot Intent
    val activity = context as? AppCompatActivity
    val shouldOpenTroubleshoot = activity?.intent?.getBooleanExtra("open_troubleshoot", false) ?: false
    var showTroubleshootDialog by rememberSaveable { mutableStateOf(shouldOpenTroubleshoot) }

    val initialStartRoute = remember(isSetupComplete) { if (isSetupComplete) Screen.Home else Screen.Onboarding }
    val allPossibleTopLevel = remember(isSetupComplete) { setOf(Screen.Onboarding, Screen.Home) }

    val navigationState = rememberNavigationState(
        startRoute = initialStartRoute,
        topLevelRoutes = allPossibleTopLevel
    )
    val navigator = remember(navigationState) { Navigator(navigationState) }

    // Tapping the listener-down notification lands on Diagnostics (#330).
    LaunchedEffect(navigator) {
        val intent = activity?.intent ?: return@LaunchedEffect
        if (isSetupComplete && intent.getBooleanExtra(ServiceHealthNotifier.EXTRA_OPEN_DIAGNOSTICS, false)) {
            intent.removeExtra(ServiceHealthNotifier.EXTRA_OPEN_DIAGNOSTICS)
            navigator.navigate(Screen.Diagnostics)
        }
    }

    LaunchedEffect(isSetupComplete, lastSeenVersion) {
        if (isSetupComplete && isInitiallySetup && lastSeenVersion != -1) {
            if (currentVersionCode > lastSeenVersion) {
                showChangelog = true
            }
        }
    }

    val entryProvider = mainNavGraph(
        context = context,
        scope = scope,
        preferences = preferences,
        navigator = navigator,
        backupManager = backupManager,
        onExit = onExit
    )

    BackHandler {
        if (!navigator.goBack()) {
            onExit()
        }
    }

    NavDisplay(
        entries = navigationState.toEntries(entryProvider),
        onBack = {
            if (!navigator.goBack()) {
                onExit()
            }
        },
        transitionSpec = {
            HyperMotion.pageTransition(forward = true)
        },
        popTransitionSpec = {
            HyperMotion.pageTransition(forward = false)
        },
        predictivePopTransitionSpec = { swipeEdge ->
            val origin = if (swipeEdge == BackEventCompat.EDGE_LEFT) {
                TransformOrigin(0.92f, 0.5f)
            } else {
                TransformOrigin(0.08f, 0.5f)
            }
            EnterTransition.None togetherWith (
                scaleOut(
                    targetScale = 0.86f,
                    transformOrigin = origin
                ) + slideOutHorizontally(
                    targetOffsetX = { if (swipeEdge == BackEventCompat.EDGE_LEFT) -it / 30 else it / 30 }
                ) + fadeOut()
            )
        },
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(32.dp))
    )

    if (showChangelog) {
        ChangelogSheet(
            currentVersionName = currentVersionName,
            onDismiss = {
                showChangelog = false
                scope.launch {
                    preferences.setLastSeenVersion(currentVersionCode)
                }
            }
        )
    }

    if (showTroubleshootDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showTroubleshootDialog = false },
            title = {
                androidx.compose.material3.Text(stringResource(R.string.featured_notifications_troubleshoot_title))
            },
            text = {
                androidx.compose.foundation.layout.Column {
                    androidx.compose.material3.Text(stringResource(R.string.featured_notifications_troubleshoot_desc))
                    androidx.compose.foundation.layout.Spacer(Modifier.height(16.dp))
                    androidx.compose.material3.Text(
                        stringResource(R.string.featured_notifications_shizuku_alternative),
                        style = MaterialTheme.typography.titleSmall
                    )
                    androidx.compose.foundation.layout.Spacer(Modifier.height(4.dp))
                    androidx.compose.material3.Text(
                        stringResource(R.string.featured_notifications_shizuku_desc),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    onClick = {
                        val intent = android.content.Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                            putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName)
                        }
                        context.startActivity(intent)
                        showTroubleshootDialog = false
                    }
                ) {
                    androidx.compose.material3.Text(stringResource(R.string.featured_notifications_open_settings))
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showTroubleshootDialog = false }) {
                    androidx.compose.material3.Text(stringResource(android.R.string.ok))
                }
            }
        )
    }
}
