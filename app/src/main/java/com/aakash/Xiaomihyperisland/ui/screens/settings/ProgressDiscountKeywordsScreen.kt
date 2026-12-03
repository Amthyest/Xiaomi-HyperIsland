package com.aakash.Xiaomihyperisland.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.data.AppPreferences
import com.aakash.Xiaomihyperisland.ui.components.BlocklistEditor
import com.aakash.Xiaomihyperisland.ui.components.HyperHeaderActionButton
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme
import kotlinx.coroutines.launch

/**
 * User words that mark a "NN%" as a discount instead of progress (#412),
 * on top of the built-in list in TextPercentageExtractor.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressDiscountKeywordsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val preferences = remember { AppPreferences(context) }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val hyperColors = HyperUiTheme.colors

    val keywords by preferences.progressDiscountKeywordsFlow.collectAsState(initial = emptySet())

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = hyperColors.background,
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.discount_keywords_title),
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = hyperColors.surface),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(
                    width = 0.8.dp,
                    color = hyperColors.divider.copy(alpha = if (hyperColors.isDark) 0.55f else 0.75f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.padding(16.dp)) {
                    BlocklistEditor(
                        terms = keywords,
                        onUpdate = { scope.launch { preferences.setProgressDiscountKeywords(it) } },
                        title = stringResource(R.string.discount_keywords_title),
                        description = stringResource(R.string.discount_keywords_editor_desc),
                        placeholder = stringResource(R.string.add_discount_keyword)
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
