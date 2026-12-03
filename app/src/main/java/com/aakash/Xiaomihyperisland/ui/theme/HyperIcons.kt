package com.aakash.Xiaomihyperisland.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Custom cohesive geometric iconography for Xiaomi HyperIsland.
 * Every glyph is built on a 24x24 grid with consistent rounded stroke caps,
 * squircle radii, and precision Dynamic Island motifs.
 */
object HyperIcons {

    private fun vector(
        name: String,
        block: ImageVector.Builder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply(block).build()

    private fun ImageVector.Builder.strokePath(
        pathData: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit,
        strokeWidth: Float = 1.9f,
        fillAlpha: Float = 0f,
        strokeAlpha: Float = 1f
    ) {
        path(
            fill = if (fillAlpha > 0f) SolidColor(Color.Black) else null,
            fillAlpha = fillAlpha,
            stroke = SolidColor(Color.Black),
            strokeAlpha = strokeAlpha,
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = pathData
        )
    }

    private fun ImageVector.Builder.fillPath(
        fillAlpha: Float = 1f,
        pathFillType: PathFillType = PathFillType.NonZero,
        pathData: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit
    ) {
        path(
            fill = SolidColor(Color.Black),
            fillAlpha = fillAlpha,
            pathFillType = pathFillType,
            pathBuilder = pathData
        )
    }

    /** Dynamic Island Capsule Outline */
    val IslandPill: ImageVector by lazy {
        vector("HyperIslandPill") {
            strokePath({
                moveTo(7f, 7f)
                lineTo(17f, 7f)
                arcTo(5f, 5f, 0f, false, true, 17f, 17f)
                lineTo(7f, 17f)
                arcTo(5f, 5f, 0f, false, true, 7f, 7f)
                close()
            })
            fillPath {
                moveTo(8.5f, 12f)
                arcTo(1.75f, 1.75f, 0f, true, true, 5f, 12f)
                arcTo(1.75f, 1.75f, 0f, true, true, 8.5f, 12f)
                close()
            }
            strokePath({
                moveTo(12f, 12f)
                lineTo(17f, 12f)
            })
        }
    }

    /** Dynamic Island Capsule Filled */
    val IslandPillFilled: ImageVector by lazy {
        vector("HyperIslandPillFilled") {
            fillPath(pathFillType = PathFillType.EvenOdd) {
                moveTo(7f, 6.5f)
                lineTo(17f, 6.5f)
                arcTo(5.5f, 5.5f, 0f, false, true, 17f, 17.5f)
                lineTo(7f, 17.5f)
                arcTo(5.5f, 5.5f, 0f, false, true, 7f, 6.5f)
                close()
                // Cutout active dot
                moveTo(9.2f, 12f)
                arcTo(1.9f, 1.9f, 0f, true, false, 5.4f, 12f)
                arcTo(1.9f, 1.9f, 0f, true, false, 9.2f, 12f)
                close()
                // Cutout telemetry bar
                moveTo(12.2f, 10.9f)
                lineTo(17.2f, 10.9f)
                arcTo(1.1f, 1.1f, 0f, false, true, 17.2f, 13.1f)
                lineTo(12.2f, 13.1f)
                arcTo(1.1f, 1.1f, 0f, false, true, 12.2f, 10.9f)
                close()
            }
        }
    }

    /** Active Bridge Tab (Outlined) */
    val BridgeActive: ImageVector by lazy {
        vector("HyperBridgeActive") {
            strokePath({
                moveTo(6.5f, 7f)
                lineTo(17.5f, 7f)
                arcTo(5f, 5f, 0f, false, true, 17.5f, 17f)
                lineTo(6.5f, 17f)
                arcTo(5f, 5f, 0f, false, true, 6.5f, 7f)
                close()
            })
            strokePath({
                moveTo(14.5f, 12f)
                arcTo(2.2f, 2.2f, 0f, true, true, 18.9f, 12f)
                arcTo(2.2f, 2.2f, 0f, true, true, 14.5f, 12f)
                close()
            })
            strokePath({
                moveTo(6.8f, 12f)
                lineTo(10.5f, 12f)
            })
        }
    }

    /** Active Bridge Tab (Filled) */
    val BridgeActiveFilled: ImageVector by lazy {
        vector("HyperBridgeActiveFilled") {
            fillPath(pathFillType = PathFillType.EvenOdd) {
                moveTo(6.5f, 6.5f)
                lineTo(17.5f, 6.5f)
                arcTo(5.5f, 5.5f, 0f, false, true, 17.5f, 17.5f)
                lineTo(6.5f, 17.5f)
                arcTo(5.5f, 5.5f, 0f, false, true, 6.5f, 6.5f)
                close()
                moveTo(14.2f, 12f)
                arcTo(2.5f, 2.5f, 0f, true, false, 19.2f, 12f)
                arcTo(2.5f, 2.5f, 0f, true, false, 14.2f, 12f)
                close()
            }
        }
    }

    /** Design Studio Tab (Outlined) */
    val DesignStudio: ImageVector by lazy {
        vector("HyperDesignStudio") {
            // Squircle canvas frame
            strokePath({
                moveTo(6.5f, 3.5f)
                lineTo(14f, 3.5f)
                moveTo(20.5f, 10f)
                lineTo(20.5f, 17.5f)
                quadTo(20.5f, 20.5f, 17.5f, 20.5f)
                lineTo(6.5f, 20.5f)
                quadTo(3.5f, 20.5f, 3.5f, 17.5f)
                lineTo(3.5f, 6.5f)
                quadTo(3.5f, 3.5f, 6.5f, 3.5f)
            })
            // Stylus / Pen nib
            strokePath({
                moveTo(18.8f, 4.2f)
                arcTo(1.6f, 1.6f, 0f, false, true, 21f, 6.4f)
                lineTo(13.2f, 14.2f)
                lineTo(9.8f, 15.2f)
                lineTo(10.8f, 11.8f)
                close()
            })
        }
    }

    /** Design Studio Tab (Filled) */
    val DesignStudioFilled: ImageVector by lazy {
        vector("HyperDesignStudioFilled") {
            fillPath {
                moveTo(19.6f, 3.4f)
                arcTo(2.1f, 2.1f, 0f, false, true, 22.6f, 6.4f)
                lineTo(14f, 15f)
                lineTo(9.8f, 16.1f)
                lineTo(10.9f, 11.9f)
                close()
            }
            strokePath({
                moveTo(13f, 4f)
                lineTo(6.5f, 4f)
                quadTo(3.5f, 4f, 3.5f, 7f)
                lineTo(3.5f, 17.5f)
                quadTo(3.5f, 20.5f, 6.5f, 20.5f)
                lineTo(17f, 20.5f)
                quadTo(20f, 20.5f, 20f, 17.5f)
                lineTo(20f, 11f)
            }, strokeWidth = 2.1f)
        }
    }

    /** App Library Bento Grid (Outlined) */
    val AppLibrary: ImageVector by lazy {
        vector("HyperAppLibrary") {
            // Top-left squircle
            strokePath({
                moveTo(4.5f, 3.5f); lineTo(9f, 3.5f); quadTo(10.5f, 3.5f, 10.5f, 5f)
                lineTo(10.5f, 9.5f); quadTo(10.5f, 10.5f, 9f, 10.5f); lineTo(4.5f, 10.5f)
                quadTo(3.5f, 10.5f, 3.5f, 9f); lineTo(3.5f, 5f); quadTo(3.5f, 3.5f, 4.5f, 3.5f); close()
            })
            // Bottom-left squircle
            strokePath({
                moveTo(4.5f, 13.5f); lineTo(9f, 13.5f); quadTo(10.5f, 13.5f, 10.5f, 15f)
                lineTo(10.5f, 19.5f); quadTo(10.5f, 20.5f, 9f, 20.5f); lineTo(4.5f, 20.5f)
                quadTo(3.5f, 20.5f, 3.5f, 19f); lineTo(3.5f, 15f); quadTo(3.5f, 13.5f, 4.5f, 13.5f); close()
            })
            // Bottom-right squircle
            strokePath({
                moveTo(14.5f, 13.5f); lineTo(19f, 13.5f); quadTo(20.5f, 13.5f, 20.5f, 15f)
                lineTo(20.5f, 19.5f); quadTo(20.5f, 20.5f, 19f, 20.5f); lineTo(14.5f, 20.5f)
                quadTo(13.5f, 20.5f, 13.5f, 19f); lineTo(13.5f, 15f); quadTo(13.5f, 13.5f, 14.5f, 13.5f); close()
            })
            // Top-right accented circle/node
            strokePath({
                moveTo(17f, 3.5f)
                arcTo(3.5f, 3.5f, 0f, true, true, 16.99f, 3.5f)
                close()
            })
        }
    }

    /** App Library Bento Grid (Filled) */
    val AppLibraryFilled: ImageVector by lazy {
        vector("HyperAppLibraryFilled") {
            fillPath {
                moveTo(4.5f, 3.3f); lineTo(9.2f, 3.3f); quadTo(10.7f, 3.3f, 10.7f, 4.8f)
                lineTo(10.7f, 9.2f); quadTo(10.7f, 10.7f, 9.2f, 10.7f); lineTo(4.8f, 10.7f)
                quadTo(3.3f, 10.7f, 3.3f, 9.2f); lineTo(3.3f, 4.8f); quadTo(3.3f, 3.3f, 4.5f, 3.3f); close()

                moveTo(4.5f, 13.3f); lineTo(9.2f, 13.3f); quadTo(10.7f, 13.3f, 10.7f, 14.8f)
                lineTo(10.7f, 19.2f); quadTo(10.7f, 20.7f, 9.2f, 20.7f); lineTo(4.8f, 20.7f)
                quadTo(3.3f, 20.7f, 3.3f, 19.2f); lineTo(3.3f, 14.8f); quadTo(3.3f, 13.3f, 4.5f, 13.3f); close()

                moveTo(14.5f, 13.3f); lineTo(19.2f, 13.3f); quadTo(20.7f, 13.3f, 20.7f, 14.8f)
                lineTo(20.7f, 19.2f); quadTo(20.7f, 20.7f, 19.2f, 20.7f); lineTo(14.8f, 20.7f)
                quadTo(13.3f, 20.7f, 13.3f, 19.2f); lineTo(13.3f, 14.8f); quadTo(13.3f, 13.3f, 14.5f, 13.3f); close()

                moveTo(17f, 3.3f)
                arcTo(3.7f, 3.7f, 0f, true, true, 16.99f, 3.3f)
                close()
            }
        }
    }

    /** Precision HyperOS Rotor Gear (Outlined) */
    val SettingsGear: ImageVector by lazy {
        vector("HyperSettingsGear") {
            strokePath({
                moveTo(12f, 8.8f)
                arcTo(3.2f, 3.2f, 0f, true, true, 11.99f, 8.8f)
                close()
            })
            strokePath({
                moveTo(19.4f, 15f)
                arcTo(1.65f, 1.65f, 0f, false, false, 19.73f, 16.82f)
                lineTo(19.79f, 16.88f)
                arcTo(2f, 2f, 0f, true, true, 16.96f, 19.71f)
                lineTo(16.9f, 19.65f)
                arcTo(1.65f, 1.65f, 0f, false, false, 15.08f, 19.32f)
                arcTo(1.65f, 1.65f, 0f, false, false, 14.08f, 20.83f)
                lineTo(14.08f, 21f)
                arcTo(2f, 2f, 0f, true, true, 10.08f, 21f)
                lineTo(10.08f, 20.91f)
                arcTo(1.65f, 1.65f, 0f, false, false, 9f, 19.4f)
                arcTo(1.65f, 1.65f, 0f, false, false, 7.18f, 19.73f)
                lineTo(7.12f, 19.79f)
                arcTo(2f, 2f, 0f, true, true, 4.29f, 16.96f)
                lineTo(4.35f, 16.9f)
                arcTo(1.65f, 1.65f, 0f, false, false, 4.68f, 15.08f)
                arcTo(1.65f, 1.65f, 0f, false, false, 3.17f, 14.08f)
                lineTo(3f, 14.08f)
                arcTo(2f, 2f, 0f, true, true, 3f, 10.08f)
                lineTo(3.09f, 10.08f)
                arcTo(1.65f, 1.65f, 0f, false, false, 4.6f, 9f)
                arcTo(1.65f, 1.65f, 0f, false, false, 4.27f, 7.18f)
                lineTo(4.21f, 7.12f)
                arcTo(2f, 2f, 0f, true, true, 7.04f, 4.29f)
                lineTo(7.1f, 4.35f)
                arcTo(1.65f, 1.65f, 0f, false, false, 8.92f, 4.68f)
                lineTo(9f, 4.68f)
                arcTo(1.65f, 1.65f, 0f, false, false, 10f, 3.17f)
                lineTo(10f, 3f)
                arcTo(2f, 2f, 0f, true, true, 14f, 3f)
                lineTo(14f, 3.09f)
                arcTo(1.65f, 1.65f, 0f, false, false, 15f, 4.6f)
                arcTo(1.65f, 1.65f, 0f, false, false, 16.82f, 4.27f)
                lineTo(16.88f, 4.21f)
                arcTo(2f, 2f, 0f, true, true, 19.71f, 7.04f)
                lineTo(19.65f, 7.1f)
                arcTo(1.65f, 1.65f, 0f, false, false, 19.32f, 8.92f)
                lineTo(19.32f, 9f)
                arcTo(1.65f, 1.65f, 0f, false, false, 20.83f, 10f)
                lineTo(21f, 10f)
                arcTo(2f, 2f, 0f, true, true, 21f, 14f)
                lineTo(20.91f, 14f)
                arcTo(1.65f, 1.65f, 0f, false, false, 19.4f, 15f)
                close()
            })
        }
    }

    /** Precision HyperOS Rotor Gear (Filled) */
    val SettingsGearFilled: ImageVector by lazy {
        vector("HyperSettingsGearFilled") {
            fillPath(pathFillType = PathFillType.EvenOdd) {
                moveTo(19.4f, 15f)
                arcTo(1.65f, 1.65f, 0f, false, false, 19.73f, 16.82f)
                lineTo(19.79f, 16.88f)
                arcTo(2f, 2f, 0f, true, true, 16.96f, 19.71f)
                lineTo(16.9f, 19.65f)
                arcTo(1.65f, 1.65f, 0f, false, false, 15.08f, 19.32f)
                arcTo(1.65f, 1.65f, 0f, false, false, 14.08f, 20.83f)
                lineTo(14.08f, 21f)
                arcTo(2f, 2f, 0f, true, true, 10.08f, 21f)
                lineTo(10.08f, 20.91f)
                arcTo(1.65f, 1.65f, 0f, false, false, 9f, 19.4f)
                arcTo(1.65f, 1.65f, 0f, false, false, 7.18f, 19.73f)
                lineTo(7.12f, 19.79f)
                arcTo(2f, 2f, 0f, true, true, 4.29f, 16.96f)
                lineTo(4.35f, 16.9f)
                arcTo(1.65f, 1.65f, 0f, false, false, 4.68f, 15.08f)
                arcTo(1.65f, 1.65f, 0f, false, false, 3.17f, 14.08f)
                lineTo(3f, 14.08f)
                arcTo(2f, 2f, 0f, true, true, 3f, 10.08f)
                lineTo(3.09f, 10.08f)
                arcTo(1.65f, 1.65f, 0f, false, false, 4.6f, 9f)
                arcTo(1.65f, 1.65f, 0f, false, false, 4.27f, 7.18f)
                lineTo(4.21f, 7.12f)
                arcTo(2f, 2f, 0f, true, true, 7.04f, 4.29f)
                lineTo(7.1f, 4.35f)
                arcTo(1.65f, 1.65f, 0f, false, false, 8.92f, 4.68f)
                lineTo(9f, 4.68f)
                arcTo(1.65f, 1.65f, 0f, false, false, 10f, 3.17f)
                lineTo(10f, 3f)
                arcTo(2f, 2f, 0f, true, true, 14f, 3f)
                lineTo(14f, 3.09f)
                arcTo(1.65f, 1.65f, 0f, false, false, 15f, 4.6f)
                arcTo(1.65f, 1.65f, 0f, false, false, 16.82f, 4.27f)
                lineTo(16.88f, 4.21f)
                arcTo(2f, 2f, 0f, true, true, 19.71f, 7.04f)
                lineTo(19.65f, 7.1f)
                arcTo(1.65f, 1.65f, 0f, false, false, 19.32f, 8.92f)
                lineTo(19.32f, 9f)
                arcTo(1.65f, 1.65f, 0f, false, false, 20.83f, 10f)
                lineTo(21f, 10f)
                arcTo(2f, 2f, 0f, true, true, 21f, 14f)
                lineTo(20.91f, 14f)
                arcTo(1.65f, 1.65f, 0f, false, false, 19.4f, 15f)
                close()
                // Inner cutout
                moveTo(12f, 8.8f)
                arcTo(3.2f, 3.2f, 0f, true, false, 11.99f, 8.8f)
                close()
            }
        }
    }

    val ChevronRight: ImageVector by lazy {
        vector("HyperChevronRight") {
            strokePath({
                moveTo(9.5f, 6.5f)
                lineTo(15f, 12f)
                lineTo(9.5f, 17.5f)
            })
        }
    }

    val BackArrow: ImageVector by lazy {
        vector("HyperBackArrow") {
            strokePath({
                moveTo(19f, 12f)
                lineTo(5f, 12f)
                moveTo(11f, 6f)
                lineTo(5f, 12f)
                lineTo(11f, 18f)
            })
        }
    }

    val Search: ImageVector by lazy {
        vector("HyperSearch") {
            strokePath({
                moveTo(11f, 4f)
                arcTo(7f, 7f, 0f, true, true, 10.99f, 4f)
                close()
                moveTo(16.2f, 16.2f)
                lineTo(20.5f, 20.5f)
            })
        }
    }

    val Close: ImageVector by lazy {
        vector("HyperClose") {
            strokePath({
                moveTo(6.5f, 6.5f)
                lineTo(17.5f, 17.5f)
                moveTo(17.5f, 6.5f)
                lineTo(6.5f, 17.5f)
            })
        }
    }

    val Check: ImageVector by lazy {
        vector("HyperCheck") {
            strokePath({
                moveTo(5.5f, 12.5f)
                lineTo(10f, 17f)
                lineTo(18.5f, 7.5f)
            }, strokeWidth = 2.1f)
        }
    }

    val Add: ImageVector by lazy {
        vector("HyperAdd") {
            strokePath({
                moveTo(12f, 5f)
                lineTo(12f, 19f)
                moveTo(5f, 12f)
                lineTo(19f, 12f)
            }, strokeWidth = 2.1f)
        }
    }

    val Tune: ImageVector by lazy {
        vector("HyperTune") {
            strokePath({
                moveTo(4f, 7f); lineTo(13f, 7f)
                moveTo(17f, 7f); lineTo(20f, 7f)
                moveTo(15f, 5f); arcTo(2f, 2f, 0f, true, true, 14.99f, 5f); close()

                moveTo(4f, 17f); lineTo(7f, 17f)
                moveTo(11f, 17f); lineTo(20f, 17f)
                moveTo(9f, 15f); arcTo(2f, 2f, 0f, true, true, 8.99f, 15f); close()
            })
        }
    }

    val Sort: ImageVector by lazy {
        vector("HyperSort") {
            strokePath({
                moveTo(4f, 7f); lineTo(16f, 7f)
                moveTo(4f, 12f); lineTo(12f, 12f)
                moveTo(4f, 17f); lineTo(9f, 17f)
                moveTo(18f, 10f); lineTo(18f, 19f)
                moveTo(15.5f, 16.5f); lineTo(18f, 19f); lineTo(20.5f, 16.5f)
            })
        }
    }

    val ThemePalette: ImageVector by lazy {
        vector("HyperThemePalette") {
            strokePath({
                moveTo(12f, 3.2f)
                curveTo(7f, 3.2f, 3.2f, 7f, 3.2f, 12f)
                curveTo(3.2f, 16.8f, 7f, 20.8f, 12f, 20.8f)
                curveTo(13.6f, 20.8f, 14.8f, 19.6f, 14.8f, 18.2f)
                curveTo(14.8f, 17.5f, 14.5f, 16.9f, 14.1f, 16.4f)
                curveTo(13.7f, 15.9f, 14f, 15.2f, 14.7f, 15.2f)
                lineTo(16.8f, 15.2f)
                curveTo(19.2f, 15.2f, 20.8f, 13.4f, 20.8f, 11.2f)
                curveTo(20.8f, 6.6f, 17f, 3.2f, 12f, 3.2f)
                close()
            })
            fillPath {
                moveTo(8.5f, 9f); arcTo(1.2f, 1.2f, 0f, true, true, 6.1f, 9f); arcTo(1.2f, 1.2f, 0f, true, true, 8.5f, 9f); close()
                moveTo(12f, 7.2f); arcTo(1.2f, 1.2f, 0f, true, true, 9.6f, 7.2f); arcTo(1.2f, 1.2f, 0f, true, true, 12f, 7.2f); close()
                moveTo(16f, 9f); arcTo(1.2f, 1.2f, 0f, true, true, 13.6f, 9f); arcTo(1.2f, 1.2f, 0f, true, true, 16f, 9f); close()
            }
        }
    }

    val WidgetBlocks: ImageVector by lazy {
        vector("HyperWidgetBlocks") {
            strokePath({
                moveTo(4f, 4.5f); lineTo(10f, 4.5f); quadTo(11f, 4.5f, 11f, 5.5f)
                lineTo(11f, 10f); quadTo(11f, 11f, 10f, 11f); lineTo(4.5f, 11f)
                quadTo(3.5f, 11f, 3.5f, 10f); lineTo(3.5f, 5.5f); quadTo(3.5f, 4.5f, 4.5f, 4.5f); close()

                moveTo(14f, 4.5f); lineTo(19.5f, 4.5f); quadTo(20.5f, 4.5f, 20.5f, 5.5f)
                lineTo(20.5f, 19.5f); quadTo(20.5f, 20.5f, 19.5f, 20.5f); lineTo(14f, 20.5f)
                quadTo(13f, 20.5f, 13f, 19.5f); lineTo(13f, 5.5f); quadTo(13f, 4.5f, 14f, 4.5f); close()

                moveTo(4.5f, 13.5f); lineTo(10f, 13.5f); quadTo(11f, 13.5f, 11f, 14.5f)
                lineTo(11f, 19.5f); quadTo(11f, 20.5f, 10f, 20.5f); lineTo(4.5f, 20.5f)
                quadTo(3.5f, 20.5f, 3.5f, 19.5f); lineTo(3.5f, 14.5f); quadTo(3.5f, 13.5f, 4.5f, 13.5f); close()
            })
        }
    }

    val TranslatorRules: ImageVector by lazy {
        vector("HyperTranslatorRules") {
            strokePath({
                moveTo(4f, 7f); lineTo(13f, 7f)
                moveTo(10.5f, 4.5f); lineTo(13f, 7f); lineTo(10.5f, 9.5f)

                moveTo(20f, 17f); lineTo(11f, 17f)
                moveTo(13.5f, 14.5f); lineTo(11f, 17f); lineTo(13.5f, 19.5f)

                moveTo(16.5f, 4.5f); lineTo(19.5f, 4.5f)
                arcTo(2.5f, 2.5f, 0f, false, true, 19.5f, 9.5f)
                lineTo(16.5f, 9.5f)
                arcTo(2.5f, 2.5f, 0f, false, true, 16.5f, 4.5f)
                close()

                moveTo(4.5f, 14.5f); lineTo(7.5f, 14.5f)
                arcTo(2.5f, 2.5f, 0f, false, true, 7.5f, 19.5f)
                lineTo(4.5f, 19.5f)
                arcTo(2.5f, 2.5f, 0f, false, true, 4.5f, 14.5f)
                close()
            })
        }
    }

    val SmartSpark: ImageVector by lazy {
        vector("HyperSmartSpark") {
            strokePath({
                moveTo(12f, 3f)
                quadTo(12f, 11f, 20f, 12f)
                quadTo(12f, 13f, 12f, 21f)
                quadTo(12f, 13f, 4f, 12f)
                quadTo(12f, 11f, 12f, 3f)
                close()
            })
            fillPath {
                moveTo(19.5f, 5f); arcTo(1.2f, 1.2f, 0f, true, true, 17.1f, 5f); arcTo(1.2f, 1.2f, 0f, true, true, 19.5f, 5f); close()
                moveTo(6.5f, 18.5f); arcTo(1f, 1f, 0f, true, true, 4.5f, 18.5f); arcTo(1f, 1f, 0f, true, true, 6.5f, 18.5f); close()
            }
        }
    }

    val ShieldCheck: ImageVector by lazy {
        vector("HyperShieldCheck") {
            strokePath({
                moveTo(12f, 3f)
                lineTo(19.5f, 6f)
                lineTo(19.5f, 11.5f)
                curveTo(19.5f, 16.2f, 16.3f, 19.7f, 12f, 21f)
                curveTo(7.7f, 19.7f, 4.5f, 16.2f, 4.5f, 11.5f)
                lineTo(4.5f, 6f)
                close()
            })
            strokePath({
                moveTo(9f, 12f)
                lineTo(11f, 14.2f)
                lineTo(15.5f, 9.8f)
            })
        }
    }

    val Notifications: ImageVector by lazy {
        vector("HyperNotifications") {
            strokePath({
                moveTo(18f, 9.5f)
                arcTo(6f, 6f, 0f, false, false, 6f, 9.5f)
                curveTo(6f, 15.2f, 4f, 17f, 4f, 17f)
                lineTo(20f, 17f)
                curveTo(20f, 17f, 18f, 15.2f, 18f, 9.5f)
                close()
                moveTo(10.3f, 19.8f)
                arcTo(1.8f, 1.8f, 0f, false, false, 13.7f, 19.8f)
            })
        }
    }

    val NotificationsOff: ImageVector by lazy {
        vector("HyperNotificationsOff") {
            strokePath({
                moveTo(9.5f, 4.6f)
                arcTo(6f, 6f, 0f, false, true, 18f, 9.5f)
                lineTo(18f, 13f)
                moveTo(6f, 10f)
                curveTo(6f, 15.2f, 4f, 17f, 4f, 17f)
                lineTo(17f, 17f)
                moveTo(10.3f, 19.8f)
                arcTo(1.8f, 1.8f, 0f, false, false, 13.7f, 19.8f)
                moveTo(3.5f, 3.5f)
                lineTo(20.5f, 20.5f)
            })
        }
    }

    val Warning: ImageVector by lazy {
        vector("HyperWarning") {
            strokePath({
                moveTo(10.4f, 4.5f)
                lineTo(3.4f, 17f)
                quadTo(2.6f, 18.5f, 4.3f, 19.5f)
                lineTo(19.7f, 19.5f)
                quadTo(21.4f, 18.5f, 20.6f, 17f)
                lineTo(13.6f, 4.5f)
                quadTo(12f, 3f, 10.4f, 4.5f)
                close()
                moveTo(12f, 9.5f)
                lineTo(12f, 13.5f)
            })
            fillPath {
                moveTo(13.1f, 16.6f); arcTo(1.1f, 1.1f, 0f, true, true, 10.9f, 16.6f); arcTo(1.1f, 1.1f, 0f, true, true, 13.1f, 16.6f); close()
            }
        }
    }

    val Info: ImageVector by lazy {
        vector("HyperInfo") {
            strokePath({
                moveTo(12f, 3f)
                arcTo(9f, 9f, 0f, true, true, 11.99f, 3f)
                close()
                moveTo(12f, 11.2f)
                lineTo(12f, 16.5f)
            })
            fillPath {
                moveTo(13.1f, 8.2f); arcTo(1.1f, 1.1f, 0f, true, true, 10.9f, 8.2f); arcTo(1.1f, 1.1f, 0f, true, true, 13.1f, 8.2f); close()
            }
        }
    }

    val Bolt: ImageVector by lazy {
        vector("HyperBolt") {
            strokePath({
                moveTo(13.2f, 3f)
                lineTo(5.5f, 13.2f)
                lineTo(11.5f, 13.2f)
                lineTo(10.5f, 21f)
                lineTo(18.5f, 10.8f)
                lineTo(12.5f, 10.8f)
                close()
            })
        }
    }

    val Diagnostics: ImageVector by lazy {
        vector("HyperDiagnostics") {
            strokePath({
                moveTo(4.5f, 4.5f); lineTo(19.5f, 4.5f); quadTo(21f, 4.5f, 21f, 6f)
                lineTo(21f, 18f); quadTo(21f, 19.5f, 19.5f, 19.5f); lineTo(4.5f, 19.5f)
                quadTo(3f, 19.5f, 3f, 18f); lineTo(3f, 6f); quadTo(3f, 4.5f, 4.5f, 4.5f); close()
                moveTo(6f, 12.5f)
                lineTo(9f, 12.5f)
                lineTo(10.8f, 8.5f)
                lineTo(13.2f, 16f)
                lineTo(15f, 12.5f)
                lineTo(18f, 12.5f)
            })
        }
    }

    val Backup: ImageVector by lazy {
        vector("HyperBackup") {
            strokePath({
                moveTo(6.5f, 18f)
                arcTo(4f, 4f, 0f, false, true, 5.8f, 10.1f)
                arcTo(5.5f, 5.5f, 0f, false, true, 16.5f, 8.5f)
                arcTo(3.8f, 3.8f, 0f, false, true, 18f, 15.8f)
                moveTo(12f, 12f)
                lineTo(12f, 20f)
                moveTo(9.5f, 14.5f)
                lineTo(12f, 12f)
                lineTo(14.5f, 14.5f)
            })
        }
    }

    val Share: ImageVector by lazy {
        vector("HyperShare") {
            strokePath({
                moveTo(18f, 5f); arcTo(2.2f, 2.2f, 0f, true, true, 17.99f, 5f); close()
                moveTo(6f, 12f); arcTo(2.2f, 2.2f, 0f, true, true, 5.99f, 12f); close()
                moveTo(18f, 19f); arcTo(2.2f, 2.2f, 0f, true, true, 17.99f, 19f); close()
                moveTo(8f, 10.9f); lineTo(16f, 6.2f)
                moveTo(8f, 13.1f); lineTo(16f, 17.8f)
            })
        }
    }

    val Delete: ImageVector by lazy {
        vector("HyperDelete") {
            strokePath({
                moveTo(4.5f, 7f); lineTo(19.5f, 7f)
                moveTo(9.5f, 4f); lineTo(14.5f, 4f)
                moveTo(6.5f, 7f); lineTo(7.5f, 19f); quadTo(7.7f, 20.5f, 9.2f, 20.5f)
                lineTo(14.8f, 20.5f); quadTo(16.3f, 20.5f, 16.5f, 19f); lineTo(17.5f, 7f)
                moveTo(10.5f, 11f); lineTo(10.5f, 16.5f)
                moveTo(13.5f, 11f); lineTo(13.5f, 16.5f)
            })
        }
    }

    val Edit: ImageVector by lazy {
        vector("HyperEdit") {
            strokePath({
                moveTo(15.5f, 4.5f)
                arcTo(2f, 2f, 0f, false, true, 18.5f, 7.5f)
                lineTo(8.5f, 17.5f)
                lineTo(4.5f, 18.5f)
                lineTo(5.5f, 14.5f)
                close()
                moveTo(13.5f, 6.5f); lineTo(16.5f, 9.5f)
            })
        }
    }

    val PhoneDevice: ImageVector by lazy {
        vector("HyperPhoneDevice") {
            strokePath({
                moveTo(8f, 3f); lineTo(16f, 3f); quadTo(18f, 3f, 18f, 5f)
                lineTo(18f, 19f); quadTo(18f, 21f, 16f, 21f); lineTo(8f, 21f)
                quadTo(6f, 21f, 6f, 19f); lineTo(6f, 5f); quadTo(6f, 3f, 8f, 3f); close()
                moveTo(10f, 6f); lineTo(14f, 6f)
                moveTo(10.5f, 18f); lineTo(13.5f, 18f)
            })
        }
    }

    val Layers: ImageVector by lazy {
        vector("HyperLayers") {
            strokePath({
                moveTo(12f, 3.5f); lineTo(20.5f, 8f); lineTo(12f, 12.5f); lineTo(3.5f, 8f); close()
                moveTo(3.5f, 12.2f); lineTo(12f, 16.5f); lineTo(20.5f, 12.2f)
                moveTo(3.5f, 16.2f); lineTo(12f, 20.5f); lineTo(20.5f, 16.2f)
            })
        }
    }

    val Bug: ImageVector by lazy {
        vector("HyperBug") {
            strokePath({
                moveTo(8f, 9f); lineTo(16f, 9f); quadTo(17.5f, 9f, 17.5f, 10.5f)
                lineTo(17.5f, 15f); arcTo(5.5f, 5.5f, 0f, false, true, 6.5f, 15f)
                lineTo(6.5f, 10.5f); quadTo(6.5f, 9f, 8f, 9f); close()
                moveTo(9.5f, 9f); arcTo(2.5f, 2.5f, 0f, false, true, 14.5f, 9f)
                moveTo(8.5f, 4.5f); lineTo(10f, 6.5f)
                moveTo(15.5f, 4.5f); lineTo(14f, 6.5f)
                moveTo(3.5f, 12f); lineTo(6.5f, 12f)
                moveTo(17.5f, 12f); lineTo(20.5f, 12f)
                moveTo(4.5f, 17f); lineTo(7f, 15.5f)
                moveTo(19.5f, 17f); lineTo(17f, 15.5f)
                moveTo(12f, 12f); lineTo(12f, 20f)
            })
        }
    }

    val DndMoon: ImageVector by lazy {
        vector("HyperDndMoon") {
            strokePath({
                moveTo(19.5f, 13.5f)
                arcTo(7.8f, 7.8f, 0f, true, true, 10.5f, 4.5f)
                arcTo(6f, 6f, 0f, false, false, 19.5f, 13.5f)
                close()
                moveTo(14.5f, 7f); lineTo(19.5f, 7f)
            })
        }
    }

    val History: ImageVector by lazy {
        vector("HyperHistory") {
            strokePath({
                moveTo(4f, 12f)
                arcTo(8f, 8f, 0f, true, true, 6.5f, 17.8f)
                moveTo(3.8f, 7.5f); lineTo(3.8f, 12f); lineTo(8f, 12f)
                moveTo(12f, 8f); lineTo(12f, 12.2f); lineTo(15f, 14f)
            })
        }
    }

    val Download: ImageVector by lazy {
        vector("HyperDownload") {
            strokePath({
                moveTo(12f, 4f); lineTo(12f, 15f)
                moveTo(7.5f, 11f); lineTo(12f, 15.5f); lineTo(16.5f, 11f)
                moveTo(4.5f, 17f); lineTo(4.5f, 18.5f); quadTo(4.5f, 20f, 6f, 20f)
                lineTo(18f, 20f); quadTo(19.5f, 20f, 19.5f, 18.5f); lineTo(19.5f, 17f)
            })
        }
    }

    val Upload: ImageVector by lazy {
        vector("HyperUpload") {
            strokePath({
                moveTo(12f, 15.5f); lineTo(12f, 4.5f)
                moveTo(7.5f, 8.5f); lineTo(12f, 4f); lineTo(16.5f, 8.5f)
                moveTo(4.5f, 17f); lineTo(4.5f, 18.5f); quadTo(4.5f, 20f, 6f, 20f)
                lineTo(18f, 20f); quadTo(19.5f, 20f, 19.5f, 18.5f); lineTo(19.5f, 17f)
            })
        }
    }

    val Duplicate: ImageVector by lazy {
        vector("HyperDuplicate") {
            strokePath({
                moveTo(9f, 8f); lineTo(17.5f, 8f); quadTo(19.5f, 8f, 19.5f, 10f)
                lineTo(19.5f, 18.5f); quadTo(19.5f, 20.5f, 17.5f, 20.5f); lineTo(9f, 20.5f)
                quadTo(7f, 20.5f, 7f, 18.5f); lineTo(7f, 10f); quadTo(7f, 8f, 9f, 8f); close()
                moveTo(4.5f, 15f); lineTo(4.5f, 6f); quadTo(4.5f, 4f, 6.5f, 4f)
                lineTo(15.5f, 4f)
            })
        }
    }

    val Play: ImageVector by lazy {
        vector("HyperPlay") {
            strokePath({
                moveTo(7.5f, 5.5f)
                quadTo(7.5f, 4.2f, 8.7f, 4.9f)
                lineTo(18.5f, 11f)
                quadTo(19.6f, 12f, 18.5f, 13f)
                lineTo(8.7f, 19.1f)
                quadTo(7.5f, 19.8f, 7.5f, 18.5f)
                close()
            })
        }
    }

    val Eye: ImageVector by lazy {
        vector("HyperEye") {
            strokePath({
                moveTo(3f, 12f)
                curveTo(5.5f, 7.2f, 8.8f, 5.5f, 12f, 5.5f)
                curveTo(15.2f, 5.5f, 18.5f, 7.2f, 21f, 12f)
                curveTo(18.5f, 16.8f, 15.2f, 18.5f, 12f, 18.5f)
                curveTo(8.8f, 18.5f, 5.5f, 16.8f, 3f, 12f)
                close()
                moveTo(12f, 9.2f)
                arcTo(2.8f, 2.8f, 0f, true, true, 11.99f, 9.2f)
                close()
            })
        }
    }

    val Clock: ImageVector by lazy {
        vector("HyperClock") {
            strokePath({
                moveTo(12f, 3.2f)
                arcTo(8.8f, 8.8f, 0f, true, true, 11.99f, 3.2f)
                close()
                moveTo(12f, 7.5f); lineTo(12f, 12.2f); lineTo(15.5f, 14.2f)
            })
        }
    }

    val Refresh: ImageVector by lazy {
        vector("HyperRefresh") {
            strokePath({
                moveTo(19.5f, 11.5f)
                arcTo(7.8f, 7.8f, 0f, false, true, 5.8f, 17f)
                moveTo(4.5f, 12.5f)
                arcTo(7.8f, 7.8f, 0f, false, true, 18.2f, 7f)
                moveTo(15.2f, 7.5f); lineTo(18.8f, 7.5f); lineTo(18.8f, 3.9f)
                moveTo(8.8f, 16.5f); lineTo(5.2f, 16.5f); lineTo(5.2f, 20.1f)
            })
        }
    }

    val Star: ImageVector by lazy {
        vector("HyperStar") {
            strokePath({
                moveTo(12f, 3.5f)
                lineTo(14.5f, 8.8f)
                lineTo(20.3f, 9.5f)
                lineTo(16f, 13.5f)
                lineTo(17.1f, 19.3f)
                lineTo(12f, 16.5f)
                lineTo(6.9f, 19.3f)
                lineTo(8f, 13.5f)
                lineTo(3.7f, 9.5f)
                lineTo(9.5f, 8.8f)
                close()
            })
        }
    }

    val StarFilled: ImageVector by lazy {
        vector("HyperStarFilled") {
            fillPath {
                moveTo(12f, 3.2f)
                lineTo(14.7f, 8.7f)
                lineTo(20.7f, 9.5f)
                lineTo(16.3f, 13.7f)
                lineTo(17.4f, 19.7f)
                lineTo(12f, 16.8f)
                lineTo(6.6f, 19.7f)
                lineTo(7.7f, 13.7f)
                lineTo(3.3f, 9.5f)
                lineTo(9.3f, 8.7f)
                close()
            }
        }
    }

    val ExpandMore: ImageVector by lazy {
        vector("HyperExpandMore") {
            strokePath({
                moveTo(6.5f, 9.5f); lineTo(12f, 15f); lineTo(17.5f, 9.5f)
            })
        }
    }

    val ExpandLess: ImageVector by lazy {
        vector("HyperExpandLess") {
            strokePath({
                moveTo(6.5f, 14.5f); lineTo(12f, 9f); lineTo(17.5f, 14.5f)
            })
        }
    }

    val MoreDots: ImageVector by lazy {
        vector("HyperMoreDots") {
            fillPath {
                moveTo(7.2f, 12f); arcTo(1.5f, 1.5f, 0f, true, true, 4.2f, 12f); arcTo(1.5f, 1.5f, 0f, true, true, 7.2f, 12f); close()
                moveTo(13.5f, 12f); arcTo(1.5f, 1.5f, 0f, true, true, 10.5f, 12f); arcTo(1.5f, 1.5f, 0f, true, true, 13.5f, 12f); close()
                moveTo(19.8f, 12f); arcTo(1.5f, 1.5f, 0f, true, true, 16.8f, 12f); arcTo(1.5f, 1.5f, 0f, true, true, 19.8f, 12f); close()
            }
        }
    }

    val OpenExternal: ImageVector by lazy {
        vector("HyperOpenExternal") {
            strokePath({
                moveTo(14.5f, 4.5f); lineTo(19.5f, 4.5f); lineTo(19.5f, 9.5f)
                moveTo(11f, 13f); lineTo(19.5f, 4.5f)
                moveTo(18.5f, 14f); lineTo(18.5f, 18f); quadTo(18.5f, 19.5f, 17f, 19.5f)
                lineTo(6f, 19.5f); quadTo(4.5f, 19.5f, 4.5f, 18f); lineTo(4.5f, 7f)
                quadTo(4.5f, 5.5f, 6f, 5.5f); lineTo(10f, 5.5f)
            })
        }
    }

    val Help: ImageVector by lazy {
        vector("HyperHelp") {
            strokePath({
                moveTo(12f, 3.2f); arcTo(8.8f, 8.8f, 0f, true, true, 11.99f, 3.2f); close()
                moveTo(9.6f, 9.2f); arcTo(2.4f, 2.4f, 0f, true, true, 14f, 10.6f)
                curveTo(13.4f, 11.6f, 12f, 12f, 12f, 13.5f)
            })
            fillPath {
                moveTo(13.1f, 16.6f); arcTo(1.1f, 1.1f, 0f, true, true, 10.9f, 16.6f); arcTo(1.1f, 1.1f, 0f, true, true, 13.1f, 16.6f); close()
            }
        }
    }

    val BlockOff: ImageVector by lazy {
        vector("HyperBlockOff") {
            strokePath({
                moveTo(12f, 3.2f); arcTo(8.8f, 8.8f, 0f, true, true, 11.99f, 3.2f); close()
                moveTo(6.2f, 6.2f); lineTo(17.8f, 17.8f)
            })
        }
    }

    val Lock: ImageVector by lazy {
        vector("HyperLock") {
            strokePath({
                moveTo(6.5f, 10.5f); lineTo(17.5f, 10.5f); quadTo(19f, 10.5f, 19f, 12f)
                lineTo(19f, 18.5f); quadTo(19f, 20f, 17.5f, 20f); lineTo(6.5f, 20f)
                quadTo(5f, 20f, 5f, 18.5f); lineTo(5f, 12f); quadTo(5f, 10.5f, 6.5f, 10.5f); close()
                moveTo(8.5f, 10.5f); lineTo(8.5f, 7.5f); arcTo(3.5f, 3.5f, 0f, false, true, 15.5f, 7.5f)
                lineTo(15.5f, 10.5f)
            })
        }
    }

    val Terminal: ImageVector by lazy {
        vector("HyperTerminal") {
            strokePath({
                moveTo(4.5f, 4.5f); lineTo(19.5f, 4.5f); quadTo(21f, 4.5f, 21f, 6f)
                lineTo(21f, 18f); quadTo(21f, 19.5f, 19.5f, 19.5f); lineTo(4.5f, 19.5f)
                quadTo(3f, 19.5f, 3f, 18f); lineTo(3f, 6f); quadTo(3f, 4.5f, 4.5f, 4.5f); close()
                moveTo(7.5f, 9.5f); lineTo(10.5f, 12f); lineTo(7.5f, 14.5f)
                moveTo(12.5f, 15f); lineTo(16.5f, 15f)
            })
        }
    }

    val RecordCircle: ImageVector by lazy {
        vector("HyperRecordCircle") {
            strokePath({
                moveTo(12f, 3.2f); arcTo(8.8f, 8.8f, 0f, true, true, 11.99f, 3.2f); close()
            })
            fillPath {
                moveTo(15.5f, 12f); arcTo(3.5f, 3.5f, 0f, true, true, 8.5f, 12f); arcTo(3.5f, 3.5f, 0f, true, true, 15.5f, 12f); close()
            }
        }
    }

    val SystemUpdate: ImageVector by lazy {
        vector("HyperSystemUpdate") {
            strokePath({
                moveTo(12f, 3.2f); arcTo(8.8f, 8.8f, 0f, true, true, 11.99f, 3.2f); close()
                moveTo(12f, 8f); lineTo(12f, 16f)
                moveTo(8.5f, 12.5f); lineTo(12f, 16f); lineTo(15.5f, 12.5f)
            })
        }
    }

    val MusicWave: ImageVector by lazy {
        vector("HyperMusicWave") {
            strokePath({
                moveTo(4f, 10f); lineTo(4f, 14f)
                moveTo(8f, 7f); lineTo(8f, 17f)
                moveTo(12f, 4.5f); lineTo(12f, 19.5f)
                moveTo(16f, 8f); lineTo(16f, 16f)
                moveTo(20f, 10.5f); lineTo(20f, 13.5f)
            }, strokeWidth = 2.1f)
        }
    }

    // ── Editor, Studio & Transform Glyphs ──

    val Undo: ImageVector by lazy {
        vector("HyperUndo") {
            strokePath({
                moveTo(9f, 7f); lineTo(4.5f, 11f); lineTo(9f, 15f)
                moveTo(5f, 11f); lineTo(14.5f, 11f)
                arcTo(4.5f, 4.5f, 0f, false, true, 14.5f, 20f)
                lineTo(10f, 20f)
            })
        }
    }

    val Redo: ImageVector by lazy {
        vector("HyperRedo") {
            strokePath({
                moveTo(15f, 7f); lineTo(19.5f, 11f); lineTo(15f, 15f)
                moveTo(19f, 11f); lineTo(9.5f, 11f)
                arcTo(4.5f, 4.5f, 0f, false, false, 9.5f, 20f)
                lineTo(14f, 20f)
            })
        }
    }

    val ZoomIn: ImageVector by lazy {
        vector("HyperZoomIn") {
            strokePath({
                moveTo(11f, 4f); arcTo(7f, 7f, 0f, true, true, 10.99f, 4f); close()
                moveTo(16.2f, 16.2f); lineTo(20.5f, 20.5f)
                moveTo(8.2f, 11f); lineTo(13.8f, 11f)
                moveTo(11f, 8.2f); lineTo(11f, 13.8f)
            })
        }
    }

    val ZoomOut: ImageVector by lazy {
        vector("HyperZoomOut") {
            strokePath({
                moveTo(11f, 4f); arcTo(7f, 7f, 0f, true, true, 10.99f, 4f); close()
                moveTo(16.2f, 16.2f); lineTo(20.5f, 20.5f)
                moveTo(8.2f, 11f); lineTo(13.8f, 11f)
            })
        }
    }

    val ResetZoom: ImageVector by lazy {
        vector("HyperResetZoom") {
            strokePath({
                moveTo(4f, 8.5f); lineTo(4f, 5.5f); quadTo(4f, 4f, 5.5f, 4f); lineTo(8.5f, 4f)
                moveTo(15.5f, 4f); lineTo(18.5f, 4f); quadTo(20f, 4f, 20f, 5.5f); lineTo(20f, 8.5f)
                moveTo(20f, 15.5f); lineTo(20f, 18.5f); quadTo(20f, 20f, 18.5f, 20f); lineTo(15.5f, 20f)
                moveTo(8.5f, 20f); lineTo(5.5f, 20f); quadTo(4f, 20f, 4f, 18.5f); lineTo(4f, 15.5f)
                moveTo(12f, 9f); arcTo(3f, 3f, 0f, true, true, 11.99f, 9f); close()
            })
        }
    }

    val GridOn: ImageVector by lazy {
        vector("HyperGridOn") {
            strokePath({
                moveTo(4.5f, 4.5f); lineTo(19.5f, 4.5f); quadTo(20.5f, 4.5f, 20.5f, 5.5f)
                lineTo(20.5f, 18.5f); quadTo(20.5f, 19.5f, 19.5f, 19.5f); lineTo(4.5f, 19.5f)
                quadTo(3.5f, 19.5f, 3.5f, 18.5f); lineTo(3.5f, 5.5f); quadTo(3.5f, 4.5f, 4.5f, 4.5f); close()
                moveTo(9.2f, 4.5f); lineTo(9.2f, 19.5f)
                moveTo(14.8f, 4.5f); lineTo(14.8f, 19.5f)
                moveTo(3.5f, 9.5f); lineTo(20.5f, 9.5f)
                moveTo(3.5f, 14.5f); lineTo(20.5f, 14.5f)
            })
        }
    }

    val GridOff: ImageVector by lazy {
        vector("HyperGridOff") {
            strokePath({
                moveTo(8f, 4.5f); lineTo(19.5f, 4.5f); quadTo(20.5f, 4.5f, 20.5f, 5.5f); lineTo(20.5f, 16f)
                moveTo(3.5f, 8f); lineTo(3.5f, 18.5f); quadTo(3.5f, 19.5f, 4.5f, 19.5f); lineTo(16f, 19.5f)
                moveTo(9.2f, 10.5f); lineTo(9.2f, 19.5f)
                moveTo(14.8f, 4.5f); lineTo(14.8f, 13.5f)
                moveTo(3.5f, 14.5f); lineTo(13.5f, 14.5f)
                moveTo(3.5f, 3.5f); lineTo(20.5f, 20.5f)
            })
        }
    }

    val LockOpen: ImageVector by lazy {
        vector("HyperLockOpen") {
            strokePath({
                moveTo(6.5f, 10.5f); lineTo(17.5f, 10.5f); quadTo(19f, 10.5f, 19f, 12f)
                lineTo(19f, 18.5f); quadTo(19f, 20f, 17.5f, 20f); lineTo(6.5f, 20f)
                quadTo(5f, 20f, 5f, 18.5f); lineTo(5f, 12f); quadTo(5f, 10.5f, 6.5f, 10.5f); close()
                moveTo(8.5f, 10.5f); lineTo(8.5f, 7.2f); arcTo(3.5f, 3.5f, 0f, false, true, 15.2f, 6f)
            })
        }
    }

    val Save: ImageVector by lazy {
        vector("HyperSave") {
            strokePath({
                moveTo(5.5f, 4f); lineTo(16.5f, 4f); lineTo(20f, 7.5f); lineTo(20f, 18.5f)
                quadTo(20f, 20f, 18.5f, 20f); lineTo(5.5f, 20f)
                quadTo(4f, 20f, 4f, 18.5f); lineTo(4f, 5.5f); quadTo(4f, 4f, 5.5f, 4f); close()
                moveTo(8f, 4f); lineTo(8f, 9f); lineTo(15f, 9f); lineTo(15f, 4f)
                moveTo(8f, 20f); lineTo(8f, 13.5f); lineTo(16f, 13.5f); lineTo(16f, 20f)
            })
        }
    }

    val PanelCollapse: ImageVector by lazy {
        vector("HyperPanelCollapse") {
            strokePath({
                moveTo(4f, 6f); lineTo(13f, 6f)
                moveTo(4f, 12f); lineTo(11f, 12f)
                moveTo(4f, 18f); lineTo(13f, 18f)
                moveTo(20f, 8.5f); lineTo(16f, 12f); lineTo(20f, 15.5f)
            })
        }
    }

    val ArrowUp: ImageVector by lazy {
        vector("HyperArrowUp") {
            strokePath({
                moveTo(12f, 19f); lineTo(12f, 5f)
                moveTo(6.5f, 10.5f); lineTo(12f, 5f); lineTo(17.5f, 10.5f)
            })
        }
    }

    val ArrowDown: ImageVector by lazy {
        vector("HyperArrowDown") {
            strokePath({
                moveTo(12f, 5f); lineTo(12f, 19f)
                moveTo(6.5f, 13.5f); lineTo(12f, 19f); lineTo(17.5f, 13.5f)
            })
        }
    }

    val AlignTop: ImageVector by lazy {
        vector("HyperAlignTop") {
            strokePath({
                moveTo(4f, 4.5f); lineTo(20f, 4.5f)
                moveTo(12f, 19.5f); lineTo(12f, 8.5f)
                moveTo(7.5f, 13f); lineTo(12f, 8.5f); lineTo(16.5f, 13f)
            })
        }
    }

    val AlignBottom: ImageVector by lazy {
        vector("HyperAlignBottom") {
            strokePath({
                moveTo(4f, 19.5f); lineTo(20f, 19.5f)
                moveTo(12f, 4.5f); lineTo(12f, 15.5f)
                moveTo(7.5f, 11f); lineTo(12f, 15.5f); lineTo(16.5f, 11f)
            })
        }
    }

    val TextGlyph: ImageVector by lazy {
        vector("HyperTextGlyph") {
            strokePath({
                moveTo(5f, 6f); lineTo(19f, 6f)
                moveTo(12f, 6f); lineTo(12f, 19f)
                moveTo(8.5f, 19f); lineTo(15.5f, 19f)
            })
        }
    }

    val TextFields: ImageVector by lazy {
        vector("HyperTextFields") {
            strokePath({
                moveTo(3.5f, 6.5f); lineTo(13.5f, 6.5f)
                moveTo(8.5f, 6.5f); lineTo(8.5f, 18.5f)
                moveTo(13f, 11.5f); lineTo(20.5f, 11.5f)
                moveTo(16.75f, 11.5f); lineTo(16.75f, 18.5f)
            })
        }
    }

    val ImageGlyph: ImageVector by lazy {
        vector("HyperImageGlyph") {
            strokePath({
                moveTo(5f, 4.5f); lineTo(19f, 4.5f); quadTo(20.5f, 4.5f, 20.5f, 6f)
                lineTo(20.5f, 18f); quadTo(20.5f, 19.5f, 19f, 19.5f); lineTo(5f, 19.5f)
                quadTo(3.5f, 19.5f, 3.5f, 18f); lineTo(3.5f, 6f); quadTo(3.5f, 4.5f, 5f, 4.5f); close()
                moveTo(4f, 16.5f); lineTo(9.5f, 11.5f); lineTo(13.5f, 15f); lineTo(16.5f, 12.2f); lineTo(20f, 16f)
            })
            fillPath {
                moveTo(9.7f, 8.8f); arcTo(1.4f, 1.4f, 0f, true, true, 6.9f, 8.8f); arcTo(1.4f, 1.4f, 0f, true, true, 9.7f, 8.8f); close()
            }
        }
    }

    val ShapeGlyph: ImageVector by lazy {
        vector("HyperShapeGlyph") {
            strokePath({
                moveTo(5f, 4.5f); lineTo(13.5f, 4.5f); quadTo(15f, 4.5f, 15f, 6f)
                lineTo(15f, 13.5f); quadTo(15f, 15f, 13.5f, 15f); lineTo(5f, 15f)
                quadTo(3.5f, 15f, 3.5f, 13.5f); lineTo(3.5f, 6f); quadTo(3.5f, 4.5f, 5f, 4.5f); close()
                moveTo(15f, 9f); arcTo(5.5f, 5.5f, 0f, true, true, 9.5f, 15.5f)
            })
        }
    }

    val ProgressGlyph: ImageVector by lazy {
        vector("HyperProgressGlyph") {
            strokePath({
                moveTo(4f, 12f); lineTo(20f, 12f)
                moveTo(5.5f, 10f); arcTo(2f, 2f, 0f, true, true, 5.49f, 10f); close()
                moveTo(12f, 10f); arcTo(2f, 2f, 0f, true, true, 11.99f, 10f); close()
                moveTo(18.5f, 10f); arcTo(2f, 2f, 0f, true, true, 18.49f, 10f); close()
            })
        }
    }

    val ButtonGlyph: ImageVector by lazy {
        vector("HyperButtonGlyph") {
            strokePath({
                moveTo(6f, 7f); lineTo(18f, 7f)
                arcTo(5f, 5f, 0f, false, true, 18f, 17f)
                lineTo(6f, 17f)
                arcTo(5f, 5f, 0f, false, true, 6f, 7f); close()
                moveTo(9f, 12f); lineTo(15f, 12f)
            })
        }
    }

    val ContainerGlyph: ImageVector by lazy {
        vector("HyperContainerGlyph") {
            strokePath({
                moveTo(4.5f, 4f); lineTo(9.5f, 4f); quadTo(10.5f, 4f, 10.5f, 5f)
                lineTo(10.5f, 11.5f); quadTo(10.5f, 12.5f, 9.5f, 12.5f); lineTo(4.5f, 12.5f)
                quadTo(3.5f, 12.5f, 3.5f, 11.5f); lineTo(3.5f, 5f); quadTo(3.5f, 4f, 4.5f, 4f); close()

                moveTo(14.5f, 4f); lineTo(19.5f, 4f); quadTo(20.5f, 4f, 20.5f, 5f)
                lineTo(20.5f, 7.5f); quadTo(20.5f, 8.5f, 19.5f, 8.5f); lineTo(14.5f, 8.5f)
                quadTo(13.5f, 8.5f, 13.5f, 7.5f); lineTo(13.5f, 5f); quadTo(13.5f, 4f, 14.5f, 4f); close()

                moveTo(14.5f, 11.5f); lineTo(19.5f, 11.5f); quadTo(20.5f, 11.5f, 20.5f, 12.5f)
                lineTo(20.5f, 19f); quadTo(20.5f, 20f, 19.5f, 20f); lineTo(14.5f, 20f)
                quadTo(13.5f, 20f, 13.5f, 19f); lineTo(13.5f, 12.5f); quadTo(13.5f, 11.5f, 14.5f, 11.5f); close()

                moveTo(4.5f, 15.5f); lineTo(9.5f, 15.5f); quadTo(10.5f, 15.5f, 10.5f, 16.5f)
                lineTo(10.5f, 19f); quadTo(10.5f, 20f, 9.5f, 20f); lineTo(4.5f, 20f)
                quadTo(3.5f, 20f, 3.5f, 19f); lineTo(3.5f, 16.5f); quadTo(3.5f, 15.5f, 4.5f, 15.5f); close()
            })
        }
    }

    val Home: ImageVector by lazy {
        vector("HyperHome") {
            strokePath({
                moveTo(3.5f, 10.8f); lineTo(12f, 4f); lineTo(20.5f, 10.8f)
                moveTo(5.8f, 9.5f); lineTo(5.8f, 19f); quadTo(5.8f, 20f, 6.8f, 20f)
                lineTo(17.2f, 20f); quadTo(18.2f, 20f, 18.2f, 19f); lineTo(18.2f, 9.5f)
                moveTo(10f, 20f); lineTo(10f, 14.5f); lineTo(14f, 14.5f); lineTo(14f, 20f)
            })
        }
    }

    val DragPan: ImageVector by lazy {
        vector("HyperDragPan") {
            strokePath({
                moveTo(12f, 3.5f); lineTo(12f, 20.5f)
                moveTo(3.5f, 12f); lineTo(20.5f, 12f)
                moveTo(9.5f, 6f); lineTo(12f, 3.5f); lineTo(14.5f, 6f)
                moveTo(9.5f, 18f); lineTo(12f, 20.5f); lineTo(14.5f, 18f)
                moveTo(6f, 9.5f); lineTo(3.5f, 12f); lineTo(6f, 14.5f)
                moveTo(18f, 9.5f); lineTo(20.5f, 12f); lineTo(18f, 14.5f)
            })
        }
    }

    val FormulaFx: ImageVector by lazy {
        vector("HyperFormulaFx") {
            strokePath({
                moveTo(5f, 4.5f); lineTo(19f, 4.5f); quadTo(20.5f, 4.5f, 20.5f, 6f)
                lineTo(20.5f, 18f); quadTo(20.5f, 19.5f, 19f, 19.5f); lineTo(5f, 19.5f)
                quadTo(3.5f, 19.5f, 3.5f, 18f); lineTo(3.5f, 6f); quadTo(3.5f, 4.5f, 5f, 4.5f); close()
                moveTo(7f, 15.5f); lineTo(9f, 9f); quadTo(9.4f, 7.8f, 10.8f, 8f)
                moveTo(6.8f, 11.5f); lineTo(10.2f, 11.5f)
                moveTo(12.5f, 10.5f); lineTo(17f, 15.5f)
                moveTo(17f, 10.5f); lineTo(12.5f, 15.5f)
            })
        }
    }

    val ColorDropper: ImageVector by lazy {
        vector("HyperColorDropper") {
            strokePath({
                moveTo(14.5f, 6f); lineTo(18f, 9.5f)
                moveTo(16f, 4.5f); arcTo(2.4f, 2.4f, 0f, false, true, 19.5f, 8f)
                lineTo(17f, 10.5f); lineTo(9.5f, 18f); lineTo(5.5f, 19f); lineTo(6.5f, 15f); lineTo(14f, 7.5f); close()
            })
        }
    }

    val RenameEdit: ImageVector by lazy {
        vector("HyperRenameEdit") {
            strokePath({
                moveTo(4f, 19.5f); lineTo(20f, 19.5f)
                moveTo(15f, 4.5f); arcTo(2f, 2f, 0f, false, true, 18f, 7.5f)
                lineTo(8.5f, 17f); lineTo(4.5f, 17.8f); lineTo(5.3f, 13.8f); close()
            })
        }
    }

    val Folder: ImageVector by lazy {
        vector("HyperFolder") {
            strokePath({
                moveTo(4.5f, 5f); lineTo(9.5f, 5f); lineTo(11.5f, 7.5f); lineTo(19f, 7.5f)
                quadTo(20.5f, 7.5f, 20.5f, 9f); lineTo(20.5f, 17.5f); quadTo(20.5f, 19f, 19f, 19f)
                lineTo(5f, 19f); quadTo(3.5f, 19f, 3.5f, 17.5f); lineTo(3.5f, 6.5f); quadTo(3.5f, 5f, 4.5f, 5f); close()
            })
        }
    }

    val FolderOpen: ImageVector by lazy {
        vector("HyperFolderOpen") {
            strokePath({
                moveTo(3.5f, 17.5f); lineTo(3.5f, 6.5f); quadTo(3.5f, 5f, 5f, 5f)
                lineTo(9.5f, 5f); lineTo(11.5f, 7.5f); lineTo(18.5f, 7.5f); quadTo(19.5f, 7.5f, 19.5f, 8.8f)
                lineTo(19.5f, 10.5f)
                moveTo(3.5f, 17.5f); lineTo(5.8f, 11f); lineTo(21f, 11f); lineTo(18.5f, 18.5f); lineTo(4.8f, 18.5f); close()
            })
        }
    }

    val Unarchive: ImageVector by lazy {
        vector("HyperUnarchive") {
            strokePath({
                moveTo(4.5f, 5f); lineTo(19.5f, 5f); lineTo(20.5f, 8f); lineTo(20.5f, 18.5f)
                quadTo(20.5f, 20f, 19f, 20f); lineTo(5f, 20f); quadTo(3.5f, 20f, 3.5f, 18.5f)
                lineTo(3.5f, 8f); close()
                moveTo(3.5f, 8.5f); lineTo(20.5f, 8.5f)
                moveTo(12f, 16.5f); lineTo(12f, 11.5f)
                moveTo(9f, 14f); lineTo(12f, 11f); lineTo(15f, 14f)
            })
        }
    }

    // ── Connectivity, Device & System Telemetry ──

    val Wifi: ImageVector by lazy {
        vector("HyperWifi") {
            strokePath({
                moveTo(3.5f, 9f); arcTo(12f, 12f, 0f, false, true, 20.5f, 9f)
                moveTo(6.8f, 12.8f); arcTo(7.5f, 7.5f, 0f, false, true, 17.2f, 12.8f)
                moveTo(10f, 16.2f); arcTo(3f, 3f, 0f, false, true, 14f, 16.2f)
            })
            fillPath {
                moveTo(13.2f, 19f); arcTo(1.2f, 1.2f, 0f, true, true, 10.8f, 19f); arcTo(1.2f, 1.2f, 0f, true, true, 13.2f, 19f); close()
            }
        }
    }

    val WifiOff: ImageVector by lazy {
        vector("HyperWifiOff") {
            strokePath({
                moveTo(10f, 6.2f); arcTo(12f, 12f, 0f, false, true, 20.5f, 9f)
                moveTo(14.5f, 11.4f); arcTo(7.5f, 7.5f, 0f, false, true, 17.2f, 12.8f)
                moveTo(3.5f, 9f); arcTo(12f, 12f, 0f, false, true, 7f, 6.9f)
                moveTo(6.8f, 12.8f); arcTo(7.5f, 7.5f, 0f, false, true, 9.8f, 11.2f)
                moveTo(3.5f, 3.5f); lineTo(20.5f, 20.5f)
            })
            fillPath {
                moveTo(13.2f, 19f); arcTo(1.2f, 1.2f, 0f, true, true, 10.8f, 19f); arcTo(1.2f, 1.2f, 0f, true, true, 13.2f, 19f); close()
            }
        }
    }

    val Bluetooth: ImageVector by lazy {
        vector("HyperBluetooth") {
            strokePath({
                moveTo(7f, 7.5f); lineTo(16.5f, 16.5f); lineTo(12f, 20.5f); lineTo(12f, 3.5f)
                lineTo(16.5f, 7.5f); lineTo(7f, 16.5f)
            })
        }
    }

    val Signal: ImageVector by lazy {
        vector("HyperSignal") {
            strokePath({
                moveTo(4.5f, 19f); lineTo(4.5f, 16.5f)
                moveTo(9.5f, 19f); lineTo(9.5f, 13f)
                moveTo(14.5f, 19f); lineTo(14.5f, 9.5f)
                moveTo(19.5f, 19f); lineTo(19.5f, 5.5f)
            }, strokeWidth = 2.2f)
        }
    }

    val Battery: ImageVector by lazy {
        vector("HyperBattery") {
            strokePath({
                moveTo(8f, 5f); lineTo(16f, 5f); quadTo(17.5f, 5f, 17.5f, 6.5f)
                lineTo(17.5f, 19.5f); quadTo(17.5f, 21f, 16f, 21f); lineTo(8f, 21f)
                quadTo(6.5f, 21f, 6.5f, 19.5f); lineTo(6.5f, 6.5f); quadTo(6.5f, 5f, 8f, 5f); close()
                moveTo(10f, 3f); lineTo(14f, 3f)
            })
            fillPath {
                moveTo(9f, 9f); lineTo(15f, 9f); lineTo(15f, 18.5f); lineTo(9f, 18.5f); close()
            }
        }
    }

    val BatteryCharging: ImageVector by lazy {
        vector("HyperBatteryCharging") {
            strokePath({
                moveTo(8f, 5f); lineTo(16f, 5f); quadTo(17.5f, 5f, 17.5f, 6.5f)
                lineTo(17.5f, 19.5f); quadTo(17.5f, 21f, 16f, 21f); lineTo(8f, 21f)
                quadTo(6.5f, 21f, 6.5f, 19.5f); lineTo(6.5f, 6.5f); quadTo(6.5f, 5f, 8f, 5f); close()
                moveTo(10f, 3f); lineTo(14f, 3f)
                moveTo(12.5f, 8.5f); lineTo(9.8f, 13f); lineTo(12f, 13f); lineTo(11.5f, 17.5f); lineTo(14.2f, 12.8f); lineTo(12f, 12.8f); close()
            })
        }
    }

    val Flashlight: ImageVector by lazy {
        vector("HyperFlashlight") {
            strokePath({
                moveTo(7f, 4f); lineTo(17f, 4f); lineTo(17f, 7.5f); lineTo(14.5f, 10.5f)
                lineTo(14.5f, 20f); lineTo(9.5f, 20f); lineTo(9.5f, 10.5f); lineTo(7f, 7.5f); close()
                moveTo(12f, 13.5f); lineTo(12f, 15.5f)
            })
        }
    }

    val Power: ImageVector by lazy {
        vector("HyperPower") {
            strokePath({
                moveTo(12f, 3.5f); lineTo(12f, 11.5f)
                moveTo(7.2f, 6.2f); arcTo(7.8f, 7.8f, 0f, true, false, 16.8f, 6.2f)
            })
        }
    }

    val AndroidBot: ImageVector by lazy {
        vector("HyperAndroidBot") {
            strokePath({
                moveTo(5.5f, 14f); arcTo(6.5f, 6.5f, 0f, false, true, 18.5f, 14f); close()
                moveTo(8f, 6f); lineTo(9.8f, 8.8f)
                moveTo(16f, 6f); lineTo(14.2f, 8.8f)
                moveTo(6.5f, 14f); lineTo(6.5f, 18f); quadTo(6.5f, 19.5f, 8f, 19.5f)
                lineTo(16f, 19.5f); quadTo(17.5f, 19.5f, 17.5f, 18f); lineTo(17.5f, 14f)
            })
            fillPath {
                moveTo(10.2f, 11.5f); arcTo(0.9f, 0.9f, 0f, true, true, 8.4f, 11.5f); arcTo(0.9f, 0.9f, 0f, true, true, 10.2f, 11.5f); close()
                moveTo(15.6f, 11.5f); arcTo(0.9f, 0.9f, 0f, true, true, 13.8f, 11.5f); arcTo(0.9f, 0.9f, 0f, true, true, 15.6f, 11.5f); close()
            }
        }
    }

    val Smartphone: ImageVector by lazy {
        vector("HyperSmartphone") {
            strokePath({
                moveTo(8f, 3f); lineTo(16f, 3f); quadTo(17.8f, 3f, 17.8f, 4.8f)
                lineTo(17.8f, 19.2f); quadTo(17.8f, 21f, 16f, 21f); lineTo(8f, 21f)
                quadTo(6.2f, 21f, 6.2f, 19.2f); lineTo(6.2f, 4.8f); quadTo(6.2f, 3f, 8f, 3f); close()
                moveTo(10.5f, 18f); lineTo(13.5f, 18f)
            })
        }
    }

    val AppsGrid: ImageVector by lazy {
        vector("HyperAppsGrid") {
            fillPath {
                moveTo(6f, 4.5f); arcTo(1.6f, 1.6f, 0f, true, true, 5.99f, 4.5f); close()
                moveTo(12f, 4.5f); arcTo(1.6f, 1.6f, 0f, true, true, 11.99f, 4.5f); close()
                moveTo(18f, 4.5f); arcTo(1.6f, 1.6f, 0f, true, true, 17.99f, 4.5f); close()
                moveTo(6f, 10.5f); arcTo(1.6f, 1.6f, 0f, true, true, 5.99f, 10.5f); close()
                moveTo(12f, 10.5f); arcTo(1.6f, 1.6f, 0f, true, true, 11.99f, 10.5f); close()
                moveTo(18f, 10.5f); arcTo(1.6f, 1.6f, 0f, true, true, 17.99f, 10.5f); close()
                moveTo(6f, 16.5f); arcTo(1.6f, 1.6f, 0f, true, true, 5.99f, 16.5f); close()
                moveTo(12f, 16.5f); arcTo(1.6f, 1.6f, 0f, true, true, 11.99f, 16.5f); close()
                moveTo(18f, 16.5f); arcTo(1.6f, 1.6f, 0f, true, true, 17.99f, 16.5f); close()
            }
        }
    }

    val ClearCircle: ImageVector by lazy {
        vector("HyperClearCircle") {
            strokePath({
                moveTo(12f, 3.2f); arcTo(8.8f, 8.8f, 0f, true, true, 11.99f, 3.2f); close()
                moveTo(9f, 9f); lineTo(15f, 15f)
                moveTo(15f, 9f); lineTo(9f, 15f)
            })
        }
    }

    val VolumeOn: ImageVector by lazy {
        vector("HyperVolumeOn") {
            strokePath({
                moveTo(4f, 9.5f); lineTo(8f, 9.5f); lineTo(13f, 5.5f); lineTo(13f, 18.5f); lineTo(8f, 14.5f); lineTo(4f, 14.5f); close()
                moveTo(16.2f, 9f); arcTo(4.5f, 4.5f, 0f, false, true, 16.2f, 15f)
                moveTo(18.8f, 6.5f); arcTo(8f, 8f, 0f, false, true, 18.8f, 17.5f)
            })
        }
    }

    val VolumeOff: ImageVector by lazy {
        vector("HyperVolumeOff") {
            strokePath({
                moveTo(4f, 9.5f); lineTo(8f, 9.5f); lineTo(13f, 5.5f); lineTo(13f, 18.5f); lineTo(8f, 14.5f); lineTo(4f, 14.5f); close()
                moveTo(16.5f, 9.5f); lineTo(20.5f, 14.5f)
                moveTo(20.5f, 9.5f); lineTo(16.5f, 14.5f)
            })
        }
    }

    val MusicNote: ImageVector by lazy {
        vector("HyperMusicNote") {
            strokePath({
                moveTo(9f, 16.5f); lineTo(9f, 6f); lineTo(18.5f, 4.5f); lineTo(18.5f, 14.5f)
                moveTo(7f, 14.5f); arcTo(2.3f, 2.3f, 0f, true, true, 6.99f, 14.5f); close()
                moveTo(16.5f, 12.5f); arcTo(2.3f, 2.3f, 0f, true, true, 16.49f, 12.5f); close()
            })
        }
    }

    val AlbumDisc: ImageVector by lazy {
        vector("HyperAlbumDisc") {
            strokePath({
                moveTo(12f, 3.2f); arcTo(8.8f, 8.8f, 0f, true, true, 11.99f, 3.2f); close()
                moveTo(12f, 9.2f); arcTo(2.8f, 2.8f, 0f, true, true, 11.99f, 9.2f); close()
            })
        }
    }

    val FastRewind: ImageVector by lazy {
        vector("HyperFastRewind") {
            strokePath({
                moveTo(11f, 6.5f); lineTo(4f, 12f); lineTo(11f, 17.5f); close()
                moveTo(19.5f, 6.5f); lineTo(12.5f, 12f); lineTo(19.5f, 17.5f); close()
            })
        }
    }

    val FastForward: ImageVector by lazy {
        vector("HyperFastForward") {
            strokePath({
                moveTo(4.5f, 6.5f); lineTo(11.5f, 12f); lineTo(4.5f, 17.5f); close()
                moveTo(13f, 6.5f); lineTo(20f, 12f); lineTo(13f, 17.5f); close()
            })
        }
    }

    val SkipPrevious: ImageVector by lazy {
        vector("HyperSkipPrevious") {
            strokePath({
                moveTo(6f, 6f); lineTo(6f, 18f)
                moveTo(18f, 6.5f); lineTo(10f, 12f); lineTo(18f, 17.5f); close()
            })
        }
    }

    val SkipNext: ImageVector by lazy {
        vector("HyperSkipNext") {
            strokePath({
                moveTo(18f, 6f); lineTo(18f, 18f)
                moveTo(6f, 6.5f); lineTo(14f, 12f); lineTo(6f, 17.5f); close()
            })
        }
    }

    val Pause: ImageVector by lazy {
        vector("HyperPause") {
            strokePath({
                moveTo(8f, 5.5f); lineTo(8f, 18.5f)
                moveTo(16f, 5.5f); lineTo(16f, 18.5f)
            }, strokeWidth = 2.4f)
        }
    }

    val Stop: ImageVector by lazy {
        vector("HyperStop") {
            strokePath({
                moveTo(6.5f, 6.5f); lineTo(17.5f, 6.5f); quadTo(18.5f, 6.5f, 18.5f, 7.5f)
                lineTo(18.5f, 16.5f); quadTo(18.5f, 17.5f, 17.5f, 17.5f); lineTo(6.5f, 17.5f)
                quadTo(5.5f, 17.5f, 5.5f, 16.5f); lineTo(5.5f, 7.5f); quadTo(5.5f, 6.5f, 6.5f, 6.5f); close()
            })
        }
    }

    // ── Communication, Navigation & Translator Category Glyphs ──

    val CallPhone: ImageVector by lazy {
        vector("HyperCallPhone") {
            strokePath({
                moveTo(6.5f, 4.5f); lineTo(9.5f, 4.5f); lineTo(11f, 8.5f); lineTo(8.8f, 10.3f)
                curveTo(10f, 12.7f, 11.3f, 14f, 13.7f, 15.2f); lineTo(15.5f, 13f); lineTo(19.5f, 14.5f)
                lineTo(19.5f, 17.5f); quadTo(19.5f, 19.8f, 17f, 19.5f)
                curveTo(10.5f, 19f, 5f, 13.5f, 4.5f, 7f); quadTo(4.2f, 4.5f, 6.5f, 4.5f); close()
            })
        }
    }

    val CallEnd: ImageVector by lazy {
        vector("HyperCallEnd") {
            strokePath({
                moveTo(3.5f, 13.5f); curveTo(7.5f, 9f, 16.5f, 9f, 20.5f, 13.5f)
                lineTo(18.5f, 16.2f); lineTo(15.5f, 14.8f); lineTo(15.5f, 13.2f)
                curveTo(13.2f, 12.5f, 10.8f, 12.5f, 8.5f, 13.2f); lineTo(8.5f, 14.8f); lineTo(5.5f, 16.2f); close()
            })
        }
    }

    val PhoneInTalk: ImageVector by lazy {
        vector("HyperPhoneInTalk") {
            strokePath({
                moveTo(5.5f, 5f); lineTo(8.5f, 5f); lineTo(9.8f, 8.5f); lineTo(7.8f, 10.2f)
                curveTo(9f, 12.5f, 10.5f, 14f, 12.8f, 15.2f); lineTo(14.5f, 13.2f); lineTo(18f, 14.5f)
                lineTo(18f, 17.5f); quadTo(18f, 19.5f, 15.8f, 19.2f)
                curveTo(9.8f, 18.6f, 4.8f, 13.6f, 4.2f, 7.6f); quadTo(3.9f, 5f, 5.5f, 5f); close()
                moveTo(14f, 6f); arcTo(4f, 4f, 0f, false, true, 18f, 10f)
                moveTo(14f, 3.2f); arcTo(7f, 7f, 0f, false, true, 20.8f, 10f)
            })
        }
    }

    val MicOn: ImageVector by lazy {
        vector("HyperMicOn") {
            strokePath({
                moveTo(12f, 3.5f); arcTo(3f, 3f, 0f, false, true, 15f, 6.5f); lineTo(15f, 11.5f)
                arcTo(3f, 3f, 0f, false, true, 9f, 11.5f); lineTo(9f, 6.5f)
                arcTo(3f, 3f, 0f, false, true, 12f, 3.5f); close()
                moveTo(6.5f, 11.5f); arcTo(5.5f, 5.5f, 0f, false, false, 17.5f, 11.5f)
                moveTo(12f, 17f); lineTo(12f, 20.5f)
                moveTo(9f, 20.5f); lineTo(15f, 20.5f)
            })
        }
    }

    val ReplyArrow: ImageVector by lazy {
        vector("HyperReplyArrow") {
            strokePath({
                moveTo(9.5f, 6.5f); lineTo(4.5f, 11f); lineTo(9.5f, 15.5f)
                moveTo(5f, 11f); lineTo(14.5f, 11f); quadTo(19.5f, 11f, 19.5f, 16f); lineTo(19.5f, 18.5f)
            })
        }
    }

    val MessageChat: ImageVector by lazy {
        vector("HyperMessageChat") {
            strokePath({
                moveTo(5.5f, 4.5f); lineTo(18.5f, 4.5f); quadTo(20.5f, 4.5f, 20.5f, 6.5f)
                lineTo(20.5f, 15f); quadTo(20.5f, 17f, 18.5f, 17f); lineTo(9.5f, 17f)
                lineTo(5f, 20.2f); lineTo(5f, 17f); quadTo(3.5f, 17f, 3.5f, 15f)
                lineTo(3.5f, 6.5f); quadTo(3.5f, 4.5f, 5.5f, 4.5f); close()
                moveTo(8f, 9.5f); lineTo(16f, 9.5f)
                moveTo(8f, 12.8f); lineTo(13.5f, 12.8f)
            })
        }
    }

    val Send: ImageVector by lazy {
        vector("HyperSend") {
            strokePath({
                moveTo(3.5f, 11.5f); lineTo(20f, 4.5f); lineTo(14.5f, 20f); lineTo(11f, 13.5f); close()
                moveTo(11f, 13.5f); lineTo(20f, 4.5f)
            })
        }
    }

    val NavigationArrow: ImageVector by lazy {
        vector("HyperNavigationArrow") {
            strokePath({
                moveTo(12f, 3.5f); lineTo(19.5f, 20f); lineTo(12f, 16.5f); lineTo(4.5f, 20f); close()
            })
        }
    }

    val TurnRight: ImageVector by lazy {
        vector("HyperTurnRight") {
            strokePath({
                moveTo(7f, 19.5f); lineTo(7f, 11f); quadTo(7f, 8.5f, 9.5f, 8.5f); lineTo(18.5f, 8.5f)
                moveTo(14.5f, 4.5f); lineTo(18.5f, 8.5f); lineTo(14.5f, 12.5f)
            })
        }
    }

    val Directions: ImageVector by lazy {
        vector("HyperDirections") {
            strokePath({
                moveTo(12f, 3f); lineTo(21f, 12f); lineTo(12f, 21f); lineTo(3f, 12f); close()
                moveTo(9.5f, 14.5f); lineTo(9.5f, 10.5f); lineTo(15f, 10.5f)
                moveTo(13f, 8.5f); lineTo(15f, 10.5f); lineTo(13f, 12.5f)
            })
        }
    }

    val MapPin: ImageVector by lazy {
        vector("HyperMapPin") {
            strokePath({
                moveTo(12f, 21f)
                curveTo(12f, 21f, 18.5f, 14.5f, 18.5f, 10f)
                arcTo(6.5f, 6.5f, 0f, true, false, 5.5f, 10f)
                curveTo(5.5f, 14.5f, 12f, 21f, 12f, 21f); close()
                moveTo(12f, 7.6f); arcTo(2.4f, 2.4f, 0f, true, true, 11.99f, 7.6f); close()
            })
        }
    }

    val MapGrid: ImageVector by lazy {
        vector("HyperMapGrid") {
            strokePath({
                moveTo(3.5f, 6f); lineTo(9f, 4f); lineTo(15f, 6.5f); lineTo(20.5f, 4.5f)
                lineTo(20.5f, 18f); lineTo(15f, 20f); lineTo(9f, 17.5f); lineTo(3.5f, 19.5f); close()
                moveTo(9f, 4f); lineTo(9f, 17.5f)
                moveTo(15f, 6.5f); lineTo(15f, 20f)
            })
        }
    }

    val Car: ImageVector by lazy {
        vector("HyperCar") {
            strokePath({
                moveTo(5.5f, 10.5f); lineTo(7.5f, 5.5f); lineTo(16.5f, 5.5f); lineTo(18.5f, 10.5f)
                lineTo(20f, 11.5f); lineTo(20f, 16.5f); lineTo(4f, 16.5f); lineTo(4f, 11.5f); close()
                moveTo(6f, 16.5f); lineTo(6f, 19f)
                moveTo(18f, 16.5f); lineTo(18f, 19f)
                moveTo(4.5f, 11f); lineTo(19.5f, 11f)
            })
            fillPath {
                moveTo(8.2f, 13.8f); arcTo(1f, 1f, 0f, true, true, 6.2f, 13.8f); arcTo(1f, 1f, 0f, true, true, 8.2f, 13.8f); close()
                moveTo(17.8f, 13.8f); arcTo(1f, 1f, 0f, true, true, 15.8f, 13.8f); arcTo(1f, 1f, 0f, true, true, 17.8f, 13.8f); close()
            }
        }
    }

    val DeliveryBox: ImageVector by lazy {
        vector("HyperDeliveryBox") {
            strokePath({
                moveTo(12f, 3.5f); lineTo(20f, 7.8f); lineTo(20f, 16.2f); lineTo(12f, 20.5f); lineTo(4f, 16.2f); lineTo(4f, 7.8f); close()
                moveTo(4f, 7.8f); lineTo(12f, 12f); lineTo(20f, 7.8f)
                moveTo(12f, 12f); lineTo(12f, 20.5f)
                moveTo(8f, 5.6f); lineTo(16f, 9.9f)
            })
        }
    }

    val Flight: ImageVector by lazy {
        vector("HyperFlight") {
            strokePath({
                moveTo(12f, 3f); lineTo(13.8f, 9.5f); lineTo(20.5f, 13.5f); lineTo(20.5f, 15.5f)
                lineTo(13.8f, 13.5f); lineTo(13.8f, 18f); lineTo(16.5f, 19.8f); lineTo(16.5f, 21f)
                lineTo(12f, 19.8f); lineTo(7.5f, 21f); lineTo(7.5f, 19.8f); lineTo(10.2f, 18f)
                lineTo(10.2f, 13.5f); lineTo(3.5f, 15.5f); lineTo(3.5f, 13.5f); lineTo(10.2f, 9.5f); close()
            })
        }
    }

    val TransitTrain: ImageVector by lazy {
        vector("HyperTransitTrain") {
            strokePath({
                moveTo(7f, 4f); lineTo(17f, 4f); quadTo(18.5f, 4f, 18.5f, 5.8f)
                lineTo(18.5f, 15.5f); quadTo(18.5f, 17.5f, 16.5f, 17.5f); lineTo(7.5f, 17.5f)
                quadTo(5.5f, 17.5f, 5.5f, 15.5f); lineTo(5.5f, 5.8f); quadTo(5.5f, 4f, 7f, 4f); close()
                moveTo(5.5f, 11.5f); lineTo(18.5f, 11.5f)
                moveTo(8f, 17.5f); lineTo(6f, 20.5f)
                moveTo(16f, 17.5f); lineTo(18f, 20.5f)
            })
            fillPath {
                moveTo(9.5f, 14.5f); arcTo(1f, 1f, 0f, true, true, 7.5f, 14.5f); arcTo(1f, 1f, 0f, true, true, 9.5f, 14.5f); close()
                moveTo(16.5f, 14.5f); arcTo(1f, 1f, 0f, true, true, 14.5f, 14.5f); arcTo(1f, 1f, 0f, true, true, 16.5f, 14.5f); close()
            }
        }
    }

    val ShoppingBag: ImageVector by lazy {
        vector("HyperShoppingBag") {
            strokePath({
                moveTo(6f, 8f); lineTo(18f, 8f); lineTo(19f, 19f); quadTo(19.1f, 20.5f, 17.5f, 20.5f)
                lineTo(6.5f, 20.5f); quadTo(4.9f, 20.5f, 5f, 19f); close()
                moveTo(8.5f, 8f); arcTo(3.5f, 3.5f, 0f, false, true, 15.5f, 8f)
            })
        }
    }

    val Heart: ImageVector by lazy {
        vector("HyperHeart") {
            strokePath({
                moveTo(12f, 20f)
                curveTo(12f, 20f, 4f, 14.8f, 4f, 9f)
                arcTo(4.3f, 4.3f, 0f, false, true, 12f, 6.8f)
                arcTo(4.3f, 4.3f, 0f, false, true, 20f, 9f)
                curveTo(20f, 14.8f, 12f, 20f, 12f, 20f); close()
            })
        }
    }

    val ThumbUp: ImageVector by lazy {
        vector("HyperThumbUp") {
            strokePath({
                moveTo(7f, 10.5f); lineTo(7f, 20f); lineTo(4.5f, 20f); lineTo(4.5f, 10.5f); close()
                moveTo(7f, 10.5f); lineTo(11f, 4.5f); quadTo(12.8f, 4f, 13f, 6f); lineTo(12.3f, 9.5f)
                lineTo(18f, 9.5f); quadTo(20f, 9.5f, 19.6f, 11.8f); lineTo(18.2f, 18.2f)
                quadTo(17.8f, 20f, 16f, 20f); lineTo(7f, 20f)
            })
        }
    }

    val Lightbulb: ImageVector by lazy {
        vector("HyperLightbulb") {
            strokePath({
                moveTo(9.2f, 15.5f); curveTo(7.5f, 14.2f, 6.5f, 12.4f, 6.5f, 10f)
                arcTo(5.5f, 5.5f, 0f, true, true, 17.5f, 10f)
                curveTo(17.5f, 12.4f, 16.5f, 14.2f, 14.8f, 15.5f)
                lineTo(14.8f, 17.5f); lineTo(9.2f, 17.5f); close()
                moveTo(10f, 20.5f); lineTo(14f, 20.5f)
            })
        }
    }

    val CodeBraces: ImageVector by lazy {
        vector("HyperCodeBraces") {
            strokePath({
                moveTo(8.5f, 7f); lineTo(4f, 12f); lineTo(8.5f, 17f)
                moveTo(15.5f, 7f); lineTo(20f, 12f); lineTo(15.5f, 17f)
                moveTo(13.5f, 5.5f); lineTo(10.5f, 18.5f)
            })
        }
    }

    val ExtensionPuzzle: ImageVector by lazy {
        vector("HyperExtensionPuzzle") {
            strokePath({
                moveTo(5f, 8f); lineTo(9.5f, 8f); arcTo(2f, 2f, 0f, true, true, 13.5f, 8f)
                lineTo(17f, 8f); lineTo(17f, 11.5f); arcTo(2f, 2f, 0f, true, true, 17f, 15.5f)
                lineTo(17f, 19.5f); lineTo(5f, 19.5f); close()
            })
        }
    }

    val SpeedGauge: ImageVector by lazy {
        vector("HyperSpeedGauge") {
            strokePath({
                moveTo(4.5f, 17f); arcTo(8.5f, 8.5f, 0f, true, true, 19.5f, 17f)
                moveTo(12f, 14.5f); lineTo(16.5f, 9.5f)
                moveTo(13.2f, 15.5f); arcTo(1.2f, 1.2f, 0f, true, true, 10.8f, 15.5f); close()
            })
        }
    }

    val Globe: ImageVector by lazy {
        vector("HyperGlobe") {
            strokePath({
                moveTo(12f, 3.2f); arcTo(8.8f, 8.8f, 0f, true, true, 11.99f, 3.2f); close()
                moveTo(3.5f, 12f); lineTo(20.5f, 12f)
                moveTo(12f, 3.2f); curveTo(15f, 6f, 15f, 18f, 12f, 20.8f)
                moveTo(12f, 3.2f); curveTo(9f, 6f, 9f, 18f, 12f, 20.8f)
            })
        }
    }

    val Flag: ImageVector by lazy {
        vector("HyperFlag") {
            strokePath({
                moveTo(6f, 20.5f); lineTo(6f, 4.5f); lineTo(18.5f, 4.5f); lineTo(16f, 9f); lineTo(18.5f, 13.5f); lineTo(6f, 13.5f)
            })
        }
    }

    val PersonAvatar: ImageVector by lazy {
        vector("HyperPersonAvatar") {
            strokePath({
                moveTo(12f, 4.5f); arcTo(3.5f, 3.5f, 0f, true, true, 11.99f, 4.5f); close()
                moveTo(5f, 20f); arcTo(7f, 6f, 0f, false, true, 19f, 20f)
            })
        }
    }

    val GroupUsers: ImageVector by lazy {
        vector("HyperGroupUsers") {
            strokePath({
                moveTo(9.5f, 5.2f); arcTo(3f, 3f, 0f, true, true, 9.49f, 5.2f); close()
                moveTo(4f, 19.5f); arcTo(5.5f, 5f, 0f, false, true, 15f, 19.5f)
                moveTo(16f, 6.2f); arcTo(2.5f, 2.5f, 0f, false, true, 16f, 11f)
                moveTo(17.5f, 15f); arcTo(4f, 4f, 0f, false, true, 20.5f, 19.5f)
            })
        }
    }

    val CopyText: ImageVector by lazy {
        vector("HyperCopyText") {
            strokePath({
                moveTo(9f, 8f); lineTo(18f, 8f); quadTo(19.5f, 8f, 19.5f, 9.5f)
                lineTo(19.5f, 18.5f); quadTo(19.5f, 20f, 18f, 20f); lineTo(9f, 20f)
                quadTo(7.5f, 20f, 7.5f, 18.5f); lineTo(7.5f, 9.5f); quadTo(7.5f, 8f, 9f, 8f); close()
                moveTo(5f, 15f); lineTo(5f, 5.5f); quadTo(5f, 4f, 6.5f, 4f); lineTo(15.5f, 4f)
            })
        }
    }

    val DoNotDisturb: ImageVector by lazy {
        vector("HyperDoNotDisturb") {
            strokePath({
                moveTo(12f, 3.2f); arcTo(8.8f, 8.8f, 0f, true, true, 11.99f, 3.2f); close()
                moveTo(7.5f, 12f); lineTo(16.5f, 12f)
            })
        }
    }

    val RssFeed: ImageVector by lazy {
        vector("HyperRssFeed") {
            strokePath({
                moveTo(5f, 4.5f); arcTo(14.5f, 14.5f, 0f, false, true, 19.5f, 19f)
                moveTo(5f, 10.5f); arcTo(8.5f, 8.5f, 0f, false, true, 13.5f, 19f)
            })
            fillPath {
                moveTo(7.5f, 17.5f); arcTo(1.8f, 1.8f, 0f, true, true, 3.9f, 17.5f); arcTo(1.8f, 1.8f, 0f, true, true, 7.5f, 17.5f); close()
            }
        }
    }

    val Email: ImageVector by lazy {
        vector("HyperEmail") {
            strokePath({
                moveTo(4.5f, 5.5f); lineTo(19.5f, 5.5f); quadTo(20.8f, 5.5f, 20.8f, 6.8f)
                lineTo(20.8f, 17.2f); quadTo(20.8f, 18.5f, 19.5f, 18.5f); lineTo(4.5f, 18.5f)
                quadTo(3.2f, 18.5f, 3.2f, 17.2f); lineTo(3.2f, 6.8f); quadTo(3.2f, 5.5f, 4.5f, 5.5f); close()
                moveTo(4f, 7f); lineTo(12f, 13f); lineTo(20f, 7f)
            })
        }
    }

    val Document: ImageVector by lazy {
        vector("HyperDocument") {
            strokePath({
                moveTo(6.5f, 3.5f); lineTo(14.5f, 3.5f); lineTo(18.5f, 7.5f); lineTo(18.5f, 19f)
                quadTo(18.5f, 20.5f, 17f, 20.5f); lineTo(6.5f, 20.5f); quadTo(5f, 20.5f, 5f, 19f)
                lineTo(5f, 5f); quadTo(5f, 3.5f, 6.5f, 3.5f); close()
                moveTo(8.5f, 11f); lineTo(15.5f, 11f)
                moveTo(8.5f, 15f); lineTo(13.5f, 15f)
            })
        }
    }

    val MenuBook: ImageVector by lazy {
        vector("HyperMenuBook") {
            strokePath({
                moveTo(12f, 6.5f); curveTo(10f, 4.8f, 6f, 4.5f, 3.5f, 5.5f); lineTo(3.5f, 18.5f)
                curveTo(6f, 17.5f, 10f, 17.8f, 12f, 19.5f)
                curveTo(14f, 17.8f, 18f, 17.5f, 20.5f, 18.5f); lineTo(20.5f, 5.5f)
                curveTo(18f, 4.5f, 14f, 4.8f, 12f, 6.5f); close()
                moveTo(12f, 6.5f); lineTo(12f, 19.5f)
            })
        }
    }

    val ListLines: ImageVector by lazy {
        vector("HyperListLines") {
            strokePath({
                moveTo(8f, 7f); lineTo(19.5f, 7f)
                moveTo(8f, 12f); lineTo(19.5f, 12f)
                moveTo(8f, 17f); lineTo(19.5f, 17f)
            })
            fillPath {
                moveTo(5.3f, 7f); arcTo(1.1f, 1.1f, 0f, true, true, 3.1f, 7f); arcTo(1.1f, 1.1f, 0f, true, true, 5.3f, 7f); close()
                moveTo(5.3f, 12f); arcTo(1.1f, 1.1f, 0f, true, true, 3.1f, 12f); arcTo(1.1f, 1.1f, 0f, true, true, 5.3f, 12f); close()
                moveTo(5.3f, 17f); arcTo(1.1f, 1.1f, 0f, true, true, 3.1f, 17f); arcTo(1.1f, 1.1f, 0f, true, true, 5.3f, 17f); close()
            }
        }
    }

    val Videocam: ImageVector by lazy {
        vector("HyperVideocam") {
            strokePath({
                moveTo(4.5f, 6.5f); lineTo(14.5f, 6.5f); quadTo(16f, 6.5f, 16f, 8f)
                lineTo(16f, 16f); quadTo(16f, 17.5f, 14.5f, 17.5f); lineTo(4.5f, 17.5f)
                quadTo(3f, 17.5f, 3f, 16f); lineTo(3f, 8f); quadTo(3f, 6.5f, 4.5f, 6.5f); close()
                moveTo(16f, 10.5f); lineTo(20.5f, 7.5f); lineTo(20.5f, 16.5f); lineTo(16f, 13.5f)
            })
        }
    }

    val Camera: ImageVector by lazy {
        vector("HyperCamera") {
            strokePath({
                moveTo(5f, 7f); lineTo(8f, 7f); lineTo(9.5f, 4.8f); lineTo(14.5f, 4.8f); lineTo(16f, 7f)
                lineTo(19f, 7f); quadTo(20.5f, 7f, 20.5f, 8.5f); lineTo(20.5f, 17.5f)
                quadTo(20.5f, 19f, 19f, 19f); lineTo(5f, 19f); quadTo(3.5f, 19f, 3.5f, 17.5f)
                lineTo(3.5f, 8.5f); quadTo(3.5f, 7f, 5f, 7f); close()
                moveTo(12f, 9.8f); arcTo(3.2f, 3.2f, 0f, true, true, 11.99f, 9.8f); close()
            })
        }
    }

    val LinkChain: ImageVector by lazy {
        vector("HyperLinkChain") {
            strokePath({
                moveTo(9.5f, 14.5f); lineTo(14.5f, 9.5f)
                moveTo(11f, 7.5f); lineTo(13.5f, 5f); arcTo(3.5f, 3.5f, 0f, false, true, 18.5f, 10f); lineTo(16f, 12.5f)
                moveTo(8f, 11.5f); lineTo(5.5f, 14f); arcTo(3.5f, 3.5f, 0f, false, false, 10.5f, 19f); lineTo(13f, 16.5f)
            })
        }
    }

    val PinPush: ImageVector by lazy {
        vector("HyperPinPush") {
            strokePath({
                moveTo(9f, 4.5f); lineTo(15f, 4.5f); lineTo(14f, 10.5f); lineTo(17f, 13.5f)
                lineTo(7f, 13.5f); lineTo(10f, 10.5f); close()
                moveTo(12f, 13.5f); lineTo(12f, 20.5f)
            })
        }
    }

    val VpnKey: ImageVector by lazy {
        vector("HyperVpnKey") {
            strokePath({
                moveTo(7.5f, 8.2f); arcTo(3.8f, 3.8f, 0f, true, true, 7.49f, 8.2f); close()
                moveTo(11.3f, 12f); lineTo(20.5f, 12f); lineTo(20.5f, 15.5f)
                moveTo(17f, 12f); lineTo(17f, 15f)
            })
        }
    }

    val TouchTap: ImageVector by lazy {
        vector("HyperTouchTap") {
            strokePath({
                moveTo(12f, 7.5f); lineTo(12f, 14.5f)
                moveTo(9f, 8f); arcTo(3.5f, 3.5f, 0f, false, true, 15f, 8f)
                moveTo(7f, 14f); lineTo(9.5f, 20f); lineTo(17f, 20f); lineTo(18.5f, 14f)
                quadTo(18.8f, 12.2f, 17f, 12f); lineTo(12f, 11.5f)
            })
        }
    }

    val ToggleSwitch: ImageVector by lazy {
        vector("HyperToggleSwitch") {
            strokePath({
                moveTo(7f, 7.5f); lineTo(17f, 7.5f)
                arcTo(4.5f, 4.5f, 0f, false, true, 17f, 16.5f)
                lineTo(7f, 16.5f)
                arcTo(4.5f, 4.5f, 0f, false, true, 7f, 7.5f); close()
            })
            fillPath {
                moveTo(16.5f, 9.8f); arcTo(2.2f, 2.2f, 0f, true, true, 16.49f, 9.8f); close()
            }
        }
    }

    val Hourglass: ImageVector by lazy {
        vector("HyperHourglass") {
            strokePath({
                moveTo(6.5f, 4f); lineTo(17.5f, 4f)
                moveTo(6.5f, 20f); lineTo(17.5f, 20f)
                moveTo(8f, 4f); lineTo(8f, 7.5f); lineTo(12f, 12f); lineTo(16f, 7.5f); lineTo(16f, 4f)
                moveTo(8f, 20f); lineTo(8f, 16.5f); lineTo(12f, 12f); lineTo(16f, 16.5f); lineTo(16f, 20f)
            })
        }
    }

    val TimerWatch: ImageVector by lazy {
        vector("HyperTimerWatch") {
            strokePath({
                moveTo(10f, 3.5f); lineTo(14f, 3.5f)
                moveTo(12f, 5.5f); arcTo(7.5f, 7.5f, 0f, true, true, 11.99f, 5.5f); close()
                moveTo(12f, 13f); lineTo(15f, 10f)
            })
        }
    }

    val AlarmClock: ImageVector by lazy {
        vector("HyperAlarmClock") {
            strokePath({
                moveTo(12f, 5.5f); arcTo(7.5f, 7.5f, 0f, true, true, 11.99f, 5.5f); close()
                moveTo(12f, 9.5f); lineTo(12f, 13f); lineTo(14.5f, 14.5f)
                moveTo(4.5f, 6.5f); lineTo(7.5f, 3.8f)
                moveTo(19.5f, 6.5f); lineTo(16.5f, 3.8f)
            })
        }
    }

    val Restart: ImageVector by lazy {
        vector("HyperRestart") {
            strokePath({
                moveTo(12f, 4.5f); arcTo(7.5f, 7.5f, 0f, true, true, 5.2f, 15.2f)
                moveTo(12f, 4.5f); lineTo(9f, 7f)
                moveTo(12f, 4.5f); lineTo(9.5f, 2f)
            })
        }
    }

    val DeleteSweep: ImageVector by lazy {
        vector("HyperDeleteSweep") {
            strokePath({
                moveTo(3.5f, 7f); lineTo(12.5f, 7f)
                moveTo(5f, 7f); lineTo(5.8f, 18.5f); lineTo(10.5f, 18.5f); lineTo(11.2f, 7f)
                moveTo(14f, 10f); lineTo(20.5f, 10f)
                moveTo(14f, 14f); lineTo(19f, 14f)
                moveTo(14f, 18f); lineTo(17.5f, 18f)
            })
        }
    }

    val CloudDownload: ImageVector by lazy {
        vector("HyperCloudDownload") {
            strokePath({
                moveTo(6.5f, 16.5f); arcTo(4f, 4f, 0f, false, true, 5.8f, 8.8f)
                arcTo(5.5f, 5.5f, 0f, false, true, 16.5f, 7.2f)
                arcTo(3.8f, 3.8f, 0f, false, true, 18f, 14.5f)
                moveTo(12f, 11.5f); lineTo(12f, 19.5f)
                moveTo(9.2f, 16.8f); lineTo(12f, 19.6f); lineTo(14.8f, 16.8f)
            })
        }
    }

    val CloudSync: ImageVector by lazy {
        vector("HyperCloudSync") {
            strokePath({
                moveTo(6.5f, 17f); arcTo(4f, 4f, 0f, false, true, 5.8f, 9.2f)
                arcTo(5.5f, 5.5f, 0f, false, true, 16.5f, 7.6f)
                arcTo(3.8f, 3.8f, 0f, false, true, 18f, 15f)
                moveTo(9.5f, 15.5f); arcTo(3f, 3f, 0f, false, true, 14.5f, 14f)
                moveTo(14.5f, 17f); arcTo(3f, 3f, 0f, false, true, 9.5f, 18.5f)
            })
        }
    }

    val ScreenRotation: ImageVector by lazy {
        vector("HyperScreenRotation") {
            strokePath({
                moveTo(7.5f, 11.5f); lineTo(12.5f, 6.5f); lineTo(17.5f, 11.5f); lineTo(12.5f, 16.5f); close()
                moveTo(16.5f, 4.5f); arcTo(8.5f, 8.5f, 0f, false, true, 19.5f, 13.5f)
                moveTo(7.5f, 19.5f); arcTo(8.5f, 8.5f, 0f, false, true, 4.5f, 10.5f)
            })
        }
    }

    val SellTag: ImageVector by lazy {
        vector("HyperSellTag") {
            strokePath({
                moveTo(4f, 4f); lineTo(11.5f, 4f); lineTo(20f, 12.5f); lineTo(12.5f, 20f); lineTo(4f, 11.5f); close()
            })
            fillPath {
                moveTo(9.2f, 8f); arcTo(1.2f, 1.2f, 0f, true, true, 6.8f, 8f); arcTo(1.2f, 1.2f, 0f, true, true, 9.2f, 8f); close()
            }
        }
    }

    val CategoryGrid: ImageVector by lazy {
        vector("HyperCategoryGrid") {
            strokePath({
                moveTo(12f, 3.5f); lineTo(16.5f, 10f); lineTo(7.5f, 10f); close()
                moveTo(17.5f, 13.5f); arcTo(3.2f, 3.2f, 0f, true, true, 17.49f, 13.5f); close()
                moveTo(4.5f, 13.5f); lineTo(10.5f, 13.5f); lineTo(10.5f, 19.5f); lineTo(4.5f, 19.5f); close()
            })
        }
    }

    val Minus: ImageVector by lazy {
        vector("HyperMinus") {
            strokePath({
                moveTo(5.5f, 12f); lineTo(18.5f, 12f)
            }, strokeWidth = 2.1f)
        }
    }

    val EyeOff: ImageVector by lazy {
        vector("HyperEyeOff") {
            strokePath({
                moveTo(9.5f, 5.8f); curveTo(13.5f, 5.2f, 18f, 7.5f, 21f, 12f)
                curveTo(19.6f, 14.3f, 17.8f, 16f, 16f, 17f)
                moveTo(3f, 12f); curveTo(4.8f, 8.8f, 7.2f, 6.8f, 9.5f, 5.8f)
                moveTo(3f, 12f); curveTo(5.5f, 16.8f, 8.8f, 18.5f, 12f, 18.5f)
                moveTo(3.5f, 3.5f); lineTo(20.5f, 20.5f)
            })
        }
    }

    val BatteryAlert: ImageVector by lazy {
        vector("HyperBatteryAlert") {
            strokePath({
                moveTo(8f, 5f); lineTo(16f, 5f); quadTo(17.5f, 5f, 17.5f, 6.5f)
                lineTo(17.5f, 19.5f); quadTo(17.5f, 21f, 16f, 21f); lineTo(8f, 21f)
                quadTo(6.5f, 21f, 6.5f, 19.5f); lineTo(6.5f, 6.5f); quadTo(6.5f, 5f, 8f, 5f); close()
                moveTo(10f, 3f); lineTo(14f, 3f)
                moveTo(12f, 9f); lineTo(12f, 14f)
            })
            fillPath {
                moveTo(13.1f, 17.2f); arcTo(1.1f, 1.1f, 0f, true, true, 10.9f, 17.2f); arcTo(1.1f, 1.1f, 0f, true, true, 13.1f, 17.2f); close()
            }
        }
    }

    val Menu: ImageVector by lazy {
        vector("HyperMenu") {
            strokePath({
                moveTo(4f, 6.5f); lineTo(20f, 6.5f)
                moveTo(4f, 12f); lineTo(20f, 12f)
                moveTo(4f, 17.5f); lineTo(20f, 17.5f)
            })
        }
    }

    val MenuOpen: ImageVector by lazy {
        vector("HyperMenuOpen") {
            strokePath({
                moveTo(3.5f, 6.5f); lineTo(15f, 6.5f)
                moveTo(3.5f, 12f); lineTo(12.5f, 12f)
                moveTo(3.5f, 17.5f); lineTo(15f, 17.5f)
                moveTo(20.5f, 8.5f); lineTo(17f, 12f); lineTo(20.5f, 15.5f)
            })
        }
    }

    val LowPriority: ImageVector by lazy {
        vector("HyperLowPriority") {
            strokePath({
                moveTo(13.5f, 6.5f); lineTo(20.5f, 6.5f)
                moveTo(13.5f, 12f); lineTo(20.5f, 12f)
                moveTo(13.5f, 17.5f); lineTo(20.5f, 17.5f)
                moveTo(9f, 6.5f); lineTo(5.5f, 6.5f); quadTo(3.5f, 6.5f, 3.5f, 8.5f)
                lineTo(3.5f, 15.5f); quadTo(3.5f, 17.5f, 5.5f, 17.5f); lineTo(9.5f, 17.5f)
                moveTo(7.5f, 15f); lineTo(10f, 17.5f); lineTo(7.5f, 20f)
            })
        }
    }

    val CheckCircle: ImageVector by lazy {
        vector("HyperCheckCircle") {
            strokePath({
                moveTo(21f, 12f); arcTo(9f, 9f, 0f, true, true, 3f, 12f)
                arcTo(9f, 9f, 0f, true, true, 21f, 12f); close()
                moveTo(8.5f, 12.2f); lineTo(11f, 14.7f); lineTo(15.8f, 9.6f)
            })
        }
    }

    val Favorite: ImageVector by lazy {
        vector("HyperFavorite") {
            strokePath({
                moveTo(12f, 20f)
                curveTo(12f, 20f, 4.2f, 14.6f, 4.2f, 9.2f)
                arcTo(4.3f, 4.3f, 0f, false, true, 12f, 6.7f)
                arcTo(4.3f, 4.3f, 0f, false, true, 19.8f, 9.2f)
                curveTo(19.8f, 14.6f, 12f, 20f, 12f, 20f)
                close()
            })
        }
    }
}

/**
 * Signature HyperOS squircle icon container with subtle gradient wash & hairline stroke.
 */
@Composable
fun HyperIconBadge(
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    iconSize: Dp = 20.dp,
    cornerRadius: Dp = 13.dp,
    contentDescription: String? = null
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier.size(size),
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(0.8.dp, tint.copy(alpha = 0.24f))
    ) {
        Box(
            modifier = Modifier.background(
                Brush.verticalGradient(
                    colors = listOf(
                        tint.copy(alpha = 0.17f),
                        tint.copy(alpha = 0.07f)
                    )
                ),
                shape = shape
            ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}
