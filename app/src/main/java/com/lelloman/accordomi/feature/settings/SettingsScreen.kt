package com.lelloman.accordomi.feature.settings

import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lelloman.accordomi.R
import com.lelloman.accordomi.domain.settings.BuiltInTheme
import com.lelloman.accordomi.domain.settings.ThemeId
import com.lelloman.accordomi.domain.settings.resolvePalette
import com.lelloman.accordomi.domain.tone.ToneDetectionMethod
import com.lelloman.accordomi.domain.tone.ToneVisualizationStyle
import com.lelloman.accordomi.domain.tone.DetectionRate
import com.lelloman.accordomi.feature.tone.openAppPermissionSettings
import com.lelloman.accordomi.ui.UiTestTags
import com.lelloman.accordomi.ui.components.AccordomiFilterChip
import com.lelloman.accordomi.ui.components.AccordomiOutlinedButton
import com.lelloman.accordomi.ui.components.AccordomiTextField
import com.lelloman.accordomi.ui.components.PaletteSwatch
import com.lelloman.accordomi.ui.components.Section
import com.lelloman.accordomi.ui.theme.AccordomiDimensions
import com.lelloman.accordomi.ui.theme.AccordomiPalette

@Composable
fun SettingsRoute(
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val updatesComponent = remember(context) {
        ComponentName(context.packageName, "com.lelloman.paravoidandroid.delivery.ShellUpdatesActivity")
    }
    val hasUpdateControls = remember(context, updatesComponent) {
        try {
            context.packageManager.getActivityInfo(updatesComponent, 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }

    LaunchedEffect(locale) {
        viewModel.onLocaleChanged(locale)
    }

    SettingsScreen(
        uiState = uiState,
        onReferencePitchChanged = viewModel::onReferencePitchChanged,
        onToneDetectionMethodChanged = viewModel::onToneDetectionMethodChanged,
        onDetectionRateChanged = viewModel::onDetectionRateChanged,
        onToneVisualizationStyleChanged = viewModel::onToneVisualizationStyleChanged,
        onThemeChanged = viewModel::onThemeChanged,
        onOpenAppPermissionSettings = { context.openAppPermissionSettings() },
        onOpenUpdates = if (hasUpdateControls) {
            { context.startActivity(Intent().setComponent(updatesComponent)) }
        } else null,
    )
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onReferencePitchChanged: (String) -> Unit,
    onToneDetectionMethodChanged: (ToneDetectionMethod) -> Unit,
    onDetectionRateChanged: (DetectionRate) -> Unit,
    onToneVisualizationStyleChanged: (ToneVisualizationStyle) -> Unit,
    onThemeChanged: (ThemeId) -> Unit,
    onOpenAppPermissionSettings: () -> Unit,
    onOpenUpdates: (() -> Unit)? = null,
) {
    val systemDark = isSystemInDarkTheme()
    Column(modifier = Modifier.fillMaxSize()) {

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .testTag(UiTestTags.SettingsContent)
                .padding(horizontal = AccordomiDimensions.gutter, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            Section(stringResource(R.string.settings_tuning)) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.reference_pitch_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                AccordomiTextField(
                    value = uiState.referencePitchHzText,
                    onValueChange = onReferencePitchChanged,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(UiTestTags.ReferencePitch),
                    label = { Text(stringResource(R.string.a4_frequency_label)) },
                    suffix = { Text(stringResource(R.string.frequency_unit)) },
                    isError = !uiState.isReferencePitchValid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    supportingText = {
                        if (!uiState.isReferencePitchValid) {
                            Text(stringResource(R.string.reference_pitch_invalid))
                        }
                    },
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.tone_visualization_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    uiState.availableToneVisualizationStyles.forEach { style ->
                        AccordomiFilterChip(
                            selected = style == uiState.selectedToneVisualizationStyle,
                            onClick = { onToneVisualizationStyleChanged(style) },
                            label = { Text(stringResource(style.labelRes())) },
                            modifier = Modifier.testTag(
                                UiTestTags.visualizationStyle(style.storageKey),
                            ),
                        )
                    }
                }
            }
            }
            Section(stringResource(R.string.settings_appearance)) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.theme_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    uiState.availableBuiltInThemes.forEach { theme ->
                        AccordomiFilterChip(
                            selected = theme.id == uiState.selectedThemeId,
                            onClick = { onThemeChanged(theme.id) },
                            leadingIcon = {
                                ThemeSwatch(theme.resolvePalette(systemDark).isDark)
                            },
                            label = { Text(stringResource(theme.labelRes())) },
                        )
                    }
                }
            }
            }
            Section(stringResource(R.string.settings_advanced)) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.tone_detection_method_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    uiState.availableToneDetectionMethods.forEach { method ->
                        AccordomiFilterChip(
                            selected = method == uiState.selectedToneDetectionMethod,
                            onClick = { onToneDetectionMethodChanged(method) },
                            label = { Text(stringResource(method.labelRes())) },
                            modifier = Modifier.testTag(
                                UiTestTags.detectionMethod(method.storageKey),
                            ),
                        )
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.detection_rate_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(R.string.detection_rate_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    uiState.availableDetectionRates.forEach { rate ->
                        AccordomiFilterChip(
                            selected = rate == uiState.selectedDetectionRate,
                            onClick = { onDetectionRateChanged(rate) },
                            label = { Text(stringResource(rate.labelRes())) },
                            modifier = Modifier.testTag(
                                UiTestTags.detectionRate(rate.storageKey),
                            ),
                        )
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.microphone_permission_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                AccordomiOutlinedButton(
                    onClick = onOpenAppPermissionSettings,
                    modifier = Modifier.testTag(UiTestTags.OpenAppPermissions),
                ) {
                    Text(stringResource(R.string.open_app_permissions))
                }
            }
            }
            if (onOpenUpdates != null) {
                Section(stringResource(R.string.settings_updates)) {
                    AccordomiOutlinedButton(onOpenUpdates) {
                        Text(stringResource(R.string.open_update_controls))
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeSwatch(dark: Boolean) {
    // Preview the interface palette the choice actually applies.
    val palette = AccordomiPalette.forAppearance(dark)
    PaletteSwatch(listOf(palette.background, palette.primary, palette.success))
}

private fun ToneDetectionMethod.labelRes(): Int = when (this) {
    ToneDetectionMethod.Yin -> R.string.tone_detection_yin
    ToneDetectionMethod.AutoCorrelation -> R.string.tone_detection_autocorrelation
    ToneDetectionMethod.McLeod -> R.string.tone_detection_mcleod
}

private fun ToneVisualizationStyle.labelRes(): Int = when (this) {
    ToneVisualizationStyle.Text -> R.string.tone_visualization_text
    ToneVisualizationStyle.Needle -> R.string.tone_visualization_needle
    ToneVisualizationStyle.SideWheel -> R.string.tone_visualization_side_wheel
    ToneVisualizationStyle.PianoKeyboard -> R.string.tone_visualization_piano_keyboard
}

private fun DetectionRate.labelRes(): Int = when (this) {
    DetectionRate.Efficient -> R.string.detection_rate_efficient
    DetectionRate.Balanced -> R.string.detection_rate_balanced
    DetectionRate.High -> R.string.detection_rate_high
}

private fun BuiltInTheme.labelRes(): Int = when (this) {
    BuiltInTheme.System -> R.string.theme_system
    BuiltInTheme.Light -> R.string.theme_light
    BuiltInTheme.Dark -> R.string.theme_dark
    BuiltInTheme.Concert -> R.string.theme_concert
    BuiltInTheme.Ocean -> R.string.theme_ocean
    BuiltInTheme.Forest -> R.string.theme_forest
}
