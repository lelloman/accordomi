# Interface

Accordomi owns its interface; it has no external design-system dependency. The
shared pieces live in `app/src/main/java/com/lelloman/accordomi/ui/`:

| File | Contents |
| --- | --- |
| `theme/Palette.kt` | `AccordomiPalette`, the green light and dark palettes; `StatusTone` and its `StatusColors`; the Material color scheme derived from a palette; `LocalAccordomiPalette` |
| `theme/Dimensions.kt` | `AccordomiDimensions` (16 dp gutter, 64 dp header, 28 dp mark, 40 dp controls, 48 dp data rows, 2 dp section rule) and `AccordomiShapes` (4 dp controls and small fills, 8 dp panels and dialogs) |
| `theme/Type.kt` | Bundled Inter (`res/font/`, license in `assets/licenses/Inter-OFL.txt`), `AccordomiTypography` for the Material roles, and `AccordomiTextStyles`: caption, note, reading, value, data and scale |
| `theme/Theme.kt` | `AccordomiTheme`: picks the light or dark palette from the selected theme, binds the Material theme, disables tonal elevation, and exposes the tuning marker and piano key colors (`MaterialTheme.accordomiColors`) |
| `components/Components.kt` | `AccordomiButton`, `AccordomiOutlinedButton`, `AccordomiTextButton` (4 dp radius, 40 dp minimum height), `AccordomiFilterChip`, `AccordomiTextField`, `Notice`, `StateMessage`, `Section`, `PaletteSwatch` and `StepProgress` |
| `components/Identity.kt` | The soft hexagon shape, `ProductMark`, `ErrorIllustration` and `HexagonLoader` |
| `components/BottomNavigation.kt` | `NavDestination` and `AccordomiBottomNavigation` on the tinted `navSurface` bar |
| `components/StatusPill.kt` | The soft status pill: tone container fill, 6 dp dot in the tone's border color, no outline |
| `AccordomiApp.kt` | `AccordomiFrame` (header with product mark, 20 sp title, actions and a hairline; bottom navigation at every width) and `AccordomiMark` |

The workspace is neutral with only the bottom bar tinted. Inter sets every text,
with tabular figures for readings; there is no monospace and no capitalised or
tracked label. Settings and piano details use open sections under a strong rule
rather than cards, status is shown as soft pills, and secondary actions are quiet.
Tuning markers use the palette's `success` and `warning` roles; only the piano key
colors come from the selected theme as product artwork. The pitch meter, piano note
selection, calibration workflow and stretch visualization are screen-specific.

Appearance is chosen in Settings: Light, Dark or System. Retired preset and custom
theme IDs fall back to System; their stored palette data is retained for
compatibility. The header holds the reference-tone control on Tuner and Piano, a
global product-level control for both tuning tabs.

## Screens

- Piano tuning reserves the meter even while waiting or paused, shows the actual
  C/profile target, correction guidance, confidence and drift, and fixes note and
  listening actions above navigation. Large text may scroll the content.
- Calibration accepts two separately recorded strikes, saves the note, and waits
  for Next note before advancing. Saved notes survive restarts. Calibration
  reference pitch stays frozen in the saved piano profile.
- Piano details contains the stretch curve, target table, partial measurements,
  remeasurement, profile switching and WAV/profile export. Opening/closing it
  preserves the current note. Remeasurement/export remain disabled during capture.
- Bottom navigation exposes Tuner, Piano, Settings, and About at every width, with no drawer.
- The reference tone opens as a menu from the header on Tuner and Piano. Starting
  the tone pauses capture; Piano uses the selected profile's reference and tuning targets.
- English and Italian labels cover every screen.

## Validation

Use `./gradlew testNormalDebugUnitTest lintNormalDebug assembleNormalDebug
assembleNormalDebugAndroidTest assembleNormalStoreRelease`, then run the instrumentation
APK on an emulator.
`PianoRedesignTest` checks the fixed controls and meter, reading loss, details
navigation, and large-text access. It captures real Compose light/dark previews of
the piano screen inside `AccordomiFrame`, using deterministic test measurements,
under the test application's external files directory (`ui-review/`). These are
fixture screenshots, not recordings of an acoustically validated tuning session.
