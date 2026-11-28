package com.lelloman.accordomi.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lelloman.lellodesign.LocalLelloPalette

enum class StatusTone { Neutral, Success, Warning, Error, Info }

/**
 * LelloDesign's soft status pill (Compose has no packaged badge yet, see platform parity): a fully
 * rounded container fill, 12/20 medium text and a 6 dp dot in the tone's border color, no outline.
 */
@Composable
fun StatusPill(
    text: String,
    tone: StatusTone,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLelloPalette.current
    val (container, content, dot) = when (tone) {
        StatusTone.Neutral -> Triple(palette["neutral"], palette["on-neutral"], palette["border-control"])
        else -> {
            val key = tone.name.lowercase()
            Triple(palette["$key-container"], palette["on-$key-container"], palette["$key-border"])
        }
    }
    Surface(modifier, shape = CircleShape, color = container, contentColor = content) {
        Row(
            Modifier.heightIn(min = 20.dp).padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Spacer(Modifier.size(6.dp).background(dot, CircleShape))
            Text(text, style = MaterialTheme.typography.labelMedium.copy(lineHeight = 20.sp))
        }
    }
}
