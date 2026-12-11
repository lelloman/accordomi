package com.lelloman.accordomi.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.lelloman.accordomi.ui.theme.LocalAccordomiPalette

/** One bottom navigation entry: its route [id], visible [label] and [icon]. */
class NavDestination(
    val id: String,
    val label: String,
    val icon: @Composable () -> Unit,
)

/**
 * Material 3 bottom navigation on the tinted `navSurface` bar. The selected item has a `primary`
 * icon, an `onSurface` semibold label and an indicator in the workspace surface color; unselected
 * items use `onSurfaceVariant` with medium labels.
 */
@Composable
fun AccordomiBottomNavigation(
    destinations: List<NavDestination>,
    selectedId: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAccordomiPalette.current
    val colors = MaterialTheme.colorScheme
    // Material's default label color is `secondary`, a pale tonal fill in these palettes.
    val itemColors =
        NavigationBarItemDefaults.colors(
            selectedIconColor = colors.primary,
            selectedTextColor = colors.onSurface,
            indicatorColor = palette.surface,
            unselectedIconColor = colors.onSurfaceVariant,
            unselectedTextColor = colors.onSurfaceVariant,
        )
    NavigationBar(modifier = modifier, containerColor = palette.navSurface, contentColor = colors.onSurface) {
        destinations.forEach { item ->
            val selected = item.id == selectedId
            NavigationBarItem(
                selected = selected,
                colors = itemColors,
                onClick = { onNavigate(item.id) },
                icon = item.icon,
                label = { Text(item.label, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium) },
            )
        }
    }
}
