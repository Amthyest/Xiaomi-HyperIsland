package com.aakash.Xiaomihyperisland.ui.screens.design.studio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.models.widget.ButtonNode
import com.aakash.Xiaomihyperisland.models.widget.ContainerLayout
import com.aakash.Xiaomihyperisland.models.widget.CustomWidgetNode
import com.aakash.Xiaomihyperisland.models.widget.ImageNode
import com.aakash.Xiaomihyperisland.models.widget.LayoutContainer
import com.aakash.Xiaomihyperisland.models.widget.NodeBounds
import com.aakash.Xiaomihyperisland.models.widget.ProgressNode
import com.aakash.Xiaomihyperisland.models.widget.ShapeNode
import com.aakash.Xiaomihyperisland.models.widget.TextNode
import com.aakash.Xiaomihyperisland.ui.components.HyperHeaderActionButton
import com.aakash.Xiaomihyperisland.ui.theme.HyperIconBadge
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme
import java.util.UUID

/** What the Studio's Add button offers, one screen of options (#328). */
enum class StudioElement(
    val labelRes: Int,
    val descriptionRes: Int,
    val icon: ImageVector
) {
    TEXT(R.string.studio_add_text, R.string.studio_add_text_desc, HyperIcons.TextFields),
    IMAGE(R.string.studio_add_image, R.string.studio_add_image_desc, HyperIcons.ImageGlyph),
    SHAPE(R.string.studio_add_shape, R.string.studio_add_shape_desc, HyperIcons.ShapeGlyph),
    PROGRESS(R.string.studio_add_progress, R.string.studio_add_progress_desc, HyperIcons.ProgressGlyph),
    BUTTON(R.string.studio_add_button, R.string.studio_add_button_desc, HyperIcons.ButtonGlyph),
    CONTAINER(R.string.studio_add_container, R.string.studio_add_container_desc, HyperIcons.ContainerGlyph);

    fun create(): CustomWidgetNode {
        val id = UUID.randomUUID().toString().take(8)
        return when (this) {
            TEXT -> TextNode(id = id, template = "{notif.title}", bounds = NodeBounds(x = 8, y = 8))
            IMAGE -> ImageNode(id = id, bounds = NodeBounds(x = 8, y = 8, widthDp = 24, heightDp = 24))
            SHAPE -> ShapeNode(id = id, bounds = NodeBounds(x = 8, y = 8, widthDp = 48, heightDp = 48))
            PROGRESS -> ProgressNode(id = id, bounds = NodeBounds(x = 8, y = 8, widthDp = 120, heightDp = 8))
            BUTTON -> ButtonNode(id = id, label = "Button", bounds = NodeBounds(x = 8, y = 8, widthDp = 80, heightDp = 36))
            CONTAINER -> LayoutContainer(id = id, layout = ContainerLayout.ROW, bounds = NodeBounds(x = 8, y = 8))
        }
    }
}

@Composable
private fun StudioElement.accentColor(): Color {
    val palette = HyperUiTheme.colors
    return when (this) {
        StudioElement.TEXT -> palette.blue
        StudioElement.IMAGE -> palette.purple
        StudioElement.SHAPE -> palette.orange
        StudioElement.PROGRESS -> palette.green
        StudioElement.BUTTON -> palette.xiaomiOrange
        StudioElement.CONTAINER -> palette.teal
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddElementScreen(
    onBack: () -> Unit,
    onPick: (StudioElement) -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                title = {
                    Text(
                        text = stringResource(R.string.studio_add_element_title),
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    HyperHeaderActionButton(
                        icon = HyperIcons.BackArrow,
                        contentDescription = stringResource(R.string.back),
                        onClick = onBack,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(StudioElement.entries) { element ->
                val accent = element.accentColor()
                Card(
                    onClick = { onPick(element) },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HyperIconBadge(
                            icon = element.icon,
                            tint = accent,
                            size = 44.dp,
                            iconSize = 22.dp,
                            cornerRadius = 14.dp
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(element.labelRes),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = stringResource(element.descriptionRes),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = HyperIcons.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

