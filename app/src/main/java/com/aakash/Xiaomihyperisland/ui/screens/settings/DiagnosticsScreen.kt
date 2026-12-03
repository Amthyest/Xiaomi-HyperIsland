package com.aakash.Xiaomihyperisland.ui.screens.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.data.AppPreferences
import com.aakash.Xiaomihyperisland.service.ListenerWatchdog
import com.aakash.Xiaomihyperisland.service.NotificationReaderService
import com.aakash.Xiaomihyperisland.service.diagnostics.DiagnosticEvent
import com.aakash.Xiaomihyperisland.service.diagnostics.DiagnosticsStore
import com.aakash.Xiaomihyperisland.ui.components.ExpressiveGroupCard
import com.aakash.Xiaomihyperisland.ui.components.ExpressiveSectionTitle
import com.aakash.Xiaomihyperisland.ui.components.HyperHeaderActionButton
import com.aakash.Xiaomihyperisland.ui.theme.HyperBridgeTheme
import com.aakash.Xiaomihyperisland.ui.theme.HyperIconBadge
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperMonoTextStyle
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme
import com.aakash.Xiaomihyperisland.util.XiaomiNotificationHelper
import com.aakash.Xiaomihyperisland.util.isNotificationServiceEnabled
import com.aakash.Xiaomihyperisland.util.isPostNotificationsEnabled
import com.aakash.Xiaomihyperisland.util.isRestrictedSettingsAllowed
import java.text.DateFormat
import java.util.Date

data class DiagnosticsData(
    val notificationAccess: Boolean,
    val postPermission: Boolean,
    val restrictedSettingsAllowed: Boolean,
    val focusSupported: Boolean,
    val focusPermission: Boolean,
    val selectedAppsCount: Int,
    val floatingReviewCount: Int,
    val activeIslands: Int,
    val lastClassification: String?,
    val lastCallState: String?,
    val lastCustomTranslator: String? = null,
    val serviceConnected: Boolean,
    val events: List<DiagnosticEvent>
) {
    val allPermissionsGranted: Boolean
        get() = notificationAccess && postPermission && restrictedSettingsAllowed && (!focusSupported || focusPermission)
}

@Composable
fun DiagnosticsScreen(
    onBack: () -> Unit,
    onReportError: (() -> Unit)? = null,
    onNavigateToHealth: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val preferences = remember { AppPreferences(context.applicationContext) }
    val state by DiagnosticsStore.state.collectAsState()
    val selectedApps by preferences.allowedPackagesFlow.collectAsState(initial = emptySet())
    val confirmedApps by preferences.floatingSetupConfirmedPackagesFlow.collectAsState(initial = emptySet())
    var notificationAccess by remember { mutableStateOf(isNotificationServiceEnabled(context)) }
    var postPermission by remember { mutableStateOf(isPostNotificationsEnabled(context)) }
    var restrictedSettingsAllowed by remember { mutableStateOf(isRestrictedSettingsAllowed(context)) }
    var focusPermission by remember { mutableStateOf(XiaomiNotificationHelper.hasFocusPermission(context)) }
    val focusSupported = remember { XiaomiNotificationHelper.isSupportIsland() }
    val diagnosticsTitle = stringResource(R.string.diagnostics_title)
    val reconnectingToast = stringResource(R.string.diagnostic_reconnecting_toast)
    val exportHeader = stringResource(R.string.diagnostic_export_header)
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(notificationAccess) {
        if (notificationAccess) ListenerWatchdog.ensureBound(context)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notificationAccess = isNotificationServiceEnabled(context)
                postPermission = isPostNotificationsEnabled(context)
                focusPermission = XiaomiNotificationHelper.hasFocusPermission(context)
                restrictedSettingsAllowed = isRestrictedSettingsAllowed(context)
                if (notificationAccess) ListenerWatchdog.ensureBound(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val isConnected = notificationAccess && (NotificationReaderService.isConnected || state.serviceConnected)

    val data = DiagnosticsData(
        notificationAccess = notificationAccess,
        postPermission = postPermission,
        restrictedSettingsAllowed = restrictedSettingsAllowed,
        focusSupported = focusSupported,
        focusPermission = focusPermission,
        selectedAppsCount = selectedApps.size,
        floatingReviewCount = (selectedApps - confirmedApps).size,
        activeIslands = state.activeIslands,
        lastClassification = state.lastClassification,
        lastCallState = state.lastCallState,
        lastCustomTranslator = state.lastCustomTranslator,
        serviceConnected = isConnected,
        events = state.events
    )

    DiagnosticsContent(
        data = data,
        onBack = onBack,
        onReportError = onReportError,
        onNavigateToHealth = onNavigateToHealth,
        onReconnect = {
            ListenerWatchdog.reconnectNow(context, "diagnostics")
            Toast.makeText(context, reconnectingToast, Toast.LENGTH_SHORT).show()
        },
        onCopyDiagnostics = {
            val text = buildDiagnosticExport(exportHeader, state.events)
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText(diagnosticsTitle, text))
            Toast.makeText(context, context.getString(R.string.diagnostic_copied_toast), Toast.LENGTH_SHORT).show()
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiagnosticsContent(
    data: DiagnosticsData,
    onBack: () -> Unit,
    onReportError: (() -> Unit)? = null,
    onNavigateToHealth: (() -> Unit)? = null,
    onReconnect: (() -> Unit)? = null,
    onCopyDiagnostics: () -> Unit
) {
    val hyperColors = HyperUiTheme.colors
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val cardBorder = BorderStroke(
        width = 0.8.dp,
        color = hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.55f else 0.75f)
    )

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = hyperColors.background,
        topBar = {
            LargeTopAppBar(
                title = { Text(stringResource(R.string.diagnostics_title), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    HyperHeaderActionButton(
                        icon = HyperIcons.BackArrow,
                        contentDescription = stringResource(R.string.back),
                        onClick = onBack
                    )
                },
                actions = {
                    if (onReportError != null) {
                        HyperHeaderActionButton(
                            icon = HyperIcons.Bug,
                            contentDescription = stringResource(R.string.bug_report),
                            onClick = onReportError,
                            tint = hyperColors.orange,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = hyperColors.background,
                    scrolledContainerColor = hyperColors.surface
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // --- 1. OVERVIEW HERO CARD ---
            item {
                val heroAccent = if (data.serviceConnected) hyperColors.success else hyperColors.alert
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = hyperColors.surface),
                    border = cardBorder,
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HyperIconBadge(
                                icon = if (data.serviceConnected) HyperIcons.CheckCircle else HyperIcons.Warning,
                                tint = heroAccent,
                                size = 48.dp,
                                iconSize = 24.dp,
                                cornerRadius = 15.dp
                            )

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.diagnostic_service),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = hyperColors.primaryText
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = stringResource(if (data.serviceConnected) R.string.connected else R.string.disconnected),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = heroAccent,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (data.serviceConnected) hyperColors.successContainer else hyperColors.alertContainer
                            ) {
                                Text(
                                    text = stringResource(if (data.serviceConnected) R.string.connected else R.string.disconnected),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (data.serviceConnected) hyperColors.onSuccessContainer else hyperColors.onAlertContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        // Access is granted but nothing is bound: offer a manual reconnect (#330).
                        if (onReconnect != null && data.notificationAccess && !data.serviceConnected) {
                            Spacer(modifier = Modifier.height(16.dp))
                            FilledTonalButton(
                                onClick = onReconnect,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(HyperIcons.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.diagnostic_reconnect_service),
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.45f else 0.7f))
                        Spacer(modifier = Modifier.height(16.dp))

                        // Quick metric pills
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DiagnosticMetricPill(
                                modifier = Modifier.weight(1f),
                                label = stringResource(R.string.diagnostic_active_islands),
                                value = data.activeIslands.toString(),
                                icon = HyperIcons.WidgetBlocks,
                                accentColor = hyperColors.blue
                            )
                            DiagnosticMetricPill(
                                modifier = Modifier.weight(1f),
                                label = stringResource(R.string.diagnostic_selected_apps),
                                value = data.selectedAppsCount.toString(),
                                icon = HyperIcons.AppsGrid,
                                accentColor = hyperColors.teal
                            )
                            DiagnosticMetricPill(
                                modifier = Modifier.weight(1f),
                                label = stringResource(R.string.diagnostic_metric_review),
                                value = if (data.floatingReviewCount > 0) data.floatingReviewCount.toString() else "0",
                                icon = HyperIcons.Warning,
                                accentColor = if (data.floatingReviewCount > 0) hyperColors.alert else hyperColors.green,
                                isWarning = data.floatingReviewCount > 0
                            )
                        }
                    }
                }
            }

            // --- 2. ACTION BUTTONS ---
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FilledTonalButton(
                        onClick = onCopyDiagnostics,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(HyperIcons.CopyText, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.copy),
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (onReportError != null) {
                        Button(
                            onClick = onReportError,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = hyperColors.orange,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(HyperIcons.Bug, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.bug_report),
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // --- 3. SERVICE & BRIDGE STATE ---
            item {
                ExpressiveSectionTitle(
                    text = stringResource(R.string.diagnostic_section_service),
                    accentColor = hyperColors.blue
                )
                ExpressiveGroupCard {
                    ExpressiveDiagnosticRow(
                        icon = HyperIcons.CheckCircle,
                        tint = if (data.serviceConnected) hyperColors.success else hyperColors.alert,
                        title = stringResource(R.string.diagnostic_service),
                        subtitle = if (data.serviceConnected) stringResource(R.string.diagnostic_service_active_desc) else stringResource(R.string.diagnostic_service_disconnected_desc),
                        trailingBadge = {
                            StatusBadge(
                                text = stringResource(if (data.serviceConnected) R.string.connected else R.string.disconnected),
                                isSuccess = data.serviceConnected,
                                isWarning = !data.serviceConnected
                            )
                        }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        color = hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.45f else 0.7f)
                    )
                    ExpressiveDiagnosticRow(
                        icon = HyperIcons.WidgetBlocks,
                        tint = hyperColors.blue,
                        title = stringResource(R.string.diagnostic_active_islands),
                        subtitle = stringResource(R.string.diagnostic_active_islands_desc),
                        trailingBadge = {
                            ValueBadge(text = stringResource(R.string.diagnostic_active_count, data.activeIslands))
                        }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        color = hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.45f else 0.7f)
                    )
                    ExpressiveDiagnosticRow(
                        icon = HyperIcons.CodeBraces,
                        tint = hyperColors.purple,
                        title = stringResource(R.string.diagnostic_last_classification),
                        subtitle = stringResource(R.string.diagnostic_last_classification_desc),
                        trailingBadge = {
                            ValueBadge(text = data.lastClassification ?: "—")
                        }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        color = hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.45f else 0.7f)
                    )
                    ExpressiveDiagnosticRow(
                        icon = HyperIcons.CallPhone,
                        tint = hyperColors.green,
                        title = stringResource(R.string.diagnostic_last_call_state),
                        subtitle = stringResource(R.string.diagnostic_last_call_state_desc),
                        trailingBadge = {
                            ValueBadge(text = data.lastCallState ?: "—")
                        }
                    )
                    if (data.lastCustomTranslator != null) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            color = hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.45f else 0.7f)
                        )
                        ExpressiveDiagnosticRow(
                            icon = HyperIcons.TranslatorRules,
                            tint = hyperColors.teal,
                            title = stringResource(R.string.diagnostic_last_custom_translator),
                            subtitle = stringResource(R.string.diagnostic_last_custom_translator_desc),
                            trailingBadge = {
                                ValueBadge(text = data.lastCustomTranslator)
                            }
                        )
                    }
                }
            }

            // --- 4. PERMISSIONS & HYPEROS INTEGRATION ---
            item {
                ExpressiveSectionTitle(
                    text = stringResource(R.string.diagnostic_section_permissions),
                    accentColor = if (data.allPermissionsGranted) hyperColors.success else hyperColors.alert
                )
                Card(
                    onClick = { onNavigateToHealth?.invoke() },
                    enabled = onNavigateToHealth != null,
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = hyperColors.surface),
                    border = cardBorder,
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HyperIconBadge(
                            icon = if (data.allPermissionsGranted) HyperIcons.CheckCircle else HyperIcons.Warning,
                            tint = if (data.allPermissionsGranted) hyperColors.success else hyperColors.alert,
                            size = 44.dp,
                            iconSize = 22.dp
                        )

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(
                                    if (data.allPermissionsGranted) R.string.diagnostic_permissions_granted_title
                                    else R.string.setup_status_action_required
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = hyperColors.primaryText
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(
                                    if (data.allPermissionsGranted) R.string.diagnostic_permissions_granted_desc
                                    else R.string.diagnostic_permissions_action_desc
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = hyperColors.secondaryText
                            )
                        }

                        if (onNavigateToHealth != null) {
                            Spacer(modifier = Modifier.width(12.dp))
                            Icon(
                                imageVector = HyperIcons.ChevronRight,
                                contentDescription = null,
                                tint = hyperColors.secondaryText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // --- 5. APPS & FLOATING SETUP ---
            item {
                ExpressiveSectionTitle(
                    text = stringResource(R.string.diagnostic_section_apps),
                    accentColor = hyperColors.teal
                )
                ExpressiveGroupCard {
                    ExpressiveDiagnosticRow(
                        icon = HyperIcons.AppsGrid,
                        tint = hyperColors.teal,
                        title = stringResource(R.string.diagnostic_selected_apps),
                        subtitle = stringResource(R.string.diagnostic_selected_apps_desc),
                        trailingBadge = {
                            ValueBadge(text = stringResource(R.string.diagnostic_apps_count, data.selectedAppsCount))
                        }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        color = hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.45f else 0.7f)
                    )
                    ExpressiveDiagnosticRow(
                        icon = HyperIcons.Warning,
                        tint = if (data.floatingReviewCount > 0) hyperColors.orange else hyperColors.success,
                        title = stringResource(R.string.diagnostic_floating_review),
                        subtitle = stringResource(R.string.diagnostic_floating_review_desc),
                        trailingBadge = {
                            if (data.floatingReviewCount > 0) {
                                StatusBadge(
                                    text = stringResource(R.string.diagnostic_pending_count, data.floatingReviewCount),
                                    isSuccess = false,
                                    isWarning = true
                                )
                            } else {
                                StatusBadge(
                                    text = stringResource(R.string.diagnostic_all_clear),
                                    isSuccess = true
                                )
                            }
                        }
                    )
                }
            }

            // --- 6. RECENT EVENTS SECTION ---
            item {
                ExpressiveSectionTitle(
                    text = "${stringResource(R.string.diagnostic_recent_events)} (${data.events.size})",
                    accentColor = hyperColors.purple
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = hyperColors.surface),
                    shape = RoundedCornerShape(16.dp),
                    border = cardBorder,
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HyperIconBadge(
                            icon = HyperIcons.Info,
                            tint = hyperColors.blue,
                            size = 34.dp,
                            iconSize = 18.dp,
                            cornerRadius = 10.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.diagnostic_privacy_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = hyperColors.secondaryText
                        )
                    }
                }
            }

            if (data.events.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = hyperColors.surface),
                        border = cardBorder,
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            HyperIconBadge(
                                icon = HyperIcons.Info,
                                tint = hyperColors.blue,
                                size = 52.dp,
                                iconSize = 24.dp,
                                cornerRadius = 16.dp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = stringResource(R.string.diagnostic_no_events),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = hyperColors.primaryText
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.diagnostic_no_events_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = hyperColors.secondaryText,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(data.events.asReversed()) { event ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = hyperColors.surface),
                        border = cardBorder,
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Top Row: Chips (Classification & Action) + Timestamp
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val classification = event.classification
                                    val chipTint = when (classification) {
                                        "MESSAGE" -> hyperColors.blue
                                        "CALL" -> hyperColors.green
                                        else -> hyperColors.purple
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = chipTint.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = classification,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = chipTint,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }

                                    val action = event.action
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = hyperColors.inactiveSurface
                                    ) {
                                        Text(
                                            text = action,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = hyperColors.secondaryText,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = formatEventTime(event.timestamp),
                                    style = HyperMonoTextStyle,
                                    color = hyperColors.secondaryText
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Middle Row: Android package name
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = HyperIcons.AndroidBot,
                                    contentDescription = null,
                                    tint = hyperColors.green,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = event.packageName ?: "System",
                                    style = HyperMonoTextStyle,
                                    fontWeight = FontWeight.SemiBold,
                                    color = hyperColors.primaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Reason (if present)
                            if (!event.reason.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = stringResource(R.string.diagnostic_reason_prefix, event.reason),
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

@Composable
private fun ExpressiveDiagnosticRow(
    icon: ImageVector,
    tint: Color = HyperUiTheme.colors.blue,
    title: String,
    subtitle: String? = null,
    trailingBadge: @Composable () -> Unit
) {
    val hyperColors = HyperUiTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HyperIconBadge(
            icon = icon,
            tint = tint,
            size = 40.dp,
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
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = hyperColors.secondaryText
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        trailingBadge()
    }
}

@Composable
private fun StatusBadge(
    text: String,
    isSuccess: Boolean,
    isWarning: Boolean = false
) {
    val hyperColors = HyperUiTheme.colors
    val bgColor = when {
        isSuccess -> hyperColors.successContainer
        isWarning -> hyperColors.alertContainer
        else -> hyperColors.inactiveSurface
    }
    val textColor = when {
        isSuccess -> hyperColors.onSuccessContainer
        isWarning -> hyperColors.onAlertContainer
        else -> hyperColors.secondaryText
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bgColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isSuccess) HyperIcons.CheckCircle else if (isWarning) HyperIcons.Warning else HyperIcons.Close,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
        }
    }
}

@Composable
private fun ValueBadge(
    text: String,
    color: Color = HyperUiTheme.colors.inactiveSurface,
    contentColor: Color = HyperUiTheme.colors.primaryText
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = color
    ) {
        Text(
            text = text,
            style = HyperMonoTextStyle,
            fontWeight = FontWeight.Bold,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun DiagnosticMetricPill(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    icon: ImageVector,
    accentColor: Color = HyperUiTheme.colors.blue,
    isWarning: Boolean = false
) {
    val hyperColors = HyperUiTheme.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = if (isWarning) hyperColors.alertContainer else hyperColors.inactiveSurface.copy(alpha = 0.7f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isWarning) hyperColors.onAlertContainer else accentColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isWarning) hyperColors.onAlertContainer else hyperColors.primaryText
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (isWarning) hyperColors.onAlertContainer else hyperColors.secondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun yesNo(value: Boolean): String = stringResource(if (value) R.string.granted else R.string.not_granted)

private fun formatEventTime(timestamp: Long): String {
    return DateFormat.getTimeInstance(DateFormat.MEDIUM).format(Date(timestamp))
}

private fun formatEvent(event: DiagnosticEvent): String {
    val time = DateFormat.getTimeInstance(DateFormat.MEDIUM).format(Date(event.timestamp))
    return listOfNotNull(time, event.classification, event.action, event.packageName, event.reason).joinToString(" · ")
}

private fun buildDiagnosticExport(header: String, events: List<DiagnosticEvent>): String {
    return (listOf(header) + events.map(::formatEvent)).joinToString("\n")
}

@Preview(showBackground = true)
@Composable
fun DiagnosticsScreenPreview() {
    HyperBridgeTheme {
        DiagnosticsContent(
            data = DiagnosticsData(
                notificationAccess = true,
                postPermission = true,
                restrictedSettingsAllowed = true,
                focusSupported = true,
                focusPermission = true,
                selectedAppsCount = 5,
                floatingReviewCount = 2,
                activeIslands = 1,
                lastClassification = "MESSAGE",
                lastCallState = "RINGING",
                lastCustomTranslator = "WhatsApp Voice Notes",
                serviceConnected = true,
                events = listOf(
                    DiagnosticEvent(
                        timestamp = 1700000000000L,
                        packageName = "com.whatsapp",
                        classification = "MESSAGE",
                        action = "updated",
                        reason = "active"
                    ),
                    DiagnosticEvent(
                        timestamp = 1699999900000L,
                        packageName = "org.telegram.messenger",
                        classification = "CALL",
                        action = "started",
                        reason = "incoming"
                    )
                )
            ),
            onBack = {},
            onReportError = {},
            onCopyDiagnostics = {}
        )
    }
}

@Preview(showBackground = true, name = "Reconnect Service")
@Composable
fun DiagnosticsScreenReconnectServicePreview() {
    HyperBridgeTheme {
        DiagnosticsContent(
            data = DiagnosticsData(
                notificationAccess = true,
                postPermission = true,
                restrictedSettingsAllowed = true,
                focusSupported = true,
                focusPermission = true,
                selectedAppsCount = 5,
                floatingReviewCount = 2,
                activeIslands = 1,
                lastClassification = "MESSAGE",
                lastCallState = "RINGING",
                serviceConnected = false,
                events = listOf(
                    DiagnosticEvent(
                        timestamp = 1700000000000L,
                        packageName = "com.whatsapp",
                        classification = "MESSAGE",
                        action = "updated",
                        reason = "active"
                    ),
                    DiagnosticEvent(
                        timestamp = 1699999900000L,
                        packageName = "org.telegram.messenger",
                        classification = "CALL",
                        action = "started",
                        reason = "incoming"
                    )
                )
            ),
            onBack = {},
            onReportError = {},
            onReconnect = {},
            onCopyDiagnostics = {}
        )
    }
}

