package com.aakash.Xiaomihyperisland.ui.screens.theme

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import androidx.graphics.shapes.RoundedPolygon
import com.aakash.Xiaomihyperisland.ui.theme.HyperColors
import com.aakash.Xiaomihyperisland.ui.theme.HyperIconBadge
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme

// --- SHAPES ---

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
fun getShapeFromId(id: String): RoundedPolygon {
    return when (id) {
        "square" -> MaterialShapes.Square
        "circle" -> MaterialShapes.Circle
        "cookie" -> MaterialShapes.Cookie4Sided
        "arch" -> MaterialShapes.Arch
        "clover8" -> MaterialShapes.Clover8Leaf
        else -> MaterialShapes.Circle
    }
}

// --- COLORS ---
fun safeParseColor(
    hex: String,
    scheme: com.aakash.Xiaomihyperisland.models.colorscheme.ColorSchemeDefinition? = null
): Color {
    val trimmed = hex.trim()
    if (trimmed.startsWith("@scheme:")) {
        val roleKey = trimmed.removePrefix("@scheme:")
        val role = com.aakash.Xiaomihyperisland.models.colorscheme.ColorSchemeRole.fromKey(roleKey)
        val resolvedHex = if (role != null) scheme?.getHex(role) else scheme?.roles?.get(roleKey)
        if (!resolvedHex.isNullOrBlank()) {
            return try { Color(resolvedHex.toColorInt()) } catch (_: Exception) { HyperColors.IslandPrimaryContent }
        }
    }
    return try { Color(trimmed.toColorInt()) } catch (_: Exception) { HyperColors.IslandPrimaryContent }
}

// --- COMPONENTS ---

@Composable
fun MenuItem(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    val colors = HyperUiTheme.colors
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(0.8.dp, colors.divider.copy(alpha = if (colors.isDark) 0.55f else 0.75f)),
        modifier = Modifier.fillMaxWidth().height(88.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HyperIconBadge(
                icon = icon,
                tint = MaterialTheme.colorScheme.primary,
                size = 44.dp,
                iconSize = 22.dp
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(HyperIcons.ChevronRight, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun AssetPickerButton(label: String, icon: ImageVector, onImageSelected: (Uri) -> Unit) {
    val launcher = rememberLauncherForActivityResult(contract = ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onImageSelected(uri)
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        FilledTonalIconButton(
            onClick = { launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            modifier = Modifier.size(56.dp)
        ) { Icon(icon, null) }
        if (label.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(label, style = MaterialTheme.typography.labelSmall)
        }
    }
}