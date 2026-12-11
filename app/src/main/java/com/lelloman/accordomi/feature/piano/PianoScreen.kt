package com.lelloman.accordomi.feature.piano

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import com.lelloman.accordomi.ui.components.StatusPill
import com.lelloman.accordomi.ui.theme.StatusTone
import com.lelloman.accordomi.ui.theme.AccordomiTextStyles
import com.lelloman.accordomi.ui.theme.accordomiColors
import com.lelloman.accordomi.ui.components.AccordomiButton
import com.lelloman.accordomi.ui.components.AccordomiOutlinedButton
import com.lelloman.accordomi.ui.components.AccordomiTextButton
import com.lelloman.accordomi.ui.components.AccordomiTextField
import com.lelloman.accordomi.ui.components.Notice
import com.lelloman.accordomi.ui.components.Section
import com.lelloman.accordomi.ui.components.StateMessage
import com.lelloman.accordomi.ui.components.StepProgress
import com.lelloman.accordomi.ui.theme.AccordomiDimensions
import com.lelloman.accordomi.ui.theme.LocalAccordomiPalette
import kotlin.math.abs
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lelloman.accordomi.R
import com.lelloman.accordomi.domain.piano.*
import com.lelloman.accordomi.domain.tone.*
import com.lelloman.accordomi.feature.tone.ReferenceToneViewModel
import com.lelloman.accordomi.feature.tone.ToneVisualization
import com.lelloman.accordomi.feature.tone.openAppPermissionSettings
import com.lelloman.accordomi.nativeaudio.*

@Composable
fun PianoRoute(
    toneViewModel: ReferenceToneViewModel,
    viewModel: PianoViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission(), viewModel::permission)
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri -> uri?.let(viewModel::export) }
    val selectedMidi = if (state.page == PianoPage.Calibration) state.calibrationMidi else state.midi
    val targets = state.profile?.targets?.associate { it.midi to it.frequencyHz }.orEmpty()
    LaunchedEffect(selectedMidi, state.profile?.referenceHz, targets) {
        toneViewModel.configure(selectedMidi, state.profile?.referenceHz, targets)
    }
    DisposableEffect(owner, viewModel) {
        fun refresh() { viewModel.permission(ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) }
        refresh()
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refresh()
            if (event == Lifecycle.Event.ON_STOP) viewModel.stop()
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer); viewModel.stop() }
    }
    PianoScreen(state, PianoActions(
        create = viewModel::create, select = viewModel::select, profiles = viewModel::profiles,
        capture = viewModel::captureTake, next = viewModel::nextCalibrationNote, stop = viewModel::stop, build = viewModel::buildTuning,
        listen = viewModel::listen, note = viewModel::selectNote, refine = viewModel::refineSelectedNote, recalibrate = viewModel::recalibrate,
        export = { export.launch("piano-profile.zip") },
        permission = { permission.launch(Manifest.permission.RECORD_AUDIO) },
        settings = { context.openAppPermissionSettings() },
    ))
}

data class PianoActions(
    val create: (String) -> Unit = {}, val select: (PianoProfile) -> Unit = {},
    val profiles: () -> Unit = {}, val capture: () -> Unit = {}, val next: () -> Unit = {}, val stop: () -> Unit = {},
    val build: () -> Unit = {}, val listen: () -> Unit = {}, val note: (Int) -> Unit = {},
    val refine: () -> Unit = {}, val export: () -> Unit = {}, val permission: () -> Unit = {},
    val settings: () -> Unit = {}, val recalibrate: (Int) -> Unit = {},
)

@Composable
fun PianoScreen(state: PianoUiState, actions: PianoActions) {
    var details by rememberSaveable(state.profile?.id, state.page) { mutableStateOf(false) }
    BackHandler(enabled = details || state.page != PianoPage.Profiles) {
        if (details) details = false else if (!state.busy) actions.profiles()
    }
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().testTag("piano_screen")) {
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = AccordomiDimensions.gutter, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (state.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                state.error?.let { Notice(stringResource(it), tone = StatusTone.Error, modifier = Modifier.fillMaxWidth()) }
                if (state.exported) Notice(stringResource(R.string.piano_exported), tone = StatusTone.Success, modifier = Modifier.fillMaxWidth())
                if (state.page == PianoPage.Profiles) {
                    Profiles(state, actions)
                } else state.profile?.let { profile ->
                    if (details) {
                        PianoDetails(state, actions, profile, onBack = { details = false })
                    } else {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(profile.name, style = MaterialTheme.typography.titleMedium)
                                Text(stringResource(R.string.piano_reference_short, profile.referenceHz), style = AccordomiTextStyles.caption)
                            }
                            AccordomiTextButton({ details = true }, modifier = Modifier.testTag("piano_details")) { Text(stringResource(R.string.piano_details_action)) }
                        }
                        if (!state.hasPermission) PermissionNotice(actions)
                        if (state.page == PianoPage.Calibration) CalibrationContent(state, profile)
                        else TuningContent(state, profile)
                    }
                }
            }
            if (!details && state.page != PianoPage.Profiles && state.profile != null) {
                HorizontalDivider(color = LocalAccordomiPalette.current.borderSubtle)
                Column(Modifier.fillMaxWidth().padding(horizontal = AccordomiDimensions.gutter, vertical = 12.dp)
                    .testTag("piano_actions"), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (state.page == PianoPage.Calibration) CalibrationActions(state, actions)
                    else TuningActions(state, actions)
                }
            }
        }
    }
}

@Composable
private fun PermissionNotice(actions: PianoActions) {
    Notice(stringResource(R.string.microphone_permission_title), Modifier.fillMaxWidth(), StatusTone.Warning) {
        Text(stringResource(R.string.microphone_permission_explanation), style = MaterialTheme.typography.bodyMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            AccordomiButton(actions.permission) { Text(stringResource(R.string.allow_permission)) }
            AccordomiTextButton(actions.settings) { Text(stringResource(R.string.open_app_permissions)) }
        }
    }
}

@Composable
private fun CalibrationContent(state: PianoUiState, profile: PianoProfile) {
    val completed = CalibrationNotes.count { note -> profile.samples.any { it.midi == note } }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(R.string.piano_calibrate_title), style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.semantics { heading() })
        Text(stringResource(R.string.piano_two_strikes), style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.piano_progress, completed, CalibrationNotes.size), style = AccordomiTextStyles.caption)
        StepProgress(completed, CalibrationNotes.size, Modifier.fillMaxWidth(), current = completed.takeIf { it < CalibrationNotes.size })
    }
    val midi = state.calibrationMidi
    if (midi == null) {
        StateMessage(stringResource(R.string.piano_calibration_complete), stringResource(R.string.piano_calculate_hint),
            Modifier.fillMaxWidth())
    } else {
        Column(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(R.string.piano_play_note), style = AccordomiTextStyles.caption)
            Text(noteLabel(midi), style = AccordomiTextStyles.note, modifier = Modifier.testTag("piano_calibration_note"))
            val both = state.completedCalibrationMidi != null
            StatusPill(stringResource(if (both) R.string.piano_both_accepted else if (state.firstTake == null) R.string.piano_strike_one else R.string.piano_strike_two),
                if (both) StatusTone.Success else StatusTone.Neutral)
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(R.string.piano_one_string), style = MaterialTheme.typography.titleSmall)
            Text(stringResource(R.string.piano_isolate), style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        HorizontalDivider(color = LocalAccordomiPalette.current.borderSubtle)
        Column(Modifier.heightIn(min = 76.dp).semantics { liveRegion = LiveRegionMode.Polite }, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(when {
                state.completedCalibrationMidi != null -> R.string.piano_note_saved
                state.listening -> R.string.piano_play_now
                state.firstTake != null -> R.string.piano_first_accepted
                else -> R.string.piano_ready_first
            }, TuningMath.noteName(midi)), style = MaterialTheme.typography.titleSmall)
            Text(stringResource(if (state.completedCalibrationMidi != null) R.string.piano_continue_when_ready else if (state.firstTake == null) R.string.piano_first_instructions else R.string.piano_second_instructions),
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (state.listening) Text(stringResource(R.string.piano_windows, state.collectedWindows), style = AccordomiTextStyles.data)
            state.measurement?.takeIf { it.status != PianoMeasurementStatus.Usable }?.let { MeasurementDetails(it) }
        }
        Text(stringResource(R.string.piano_autosaved), style = AccordomiTextStyles.caption)
    }
}

@Composable
private fun CalibrationActions(state: PianoUiState, actions: PianoActions) {
    if (state.completedCalibrationMidi != null) AccordomiButton(actions.next, Modifier.fillMaxWidth().testTag("piano_next"), enabled = !state.busy) {
        Text(stringResource(R.string.piano_next_note))
    } else if (state.calibrationMidi == null) AccordomiButton(actions.build, Modifier.fillMaxWidth().testTag("piano_build"), enabled = !state.busy) {
        Text(stringResource(R.string.piano_build))
    } else if (state.listening) AccordomiOutlinedButton(actions.stop, Modifier.fillMaxWidth()) { Text(stringResource(R.string.piano_stop)) }
    else AccordomiButton(actions.capture, Modifier.fillMaxWidth().testTag("piano_record"), enabled = state.hasPermission && !state.busy) {
        Text(stringResource(if (state.firstTake == null) R.string.piano_record_first else R.string.piano_record_second))
    }
}

@Composable
private fun TuningContent(state: PianoUiState, profile: PianoProfile) {
    val target = profile.targets.find { it.midi == state.midi } ?: return
    val cents = state.cents
    val measurement = state.measurement
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(stringResource(R.string.piano_selected_note), style = AccordomiTextStyles.caption)
        Text(noteLabel(state.midi), style = AccordomiTextStyles.note)
        val centsLabel = if (cents == null) stringResource(R.string.piano_no_reading) else stringResource(R.string.piano_cents, cents)
        Text(buildAnnotatedString {
            append(centsLabel.substringBeforeLast(' '))
            withStyle(SpanStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal, color = MaterialTheme.colorScheme.onSurfaceVariant)) {
                append(" " + centsLabel.substringAfterLast(' '))
            }
        },
            style = MaterialTheme.typography.headlineLarge.copy(fontFeatureSettings = "tnum"), modifier = Modifier.testTag("piano_cents"))
        val status = when {
            !state.listening -> R.string.piano_paused
            cents == null && measurement?.status == PianoMeasurementStatus.Quiet -> R.string.piano_quiet
            cents == null -> R.string.piano_waiting_note
            state.stability == 2 -> R.string.piano_drifting_short
            abs(cents) <= 1 && state.stability == 1 -> R.string.piano_on_target
            abs(cents) <= 1 -> R.string.piano_settling
            cents < 0 -> R.string.piano_raise
            else -> R.string.piano_lower
        }
        // Color stays on the instrument: the needle turns success or warning, the guidance stays text.
        val needle = when {
            state.stability == 2 -> MaterialTheme.accordomiColors.offPitch
            cents != null && abs(cents) <= 1 && state.stability == 1 -> MaterialTheme.accordomiColors.inTune
            else -> MaterialTheme.colorScheme.primary
        }
        PianoMeter(cents, needle)
        Column(Modifier.fillMaxWidth().heightIn(min = 76.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(status), style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center,
                modifier = Modifier.testTag("piano_status"))
            Text(stringResource(if (state.stability == 2) R.string.piano_drift_hint else R.string.piano_meter_hint),
                style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        HorizontalDivider(color = LocalAccordomiPalette.current.borderSubtle)
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.piano_target_label), style = AccordomiTextStyles.caption)
                Text(stringResource(R.string.piano_hz, target.frequencyHz), style = AccordomiTextStyles.value, modifier = Modifier.testTag("piano_target"))
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Text(stringResource(R.string.piano_current_label), style = AccordomiTextStyles.caption)
                Text(if (cents != null && measurement != null) stringResource(R.string.piano_hz, measurement.firstPartialHz) else "—",
                    style = AccordomiTextStyles.value)
            }
        }
        HorizontalDivider(color = LocalAccordomiPalette.current.borderSubtle)
        Text(if (cents == null || measurement == null) stringResource(R.string.piano_signal_waiting)
            else if (measurement.partials.count { it.used } < 3) stringResource(R.string.piano_low_partials)
            else stringResource(R.string.piano_signal_partials, measurement.partials.count { it.used }),
            style = AccordomiTextStyles.caption, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 10.dp))
    }
}

@Composable
private fun PianoMeter(cents: Double?, needle: Color) {
    val primary = MaterialTheme.colorScheme.primary
    val line = MaterialTheme.colorScheme.outlineVariant
    val band = MaterialTheme.colorScheme.primaryContainer
    val description = stringResource(R.string.piano_meter_description)
    Column(Modifier.fillMaxWidth().height(100.dp).padding(top = 12.dp).testTag("piano_meter").semantics { contentDescription = description }) {
        Canvas(Modifier.fillMaxWidth().weight(1f)) {
            val left = 10.dp.toPx(); val span = size.width - 2 * left
            val center = size.width / 2; val y = size.height * .55f
            drawRoundRect(band, Offset(center - span / 40, y - 20.dp.toPx()), Size(span / 20, 40.dp.toPx()), CornerRadius(4.dp.toPx()))
            drawLine(line, Offset(left, y), Offset(size.width - left, y), 1.dp.toPx())
            for (i in 0..8) {
                val x = left + span * i / 8; val length = if (i == 4) 20.dp.toPx() else 7.dp.toPx()
                drawLine(if (i == 4) primary else line, Offset(x, y - length), Offset(x, y + length), 1.dp.toPx())
            }
            if (cents != null) {
                val x = left + span * ((cents.coerceIn(-20.0, 20.0) + 20) / 40).toFloat()
                drawLine(needle, Offset(x, y - 24.dp.toPx()), Offset(x, y + 22.dp.toPx()), 3.dp.toPx())
                drawCircle(needle, 4.dp.toPx(), Offset(x, y - 24.dp.toPx()))
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf("−20", "−10", "0", "+10", "+20").forEach {
                Text(it, style = AccordomiTextStyles.scale, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun TuningActions(state: PianoUiState, actions: PianoActions) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(-12, -1, 1, 12).forEach { step ->
            val enabled = !state.busy && if (step < 0) state.midi > 21 else state.midi < 108
            AccordomiOutlinedButton({ actions.note(state.midi + step) }, Modifier.weight(1f), enabled = enabled, contentPadding = PaddingValues(4.dp)) {
                Text(when (step) {
                    -12 -> stringResource(R.string.piano_octave_down)
                    12 -> stringResource(R.string.piano_octave_up)
                    -1 -> "‹ " + TuningMath.noteName((state.midi - 1).coerceAtLeast(21))
                    else -> TuningMath.noteName((state.midi + 1).coerceAtMost(108)) + " ›"
                }, style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"), textAlign = TextAlign.Center, maxLines = 1)
            }
        }
    }
    if (state.listening) AccordomiOutlinedButton(actions.stop, Modifier.fillMaxWidth()) { Text(stringResource(R.string.piano_pause_listening)) }
    else AccordomiButton(actions.listen, Modifier.fillMaxWidth().testTag("piano_listen"), enabled = state.hasPermission && !state.busy) { Text(stringResource(R.string.piano_listen)) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PianoDetails(state: PianoUiState, actions: PianoActions, profile: PianoProfile, onBack: () -> Unit) {
    AccordomiTextButton(onBack) { Text(stringResource(R.string.piano_back_to_task)) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(R.string.piano_details), style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
        Text(profile.name, style = MaterialTheme.typography.titleMedium)
        Text(stringResource(R.string.piano_reference, profile.referenceHz), style = AccordomiTextStyles.caption)
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AccordomiOutlinedButton(actions.profiles, enabled = !state.busy) { Text(stringResource(R.string.piano_profiles)) }
        if (state.listening) AccordomiOutlinedButton(actions.stop) { Text(stringResource(R.string.piano_pause_listening)) }
    }
    Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(28.dp)) {
        if (profile.ready) Section(stringResource(R.string.piano_curve)) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StretchCurve(profile)
                Text(stringResource(R.string.piano_curve_explanation), style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            val target = profile.targets.find { it.midi == state.midi }
            if (target != null) Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(TuningMath.noteName(state.midi), style = MaterialTheme.typography.titleSmall)
                Text(stringResource(R.string.piano_stretch, NativeAudio.cents(target.frequencyHz, NativeAudio.equalTemperedHz(state.midi, profile.referenceHz))),
                    style = AccordomiTextStyles.data)
                val measured = profile.samples.any { it.midi == state.midi }
                val outside = state.midi !in profile.samples.minOf { it.midi }..profile.samples.maxOf { it.midi }
                Text(stringResource(if (measured) R.string.piano_measured else if (outside) R.string.piano_outside_samples else R.string.piano_interpolated),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                AccordomiOutlinedButton(actions.refine, Modifier.padding(top = 4.dp), enabled = !state.listening && !state.busy) {
                    Text(stringResource(R.string.piano_refine))
                }
            }
            var showTable by rememberSaveable(profile.id) { mutableStateOf(false) }
            Column {
                AccordomiTextButton({ showTable = !showTable }) { Text(stringResource(R.string.piano_target_table)) }
                if (showTable) profile.targets.forEach { t ->
                    Text(stringResource(R.string.piano_target_row, TuningMath.noteName(t.midi), t.frequencyHz,
                        NativeAudio.cents(t.frequencyHz, NativeAudio.equalTemperedHz(t.midi, profile.referenceHz))),
                        style = AccordomiTextStyles.data, modifier = Modifier.padding(vertical = 2.dp))
                }
            }
        }
        Section(stringResource(R.string.piano_how_to_tune)) {
            Text(stringResource(R.string.piano_tuning_instructions), style = MaterialTheme.typography.bodyMedium)
            state.measurement?.let { MeasurementDetails(it) }
        }
        if (profile.samples.isNotEmpty()) Section(stringResource(R.string.piano_saved_notes)) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                profile.samples.forEach { sample ->
                    AccordomiOutlinedButton({ actions.recalibrate(sample.midi) }, enabled = !state.listening && !state.busy,
                        contentPadding = PaddingValues(horizontal = 12.dp)) {
                        Text(TuningMath.noteName(sample.midi), style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"))
                    }
                }
            }
        }
        Section(stringResource(R.string.piano_export_title)) {
            AccordomiOutlinedButton(actions.export, enabled = !state.listening && !state.busy) { Text(stringResource(R.string.piano_export)) }
        }
    }
}

@Composable
private fun Profiles(state: PianoUiState, actions: PianoActions) {
    val divider = LocalAccordomiPalette.current.borderSubtle
    Column(verticalArrangement = Arrangement.spacedBy(28.dp)) {
        Section(stringResource(R.string.piano_profiles)) {
            Text(stringResource(R.string.piano_intro), style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (!state.loaded && state.error == null) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (state.profiles.isNotEmpty()) Column {
                HorizontalDivider(color = divider)
                state.profiles.forEach { profile ->
                    Column(Modifier.fillMaxWidth().heightIn(min = AccordomiDimensions.dataRowHeight).padding(vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(profile.name, Modifier.weight(1f, fill = false), style = MaterialTheme.typography.titleMedium)
                            if (!profile.ready) StatusPill(stringResource(R.string.piano_draft_status), StatusTone.Neutral)
                        }
                        Text(stringResource(if (profile.ready) R.string.piano_ready_profile else R.string.piano_draft_profile,
                            profile.samples.size, profile.referenceHz), style = AccordomiTextStyles.caption)
                        AccordomiOutlinedButton({ actions.select(profile) }, Modifier.padding(top = 4.dp), enabled = !state.busy) {
                            Text(stringResource(if (profile.ready) R.string.piano_tune else R.string.piano_continue))
                        }
                    }
                    HorizontalDivider(color = divider)
                }
            }
        }
        Section(stringResource(R.string.piano_new_section)) {
            var name by rememberSaveable { mutableStateOf("") }
            AccordomiTextField(name, { name = it.take(80) }, label = { Text(stringResource(R.string.piano_name)) },
                modifier = Modifier.fillMaxWidth().testTag("piano_name"), singleLine = true,
                supportingText = { Text(stringResource(R.string.piano_reference_hint)) })
            AccordomiButton({ actions.create(name) }, enabled = state.loaded && !state.busy && name.isNotBlank() && state.profiles.size < 20,
                modifier = Modifier.testTag("piano_new")) { Text(stringResource(R.string.piano_new)) }
        }
    }
}

@Composable
private fun MeasurementDetails(measurement: PianoMeasurement) {
    if (measurement.status != PianoMeasurementStatus.Usable) {
        Text(stringResource(when (measurement.status) {
            PianoMeasurementStatus.Quiet -> R.string.piano_quiet
            PianoMeasurementStatus.InsufficientPartials -> R.string.piano_insufficient
            else -> R.string.piano_poor_fit
        }), style = MaterialTheme.typography.bodyMedium)
    } else {
        var expanded by rememberSaveable { mutableStateOf(false) }
        Column {
            AccordomiTextButton({ expanded = !expanded }) { Text(stringResource(R.string.piano_diagnostics)) }
            if (expanded) {
                Text(stringResource(R.string.piano_fit, measurement.inharmonicity, measurement.rmsCents), style = AccordomiTextStyles.data)
                measurement.partials.forEach { p ->
                    Text(stringResource(R.string.piano_partial_row, p.number, p.frequencyHz, p.residualCents,
                        stringResource(if (p.used) R.string.piano_used else R.string.piano_excluded)), style = AccordomiTextStyles.data)
                }
            }
        }
    }
}

@Composable
private fun StretchCurve(profile: PianoProfile) {
    val offsets = remember(profile) { profile.targets.map { NativeAudio.cents(it.frequencyHz, NativeAudio.equalTemperedHz(it.midi, profile.referenceHz)).toFloat() } }
    val low = minOf(-1f, offsets.min()); val high = maxOf(1f, offsets.max())
    val line = MaterialTheme.colorScheme.primary; val grid = MaterialTheme.colorScheme.outlineVariant
    val description = stringResource(R.string.piano_curve_range, low, high)
    Text(description, style = AccordomiTextStyles.caption)
    Canvas(Modifier.fillMaxWidth().height(150.dp).semantics { contentDescription = description }) {
        fun point(index: Int, value: Float) = Offset(index / 87f * size.width, (high - value) / (high - low) * size.height)
        drawLine(grid, point(0, 0f), point(87, 0f), 1.dp.toPx())
        offsets.zipWithNext().forEachIndexed { index, (a, b) -> drawLine(line, point(index, a), point(index + 1, b), strokeWidth = 2.dp.toPx()) }
        profile.samples.forEach { sample -> drawCircle(line, 3.dp.toPx(), point(sample.midi - 21, offsets[sample.midi - 21])) }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        listOf("A0", "A4", "C8").forEach { Text(it, style = AccordomiTextStyles.scale, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

private fun noteLabel(midi: Int) = buildAnnotatedString {
    val name = TuningMath.noteName(midi)
    append(name.dropLast(1))
    withStyle(SpanStyle(fontSize = 32.sp)) { append(name.takeLast(1)) }
}
