package com.lelloman.accordomi.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lelloman.accordomi.ui.theme.LocalAccordomiPalette
import com.lelloman.accordomi.ui.theme.StatusTone

/**
 * A soft status pill: a fully rounded fill in the tone's container color, 12/20 medium text and a
 * 6 dp dot in the tone's border color, with no outline.
 */
@Composable
fun StatusPill(
    text: String,
    tone: StatusTone,
    modifier: Modifier = Modifier,
) {
    val colors = LocalAccordomiPalette.current.status(tone)
    Surface(modifier, shape = CircleShape, color = colors.container, contentColor = colors.onContainer) {
        Row(
            Modifier.heightIn(min = 20.dp).padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Spacer(Modifier.size(6.dp).background(colors.border, CircleShape))
            Text(text, style = MaterialTheme.typography.labelMedium.copy(lineHeight = 20.sp))
        }
    }
}
