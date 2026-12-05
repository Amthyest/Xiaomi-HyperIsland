package com.aakash.Xiaomihyperisland.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.data.AppPreferences
import com.aakash.Xiaomihyperisland.ui.components.HyperHeaderActionButton
import com.aakash.Xiaomihyperisland.ui.components.HyperSlider
import com.aakash.Xiaomihyperisland.ui.components.PermanentIslandPreview
import com.aakash.Xiaomihyperisland.ui.theme.HyperBridgeTheme
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme
import kotlinx.coroutines.launch

@Composable
fun PermanentIslandConfigScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val prefs = AppPreferences(context)
    val scope = rememberCoroutineScope()

    val isEnabled by prefs.isPermanentIslandEnabledFlow.collectAsState(initial = false)
    val islandWidth by prefs.permanentIslandWidthFlow.collectAsState(initial = 0)
    val hideInLandscape by prefs.hidePermanentIslandLandscapeFlow.collectAsState(initial = false)

    PermanentIslandConfigContent(
        isEnabled = isEnabled,
        islandWidth = islandWidth,
        hideInLandscape = hideInLandscape,
        onEnabledChange = { checked ->
            scope.launch {
                prefs.setPermanentIslandEnabled(checked)
            }
        },
        onWidthChange = { width ->
            scope.launch {
                prefs.setPermanentIslandWidth(width)
            }
        },
        onHideInLandscapeChange = { hide ->
            scope.launch {
                prefs.setHidePermanentIslandLandscape(hide)
            }
        },
        onBack = onBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermanentIslandConfigContent(
    isEnabled: Boolean,
    islandWidth: Int,
    hideInLandscape: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    onWidthChange: (Int) -> Unit,
    onHideInLandscapeChange: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    val hyperColors = HyperUiTheme.colors
    var sliderValue by androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    var isDragging by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }

    androidx.compose.runtime.LaunchedEffect(islandWidth) {
        if (!isDragging) {
            sliderValue = islandWidth.toFloat()
        }
    }

    Scaffold(
        containerColor = hyperColors.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.permanent_island_title),
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    HyperHeaderActionButton(
                        icon = HyperIcons.BackArrow,
                        contentDescription = stringResource(R.string.back),
                        onClick = onBack
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = hyperColors.background)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .navigationBarsPadding()
                .padding(16.dp)
                .fillMaxSize()
        ) {
            PermanentIslandPreview(islandWidthValue = if (isDragging) sliderValue.toInt() else islandWidth)

            Spacer(Modifier.height(24.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = hyperColors.surface),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
                border = BorderStroke(
                    width = 0.8.dp,
                    color = hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.55f else 0.75f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.permanent_island_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = hyperColors.primaryText
                            )
                        }
                        Switch(
                            checked = isEnabled,
                            onCheckedChange = onEnabledChange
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
                                onWidthChange(value.toInt())
                            },
                            onValueChangeFinished = {
                                isDragging = false
                            },
                            valueRange = 0f..20f,
                            hapticStep = 1f
                        )
                        Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.permanent_island_hide_landscape),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Medium,
                                    color = hyperColors.primaryText
                                )
                            }
                            Switch(
                                checked = hideInLandscape,
                                onCheckedChange = onHideInLandscapeChange
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.permanent_island_screen_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = hyperColors.secondaryText
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PermanentIslandConfigScreenPreview() {
    HyperBridgeTheme {
        PermanentIslandConfigContent(
            isEnabled = true,
            islandWidth = 10,
            hideInLandscape = false,
            onEnabledChange = {},
            onWidthChange = {},
            onHideInLandscapeChange = {},
            onBack = {}
        )
    }
}


