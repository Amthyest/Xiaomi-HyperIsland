package com.aakash.Xiaomihyperisland.ui.screens.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.data.AppPreferences
import com.aakash.Xiaomihyperisland.ui.components.HyperHeaderActionButton
import com.aakash.Xiaomihyperisland.ui.components.ListOptionCard
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DndSettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { AppPreferences(context) }
    val isDndModeEnabled by prefs.isDndModeEnabledFlow.collectAsState(initial = false)
    val autoDetectDnd by prefs.autoDetectDndFlow.collectAsState(initial = false)
    val scope = rememberCoroutineScope()
    val hyperColors = HyperUiTheme.colors

    Scaffold(
        containerColor = hyperColors.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.dnd_mode_title),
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
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = stringResource(R.string.dnd_mode_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = hyperColors.secondaryText,
                modifier = Modifier.padding(bottom = 16.dp, start = 8.dp, end = 8.dp)
            )

            ListOptionCard(
                title = stringResource(R.string.dnd_auto_detect),
                subtitle = stringResource(R.string.dnd_auto_detect_desc),
                icon = HyperIcons.DoNotDisturb,
                shape = RoundedCornerShape(24.dp, 24.dp, 6.dp, 6.dp),
                isSelected = autoDetectDnd,
                onClick = {
                    scope.launch { prefs.setAutoDetectDnd(!autoDetectDnd) }
                },
                trailingContent = {
                    Switch(checked = autoDetectDnd, onCheckedChange = {
                        scope.launch { prefs.setAutoDetectDnd(it) }
                    })
                }
            )

            Spacer(Modifier.height(4.dp))

            ListOptionCard(
                title = stringResource(R.string.dnd_manual_toggle),
                subtitle = stringResource(R.string.dnd_manual_toggle_desc),
                icon = HyperIcons.NotificationsOff,
                shape = RoundedCornerShape(6.dp, 6.dp, 24.dp, 24.dp),
                isSelected = isDndModeEnabled,
                onClick = {
                    scope.launch { prefs.setDndModeEnabled(!isDndModeEnabled) }
                },
                trailingContent = {
                    Switch(checked = isDndModeEnabled, onCheckedChange = {
                        scope.launch { prefs.setDndModeEnabled(it) }
                    })
                }
            )
        }
    }
}
