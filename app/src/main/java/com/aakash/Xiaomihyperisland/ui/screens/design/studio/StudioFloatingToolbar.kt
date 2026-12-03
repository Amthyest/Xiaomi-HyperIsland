package com.aakash.Xiaomihyperisland.ui.screens.design.studio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.ui.theme.HyperColors
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme

@Composable
fun StudioFloatingToolbar(
    zoom: Float,
    isGridVisible: Boolean,
    isWireframeMode: Boolean,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onResetZoom: () -> Unit,
    onToggleGrid: () -> Unit,
    onToggleWireframe: () -> Unit,
    modifier: Modifier = Modifier,
    canUndo: Boolean = false,
    canRedo: Boolean = false,
    onUndo: () -> Unit = {},
    onRedo: () -> Unit = {},
    onOpenAddElement: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = HyperColors.IslandSurface.copy(alpha = 0.94f),
            border = BorderStroke(1.dp, HyperColors.IslandBorder),
            shadowElevation = 10.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ToolbarIconButton(
                    onClick = onUndo,
                    enabled = canUndo,
                    icon = HyperIcons.Undo,
                    contentDescription = stringResource(R.string.studio_undo)
                )
                ToolbarIconButton(
                    onClick = onRedo,
                    enabled = canRedo,
                    icon = HyperIcons.Redo,
                    contentDescription = stringResource(R.string.studio_redo)
                )

                ToolbarDivider()

                ToolbarIconButton(
                    onClick = onZoomOut,
                    icon = HyperIcons.ZoomOut,
                    contentDescription = stringResource(R.string.studio_toolbar_zoom_out)
                )
                ToolbarIconButton(
                    onClick = onResetZoom,
                    icon = HyperIcons.ResetZoom,
                    contentDescription = stringResource(R.string.studio_toolbar_zoom_reset),
                    active = zoom != 1f,
                    activeColor = HyperUiTheme.colors.blue
                )
                ToolbarIconButton(
                    onClick = onZoomIn,
                    icon = HyperIcons.ZoomIn,
                    contentDescription = stringResource(R.string.studio_toolbar_zoom_in)
                )

                ToolbarDivider()

                ToolbarIconButton(
                    onClick = onToggleGrid,
                    icon = if (isGridVisible) HyperIcons.GridOn else HyperIcons.GridOff,
                    contentDescription = stringResource(R.string.studio_toolbar_grid),
                    active = isGridVisible,
                    activeColor = HyperUiTheme.colors.teal
                )
                ToolbarIconButton(
                    onClick = onToggleWireframe,
                    icon = if (isWireframeMode) HyperIcons.EyeOff else HyperIcons.Eye,
                    contentDescription = stringResource(R.string.studio_toolbar_wireframe),
                    active = isWireframeMode,
                    activeColor = HyperUiTheme.colors.purple
                )
            }
        }

        onOpenAddElement?.let { onAdd ->
            Surface(
                onClick = onAdd,
                shape = RoundedCornerShape(18.dp),
                color = HyperUiTheme.colors.xiaomiOrange,
                contentColor = HyperColors.HyperWhite,
                shadowElevation = 10.dp,
                modifier = Modifier.size(50.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = HyperIcons.Add,
                        contentDescription = stringResource(R.string.studio_add_element_title),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ToolbarDivider() {
    Box(
        modifier = Modifier
            .padding(horizontal = 3.dp)
            .size(width = 1.dp, height = 20.dp)
            .background(HyperColors.IslandBorder)
    )
}

@Composable
private fun ToolbarIconButton(
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    enabled: Boolean = true,
    active: Boolean = false,
    activeColor: androidx.compose.ui.graphics.Color = HyperUiTheme.colors.blue
) {
    FilledIconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(36.dp),
        shape = RoundedCornerShape(12.dp),
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = if (active) activeColor.copy(alpha = 0.22f) else HyperColors.IslandCard,
            contentColor = if (active) activeColor else HyperColors.HyperWhite,
            disabledContainerColor = HyperColors.IslandCard.copy(alpha = 0.45f),
            disabledContentColor = HyperColors.HyperGray.copy(alpha = 0.45f)
        )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(18.dp)
        )
    }
}

