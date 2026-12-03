package com.aakash.Xiaomihyperisland.ui.components.island

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aakash.Xiaomihyperisland.models.translator.ActionDisplayMode
import com.aakash.Xiaomihyperisland.models.translator.ActionSlotConfig
import com.aakash.Xiaomihyperisland.models.translator.ActionSource
import com.aakash.Xiaomihyperisland.models.translator.PillLeftDesign
import com.aakash.Xiaomihyperisland.models.translator.PillMediaItem
import com.aakash.Xiaomihyperisland.models.translator.PillRightDesign
import com.aakash.Xiaomihyperisland.models.translator.ProgressSlotConfig
import com.aakash.Xiaomihyperisland.models.translator.ProgressSlotType
import com.aakash.Xiaomihyperisland.models.translator.SmartActionType
import com.aakash.Xiaomihyperisland.ui.theme.HyperColors
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme

// ==========================================
// 1. HYPEROS 3 EXPANDED ISLAND CONTAINER
// ==========================================

/**
 * HyperOS 3 Expanded Island Base Card
 * Replicates the pure black OLED canvas, 28dp smooth squircle, top center camera indicator slot,
 * and standard padding specified in the Xiaomi HyperOS 3 developer documentation.
 */
@Composable
fun HyperOsExpandedIsland(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = HyperColors.IslandSurface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.verticalGradient(
                colors = listOf(HyperColors.IslandCard, HyperColors.IslandSurface)
            ),
            width = 1.dp
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            content()

            // Bottom Drag Handle / Pill Bar indicator (matching real HyperOS Focus Island UI)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 4.dp)
                        .clip(CircleShape)
                        .background(HyperColors.IslandTrack)
                )
            }
        }
    }
}

// ==========================================
// 2. IDENTIFICATION GRAPHIC (LEFT COMPONENT)
// ==========================================

/**
 * Replicates HyperOS 3 Identification Graphics:
 * - App Icon (with theme squircle/shape)
 * - User Profile Avatar (48dp with circular clip and sub-badge)
 * - Large Artwork / Cover
 */
@Composable
fun HyperOsLeftGraphic(
    source: String,
    highlightColor: Color,
    iconShape: Shape,
    modifier: Modifier = Modifier,
    avatarBitmap: Bitmap? = null,
    smallIconBitmap: Bitmap? = null,
    pictureBitmap: Bitmap? = null
) {
    when (source.uppercase()) {
        "AVATAR" -> {
            Box(modifier = modifier.size(48.dp)) {
                // Main Avatar Circle
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(HyperColors.IslandTrack),
                    contentAlignment = Alignment.Center
                ) {
                    if (avatarBitmap != null) {
                        Image(
                            bitmap = avatarBitmap.asImageBitmap(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(48.dp)
                        )
                    } else {
                        Icon(
                            HyperIcons.PersonAvatar,
                            contentDescription = null,
                            tint = HyperColors.IslandPrimaryContent,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
                // Mini App Badge at Bottom-Right
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .align(Alignment.BottomEnd)
                        .clip(CircleShape)
                        .background(HyperColors.IslandSurface)
                        .padding(1.5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(15.dp)
                            .clip(CircleShape)
                            .background(highlightColor),
                        contentAlignment = Alignment.Center
                    ) {
                        if (smallIconBitmap != null) {
                            Image(
                                bitmap = smallIconBitmap.asImageBitmap(),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(15.dp)
                            )
                        } else {
                            Icon(
                                HyperIcons.SmartSpark,
                                contentDescription = null,
                                tint = HyperColors.IslandPrimaryContent,
                                modifier = Modifier.size(9.dp)
                            )
                        }
                    }
                }
            }
        }
        "ALBUM_ART", "PICTURE", "COVER", "MEDIA" -> {
            val coverBmp = pictureBitmap ?: avatarBitmap ?: smallIconBitmap
            Box(
                modifier = modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(highlightColor),
                contentAlignment = Alignment.Center
            ) {
                if (coverBmp != null) {
                    Image(
                        bitmap = coverBmp.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(48.dp)
                    )
                } else {
                    Icon(
                        HyperIcons.AlbumDisc,
                        contentDescription = null,
                        tint = HyperColors.IslandPrimaryContent,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
        "HIDDEN" -> {
            // Hidden - does not occupy space
        }
        else -> {
            // Standard App Icon Graphic (44dp with custom squircle shape & highlight container)
            Box(
                modifier = modifier
                    .size(44.dp)
                    .clip(iconShape)
                    .background(highlightColor),
                contentAlignment = Alignment.Center
            ) {
                if (smallIconBitmap != null) {
                    Image(
                        bitmap = smallIconBitmap.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(44.dp)
                    )
                } else {
                    Icon(
                        HyperIcons.SmartSpark,
                        contentDescription = null,
                        tint = HyperColors.IslandPrimaryContent,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}

// ==========================================
// 3. TEXT GROUP COMPONENT
// ==========================================

/**
 * Replicates HyperOS 3 Text Component specifications:
 * - Primary Text (Title): Bold 15sp, max 1-2 lines, high contrast.
 * - Secondary Text (Subtitle): 13sp with 75% opacity and optional prefix separator or icon.
 * - Highlight Badge / Special Tag: Rounded pill tag with theme background.
 */
@Composable
fun HyperOsTextGroup(
    title: String,
    subtitle: String,
    highlightText: String? = null,
    highlightColor: Color = HyperColors.HyperBlue,
    textColor: Color = HyperColors.IslandPrimaryContent,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = title.ifBlank { "Notification Title" },
                color = textColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )

            if (!highlightText.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = highlightColor.copy(alpha = 0.2f),
                    modifier = Modifier.padding(start = 2.dp)
                ) {
                    Text(
                        text = highlightText,
                        color = highlightColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }

        if (subtitle.isNotBlank()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(textColor.copy(alpha = 0.4f))
                )
                Text(
                    text = subtitle,
                    color = textColor.copy(alpha = 0.72f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// ==========================================
// 4. PROGRESS COMPONENT (HYPEROS 3 SPEC)
// ==========================================

/**
 * Replicates HyperOS 3 Progress Component (Template 4 / 5 / 6 / 7):
 * - Linear smooth progress bar with highlight or gradient track.
 * - Waypoints / Multi-stage dots or destination icon.
 * - Percentage or status text counter.
 */
@Composable
fun HyperOsProgressBar(
    progressPercent: Int = 65,
    progressSlot: ProgressSlotConfig,
    highlightColor: Color = HyperColors.HyperBlue,
    modifier: Modifier = Modifier
) {
    if (progressSlot.type == ProgressSlotType.NONE) return

    val clampedProgress = progressPercent.coerceIn(0, 100)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        when (progressSlot.type) {
            ProgressSlotType.PROGRESS_BAR -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Linear Track
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(HyperColors.IslandTrack)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(clampedProgress / 100f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(highlightColor.copy(alpha = 0.8f), highlightColor)
                                    )
                                )
                        )
                    }

                    if (progressSlot.showPercentage) {
                        Text(
                            text = "$clampedProgress%",
                            color = HyperColors.IslandPrimaryContent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            ProgressSlotType.WAYPOINT -> {
                // Waypoint Multi-stage track (Delivery / Ride hail HyperOS 3 spec)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(HyperColors.IslandTrack)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(clampedProgress / 100f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                                .background(highlightColor)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(highlightColor))
                            Text("Pickup", color = HyperColors.IslandPrimaryContent.copy(alpha = 0.6f), fontSize = 10.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(if (clampedProgress >= 50) highlightColor else HyperColors.IslandBorder))
                            Text("On Way", color = HyperColors.IslandPrimaryContent.copy(alpha = 0.6f), fontSize = 10.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(HyperIcons.NavigationArrow, contentDescription = null, tint = if (clampedProgress >= 100) highlightColor else HyperColors.IslandBorder, modifier = Modifier.size(10.dp))
                            Text("Arrived", color = HyperColors.IslandPrimaryContent.copy(alpha = 0.6f), fontSize = 10.sp)
                        }
                    }
                }
            }
            ProgressSlotType.TIMER -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Elapsed Time",
                        color = HyperColors.IslandPrimaryContent.copy(alpha = 0.6f),
                        fontSize = 12.sp
                    )
                    Text(
                        text = "04:25",
                        color = highlightColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// ==========================================
// 5. ACTION BUTTONS ROW (HYPEROS 3 SPEC)
// ==========================================

/**
 * Replicates HyperOS 3 Action Components (Buttons 1, 2, 3, 4, 5):
 * - Primary Pill Button (Accent background or white on black)
 * - Secondary Circular Buttons (36dp glassmorphism / dark grey background)
 * - Inline Reply Pill
 */
@Composable
fun HyperOsActionButtons(
    actionSlots: List<ActionSlotConfig>,
    highlightColor: Color = HyperColors.HyperBlue,
    buttonShape: Shape = CircleShape,
    buttonPaddingPercent: Int = 15,
    buttonBackgroundColor: Color = HyperColors.IslandElevatedCard,
    buttonTextColor: Color = HyperColors.IslandPrimaryContent,
    modifier: Modifier = Modifier
) {
    val visibleSlots = actionSlots.filter { it.isVisible }.sortedBy { it.slotPosition }
    if (visibleSlots.isEmpty()) return

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        visibleSlots.forEachIndexed { index, slot ->
            val isPrimary = index == 0 && visibleSlots.size > 1 && slot.displayMode != ActionDisplayMode.ICON_ONLY

            val iconVector: ImageVector = when (slot.source) {
                ActionSource.INLINE_REPLY -> HyperIcons.ReplyArrow
                ActionSource.SMART_ACTION -> when (slot.smartActionType) {
                    SmartActionType.OTP_COPY -> HyperIcons.CopyText
                    SmartActionType.OPEN_URL -> HyperIcons.OpenExternal
                    SmartActionType.DIAL_NUMBER -> HyperIcons.CallPhone
                    else -> HyperIcons.SmartSpark
                }
                else -> HyperIcons.Play
            }

            val label = slot.customLabel ?: when (slot.source) {
                ActionSource.INLINE_REPLY -> "Reply"
                ActionSource.SMART_ACTION -> when (slot.smartActionType) {
                    SmartActionType.OTP_COPY -> "Copy OTP"
                    SmartActionType.OPEN_URL -> "Open Link"
                    SmartActionType.DIAL_NUMBER -> "Call"
                    else -> "Action"
                }
                else -> "Action ${index + 1}"
            }

            when (slot.displayMode) {
                ActionDisplayMode.ICON_ONLY -> {
                    // Icon Action Button (Applies theme shape, color, and padding)
                    val bg = if (isPrimary) highlightColor else buttonBackgroundColor
                    val tint = if (isPrimary) HyperColors.IslandPrimaryContent else buttonTextColor
                    val innerPadding = (38 * (buttonPaddingPercent / 100f)).coerceAtLeast(6f).dp

                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(buttonShape)
                            .background(bg)
                            .padding(innerPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            iconVector,
                            contentDescription = label,
                            tint = tint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                ActionDisplayMode.TEXT_ONLY -> {
                    // Text Pill / Styled Button
                    val bg = if (isPrimary) highlightColor else buttonBackgroundColor
                    val txtColor = if (isPrimary) HyperColors.IslandPrimaryContent else buttonTextColor

                    Box(
                        modifier = Modifier
                            .height(38.dp)
                            .clip(RoundedCornerShape(50))
                            .background(bg)
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = txtColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                ActionDisplayMode.ICON_AND_TEXT -> {
                    // Full Feature Pill / Styled Button
                    val bg = if (isPrimary) highlightColor else buttonBackgroundColor
                    val txtColor = if (isPrimary) HyperColors.IslandPrimaryContent else buttonTextColor

                    Row(
                        modifier = Modifier
                            .height(38.dp)
                            .clip(RoundedCornerShape(50))
                            .background(bg)
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            iconVector,
                            contentDescription = null,
                            tint = txtColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = label,
                            color = txtColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// 6. COMPACT STATUS BAR PILL (HYPEROS 3 SPEC)
// ==========================================

/**
 * Fading text helper for Compact Pill:
 * When text is long/overflowing, fades out the edge closest to the central camera cutout.
 * - Left side of camera: right edge fades out towards the camera cutout.
 * - Right side of camera: left edge fades out towards the camera cutout.
 */
@Composable
private fun HyperOsPillFadingText(
    text: String,
    color: Color,
    fontSize: TextUnit = 12.sp,
    fontWeight: FontWeight = FontWeight.Medium,
    isLeftSide: Boolean = true,
    maxTextWidth: Dp = 80.dp,
    modifier: Modifier = Modifier
) {
    var hasOverflow by remember(text, maxTextWidth) { mutableStateOf(false) }

    val fadeModifier = if (hasOverflow) {
        Modifier
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
            .drawWithContent {
                drawContent()
                val fadeLengthPx = 14.dp.toPx()
                if (size.width > 0f && fadeLengthPx > 0f) {
                    val brush = if (isLeftSide) {
                        val fadeStart = (size.width - fadeLengthPx).coerceAtLeast(0f) / size.width
                        Brush.horizontalGradient(
                            0f to Color.Black,
                            fadeStart to Color.Black,
                            1f to Color.Transparent
                        )
                    } else {
                        val fadeEnd = fadeLengthPx.coerceAtMost(size.width) / size.width
                        Brush.horizontalGradient(
                            0f to Color.Transparent,
                            fadeEnd to Color.Black,
                            1f to Color.Black
                        )
                    }
                    drawRect(brush = brush, blendMode = BlendMode.DstIn)
                }
            }
    } else {
        Modifier
    }

    Text(
        text = text,
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Clip,
        onTextLayout = { result ->
            hasOverflow = result.hasVisualOverflow || result.didOverflowWidth
        },
        modifier = modifier
            .widthIn(max = maxTextWidth)
            .then(fadeModifier)
    )
}

/**
 * Replicates HyperOS 3 Compact Pill Island in status bar:
 * Uses symmetrical punch-hole geometry with left and right balancing.
 * Wraps content symmetrically, clamping width and fading text near the camera cutout when long.
 */
@Composable
fun HyperOsCompactPill(
    leftDesign: PillLeftDesign,
    rightDesign: PillRightDesign,
    title: String = "App Alert",
    rightText: String = "00:05",
    progressPercent: Int = 65,
    hasProgress: Boolean = false,
    highlightColor: Color = HyperColors.HyperBlue,
    iconShape: Shape = CircleShape,
    mediaOrder: List<PillMediaItem> = listOf(
        PillMediaItem.ALBUM_COVER,
        PillMediaItem.TRACK,
        PillMediaItem.ARTIST
    ),
    mediaTrack: String = "Track Title",
    mediaArtist: String = "Artist Name",
    senderName: String = "Alice",
    pictureBitmap: Bitmap? = null,
    avatarBitmap: Bitmap? = null,
    smallIconBitmap: Bitmap? = null,
    modifier: Modifier = Modifier
) {
    val horizontalPaddingPx = with(LocalDensity.current) { 10.dp.roundToPx() }
    val cameraGapPx = with(LocalDensity.current) { 6.dp.roundToPx() }
    val minSideWidthPx = with(LocalDensity.current) { 14.dp.roundToPx() }
    val maxSideWidthPx = with(LocalDensity.current) { 52.dp.roundToPx() }
    val pillHeightPx = with(LocalDensity.current) { 34.dp.roundToPx() }

    val showProgressCircle = when (rightDesign) {
        PillRightDesign.PROGRESS_PERCENT -> true
        PillRightDesign.AUTO -> hasProgress
        else -> false
    }

    val iconImage = remember(smallIconBitmap) { smallIconBitmap?.asImageBitmap() }
    val avatarImage = remember(avatarBitmap, pictureBitmap) { (avatarBitmap ?: pictureBitmap)?.asImageBitmap() }
    val coverImage = remember(pictureBitmap, avatarBitmap) { (pictureBitmap ?: avatarBitmap)?.asImageBitmap() }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(HyperColors.IslandSurface),
        contentAlignment = Alignment.Center
    ) {
        Layout(
            content = {
                // Measurable 0: Left Content
                Box(contentAlignment = Alignment.CenterStart) {
                    when (leftDesign) {
                        PillLeftDesign.ICON_ONLY -> {
                            if (iconImage != null) {
                                Image(
                                    bitmap = iconImage,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(iconShape)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(iconShape)
                                        .background(highlightColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        HyperIcons.SmartSpark,
                                        contentDescription = null,
                                        tint = HyperColors.IslandPrimaryContent,
                                        modifier = Modifier.size(10.dp)
                                    )
                                }
                            }
                        }
                        PillLeftDesign.ICON_AND_TEXT -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.widthIn(max = 52.dp)
                            ) {
                                if (iconImage != null) {
                                    Image(
                                        bitmap = iconImage,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(iconShape)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(iconShape)
                                            .background(highlightColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            HyperIcons.SmartSpark,
                                            contentDescription = null,
                                            tint = HyperColors.IslandPrimaryContent,
                                            modifier = Modifier.size(10.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.width(4.dp))
                                HyperOsPillFadingText(
                                    text = title,
                                    color = HyperColors.IslandPrimaryContent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    isLeftSide = true,
                                    maxTextWidth = 32.dp
                                )
                            }
                        }
                        PillLeftDesign.TEXT_ONLY -> {
                            HyperOsPillFadingText(
                                text = title,
                                color = HyperColors.IslandPrimaryContent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                isLeftSide = true,
                                maxTextWidth = 52.dp
                            )
                        }
                        PillLeftDesign.AVATAR -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.widthIn(max = 52.dp)
                            ) {
                                if (avatarImage != null) {
                                    Image(
                                        bitmap = avatarImage,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(highlightColor.copy(alpha = 0.8f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            HyperIcons.PersonAvatar,
                                            contentDescription = null,
                                            tint = HyperColors.IslandPrimaryContent,
                                            modifier = Modifier.size(10.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.width(4.dp))
                                HyperOsPillFadingText(
                                    text = senderName.ifBlank { title },
                                    color = HyperColors.IslandPrimaryContent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    isLeftSide = true,
                                    maxTextWidth = 32.dp
                                )
                            }
                        }
                        PillLeftDesign.MEDIA -> {
                            val effectiveOrder = mediaOrder.ifEmpty {
                                listOf(
                                    PillMediaItem.ALBUM_COVER,
                                    PillMediaItem.TRACK,
                                    PillMediaItem.ARTIST
                                )
                            }
                            val hasAlbumCover = effectiveOrder.contains(PillMediaItem.ALBUM_COVER)
                            val mediaPillText = when (effectiveOrder.firstOrNull { it != PillMediaItem.ALBUM_COVER }) {
                                PillMediaItem.ARTIST -> mediaArtist.ifBlank { mediaTrack }
                                PillMediaItem.TRACK -> mediaTrack.ifBlank { mediaArtist }
                                else -> ""
                            }

                            if (hasAlbumCover && mediaPillText.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.widthIn(max = 52.dp)
                                ) {
                                    if (coverImage != null) {
                                        Image(
                                            bitmap = coverImage,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(highlightColor),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                HyperIcons.AlbumDisc,
                                                contentDescription = null,
                                                tint = HyperColors.IslandPrimaryContent,
                                                modifier = Modifier.size(10.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(4.dp))
                                    HyperOsPillFadingText(
                                        text = mediaPillText,
                                        color = HyperColors.IslandPrimaryContent,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        isLeftSide = true,
                                        maxTextWidth = 32.dp
                                    )
                                }
                            } else if (hasAlbumCover) {
                                if (coverImage != null) {
                                    Image(
                                        bitmap = coverImage,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(highlightColor),
                                            contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            HyperIcons.AlbumDisc,
                                            contentDescription = null,
                                            tint = HyperColors.IslandPrimaryContent,
                                            modifier = Modifier.size(10.dp)
                                        )
                                    }
                                }
                            } else if (mediaPillText.isNotBlank()) {
                                HyperOsPillFadingText(
                                    text = mediaPillText,
                                    color = HyperColors.IslandPrimaryContent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    isLeftSide = true,
                                    maxTextWidth = 52.dp
                                )
                            }
                        }
                        PillLeftDesign.HIDDEN -> {}
                    }
                }

                // Measurable 1: Camera Punch-Hole Mock
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(HyperColors.IslandCard),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(HyperColors.IslandSurface)
                    )
                }

                // Measurable 2: Right Content
                Box(contentAlignment = Alignment.CenterEnd) {
                    if (showProgressCircle) {
                        Box(
                            modifier = Modifier.size(18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                progress = { (progressPercent.coerceIn(0, 100) / 100f) },
                                modifier = Modifier.size(16.dp),
                                color = highlightColor,
                                trackColor = highlightColor.copy(alpha = 0.25f),
                                strokeWidth = 2.dp
                            )
                            Text(
                                text = "$progressPercent",
                                color = HyperColors.IslandPrimaryContent,
                                fontSize = 7.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        when (rightDesign) {
                            PillRightDesign.AUTO, PillRightDesign.TIMER,
                            PillRightDesign.NOTIF_TITLE, PillRightDesign.MESSAGE,
                            PillRightDesign.SENDER_NAME, PillRightDesign.MEDIA_TRACK,
                            PillRightDesign.MEDIA_ARTIST, PillRightDesign.MEDIA_COUNTER,
                            PillRightDesign.CHAT_COUNTER -> {
                                HyperOsPillFadingText(
                                    text = rightText,
                                    color = HyperColors.IslandPrimaryContent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Normal,
                                    isLeftSide = false,
                                    maxTextWidth = 46.dp
                                )
                            }
                            PillRightDesign.HIGHLIGHT_TEXT,
                            PillRightDesign.OTP_CODE,
                            PillRightDesign.BOARDING_PASS -> {
                                HyperOsPillFadingText(
                                    text = rightText.ifBlank { "Done" },
                                    color = highlightColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    isLeftSide = false,
                                    maxTextWidth = 46.dp
                                )
                            }
                            PillRightDesign.NONE -> {}
                            PillRightDesign.PROGRESS_PERCENT -> {} // handled above
                        }
                    }
                }
            }
        ) { measurables, constraints ->
            val unconstrained = constraints.copy(minWidth = 0, minHeight = 0)
            val leftPlaceable = measurables[0].measure(unconstrained)
            val cameraPlaceable = measurables[1].measure(unconstrained)
            val rightPlaceable = measurables[2].measure(unconstrained)

            val sideWidth = maxOf(leftPlaceable.width, rightPlaceable.width, minSideWidthPx).coerceAtMost(maxSideWidthPx)
            val totalWidth = (horizontalPaddingPx * 2) + (sideWidth * 2) + cameraPlaceable.width + (cameraGapPx * 2)
            val totalHeight = pillHeightPx

            layout(totalWidth, totalHeight) {
                leftPlaceable.placeRelative(
                    x = horizontalPaddingPx,
                    y = (totalHeight - leftPlaceable.height) / 2
                )
                val cameraX = horizontalPaddingPx + sideWidth + cameraGapPx
                cameraPlaceable.placeRelative(
                    x = cameraX,
                    y = (totalHeight - cameraPlaceable.height) / 2
                )
                val rightX = totalWidth - horizontalPaddingPx - rightPlaceable.width
                rightPlaceable.placeRelative(
                    x = rightX,
                    y = (totalHeight - rightPlaceable.height) / 2
                )
            }
        }
    }
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "HyperOS Expanded Island", showBackground = true, backgroundColor = 0xFF121212)
@Composable
fun HyperOsExpandedIslandPreview() {
    HyperUiTheme(darkTheme = true) {
        Box(modifier = Modifier.padding(16.dp)) {
            HyperOsExpandedIsland {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HyperOsLeftGraphic(
                        source = "DEFAULT",
                        highlightColor = HyperColors.HyperBlue,
                        iconShape = RoundedCornerShape(12.dp)
                    )
                    HyperOsTextGroup(
                        title = "Order on the way",
                        subtitle = "Arriving in 15 mins",
                        highlightText = "In Transit",
                        highlightColor = HyperColors.HyperBlue
                    )
                }
                HyperOsProgressBar(
                    progressPercent = 70,
                    progressSlot = ProgressSlotConfig(type = ProgressSlotType.WAYPOINT),
                    highlightColor = HyperColors.HyperBlue
                )
                HyperOsActionButtons(
                    actionSlots = listOf(
                        ActionSlotConfig(
                            slotPosition = 0,
                            isVisible = true,
                            displayMode = ActionDisplayMode.ICON_AND_TEXT,
                            customLabel = "Track"
                        ),
                        ActionSlotConfig(
                            slotPosition = 1,
                            isVisible = true,
                            displayMode = ActionDisplayMode.ICON_ONLY
                        )
                    ),
                    highlightColor = HyperColors.HyperBlue
                )
            }
        }
    }
}

@Preview(name = "HyperOS Compact Pill (Timer)", showBackground = true, backgroundColor = 0xFF121212)
@Composable
fun HyperOsCompactPillPreview() {
    HyperUiTheme(darkTheme = true) {
        Box(
            modifier = Modifier.padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            HyperOsCompactPill(
                leftDesign = PillLeftDesign.ICON_AND_TEXT,
                rightDesign = PillRightDesign.TIMER,
                title = "Timer",
                rightText = "04:30",
                highlightColor = HyperColors.HyperBlue,
                iconShape = RoundedCornerShape(6.dp)
            )
        }
    }
}

@Preview(name = "HyperOS Compact Pill (Circular Progress)", showBackground = true, backgroundColor = 0xFF121212)
@Composable
fun HyperOsCompactPillProgressPreview() {
    HyperUiTheme(darkTheme = true) {
        Box(
            modifier = Modifier.padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            HyperOsCompactPill(
                leftDesign = PillLeftDesign.ICON_AND_TEXT,
                rightDesign = PillRightDesign.PROGRESS_PERCENT,
                title = "Downloading",
                progressPercent = 75,
                highlightColor = HyperColors.HyperGreen,
                iconShape = RoundedCornerShape(6.dp)
            )
        }
    }
}

@Preview(name = "Component: Left Graphic", showBackground = true, backgroundColor = 0xFF121212)
@Composable
fun HyperOsLeftGraphicPreview() {
    HyperUiTheme(darkTheme = true) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HyperOsLeftGraphic(
                source = "APP_ICON",
                highlightColor = HyperColors.HyperBlue,
                iconShape = RoundedCornerShape(12.dp)
            )
            HyperOsLeftGraphic(
                source = "AVATAR",
                highlightColor = HyperColors.HyperGreen,
                iconShape = CircleShape
            )
        }
    }
}

@Preview(name = "Component: Text Group", showBackground = true, backgroundColor = 0xFF121212)
@Composable
fun HyperOsTextGroupPreview() {
    HyperUiTheme(darkTheme = true) {
        Box(modifier = Modifier.padding(16.dp)) {
            HyperOsTextGroup(
                title = "Flight LH 401",
                subtitle = "Boarding at Gate B22 • On time",
                highlightText = "Gate B22",
                highlightColor = HyperColors.HyperOrange,
                textColor = HyperColors.IslandPrimaryContent
            )
        }
    }
}

@Preview(name = "Component: Progress Bar & Waypoints", showBackground = true, backgroundColor = 0xFF121212)
@Composable
fun HyperOsProgressBarPreview() {
    HyperUiTheme(darkTheme = true) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            HyperOsProgressBar(
                progressPercent = 65,
                progressSlot = ProgressSlotConfig(type = ProgressSlotType.PROGRESS_BAR, showPercentage = true),
                highlightColor = HyperColors.HyperBlue
            )
            HyperOsProgressBar(
                progressPercent = 50,
                progressSlot = ProgressSlotConfig(type = ProgressSlotType.WAYPOINT),
                highlightColor = HyperColors.HyperGreen
            )
            HyperOsProgressBar(
                progressPercent = 0,
                progressSlot = ProgressSlotConfig(type = ProgressSlotType.TIMER),
                highlightColor = HyperColors.HyperOrange
            )
        }
    }
}

@Preview(name = "Component: Action Buttons", showBackground = true, backgroundColor = 0xFF121212)
@Composable
fun HyperOsActionButtonsPreview() {
    HyperUiTheme(darkTheme = true) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HyperOsActionButtons(
                actionSlots = listOf(
                    ActionSlotConfig(
                        slotPosition = 0,
                        isVisible = true,
                        displayMode = ActionDisplayMode.ICON_AND_TEXT,
                        source = ActionSource.INLINE_REPLY
                    ),
                    ActionSlotConfig(
                        slotPosition = 1,
                        isVisible = true,
                        displayMode = ActionDisplayMode.ICON_ONLY,
                        source = ActionSource.SMART_ACTION,
                        smartActionType = SmartActionType.OTP_COPY
                    )
                ),
                highlightColor = HyperColors.HyperBlue
            )
        }
    }
}

