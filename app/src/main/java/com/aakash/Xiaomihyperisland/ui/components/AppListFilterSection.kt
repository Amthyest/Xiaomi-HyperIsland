package com.aakash.Xiaomihyperisland.ui.components

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.ui.AppCategory
import com.aakash.Xiaomihyperisland.ui.SortOption
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme
import com.aakash.Xiaomihyperisland.ui.theme.LocalHyperHaptics

@Composable
fun AppListFilterSection(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedCategory: AppCategory,
    onCategoryChange: (AppCategory) -> Unit,
    sortOption: SortOption,
    onSortChange: (SortOption) -> Unit,
    showSystemCategory: Boolean = false,
    systemSelected: Boolean = false,
    onSystemSelected: (Boolean) -> Unit = {}
) {
    val scrollState = rememberScrollState()
    val focusManager = LocalFocusManager.current
    val categories = AppCategory.entries.toTypedArray()
    val colors = HyperUiTheme.colors
    val haptics = LocalHyperHaptics.current

    Column(modifier = Modifier.fillMaxWidth()) {
        // 1. Sleek Capsule Search & Sort Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(
                    width = 0.8.dp,
                    color = if (searchQuery.isNotEmpty()) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                    } else {
                        colors.divider.copy(alpha = if (colors.isDark) 0.55f else 0.8f)
                    }
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = HyperIcons.Search,
                        contentDescription = null,
                        tint = if (searchQuery.isNotEmpty()) MaterialTheme.colorScheme.primary else colors.secondaryText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = stringResource(R.string.search_hint),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.secondaryText
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                haptics.tap()
                                onSearchChange("")
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = HyperIcons.Close,
                                contentDescription = stringResource(R.string.clear),
                                tint = colors.secondaryText,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Sort Squircle Pill Button
            val isZa = sortOption == SortOption.NAME_ZA
            Surface(
                onClick = {
                    haptics.tap()
                    onSortChange(if (isZa) SortOption.NAME_AZ else SortOption.NAME_ZA)
                },
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(16.dp),
                color = if (isZa) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(
                    width = 0.8.dp,
                    color = if (isZa) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                    } else {
                        colors.divider.copy(alpha = if (colors.isDark) 0.55f else 0.8f)
                    }
                )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = HyperIcons.Sort,
                        contentDescription = stringResource(R.string.sort_order),
                        tint = if (isZa) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .size(20.dp)
                            .graphicsLayer { scaleY = if (isZa) -1f else 1f }
                    )
                }
            }
        }

        // 2. Category Filter Squircle Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (showSystemCategory) {
                HyperCategoryPill(
                    label = stringResource(R.string.system_integrations),
                    icon = HyperIcons.AndroidBot,
                    selected = systemSelected,
                    accentColor = colors.teal,
                    onClick = { onSystemSelected(true) }
                )
            }

            categories.forEach { category ->
                val isSelected = !systemSelected && selectedCategory == category
                val accent = when (category) {
                    AppCategory.ALL -> colors.blue
                    AppCategory.MUSIC -> colors.purple
                    AppCategory.MAPS -> colors.green
                    AppCategory.TIMER -> colors.orange
                    AppCategory.OTHER -> colors.teal
                }
                HyperCategoryPill(
                    label = stringResource(getCategoryLabelRes(category)),
                    icon = getCategoryIcon(category, isSelected),
                    selected = isSelected,
                    accentColor = accent,
                    onClick = { onCategoryChange(category) }
                )
            }
        }

        Spacer(Modifier.height(6.dp))
    }
}

@Composable
private fun HyperCategoryPill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    accentColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    val colors = HyperUiTheme.colors
    val haptics = LocalHyperHaptics.current
    val containerColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainer,
        animationSpec = tween(180),
        label = "PillBg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(180),
        label = "PillFg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.45f) else colors.divider.copy(alpha = if (colors.isDark) 0.5f else 0.85f),
        animationSpec = tween(180),
        label = "PillBorder"
    )

    Surface(
        modifier = Modifier
            .height(38.dp)
            .clip(RoundedCornerShape(13.dp))
            .clickable(onClick = {
                haptics.tap()
                onClick()
            })
            .semantics { role = Role.RadioButton },
        shape = RoundedCornerShape(13.dp),
        color = containerColor,
        border = BorderStroke(0.9.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AnimatedContent(
                targetState = selected,
                transitionSpec = { fadeIn(tween(150)).togetherWith(fadeOut(tween(150))) },
                label = "CatIconAnim"
            ) { _ ->
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (selected) accentColor else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@StringRes
private fun getCategoryLabelRes(category: AppCategory): Int {
    return when (category) {
        AppCategory.ALL -> R.string.all
        AppCategory.MUSIC -> R.string.cat_music
        AppCategory.MAPS -> R.string.cat_nav
        AppCategory.TIMER -> R.string.cat_timer
        AppCategory.OTHER -> R.string.cat_other
    }
}

private fun getCategoryIcon(category: AppCategory, isSelected: Boolean): ImageVector {
    return when (category) {
        AppCategory.ALL -> if (isSelected) HyperIcons.AppLibraryFilled else HyperIcons.AppLibrary
        AppCategory.MUSIC -> HyperIcons.MusicNote
        AppCategory.MAPS -> HyperIcons.MapPin
        AppCategory.TIMER -> HyperIcons.TimerWatch
        AppCategory.OTHER -> HyperIcons.CategoryGrid
    }
}