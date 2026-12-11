package com.lelloman.accordomi.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Status tones shared by [com.lelloman.accordomi.ui.components.StatusPill] and notices. */
enum class StatusTone { Neutral, Success, Warning, Error, Info }

/** Container fill, readable foreground and edge (border or dot) of one [StatusTone]. */
@Immutable
class StatusColors(val container: Color, val onContainer: Color, val border: Color)

/**
 * Accordomi's semantic interface colors: a green light and a green dark palette. Every selectable
 * theme maps to one of the two through its `isDark` flag; the material color scheme is derived in
 * [materialColorScheme], and the remaining roles (navigation shell, status tones, illustration
 * tones) are read through [LocalAccordomiPalette].
 */
@Immutable
class AccordomiPalette(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceRaised: Color,
    val surfaceSunken: Color,
    val surfacePressed: Color,
    /** Fill of the bottom navigation bar. */
    val navSurface: Color,
    val text: Color,
    val textSecondary: Color,
    val surfaceInverse: Color,
    val textInverse: Color,
    val borderSubtle: Color,
    val borderControl: Color,
    val scrim: Color,
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val tertiary: Color,
    val onTertiary: Color,
    val tertiaryContainer: Color,
    val onTertiaryContainer: Color,
    val errorSolid: Color,
    val onErrorSolid: Color,
    val iconLight: Color,
    val iconMedium: Color,
    val iconStrong: Color,
    /** Foreground of a positive status, such as the in-tune marker. */
    val success: Color,
    /** Foreground of a cautionary status, such as the off-pitch marker. */
    val warning: Color,
    val neutralStatus: StatusColors,
    val successStatus: StatusColors,
    val warningStatus: StatusColors,
    val errorStatus: StatusColors,
    val infoStatus: StatusColors,
) {
    /** The strong structural rule above sections; the header hairline leans toward it. */
    val rule: Color get() = text

    fun status(tone: StatusTone): StatusColors = when (tone) {
        StatusTone.Neutral -> neutralStatus
        StatusTone.Success -> successStatus
        StatusTone.Warning -> warningStatus
        StatusTone.Error -> errorStatus
        StatusTone.Info -> infoStatus
    }

    companion object {
        fun forAppearance(dark: Boolean): AccordomiPalette = if (dark) Dark else Light

        val Light = AccordomiPalette(
            isDark = false,
            background = Color(0xFFF9FAF9),
            surface = Color(0xFFFFFFFF),
            surfaceRaised = Color(0xFFFFFFFF),
            surfaceSunken = Color(0xFFF2F5F3),
            surfacePressed = Color(0xFFE5E8E6),
            navSurface = Color(0xFFE7FEEE),
            text = Color(0xFF111827),
            textSecondary = Color(0xFF3D423F),
            surfaceInverse = Color(0xFF141A17),
            textInverse = Color(0xFFF9FAF9),
            borderSubtle = Color(0xFFE5E8E6),
            borderControl = Color(0xFF6F7370),
            scrim = Color(0x99000000),
            primary = Color(0xFF006C45),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFDCFCE7),
            onPrimaryContainer = Color(0xFF003822),
            secondary = Color(0xFFB9FFD2),
            onSecondary = Color(0xFF002113),
            secondaryContainer = Color(0xFFDCFCE7),
            onSecondaryContainer = Color(0xFF002113),
            tertiary = Color(0xFFB9FFD2),
            onTertiary = Color(0xFF002113),
            tertiaryContainer = Color(0xFFF0FFF5),
            onTertiaryContainer = Color(0xFF002113),
            errorSolid = Color(0xFFB91C1C),
            onErrorSolid = Color(0xFFFFFFFF),
            iconLight = Color(0xFFB9FFD2),
            iconMedium = Color(0xFF3DDC84),
            iconStrong = Color(0xFF006C45),
            success = Color(0xFF166534),
            warning = Color(0xFF92400E),
            neutralStatus = StatusColors(Color(0xFFF2F5F3), Color(0xFF141A17), Color(0xFF6F7370)),
            successStatus = StatusColors(Color(0xFFF0FDF4), Color(0xFF14532D), Color(0xFF15803D)),
            warningStatus = StatusColors(Color(0xFFFFFBEB), Color(0xFF78350F), Color(0xFFB45309)),
            errorStatus = StatusColors(Color(0xFFFEF2F2), Color(0xFF7F1D1D), Color(0xFFB91C1C)),
            infoStatus = StatusColors(Color(0xFFEFF6FF), Color(0xFF1E3A8A), Color(0xFF1D4ED8)),
        )

        val Dark = AccordomiPalette(
            isDark = true,
            background = Color(0xFF050806),
            surface = Color(0xFF141A17),
            surfaceRaised = Color(0xFF252A27),
            surfaceSunken = Color(0xFF050806),
            surfacePressed = Color(0xFF3D423F),
            navSurface = Color(0xFF04150D),
            text = Color(0xFFF9FAFB),
            textSecondary = Color(0xFFE5E8E6),
            surfaceInverse = Color(0xFFF9FAF9),
            textInverse = Color(0xFF141A17),
            borderSubtle = Color(0xFF3D423F),
            borderControl = Color(0xFFD2D6D3),
            scrim = Color(0xB3000000),
            primary = Color(0xFF3DDC84),
            onPrimary = Color(0xFF002113),
            primaryContainer = Color(0xFF002113),
            onPrimaryContainer = Color(0xFFB9FFD2),
            secondary = Color(0xFF005233),
            onSecondary = Color(0xFFF0FFF5),
            secondaryContainer = Color(0xFF003822),
            onSecondaryContainer = Color(0xFFF0FFF5),
            tertiary = Color(0xFFB9FFD2),
            onTertiary = Color(0xFF002113),
            tertiaryContainer = Color(0xFF005233),
            onTertiaryContainer = Color(0xFFF0FFF5),
            errorSolid = Color(0xFFDC2626),
            onErrorSolid = Color(0xFFFFFFFF),
            iconLight = Color(0xFFB9FFD2),
            iconMedium = Color(0xFF3DDC84),
            iconStrong = Color(0xFF006C45),
            success = Color(0xFF86EFAC),
            warning = Color(0xFFFCD34D),
            neutralStatus = StatusColors(Color(0xFF252A27), Color(0xFFF9FAF9), Color(0xFFD2D6D3)),
            successStatus = StatusColors(Color(0xFF143B32), Color(0xFFBBF7D0), Color(0xFF4ADE80)),
            warningStatus = StatusColors(Color(0xFF3F3321), Color(0xFFFEF3C7), Color(0xFFFBBF24)),
            errorStatus = StatusColors(Color(0xFF3D212D), Color(0xFFFEE2E2), Color(0xFFF87171)),
            infoStatus = StatusColors(Color(0xFF192D50), Color(0xFFDBEAFE), Color(0xFF60A5FA)),
        )
    }
}

val LocalAccordomiPalette = staticCompositionLocalOf { AccordomiPalette.Light }

/**
 * Every Material role is assigned explicitly so no default purple or tinted surface leaks in.
 * `surfaceTint` is the surface itself, so tonal elevation never shifts a surface's color.
 */
fun AccordomiPalette.materialColorScheme(): ColorScheme =
    lightColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        inversePrimary = iconLight,
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        tertiary = tertiary,
        onTertiary = onTertiary,
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onTertiaryContainer,
        background = background,
        onBackground = text,
        surface = surface,
        onSurface = text,
        surfaceVariant = surfaceSunken,
        onSurfaceVariant = textSecondary,
        surfaceTint = surface,
        inverseSurface = surfaceInverse,
        inverseOnSurface = textInverse,
        error = errorSolid,
        onError = onErrorSolid,
        errorContainer = errorStatus.container,
        onErrorContainer = errorStatus.onContainer,
        outline = borderControl,
        outlineVariant = borderSubtle,
        scrim = scrim,
        surfaceBright = surfaceRaised,
        surfaceDim = surfaceSunken,
        surfaceContainerLowest = background,
        surfaceContainerLow = surface,
        surfaceContainer = surface,
        surfaceContainerHigh = surfaceRaised,
        surfaceContainerHighest = surfacePressed,
        primaryFixed = primaryContainer,
        primaryFixedDim = primary,
        onPrimaryFixed = onPrimaryContainer,
        onPrimaryFixedVariant = onPrimaryContainer,
        secondaryFixed = secondaryContainer,
        secondaryFixedDim = secondary,
        onSecondaryFixed = onSecondaryContainer,
        onSecondaryFixedVariant = onSecondaryContainer,
        tertiaryFixed = tertiaryContainer,
        tertiaryFixedDim = tertiary,
        onTertiaryFixed = onTertiaryContainer,
        onTertiaryFixedVariant = onTertiaryContainer,
    )
