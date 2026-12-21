package com.nationaldaytracker.app.ui.theme

import androidx.compose.ui.graphics.Color
import com.nationaldaytracker.app.data.model.DayCategory

// Material 3 Expressive vibrant tonal palette (tone-30 saturated on-container text on tone-90 containers)
val TerracottaPrimary = Color(0xFFB83B1B)
val OnTerracotta = Color(0xFFFFFFFF)
val TerracottaContainer = Color(0xFFFFDAD1)
val OnTerracottaContainer = Color(0xFF7D240B) // M3E tone-30 saturated on-container

val IndigoSecondary = Color(0xFF334785)
val OnIndigo = Color(0xFFFFFFFF)
val IndigoContainer = Color(0xFFDCE1FF)
val OnIndigoContainer = Color(0xFF1F326B) // M3E tone-30

val MarigoldTertiary = Color(0xFF965500)
val OnMarigold = Color(0xFFFFFFFF)
val MarigoldContainer = Color(0xFFFFDDBB)
val OnMarigoldContainer = Color(0xFF6B3B00) // M3E tone-30

// Complete M3 Surface Container tonal hierarchy (Light)
val LightBackground = Color(0xFFFFF8F5)
val LightOnBackground = Color(0xFF231916)
val LightSurface = Color(0xFFFFF8F5)
val LightSurfaceContainerLowest = Color(0xFFFFFFFF)
val LightSurfaceContainerLow = Color(0xFFFFF0EB)
val LightSurfaceContainer = Color(0xFFFAE8E1)
val LightSurfaceContainerHigh = Color(0xFFF4E1D9)
val LightSurfaceContainerHighest = Color(0xFFEEDAD1)
val LightSurfaceVariant = Color(0xFFF5DDD5)
val LightOnSurfaceVariant = Color(0xFF53433E)
val LightOutline = Color(0xFF85736D)
val LightOutlineVariant = Color(0xFFD8C2BA)

// Dark theme tokens
val DarkTerracottaPrimary = Color(0xFFFFB5A0)
val DarkOnTerracotta = Color(0xFF601905)
val DarkTerracottaContainer = Color(0xFF8E2A0F)
val DarkOnTerracottaContainer = Color(0xFFFFDAD1)

val DarkIndigoSecondary = Color(0xFFB7C4FF)
val DarkOnIndigo = Color(0xFF0A205C)
val DarkIndigoContainer = Color(0xFF263A77)
val DarkOnIndigoContainer = Color(0xFFDCE1FF)

val DarkMarigoldTertiary = Color(0xFFFFB86B)
val DarkOnMarigold = Color(0xFF512B00)
val DarkMarigoldContainer = Color(0xFF744000)
val DarkOnMarigoldContainer = Color(0xFFFFDDBB)

// Complete M3 Surface Container tonal hierarchy (Dark)
val DarkBackground = Color(0xFF191210)
val DarkOnBackground = Color(0xFFF1DFD9)
val DarkSurface = Color(0xFF191210)
val DarkSurfaceContainerLowest = Color(0xFF140D0B)
val DarkSurfaceContainerLow = Color(0xFF221A17)
val DarkSurfaceContainer = Color(0xFF261E1B)
val DarkSurfaceContainerHigh = Color(0xFF312825)
val DarkSurfaceContainerHighest = Color(0xFF3C322F)
val DarkSurfaceVariant = Color(0xFF423530)
val DarkOnSurfaceVariant = Color(0xFFD8C2BA)
val DarkOutline = Color(0xFFA08D86)
val DarkOutlineVariant = Color(0xFF53433E)

val CelebratedGreen = Color(0xFF16804F)
val CelebratedGreenContainer = Color(0xFFC9F2DD)
val DarkCelebratedGreen = Color(0xFF7CE0AE)
val DarkCelebratedGreenContainer = Color(0xFF0D5231)

fun DayCategory.accentColor(): Color = when (this) {
    DayCategory.FOOD_AND_DRINK -> Color(0xFFD94F2A)
    DayCategory.FUN_AND_QUIRKY -> Color(0xFF8C3DB5)
    DayCategory.NATURE_AND_ANIMALS -> Color(0xFF1E8E5A)
    DayCategory.ARTS_AND_CULTURE -> Color(0xFF335BBF)
    DayCategory.HEALTH_AND_WELLNESS -> Color(0xFF00837B)
    DayCategory.COMMUNITY_AND_HERITAGE -> Color(0xFFB86E08)
    DayCategory.FAITH_AND_TRADITION -> Color(0xFF6A4C93)
    DayCategory.CUSTOM -> Color(0xFFC22563)
}

fun com.nationaldaytracker.app.data.model.ObservanceType.accentColor(): Color = when (this) {
    com.nationaldaytracker.app.data.model.ObservanceType.PUBLIC_HOLIDAY -> Color(0xFF1E4E8C)
    com.nationaldaytracker.app.data.model.ObservanceType.RELIGIOUS_OBSERVANCE -> Color(0xFF6A4C93)
    com.nationaldaytracker.app.data.model.ObservanceType.SPONSORED_DAY -> Color(0xFFB83B1B)
    com.nationaldaytracker.app.data.model.ObservanceType.CULTURAL_AND_FUN -> Color(0xFF1E8E5A)
}
