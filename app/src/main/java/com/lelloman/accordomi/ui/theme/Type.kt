package com.lelloman.accordomi.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.lelloman.accordomi.R

/**
 * Inter, bundled as static Regular, Medium, SemiBold and Bold faces (`res/font/`, license in
 * `assets/licenses/Inter-OFL.txt`) so text renders the same offline and on every API level.
 */
val InterFontFamily =
    FontFamily(
        Font(R.font.inter_regular, FontWeight.Normal),
        Font(R.font.inter_medium, FontWeight.Medium),
        Font(R.font.inter_semibold, FontWeight.SemiBold),
        Font(R.font.inter_bold, FontWeight.Bold),
    )

private fun inter(size: Int, height: Int, weight: FontWeight = FontWeight.Normal) =
    TextStyle(fontFamily = InterFontFamily, fontSize = size.sp, lineHeight = height.sp, fontWeight = weight)

/**
 * The Material type roles, all in Inter. Display styles and labelSmall keep Material 3 metrics;
 * titleLarge (20/28 semibold) heads sections and the app header, bodyLarge (16/24) carries copy.
 */
val AccordomiTypography =
    Typography(
        displayLarge = inter(57, 64),
        displayMedium = inter(45, 52),
        displaySmall = inter(36, 44),
        headlineLarge = inter(24, 32, FontWeight.SemiBold),
        headlineMedium = inter(20, 28, FontWeight.SemiBold),
        headlineSmall = inter(18, 28, FontWeight.SemiBold),
        titleLarge = inter(20, 28, FontWeight.SemiBold),
        titleMedium = inter(16, 24, FontWeight.SemiBold),
        titleSmall = inter(14, 20, FontWeight.SemiBold),
        bodyLarge = inter(16, 24),
        bodyMedium = inter(14, 20),
        bodySmall = inter(12, 16),
        labelLarge = inter(14, 20, FontWeight.Medium),
        labelMedium = inter(12, 16, FontWeight.Medium),
        labelSmall = inter(11, 16, FontWeight.Medium),
    )

private const val TabularFigures = "tnum"

private val CaptionMetrics =
    inter(12, 16).copy(letterSpacing = 0.em, fontFeatureSettings = TabularFigures)

/**
 * The app's explicit text styles on top of [AccordomiTypography]. Everything else uses the
 * Material roles (titleLarge for section headings, bodyLarge for copy). Readouts use tabular
 * figures so digits do not jump while the pitch changes.
 */
object AccordomiTextStyles {
    /** Captions and metadata: Inter 12/16, tabular figures, in the palette's secondary text color. */
    val caption: TextStyle
        @Composable @ReadOnlyComposable
        get() = CaptionMetrics.copy(color = LocalAccordomiPalette.current.textSecondary)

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
