# LelloDesign adoption

Accordomi consumes the published Maven artifact
`com.lelloman:lellodesign-compose:0.5.0` from Fucina (tag `compose-v0.5.0`). There is
no source-module substitution or vendored copy of the shared controls.

The 0.5.0 adoption moved the app from 0.2.1 through the open-workspace, 0.4.0 and
0.5.0 upgrade guides: a neutral workspace with only the bottom bar tinted, Inter
everywhere with tabular figures for readings (no monospace, no capitals or tracked
labels), open sections instead of cards, status as soft pills, and quiet secondary
actions. App type lives in `ui/theme/Type.kt` (`AccordomiTextStyles`: note, reading,
value, data and scale styles on top of the Lello Material roles); everything else
uses `MaterialTheme.typography` and `LelloTextStyles.caption`.

## Ownership

| Shared LelloDesign component | Accordomi usage |
| --- | --- |
| `LelloTheme`, palettes, shapes, typography | Green Light/Dark/System appearance |
| `LelloBottomNavigation`, `LelloProductMark`, Material Scaffold | App frame matching LelloScaffold's phone bottom mode (28 dp mark, 20 sp title, header hairline toward the family rule), kept as bottom navigation at every width |
| `LelloButton`, `LelloOutlinedButton`, `LelloTextButton` | Actions throughout piano, chromatic tuner, tone player and settings |
| `LelloTextField`, `LelloFilterChip` | Profile names, reference pitch and preference choices |
| `LelloSettingsSection`, `LelloPaletteSwatch` | Grouped settings and palette previews |
| `LelloStepProgress` | Accessible segmented calibration progress |
| `LelloSection`, `LelloAlert`, `LelloState`, `LelloIllustration`, `LelloLoader` | Open profile/details sections, permission notices, recording failure, listening and calibration completion |
| `LelloTextStyles.caption`, `LelloDimensions` | Metadata captions, 16 dp mobile gutters, 64 dp header |

Basic Compose text/layout and Material progress indicators/dividers use the
library's theme, as supported by its API. The pitch meter, piano note selection,
calibration workflow and stretch visualization remain product-specific.

Compose has no packaged status badge yet, so `ui/components/StatusPill.kt`
implements the interim soft pill from LelloDesign's platform-parity page (container
fill, 6 dp dot in the tone's border role, no outline). It carries the tuner's
in-tune/flat/sharp status, the processing-lag warning, calibration strike progress
and draft profiles. Tuning markers use the shared `success` and `warning` roles;
only the piano key colors remain product artwork. The header keeps the reference-tone
control, a deliberate exception to "connection status only" because it is a
global, product-level control for both tuning tabs.

There is no account or service connection in Accordomi, so the optional shared
account/connection controls are intentionally omitted. Android appearance is selected
only in Settings, using Light, Dark, or System. Retired preset/custom theme IDs
fall back to System; their stored palette data is retained for compatibility.
Calibration reference pitch stays
frozen in the saved piano profile.

## Screens

- Piano tuning reserves the meter even while waiting or paused, shows the actual
  C/profile target, correction guidance, confidence and drift, and fixes note and
  listening actions above navigation. Large text may scroll the content.
- Calibration accepts two separately recorded strikes, saves the note, and waits
  for Next note before advancing. Saved notes survive restarts.
- Piano details contains the stretch curve, target table, partial measurements,
  remeasurement, profile switching and WAV/profile export. Opening/closing it
  preserves the current note. Remeasurement/export remain disabled during capture.
- Bottom navigation exposes Tuner, Piano, Settings, and About at every width, with no drawer.
- Reference tones open in a bottom sheet from Tuner and Piano. Capture pauses while the sheet is open; Piano uses the selected profile’s reference and tuning targets.
- English and Italian labels cover the added flow and library controls.

## Build access

Fucina requires the existing LAN/VPN, DNS and trusted certificate setup. Gradle
reads `FUCINA_MAVEN_TOKEN`, then `FUCINA_MAVEN_TOKEN_FILE`, then the workstation's
protected `~/.config/fucina/lellodesign-maven-consume.token`. It routes only the
LelloDesign Maven module to this registry. Tokens are never written to the repo
or packaged in the APK. CI should inject the consumer credential.

The application now targets Java 17 bytecode to match the shared library.

## Validation

Use `./gradlew testNormalDebugUnitTest lintNormalDebug assembleNormalDebug
assembleNormalDebugAndroidTest assembleNormalStoreRelease`, then run the instrumentation
APK on an emulator.
`PianoRedesignTest` checks the fixed controls and meter, reading loss, details
navigation, and large-text access. It captures real Compose light/dark previews
using deterministic test measurements under the test application's external
files directory (`ui-review/`). These are fixture screenshots, not recordings
of an acoustically validated tuning session.
