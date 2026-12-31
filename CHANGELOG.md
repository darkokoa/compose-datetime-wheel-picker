# Changelog

All notable changes to this project will be documented in this file.

## 1.5.1 - 2026-12-31

### Changed

- Updated **Kotlin** from `2.4.20` to `2.5.0`
  ([#168](https://github.com/darkokoa/compose-datetime-wheel-picker/pull/168)).
- Updated **Compose Multiplatform** (`runtime`, `foundation`, `ui`) from `1.12.1` to `1.13.0`
  ([#169](https://github.com/darkokoa/compose-datetime-wheel-picker/pull/169)) and **Compose
  Material 3** from `1.9.0` to `1.13.0`
  ([#171](https://github.com/darkokoa/compose-datetime-wheel-picker/pull/171)). Android consumers
  building against Compose 1.13.0 require `compileSdk` 37.1 or later; `minSdk` remains 21.
- Updated **kotlinx-datetime** from `0.8.0` to `0.9.1`
  ([#173](https://github.com/darkokoa/compose-datetime-wheel-picker/pull/173)). Internal default
  time zone helpers still call `TimeZone.currentSystemDefault()`, preserving runtime compatibility
  with applications that force `kotlinx-datetime 0.8.0` on the JVM. Public picker APIs are
  unchanged.

## 1.5.0 - 2026-10-03

### Breaking changes

- **`rowCount: Int` is replaced by `rows: WheelRows`** on `WheelDatePicker`, `WheelTimePicker`,
  `WheelDateTimePicker`, and `WheelTextPicker`. `WheelRows.Count(n)` is the previous behavior
  (default `Count(3)`); migrate with `rowCount = 5` → `rows = WheelRows.Count(5)`. The drum
  always holds an odd number of rows so the selected row sits at the center with whole rows on
  both sides: an even count is laid out as the next odd number (`Count(4)` shows the same five
  rows as `Count(5)`; `Count(4).count` stays `4`). Previously an even `rowCount` rendered half a
  row cut off at each rim. `WheelTextPicker.rows` now defaults to `Count(3)` like the other
  pickers.
- **Not binary compatible with 1.4.x.** The 1.4.x signatures of the four pickers (the ones with
  `rowCount`) no longer exist in the binary, so code compiled against 1.4.x, including libraries
  that depend on this one, must be recompiled against 1.5.0. Binaries compiled against 1.3.x still
  link through the hidden compatibility overloads.

### Added

- **`WheelRows.Height(h)`** fixes the row and selector height instead of the row count and shows
  as many rows as fit, like a native iOS picker. Its intrinsic picker height is seven rows and
  its default rim angle is 90°. See [Rows](docs/rows-and-barrel.md#rows).

### Changed

- **Wheel rows are now laid out on a cylinder ("barrel projection") in all pickers**, replacing
  the previous per-row tilt and fade. With `WheelRows.Count` the rows span the drum from rim to
  rim; for odd counts the centered row is slightly taller than `height / count` and picker sizes
  are unchanged. The rim angle is configurable through the new `barrelProperties` parameter,
  created with `WheelPickerDefaults.barrelProperties(rimAngle, fadeStrength)` (angle `0` to `90`;
  strength any non-negative finite value, default `1`). The default
  `WheelPickerDefaults.barrelPropertiesFor(rows)` is 13° × (rows − 1) capped at 70° for
  `WheelRows.Count`, so 3-row wheels stay gently curved (26°) and wheels of 7 or more rows get the
  70° cap, and the full 90° for `WheelRows.Height`. Pass `90f` for the iOS look or `0f` for a flat
  wheel with no projection. Rows fade by their on-screen distance from the center, so the fade
  looks the same at any angle and also applies to a flat wheel. `fadeStrength` of `1` fades a row
  out exactly at the edge, `4` halfway there, and `0` leaves every row opaque; larger values only
  hide more rows, since alpha is clamped to `[0, 1]`. This also fixes rows more than four
  positions from the center rendering mirrored in the old implementation. Based on the
  contribution by
  [@bnrdk](https://github.com/bnrdk) in
  [#150](https://github.com/darkokoa/compose-datetime-wheel-picker/pull/150).

### Fixed

- Wheel callbacks no longer fire on first composition: initially positioning
  the wheels at `startDate`/`startTime` no longer triggers `onScrollChanged` /
  `onSnappedDateChanged` ([#71](https://github.com/darkokoa/compose-datetime-wheel-picker/issues/71)).
- Wheel callbacks no longer fire twice for a single scroll gesture: the brief
  idle gap between the end of a drag and the start of the snap fling could be
  misreported as a finished scroll ([#71](https://github.com/darkokoa/compose-datetime-wheel-picker/issues/71)).
- `startDate`/`startTime` outside the `minDate`/`maxDate` (`minTime`/`maxTime`)
  bounds is now coerced into range, keeping the initial wheel position
  consistent with the reported callback values.
- Date pickers now deduplicate consecutive `onSnappedDateChanged` notifications
  that resolve to the same date, so multiple wheel columns reporting the same
  snapped date only notify once.

## 1.4.0 - 2026-07-28

### Breaking changes

- **Removed the public `size: DpSize` parameter** from `WheelDatePicker`,
  `WheelTimePicker`, `WheelDateTimePicker`, and `WheelTextPicker`. Picker size
  is now controlled entirely through `Modifier` (`Modifier.size`, `width`,
  `height`, `fillMaxWidth`, `widthIn`, `weight`, ...). Pickers honor
  constraints from their root `Modifier` and parent layout, and shrink to fit
  parents narrower than their intrinsic width. `BoxWithConstraints`
  workarounds for responsive sizing can be removed.
- With no height constraint, the default wheel height now scales with
  `rowCount` (~42.7dp per row; `rowCount = 3` stays exactly 128.dp). Use
  `Modifier.height(128.dp)` to keep the former fixed total height for larger
  row counts.
- Renamed the public `WheelTextPicker` parameters `style` and `color` to
  `textStyle` and `textColor`.
- Added `selectedTextStyle` and `selectedTextColor` to the public
  `WheelDatePicker`, `WheelTimePicker`, `WheelDateTimePicker`, and
  `WheelTextPicker` APIs.
- These changes are **source-breaking**. Binaries compiled against 1.3.x keep
  linking through hidden compatibility overloads that restore the exact 1.3.x
  signatures; the hidden overloads will be removed in the next major release.

### Known limitations

- Pickers resolve their size via subcomposition and no longer support
  intrinsic-measurement parents (`IntrinsicSize.Min`/`Max` will throw). Pass
  an explicit `width`/`height` instead.

#### Migration

Before:

```kotlin
WheelDatePicker(size = DpSize(300.dp, 160.dp)) { }

BoxWithConstraints(Modifier.fillMaxWidth()) {
  WheelDatePicker(size = DpSize(maxWidth, 200.dp)) { }
}

WheelTextPicker(
  texts = values,
  rowCount = 3,
  size = DpSize(96.dp, 128.dp),
  style = MaterialTheme.typography.titleMedium,
  color = LocalContentColor.current,
)
```

After:

```kotlin
WheelDatePicker(modifier = Modifier.size(300.dp, 160.dp)) { }

WheelDatePicker(modifier = Modifier.fillMaxWidth().height(200.dp)) { }

WheelTextPicker(
  modifier = Modifier.size(96.dp, 128.dp),
  texts = values,
  rowCount = 3,
  textStyle = MaterialTheme.typography.titleMedium,
  textColor = LocalContentColor.current,
  selectedTextStyle = MaterialTheme.typography.titleMedium.copy(
    fontWeight = FontWeight.Bold,
  ),
  selectedTextColor = MaterialTheme.colorScheme.primary,
)
```

### Added

- Added independent text styles and colors for the selected (centered) wheel
  item.
- Applied selected-item styling to date, time, date-time, and text pickers,
  including time separators and CJK date suffixes.

### Changed

- Partial picker text styles are now resolved against the default and inactive
  styles.
- Reduced selected-index recomposition to rows whose selected state changes.
- Reduced text measurement work for CJK pickers.
- Time picker column widths now update live when the container resizes
  (removed a stale width cache).
