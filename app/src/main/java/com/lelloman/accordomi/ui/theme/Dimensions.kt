package com.lelloman.accordomi.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/** Layout sizes of the Accordomi interface. */
object AccordomiDimensions {
    /** Corner radius of small fills such as notices, swatches and progress segments. */
    val radiusSmall = 4.dp

    /** Corner radius of buttons, chips and text fields. */
    val radiusControl = 4.dp

    /** Corner radius of panels. */
    val radiusPanel = 8.dp

    /** Corner radius of dialogs and sheets. */
    val radiusDialog = 8.dp

    /** Minimum visual height of buttons; Material keeps the 48 dp touch target. */
    val controlHeight = 40.dp

    /** Minimum height of a data row, such as a saved piano profile. */
    val dataRowHeight = 48.dp

    /** Thickness of the strong rule above a [com.lelloman.accordomi.ui.components.Section]. */
    val ruleWidth = 2.dp

    /** The product mark in the app header. */
    val markSize = 28.dp

    /** One hexagon of the listening loader. */
    val loaderCell = 12.dp

    /** Width of a state illustration. */
    val illustrationWidth = 112.dp

    /** Minimum height of the app header row. */
    val headerHeight = 64.dp

    /** Horizontal page gutter. */
    val gutter = 16.dp
}

/** Material shape roles: 4 dp for small fills and controls, 8 dp for panels and dialogs. */
val AccordomiShapes =
    Shapes(
        extraSmall = RoundedCornerShape(AccordomiDimensions.radiusSmall),
        small = RoundedCornerShape(AccordomiDimensions.radiusControl),
        medium = RoundedCornerShape(AccordomiDimensions.radiusPanel),
        large = RoundedCornerShape(AccordomiDimensions.radiusDialog),
        extraLarge = RoundedCornerShape(AccordomiDimensions.radiusDialog),
    )
