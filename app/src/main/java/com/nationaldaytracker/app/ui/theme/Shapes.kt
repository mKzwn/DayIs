package com.nationaldaytracker.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.Shapes
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.nationaldaytracker.app.data.model.DayCategory

val AppExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

/**
 * Maps each National Day category to a distinctive Material 3 Expressive decorative polygon shape.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DayCategory.expressiveBadgeShape(): Shape = when (this) {
    DayCategory.FOOD_AND_DRINK -> MaterialShapes.Cookie9Sided.toShape()
    DayCategory.FUN_AND_QUIRKY -> MaterialShapes.SoftBurst.toShape()
    DayCategory.NATURE_AND_ANIMALS -> MaterialShapes.Clover4Leaf.toShape()
    DayCategory.ARTS_AND_CULTURE -> MaterialShapes.Sunny.toShape()
    DayCategory.HEALTH_AND_WELLNESS -> MaterialShapes.Pill.toShape()
    DayCategory.COMMUNITY_AND_HERITAGE -> MaterialShapes.Cookie6Sided.toShape()
    DayCategory.FAITH_AND_TRADITION -> MaterialShapes.Arch.toShape()
    DayCategory.CUSTOM -> MaterialShapes.Flower.toShape()
}
