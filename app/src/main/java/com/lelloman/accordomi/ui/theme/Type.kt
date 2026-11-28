package com.lelloman.accordomi.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * The product-specific readout styles, built on LelloDesign's Inter typography. Everything else uses
 * the Material roles bound by `LelloTheme` (titleLarge for section headings, bodyLarge for copy,
 * LelloTextStyles.caption for metadata). Readouts use tabular figures so digits do not jump while
 * the pitch changes.
 */
object AccordomiTextStyles {
    private const val TabularFigures = "tnum"

    /** The detected or selected note name: the one large figure on a tuning screen. */
    val note: TextStyle
        @Composable @ReadOnlyComposable
        get() = MaterialTheme.typography.displayLarge.copy(
            fontSize = 72.sp,
            lineHeight = 80.sp,
            fontWeight = FontWeight.SemiBold,
            fontFeatureSettings = TabularFigures,
        )

    /** The main numeric reading under the note, such as the cents offset. */
    val reading: TextStyle
        @Composable @ReadOnlyComposable
        get() = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = TabularFigures)

    /** Secondary numeric values such as frequencies. */
    val value: TextStyle
        @Composable @ReadOnlyComposable
        get() = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = TabularFigures)

    /** Numbers inside running text and data rows. */
    val data: TextStyle
        @Composable @ReadOnlyComposable
        get() = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = TabularFigures)

    /** Scale labels on meters (−20, 0, +20). */
    val scale: TextStyle
        @Composable @ReadOnlyComposable
        get() = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = TabularFigures)
}
