package com.aakash.Xiaomihyperisland.ui.screens.translators

import androidx.compose.ui.graphics.vector.ImageVector
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons

data class TranslatorIconOption(
    val id: String,
    val label: String,
    val icon: ImageVector
)

val TRANSLATOR_OUTLINED_ICONS = listOf(
    TranslatorIconOption("AutoAwesome", "Magic", HyperIcons.SmartSpark),
    TranslatorIconOption("MusicNote", "Music", HyperIcons.MusicNote),
    TranslatorIconOption("Navigation", "Navigation", HyperIcons.NavigationArrow),
    TranslatorIconOption("DirectionsCar", "Rideshare", HyperIcons.Car),
    TranslatorIconOption("LocalShipping", "Delivery", HyperIcons.DeliveryBox),
    TranslatorIconOption("Chat", "Chat", HyperIcons.MessageChat),
    TranslatorIconOption("Timer", "Timer", HyperIcons.TimerWatch),
    TranslatorIconOption("Download", "Download", HyperIcons.Download),
    TranslatorIconOption("SportsScore", "Sports", HyperIcons.Flag),
    TranslatorIconOption("Notifications", "Alerts", HyperIcons.Notifications),
    TranslatorIconOption("Call", "Phone", HyperIcons.CallPhone),
    TranslatorIconOption("Flight", "Flights", HyperIcons.Flight),
    TranslatorIconOption("Train", "Transit", HyperIcons.TransitTrain),
    TranslatorIconOption("ShoppingBag", "Shopping", HyperIcons.ShoppingBag),
    TranslatorIconOption("Favorite", "Health", HyperIcons.Heart),
    TranslatorIconOption("Star", "Star", HyperIcons.Star),
    TranslatorIconOption("Lightbulb", "Utilities", HyperIcons.Lightbulb),
    TranslatorIconOption("Code", "Developer", HyperIcons.CodeBraces),
    TranslatorIconOption("Extension", "Extension", HyperIcons.ExtensionPuzzle),
    TranslatorIconOption("Widgets", "Widgets", HyperIcons.WidgetBlocks),
    TranslatorIconOption("Speed", "Performance", HyperIcons.SpeedGauge),
    TranslatorIconOption("Apps", "Apps", HyperIcons.AppsGrid),
    TranslatorIconOption("Public", "Global", HyperIcons.Globe),
    TranslatorIconOption("Category", "Category", HyperIcons.CategoryGrid)
)

fun getTranslatorOutlinedIcon(iconName: String?): ImageVector {
    return TRANSLATOR_OUTLINED_ICONS.firstOrNull { it.id.equals(iconName, ignoreCase = true) }?.icon
        ?: HyperIcons.SmartSpark
}
