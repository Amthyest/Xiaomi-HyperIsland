package com.aakash.Xiaomihyperisland.ui.screens.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.data.AppPreferences
import com.aakash.Xiaomihyperisland.models.IslandLimitMode
import com.aakash.Xiaomihyperisland.ui.components.HyperHeaderActionButton
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrioritySettingsScreen(
    onBack: () -> Unit,
    onNavigateToPriorityList: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val preferences = remember { AppPreferences(context) }
    val hyperColors = HyperUiTheme.colors

    val currentMode by preferences.limitModeFlow.collectAsState(initial = IslandLimitMode.MOST_RECENT)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.limit_strategy), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    Box(modifier = Modifier.padding(start = 8.dp)) {
                        HyperHeaderActionButton(
                            icon = HyperIcons.BackArrow,
                            contentDescription = stringResource(R.string.back),
                            onClick = onBack
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
        ) {

            // 1. VISUALIZER ANIMATION AREA
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(24.dp))
                    .border(
                        width = 0.8.dp,
                        color = hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.55f else 0.75f),
                        shape = RoundedCornerShape(24.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                BehaviorVisualizer(currentMode)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 2. BIG TITLE
            Text(
                text = stringResource(R.string.limit_strategy),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.limit_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 3. OPTION CARDS
            IslandLimitMode.entries.forEach { mode ->
                BehaviorOptionCard(
                    mode = mode,
                    isSelected = currentMode == mode,
                    onClick = { scope.launch { preferences.setLimitMode(mode) } }
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            // 4. PRIORITY CONFIG BUTTON (Only if Priority is selected)
            if (currentMode == IslandLimitMode.PRIORITY) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onNavigateToPriorityList,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(HyperIcons.ListLines, null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.configure_order), fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun BehaviorVisualizer(mode: IslandLimitMode) {
    val hyperColors = HyperUiTheme.colors
    val color = hyperColors.blue

    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        when (mode) {
            IslandLimitMode.FIRST_COME -> {
                Dot(color); Spacer(Modifier.width(6.dp)); Dot(color); Spacer(Modifier.width(6.dp))
                Icon(HyperIcons.BlockOff, null, tint = hyperColors.alert, modifier = Modifier.size(28.dp))
            }
            IslandLimitMode.MOST_RECENT -> {
                Dot(color.copy(0.3f)); Spacer(Modifier.width(6.dp)); Dot(color.copy(0.6f)); Spacer(Modifier.width(6.dp))
                Icon(HyperIcons.History, null, tint = color, modifier = Modifier.size(28.dp))
            }
            IslandLimitMode.PRIORITY -> {
                Icon(HyperIcons.LowPriority, null, tint = hyperColors.purple, modifier = Modifier.size(34.dp))
            }
        }
    }
}

@Composable
fun Dot(color: Color) {
    Box(modifier = Modifier.size(16.dp).background(color, CircleShape))
}

@Composable
fun BehaviorOptionCard(
    mode: IslandLimitMode,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colors = HyperUiTheme.colors
    val borderColor by animateColorAsState(
        if (isSelected) MaterialTheme.colorScheme.primary else colors.divider.copy(alpha = if (colors.isDark) 0.5f else 0.75f),
        label = "border"
    )
    val containerColor = if (isSelected)
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    else
        MaterialTheme.colorScheme.surfaceContainer

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(if (isSelected) 1.5.dp else 0.8.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(selected = isSelected, onClick = null)
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(stringResource(mode.titleRes), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text(stringResource(mode.descRes), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}