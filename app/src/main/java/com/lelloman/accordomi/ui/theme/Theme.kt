package com.lelloman.accordomi.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalTonalElevationEnabled
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.lelloman.accordomi.domain.settings.BuiltInTheme
import com.lelloman.accordomi.domain.settings.ThemeId
import com.lelloman.accordomi.domain.settings.ThemePalette
import com.lelloman.accordomi.domain.settings.androidTheme
import com.lelloman.accordomi.domain.settings.resolvePalette

@Immutable
data class AccordomiColors(
    val inTune: Color,
    val offPitch: Color,
    val pianoWhite: Color,
    val pianoBlack: Color,
)

private val LocalAccordomiColors = staticCompositionLocalOf {
    AccordomiColors(
        inTune = Color.Unspecified,
        offPitch = Color.Unspecified,
        pianoWhite = Color.Unspecified,
        pianoBlack = Color.Unspecified,
    )
}

val MaterialTheme.accordomiColors: AccordomiColors
    @Composable
    @ReadOnlyComposable
    get() = LocalAccordomiColors.current

@Composable
fun AccordomiTheme(
    selectedThemeId: ThemeId = BuiltInTheme.System.id,
    systemDark: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val selectedTheme = selectedThemeId.androidTheme()
    val palette = selectedTheme.resolvePalette(systemDark)
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !palette.isDark
                isAppearanceLightNavigationBars = !palette.isDark
            }
        }
    }
    val colors = AccordomiPalette.forAppearance(palette.isDark)
    val colorScheme = remember(colors) { colors.materialColorScheme() }
    CompositionLocalProvider(
        LocalAccordomiPalette provides colors,
        LocalAccordomiColors provides palette.toAccordomiColors(colors),
        LocalTonalElevationEnabled provides false,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AccordomiTypography,
            shapes = AccordomiShapes,
            content = content,
        )
    }
}

// Tuning markers use the interface's status roles so they follow the light and dark palettes; the
// piano keys remain product artwork from the selected theme.
private fun ThemePalette.toAccordomiColors(colors: AccordomiPalette) = AccordomiColors(
    inTune = colors.success,
    offPitch = colors.warning,
    pianoWhite = Color(pianoWhite),
    pianoBlack = Color(pianoBlack),
)
