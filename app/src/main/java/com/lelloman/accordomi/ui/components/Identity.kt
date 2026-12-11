package com.lelloman.accordomi.ui.components

import android.provider.Settings
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.lelloman.accordomi.ui.theme.AccordomiDimensions
import com.lelloman.accordomi.ui.theme.LocalAccordomiPalette
import kotlin.math.PI
import kotlin.math.sin

/*
 * The soft hexagon frames the product mark and draws the illustration and loader cells; controls
 * stay rectangular. Every use scales the same 40 × 40 flat-top silhouette.
 */

/** The soft hexagon in its 40 × 40 coordinate system. */
private const val SoftHexagonPath =
    "M7.7 6.14 Q10 2 14.6 2 L25.4 2 Q30 2 32.3 6.14 L37.7 15.86 Q40 20 37.7 24.14 " +
        "L32.3 33.86 Q30 38 25.4 38 L14.6 38 Q10 38 7.7 33.86 L2.3 24.14 Q0 20 2.3 15.86 Z"

/** A fresh copy of the soft hexagon path in 40 × 40 units; callers transform it. */
private fun softHexagonPath(): Path = PathParser().parsePathString(SoftHexagonPath).toPath()

/** The soft hexagon scaled to the bounds it fills. */
val SoftHexagonShape: Shape =
    object : Shape {
        override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
            val path = softHexagonPath()
            path.transform(Matrix().apply { scale(size.width / 40f, size.height / 40f) })
            return Outline.Generic(path)
        }
    }

/**
 * The product symbol framed in a soft hexagon filled with `primary`; [content] (the symbol) is
 * centred in a box 75% of [size] and inherits `onPrimary` as its content color. Decorative: the
 * app name beside it carries the meaning.
 */
@Composable
fun ProductMark(
    modifier: Modifier = Modifier,
    size: Dp = AccordomiDimensions.markSize,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier.size(size).background(colors.primary, SoftHexagonShape),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides colors.onPrimary) {
            Box(Modifier.size(size * 0.75f), contentAlignment = Alignment.Center, content = content)
        }
    }
}

private class HoneycombCell(val x: Float, val y: Float, val tone: Int)

// A seven-cell flower of flat-top cells (centre spacing 30 × 18 path units).
private val honeycomb =
    listOf(
        HoneycombCell(0f, 0f, 3),
        HoneycombCell(0f, -36f, 1),
        HoneycombCell(30f, -18f, 2),
        HoneycombCell(30f, 18f, 1),
        HoneycombCell(0f, 36f, 2),
        HoneycombCell(-30f, 18f, 1),
        HoneycombCell(-30f, -18f, 2),
    )

private const val IllustrationViewWidth = 116f
private const val IllustrationViewHeight = 148f
private const val CellScale = 0.9f
private const val MissingCell = 3

/**
 * A decorative honeycomb for failure states: seven cells in the `iconLight`, `iconMedium` and
 * `iconStrong` tones with one cell left as a dashed `borderControl` slot and its cell dropped,
 * rotated, below the cluster. It has no semantics; the state's title and description carry the
 * meaning. Pass it to [StateMessage]'s illustration.
 */
@Composable
fun ErrorIllustration(
    modifier: Modifier = Modifier,
    width: Dp = AccordomiDimensions.illustrationWidth,
) {
    val palette = LocalAccordomiPalette.current
    val tones = listOf(palette.iconLight, palette.iconMedium, palette.iconStrong)
    val slot = palette.borderControl
    val hexagon = remember { softHexagonPath() }
    Canvas(modifier.width(width).aspectRatio(IllustrationViewWidth / IllustrationViewHeight)) {
        val scale = size.width / IllustrationViewWidth
        withTransform({
            scale(scale, scale, Offset.Zero)
            translate(56f, 58f)
        }) {
            val unit = 1f / (scale * CellScale)
            honeycomb.forEachIndexed { index, cell ->
                if (index == MissingCell) {
                    drawCell(hexagon, cell.x, cell.y) {
                        drawPath(
                            hexagon,
                            slot,
                            style =
                                Stroke(
                                    width = 1.5.dp.toPx() * unit,
                                    pathEffect =
                                        PathEffect.dashPathEffect(
                                            floatArrayOf(4.dp.toPx() * unit, 3.dp.toPx() * unit),
                                        ),
                                ),
                        )
                    }
                } else {
                    drawCell(hexagon, cell.x, cell.y) { drawPath(hexagon, tones[cell.tone - 1]) }
                }
            }
            drawCell(hexagon, 40f, 66f, rotation = 22f) { drawPath(hexagon, tones[1]) }
        }
    }
}

private fun DrawScope.drawCell(
    hexagon: Path,
    x: Float,
    y: Float,
    rotation: Float = 0f,
    draw: DrawScope.() -> Unit,
) {
    withTransform({
        translate(x, y)
        rotate(rotation, Offset.Zero)
        scale(CellScale, CellScale, Offset.Zero)
        translate(-20f, -20f)
    }) { draw() }
}

/**
 * Whether the system asks for reduced motion: Android has no dedicated setting, so this reads the
 * "Animator duration scale" (`Settings.Global.ANIMATOR_DURATION_SCALE`) and treats 0 ("Animation
 * off", also set by "Remove animations") as reduced motion. It is read once per composition of
 * the caller.
 */
@Composable
private fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}

/** One full lift-and-return cycle of the loader, in milliseconds. */
private const val LoaderCycleMillis = 900

/**
 * An indeterminate loader: three [AccordomiDimensions.loaderCell] hexagons in the `iconStrong`,
 * `iconMedium` and `iconLight` tones lift and return one after another over a 900 ms cycle,
 * followed by the visible [label] (for example "Listening…"). The row is a polite live region
 * with indeterminate progress semantics. With [reduceMotion] (default: the system animator
 * duration scale is 0) it shows the static pose.
 */
@Composable
fun HexagonLoader(
    label: String,
    modifier: Modifier = Modifier,
    reduceMotion: Boolean = rememberReducedMotion(),
) {
    val palette = LocalAccordomiPalette.current
    val tones = listOf(palette.iconStrong, palette.iconMedium, palette.iconLight)
    Row(
        modifier.semantics(mergeDescendants = true) {
            liveRegion = LiveRegionMode.Polite
            progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
        },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (reduceMotion) {
            LoaderCells(tones) { 0f }
        } else {
            val cycle by rememberInfiniteTransition(label = "Loader").animateFloat(
                0f,
                1f,
                infiniteRepeatable(tween(LoaderCycleMillis, easing = LinearEasing), RepeatMode.Restart),
                label = "Loader cycle",
            )
            LoaderCells(tones) { cycle }
        }
        Text(label, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
    }
}

@Composable
private fun LoaderCells(tones: List<Color>, cycle: () -> Float) {
    Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.clearAndSetSemantics {}) {
        tones.forEachIndexed { index, tone ->
            Box(
                Modifier
                    .size(AccordomiDimensions.loaderCell)
                    .graphicsLayer {
                        translationY = -loaderLift(cycle(), index) * (AccordomiDimensions.loaderCell / 3).toPx()
                    }.background(tone, SoftHexagonShape),
            )
        }
    }
}

/**
 * Lift (0..1) of cell [index] at [cycle] (0..1): each cell rises and returns during its own third
 * of the cycle, a third later than the previous one, and rests for the remaining two thirds.
 */
private fun loaderLift(cycle: Float, index: Int): Float {
    val phase = ((cycle - index / 3f) % 1f + 1f) % 1f
    return if (phase < 1f / 3f) sin(phase * 3f * PI.toFloat()) else 0f
}
