package com.aakash.Xiaomihyperisland.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Centralized Xiaomi HyperOS ("HyperUI") Colour System.
 *
 * All UI screens and components should reference these semantic tokens directly
 * or through [HyperUiTheme.colors] / [androidx.compose.material3.MaterialTheme.colorScheme].
 */
object HyperColors {
    // Primary accent colours
    val HyperBlue = Color(0xFF3488F5)       // Wi-Fi, Bluetooth, selected controls, links
    val HyperGreen = Color(0xFF27B875)      // Mobile data, active connectivity, success indicators
    val HyperPurple = Color(0xFF9877E8)     // Dynamic accents, media and decorative elements
    val HyperOrange = Color(0xFFFF9E42)     // Warm highlights and visual accents
    val HyperRed = Color(0xFFE75C65)        // Alerts, recording indicators, notification badges
    val HyperYellow = Color(0xFFF2C34E)     // Battery warnings and attention indicators
    val HyperTeal = Color(0xFF26B9BD)       // Smart-device indicators and secondary accents
    val XiaomiOrange = Color(0xFFFF6900)    // Xiaomi branding, highlights and brand identity

    // Light and dark neutral colours
    val HyperWhite = Color(0xFFFFFFFF)                 // Light-mode cards/panels; dark-mode primary text/icons
    val HyperLightBackground = Color(0xFFFFFFFF)       // Light-mode root scaffold canvas (pure white)
    val HyperLightPaneBackground = Color(0xFFF6F7FA)   // Light-mode outer sheet/pane container behind white cards
    val HyperLightSurfaceElevated = Color(0xFFEEF1F6)  // Light-mode elevated chips, badges, and buttons
    val HyperLightInactiveSurface = Color(0xFFE1E5EE)  // Light-mode inactive switches and progress tracks
    val HyperDivider = Color(0xFFD5DBE6)               // Light-mode borders and hairline dividers
    val HyperLightSecondaryText = Color(0xFF565C6B)    // Light-mode secondary text & inactive icons (WCAG AA+)
    val HyperGray = Color(0xFF999999)                  // Legacy neutral muted gray (used on dark island capsule)
    val HyperDarkSurface = Color(0xFF26272B)           // Dark-mode cards and surfaces
    val HyperDarkBackground = Color(0xFF121214)        // Dark-mode root scaffold background
    val HyperBlack = Color(0xFF000000)                 // Light-mode primary text and icons

    // Adapted dark-mode neutral surfaces & dividers
    val HyperDarkPaneBackground = Color(0xFF1C1D21)
    val HyperDarkSurfaceElevated = Color(0xFF323338)
    val HyperDarkInactiveSurface = Color(0xFF3E4047)
    val HyperDarkDivider = Color(0xFF42444C)
    val HyperDarkSecondaryText = Color(0xFFABB1BD)     // Dark-mode secondary text & inactive icons (WCAG AA+)

    // Semantic container & readable on-container tones (Light)
    val LightBlueContainer = Color(0xFFE3EFFE)
    val LightOnBlueContainer = Color(0xFF0B3D82)
    val LightTealContainer = Color(0xFFE0F6F7)
    val LightOnTealContainer = Color(0xFF0A4D4F)
    val LightPurpleContainer = Color(0xFFEEE8FC)
    val LightOnPurpleContainer = Color(0xFF3B247A)
    val LightRedContainer = Color(0xFFFCE6E8)
    val LightOnRedContainer = Color(0xFF7D1D24)
    val LightGreenContainer = Color(0xFFE1F6EC)
    val LightOnGreenContainer = Color(0xFF0E5332)
    val LightYellowContainer = Color(0xFFFCF3DA)
    val LightOnYellowContainer = Color(0xFF6B4E00)
    val LightOrangeContainer = Color(0xFFFFEFE0)
    val LightOnOrangeContainer = Color(0xFF7A3E00)
    val LightBrandContainer = Color(0xFFFFE8D9)
    val LightOnBrandContainer = Color(0xFF8C3600)

    // Semantic container & readable on-container tones (Dark)
    val DarkBlueContainer = Color(0xFF18365C)
    val DarkOnBlueContainer = Color(0xFFD6E6FD)
    val DarkTealContainer = Color(0xFF134143)
    val DarkOnTealContainer = Color(0xFFCFF2F3)
    val DarkPurpleContainer = Color(0xFF362959)
    val DarkOnPurpleContainer = Color(0xFFE9E1FC)
    val DarkRedContainer = Color(0xFF542024)
    val DarkOnRedContainer = Color(0xFFFADCDF)
    val DarkGreenContainer = Color(0xFF14422D)
    val DarkOnGreenContainer = Color(0xFFC9F2DF)
    val DarkYellowContainer = Color(0xFF4B3B12)
    val DarkOnYellowContainer = Color(0xFFFAE6AD)
    val DarkOrangeContainer = Color(0xFF533110)
    val DarkOnOrangeContainer = Color(0xFFFFDFC0)
    val DarkBrandContainer = Color(0xFF572404)
    val DarkOnBrandContainer = Color(0xFFFFD6BA)

    // Always-dark HyperIsland capsule & preview stage tokens
    val IslandSurface = HyperBlack
    val IslandCard = HyperDarkSurface
    val IslandElevatedCard = HyperDarkSurfaceElevated
    val IslandTrack = HyperDarkInactiveSurface
    val IslandBorder = HyperDarkDivider
    val IslandPrimaryContent = HyperWhite
    val IslandSecondaryContent = HyperGray
}

@Immutable
data class HyperUiColors(
    val isDark: Boolean,
    // Core neutral hierarchy
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val divider: Color,
    val inactiveSurface: Color,
    val inactiveIcon: Color,
    // Primary semantic accents
    val blue: Color,
    val green: Color,
    val purple: Color,
    val orange: Color,
    val red: Color,
    val yellow: Color,
    val teal: Color,
    val xiaomiOrange: Color,
    // Semantic roles
    val connectivityWifi: Color,
    val connectivityBluetooth: Color,
    val connectivityMobileData: Color,
    val connectivityActive: Color,
    val success: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val media: Color,
    val decorative: Color,
    val warmHighlight: Color,
    val alert: Color,
    val alertContainer: Color,
    val onAlertContainer: Color,
    val recording: Color,
    val badge: Color,
    val batteryWarning: Color,
    val batteryWarningContainer: Color,
    val onBatteryWarningContainer: Color,
    val smartDevice: Color,
    val brand: Color,
    val brandContainer: Color,
    val onBrandContainer: Color,
    // HyperIsland capsule & dark studio canvas surface tokens
    val islandSurface: Color,
    val islandCard: Color,
    val islandElevatedCard: Color,
    val islandTrack: Color,
    val islandBorder: Color,
    val islandPrimaryContent: Color,
    val islandSecondaryContent: Color
)

val LightHyperUiColors = HyperUiColors(
    isDark = false,
    background = HyperColors.HyperLightBackground,
    surface = HyperColors.HyperWhite,
    surfaceElevated = HyperColors.HyperLightSurfaceElevated,
    primaryText = HyperColors.HyperBlack,
    secondaryText = HyperColors.HyperLightSecondaryText,
    divider = HyperColors.HyperDivider,
    inactiveSurface = HyperColors.HyperLightInactiveSurface,
    inactiveIcon = HyperColors.HyperLightSecondaryText,
    blue = HyperColors.HyperBlue,
    green = HyperColors.HyperGreen,
    purple = HyperColors.HyperPurple,
    orange = HyperColors.HyperOrange,
    red = HyperColors.HyperRed,
    yellow = HyperColors.HyperYellow,
    teal = HyperColors.HyperTeal,
    xiaomiOrange = HyperColors.XiaomiOrange,
    connectivityWifi = HyperColors.HyperBlue,
    connectivityBluetooth = HyperColors.HyperBlue,
    connectivityMobileData = HyperColors.HyperGreen,
    connectivityActive = HyperColors.HyperGreen,
    success = HyperColors.HyperGreen,
    successContainer = HyperColors.LightGreenContainer,
    onSuccessContainer = HyperColors.LightOnGreenContainer,
    media = HyperColors.HyperPurple,
    decorative = HyperColors.HyperPurple,
    warmHighlight = HyperColors.HyperOrange,
    alert = HyperColors.HyperRed,
    alertContainer = HyperColors.LightRedContainer,
    onAlertContainer = HyperColors.LightOnRedContainer,
    recording = HyperColors.HyperRed,
    badge = HyperColors.HyperRed,
    batteryWarning = HyperColors.HyperYellow,
    batteryWarningContainer = HyperColors.LightYellowContainer,
    onBatteryWarningContainer = HyperColors.LightOnYellowContainer,
    smartDevice = HyperColors.HyperTeal,
    brand = HyperColors.XiaomiOrange,
    brandContainer = HyperColors.LightBrandContainer,
    onBrandContainer = HyperColors.LightOnBrandContainer,
    islandSurface = HyperColors.IslandSurface,
    islandCard = HyperColors.IslandCard,
    islandElevatedCard = HyperColors.IslandElevatedCard,
    islandTrack = HyperColors.IslandTrack,
    islandBorder = HyperColors.IslandBorder,
    islandPrimaryContent = HyperColors.IslandPrimaryContent,
    islandSecondaryContent = HyperColors.IslandSecondaryContent
)

val DarkHyperUiColors = HyperUiColors(
    isDark = true,
    background = HyperColors.HyperDarkBackground,
    surface = HyperColors.HyperDarkSurface,
    surfaceElevated = HyperColors.HyperDarkSurfaceElevated,
    primaryText = HyperColors.HyperWhite,
    secondaryText = HyperColors.HyperDarkSecondaryText,
    divider = HyperColors.HyperDarkDivider,
    inactiveSurface = HyperColors.HyperDarkInactiveSurface,
    inactiveIcon = HyperColors.HyperDarkSecondaryText,
    blue = HyperColors.HyperBlue,
    green = HyperColors.HyperGreen,
    purple = HyperColors.HyperPurple,
    orange = HyperColors.HyperOrange,
    red = HyperColors.HyperRed,
    yellow = HyperColors.HyperYellow,
    teal = HyperColors.HyperTeal,
    xiaomiOrange = HyperColors.XiaomiOrange,
    connectivityWifi = HyperColors.HyperBlue,
    connectivityBluetooth = HyperColors.HyperBlue,
    connectivityMobileData = HyperColors.HyperGreen,
    connectivityActive = HyperColors.HyperGreen,
    success = HyperColors.HyperGreen,
    successContainer = HyperColors.DarkGreenContainer,
    onSuccessContainer = HyperColors.DarkOnGreenContainer,
    media = HyperColors.HyperPurple,
    decorative = HyperColors.HyperPurple,
    warmHighlight = HyperColors.HyperOrange,
    alert = HyperColors.HyperRed,
    alertContainer = HyperColors.DarkRedContainer,
    onAlertContainer = HyperColors.DarkOnRedContainer,
    recording = HyperColors.HyperRed,
    badge = HyperColors.HyperRed,
    batteryWarning = HyperColors.HyperYellow,
    batteryWarningContainer = HyperColors.DarkYellowContainer,
    onBatteryWarningContainer = HyperColors.DarkOnYellowContainer,
    smartDevice = HyperColors.HyperTeal,
    brand = HyperColors.XiaomiOrange,
    brandContainer = HyperColors.DarkBrandContainer,
    onBrandContainer = HyperColors.DarkOnBrandContainer,
    islandSurface = HyperColors.IslandSurface,
    islandCard = HyperColors.IslandCard,
    islandElevatedCard = HyperColors.IslandElevatedCard,
    islandTrack = HyperColors.IslandTrack,
    islandBorder = HyperColors.IslandBorder,
    islandPrimaryContent = HyperColors.IslandPrimaryContent,
    islandSecondaryContent = HyperColors.IslandSecondaryContent
)

val LocalHyperColors = staticCompositionLocalOf { LightHyperUiColors }
