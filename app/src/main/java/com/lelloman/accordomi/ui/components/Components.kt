package com.lelloman.accordomi.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lelloman.accordomi.ui.theme.AccordomiDimensions
import com.lelloman.accordomi.ui.theme.LocalAccordomiPalette
import com.lelloman.accordomi.ui.theme.StatusTone

/**
 * The primary action: a Material filled button with the 4 dp control radius instead of Material's
 * pill. Its visual height is at least [AccordomiDimensions.controlHeight] (40 dp); Material keeps
 * the 48 dp touch target.
 */
@Composable
fun AccordomiButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    Button(
        onClick,
        modifier.heightIn(min = AccordomiDimensions.controlHeight),
        enabled = enabled,
        shape = MaterialTheme.shapes.small,
        content = content,
    )
}

/** Secondary action with the same geometry and target size as [AccordomiButton]. */
@Composable
fun AccordomiOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) {
    OutlinedButton(
        onClick,
        modifier.heightIn(min = AccordomiDimensions.controlHeight),
        enabled = enabled,
        shape = MaterialTheme.shapes.small,
        contentPadding = contentPadding,
        content = content,
    )
}

/** Quiet action with the same geometry and target size as [AccordomiButton]. */
@Composable
fun AccordomiTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    TextButton(
        onClick,
        modifier.heightIn(min = AccordomiDimensions.controlHeight),
        enabled = enabled,
        shape = MaterialTheme.shapes.small,
        content = content,
    )
}

/** A Material filter chip with the 4 dp control radius. */
@Composable
fun AccordomiFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    FilterChip(
        selected,
        onClick,
        label,
        modifier,
        enabled = enabled,
        leadingIcon = leadingIcon,
        shape = MaterialTheme.shapes.small,
    )
}

/** A Material outlined text field with the 4 dp control radius, single-line by default. */
@Composable
fun AccordomiTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isError: Boolean = false,
    supportingText: (@Composable () -> Unit)? = null,
    singleLine: Boolean = true,
    suffix: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    OutlinedTextField(
        value,
        onValueChange,
        modifier,
        enabled = enabled,
        label = label,
        isError = isError,
        supportingText = supportingText,
        singleLine = singleLine,
        shape = MaterialTheme.shapes.small,
        suffix = suffix,
        keyboardOptions = keyboardOptions,
    )
}

/**
 * An inline status notice: the tone's container fill, readable foreground and 1 dp border, 4 dp
 * corners, a titleSmall [title] and optional [content] below it. It is a live region, assertive
 * for [StatusTone.Error] and polite otherwise.
 */
@Composable
fun Notice(
    title: String,
    modifier: Modifier = Modifier,
    tone: StatusTone = StatusTone.Info,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    val colors = LocalAccordomiPalette.current.status(tone)
    Surface(
        modifier.semantics {
            liveRegion = if (tone == StatusTone.Error) LiveRegionMode.Assertive else LiveRegionMode.Polite
        },
        shape = MaterialTheme.shapes.extraSmall,
        color = colors.container,
        contentColor = colors.onContainer,
        border = BorderStroke(1.dp, colors.border),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            content()
        }
    }
}

/**
 * A centred state message (permission needed, failure, completion): an optional [icon] tinted
 * `primary`, or an [illustration] in its place, then the title, the description and [action].
 */
@Composable
fun StateMessage(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit = {},
    action: @Composable () -> Unit = {},
    illustration: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (illustration != null) {
            illustration()
        } else {
            CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.primary) { icon() }
        }
        Text(title, style = MaterialTheme.typography.titleLarge)
        Text(
            description,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        action()
    }
}

/**
 * An open section: a strong 2 dp rule in the text color, a titleLarge heading and the content
 * below it, spaced 24 dp apart.
 */
@Composable
fun Section(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        HorizontalDivider(thickness = AccordomiDimensions.ruleWidth, color = LocalAccordomiPalette.current.rule)
        Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
        Column(verticalArrangement = Arrangement.spacedBy(24.dp), content = content)
    }
}

/** Decorative palette preview; the accompanying choice supplies its accessible name. */
@Composable
fun PaletteSwatch(
    colors: List<Color>,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .size(width = 26.dp, height = 18.dp)
            .clip(MaterialTheme.shapes.extraSmall)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.extraSmall)
            .clearAndSetSemantics {},
    ) {
        colors.forEach { color -> Spacer(Modifier.weight(1f).fillMaxHeight().background(color)) }
    }
}

/**
 * Non-interactive segmented progress for a finite sequence: [completed] segments in `primary`, the
 * [current] one in `secondary`, the rest in `outlineVariant`. Exposes range progress semantics.
 */
@Composable
fun StepProgress(
    completed: Int,
    total: Int,
    modifier: Modifier = Modifier,
    current: Int? = null,
) {
    require(total > 0) { "total must be positive" }
    val count = completed.coerceIn(0, total)
    Row(
        modifier.fillMaxWidth().semantics {
            progressBarRangeInfo =
                ProgressBarRangeInfo(count.toFloat(), 0f..total.toFloat(), (total - 1).coerceAtLeast(0))
        },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        repeat(total) { index ->
            Spacer(
                Modifier
                    .weight(1f)
                    .height(5.dp)
                    .clip(MaterialTheme.shapes.extraSmall)
                    .background(
                        when {
                            index < count -> MaterialTheme.colorScheme.primary
                            index == current -> MaterialTheme.colorScheme.secondary
                            else -> MaterialTheme.colorScheme.outlineVariant
                        },
                    ),
            )
        }
    }
}
