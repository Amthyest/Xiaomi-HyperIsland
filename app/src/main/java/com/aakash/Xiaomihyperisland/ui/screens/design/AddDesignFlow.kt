package com.aakash.Xiaomihyperisland.ui.screens.design

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.models.NotificationType
import com.aakash.Xiaomihyperisland.models.translator.CustomTranslator
import com.aakash.Xiaomihyperisland.models.translator.IslandTemplate
import com.aakash.Xiaomihyperisland.models.translator.IslandTemplateCatalog
import com.aakash.Xiaomihyperisland.ui.components.island.IslandTemplateGallery
import com.aakash.Xiaomihyperisland.ui.screens.translators.getTranslatorOutlinedIcon
import com.aakash.Xiaomihyperisland.ui.theme.HyperIconBadge
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme

/**
 * Adding a design: pick a template or build a custom one in the Widget Studio, then
 * say when it should show. Nothing else -- a design starts as "this template, for this kind of
 * notification", and the translator editor is where match conditions and per-element bindings live.
 */
private enum class AddDesignStep { SOURCE, TEMPLATE, NOTIFICATION_TYPE }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddDesignFlow(
    onDismiss: () -> Unit,
    onDesignCreated: (CustomTranslator) -> Unit,
    onCustomDesign: (() -> Unit)? = null
) {
    var step by remember { mutableStateOf(AddDesignStep.SOURCE) }
    var chosenTemplate by remember { mutableStateOf<IslandTemplate?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        when (step) {
            AddDesignStep.SOURCE -> DesignSourceContent(
                customEnabled = onCustomDesign != null,
                onFromTemplate = { step = AddDesignStep.TEMPLATE },
                onCustom = { onCustomDesign?.invoke() }
            )

            AddDesignStep.TEMPLATE -> Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SheetHeader(
                    icon = HyperIcons.DesignStudio,
                    title = stringResource(R.string.design_template_gallery_title)
                )
                IslandTemplateGallery(
                    currentTemplateId = chosenTemplate?.id,
                    onTemplateSelected = { id ->
                        chosenTemplate = IslandTemplateCatalog.find(id)
                        step = AddDesignStep.NOTIFICATION_TYPE
                    },
                    modifier = Modifier.weight(1f, fill = false)
                )
            }

            // Only reachable with a template already chosen.
            AddDesignStep.NOTIFICATION_TYPE -> chosenTemplate?.let { template ->
                val designName = stringResource(template.nameRes)
                NotificationTypeContent(
                    template = template,
                    onTypeSelected = { type ->
                        onDesignCreated(IslandTemplateCatalog.newDesign(template, type, designName))
                    }
                )
            }
        }
    }
}

@Composable
private fun DesignSourceContent(
    customEnabled: Boolean,
    onFromTemplate: () -> Unit,
    onCustom: () -> Unit
) {
    val colors = HyperUiTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SheetHeader(
            icon = HyperIcons.DesignStudio,
            title = stringResource(R.string.design_add_design_title)
        )

        DesignSourceCard(
            icon = HyperIcons.DesignStudio,
            accentColor = colors.xiaomiOrange,
            title = stringResource(R.string.design_add_from_template),
            subtitle = stringResource(R.string.design_add_from_template_desc),
            enabled = true,
            onClick = onFromTemplate
        )

        DesignSourceCard(
            icon = HyperIcons.WidgetBlocks,
            accentColor = colors.blue,
            title = stringResource(R.string.design_add_custom),
            subtitle = stringResource(R.string.design_add_custom_desc),
            enabled = customEnabled,
            onClick = onCustom
        )
    }
}
private fun getNotificationTypeIcon(type: NotificationType): ImageVector {
    return when (type) {
        NotificationType.STANDARD -> HyperIcons.Notifications
        NotificationType.MESSAGE -> HyperIcons.MessageChat
        NotificationType.PROGRESS -> HyperIcons.Hourglass
        NotificationType.DOWNLOAD -> HyperIcons.CloudDownload
        NotificationType.MEDIA -> HyperIcons.MusicWave
        NotificationType.NAVIGATION -> HyperIcons.MapGrid
        NotificationType.CALL -> HyperIcons.CallPhone
        NotificationType.TIMER -> HyperIcons.Clock
        NotificationType.SCREEN_RECORDING -> HyperIcons.RecordCircle
    }
}

@Composable
private fun NotificationTypeContent(
    template: IslandTemplate,
    onTypeSelected: (NotificationType) -> Unit
) {
    val suggested = template.suggestedTypes
    val types = NotificationType.configurableEntries.sortedByDescending { suggested.contains(it) }

    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SheetHeader(
            icon = getTranslatorOutlinedIcon(template.iconName),
            title = stringResource(R.string.design_template_type_title)
        )
        Text(
            text = stringResource(R.string.design_template_type_desc),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // 2-column card grid
        val chunkedTypes = types.chunked(2)
        chunkedTypes.forEach { rowTypes ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowTypes.forEach { type ->
                    val isSuggested = suggested.contains(type)
                    NotificationTypeGridCard(
                        type = type,
                        isSuggested = isSuggested,
                        modifier = Modifier.weight(1f),
                        onClick = { onTypeSelected(type) }
                    )
                }
                if (rowTypes.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun NotificationTypeGridCard(
    type: NotificationType,
    isSuggested: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = HyperUiTheme.colors
    val icon = getNotificationTypeIcon(type)
    val accent = if (isSuggested) colors.xiaomiOrange else colors.blue

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSuggested) {
                MaterialTheme.colorScheme.surfaceContainerHigh
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            }
        ),
        border = BorderStroke(
            width = if (isSuggested) 1.dp else 0.8.dp,
            color = if (isSuggested) accent.copy(alpha = 0.45f) else colors.divider.copy(alpha = if (colors.isDark) 0.55f else 0.75f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 142.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                if (isSuggested) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = accent.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = stringResource(R.string.design_template_type_suggested),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            HyperIconBadge(
                icon = icon,
                tint = accent,
                size = 48.dp,
                iconSize = 24.dp,
                cornerRadius = 15.dp
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = stringResource(type.labelRes),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SheetHeader(icon: ImageVector, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        HyperIconBadge(
            icon = icon,
            tint = HyperUiTheme.colors.xiaomiOrange,
            size = 40.dp,
            iconSize = 20.dp,
            cornerRadius = 13.dp
        )
        Spacer(Modifier.width(12.dp))
        Text(text = title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DesignSourceCard(
    icon: ImageVector,
    accentColor: Color,
    title: String,
    subtitle: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val colors = HyperUiTheme.colors
    val contentAlpha = if (enabled) 1f else 0.4f
    Card(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(0.8.dp, colors.divider.copy(alpha = if (colors.isDark) 0.55f else 0.75f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HyperIconBadge(
                icon = icon,
                tint = accentColor.copy(alpha = contentAlpha),
                size = 44.dp,
                iconSize = 22.dp,
                cornerRadius = 14.dp
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = contentAlpha)
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = contentAlpha)
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = HyperIcons.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f * contentAlpha),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
