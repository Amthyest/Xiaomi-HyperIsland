package com.aakash.Xiaomihyperisland.ui.screens.settings

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.data.AppPreferences
import com.aakash.Xiaomihyperisland.data.theme.ThemeRepository
import com.aakash.Xiaomihyperisland.service.NotificationReaderService
import com.aakash.Xiaomihyperisland.ui.components.EngineOptionCard
import com.aakash.Xiaomihyperisland.ui.components.EnginePreview
import com.aakash.Xiaomihyperisland.ui.components.ExpressiveSectionTitle
import com.aakash.Xiaomihyperisland.ui.components.HyperHeaderActionButton
import com.aakash.Xiaomihyperisland.ui.screens.onboarding.ListOptionCard
import com.aakash.Xiaomihyperisland.ui.theme.HyperColors
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EngineSettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { AppPreferences(context) }
    val repo = remember { ThemeRepository(context) }
    val scope = rememberCoroutineScope()
    val hyperColors = HyperUiTheme.colors
    val dividerColor = hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.55f else 0.75f)

    // 1. Observe both the Global Preference and the Active Theme
    val defaultEnginePref by prefs.useNativeLiveUpdates.collectAsState(initial = false)
    val activeTheme by repo.activeTheme.collectAsState(initial = null)

    // 2. Calculate which engine is ACTUALLY being used right now
    val isCustomTheme = activeTheme != null && activeTheme!!.id.isNotEmpty()
    val isNative = if (isCustomTheme) {
        // [FIX] If the theme inherits (null), fall back to the global preference!
        activeTheme!!.global.useNativeLiveUpdates ?: defaultEnginePref
    } else {
        defaultEnginePref
    }

    // 3. Handle Engine Changes intelligently based on active state
    val onEngineChange = { useNative: Boolean ->
        scope.launch {
            if (isCustomTheme) {
                // Patch the active Custom Theme so the setting actually sticks!
                val currentTheme = activeTheme!!
                val updatedGlobal = currentTheme.global.copy(useNativeLiveUpdates = useNative)
                val updatedTheme = currentTheme.copy(global = updatedGlobal)
                repo.saveTheme(updatedTheme)
                repo.activateTheme(updatedTheme.id)
            } else {
                // Save to standard AppPreferences
                prefs.setUseNativeLiveUpdates(useNative)
            }

            // Immediately tell the background service to reload the engine config
            val intent = Intent(context, NotificationReaderService::class.java).apply {
                action = NotificationReaderService.ACTION_RELOAD_THEME
            }
            context.startService(intent)
        }
    }

    Scaffold(
        containerColor = hyperColors.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.engine),
                        fontWeight = FontWeight.Bold,
                        color = hyperColors.primaryText
                    )
                },
                navigationIcon = {
                    HyperHeaderActionButton(
                        icon = HyperIcons.BackArrow,
                        contentDescription = stringResource(R.string.back),
                        onClick = onBack,
                        modifier = Modifier.padding(start = 8.dp),
                        tint = hyperColors.primaryText,
                        containerColor = hyperColors.surface
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = hyperColors.background,
                    scrolledContainerColor = hyperColors.background
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            ExpressiveSectionTitle(
                text = stringResource(R.string.preview),
                accentColor = hyperColors.purple
            )

            EnginePreview(isNative = isNative)

            ExpressiveSectionTitle(
                text = stringResource(R.string.engine_section_design),
                accentColor = hyperColors.blue
            )

            EngineOptionCard(
                title = stringResource(R.string.engine_xiaomi_title),
                description = stringResource(R.string.engine_xiaomi_desc),
                isSelected = !isNative,
                onClick = { onEngineChange(false) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            EngineOptionCard(
                title = stringResource(R.string.engine_native_title),
                description = stringResource(R.string.engine_native_desc),
                isSelected = isNative,
                onClick = { onEngineChange(true) }
            )

            if (!isNative) {
                Spacer(modifier = Modifier.height(24.dp))

                val isShizukuInstalled = remember { com.aakash.Xiaomihyperisland.util.ShizukuManager.isShizukuInstalled(context) }
                val isPermissionGranted by com.aakash.Xiaomihyperisland.util.ShizukuManager.isPermissionGranted.collectAsState()
                val isWorkaroundEnabled by prefs.isShizukuWorkaroundEnabled.collectAsState(initial = false)

                Card(
                    colors = CardDefaults.cardColors(containerColor = hyperColors.surface),
                    border = BorderStroke(0.8.dp, dividerColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.shizuku_workaround_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = hyperColors.primaryText,
                                modifier = Modifier.weight(1f).padding(end = 12.dp)
                            )
                            Switch(
                                checked = isWorkaroundEnabled,
                                onCheckedChange = { scope.launch { prefs.setShizukuWorkaroundEnabled(it) } },
                                enabled = isShizukuInstalled
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.shizuku_workaround_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = hyperColors.secondaryText
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                if (isShizukuInstalled && isWorkaroundEnabled) {
                    ListOptionCard(
                        title = stringResource(if (isPermissionGranted) R.string.perm_granted else R.string.shizuku_status_running),
                        subtitle = stringResource(if (isPermissionGranted) R.string.shizuku_status_running else R.string.shizuku_permission_denied),
                        icon = if (isPermissionGranted) HyperIcons.ShieldCheck else HyperIcons.Warning,
                        iconTint = if (isPermissionGranted) hyperColors.success else hyperColors.orange,
                        shape = RoundedCornerShape(18.dp),
                        onClick = {},
                        trailingContent = {}
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            if (!isPermissionGranted) {
                                com.aakash.Xiaomihyperisland.util.ShizukuManager.requestPermission(context, 1)
                            }
                        },
                        enabled = !isPermissionGranted,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = hyperColors.brand,
                            contentColor = HyperColors.HyperWhite
                        )
                    ) {
                        Text(
                            stringResource(if (isPermissionGranted) R.string.perm_granted else R.string.shizuku_request_permission),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                if (!isShizukuInstalled) {
                    Text(
                        text = stringResource(R.string.shizuku_not_installed),
                        style = MaterialTheme.typography.bodyMedium,
                        color = hyperColors.alert,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}