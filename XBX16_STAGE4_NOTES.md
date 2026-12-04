# Xbx16 — Stage 4: HP Kentang Single-Switch Profile

## Goal

Add a single master switch for a conservative performance profile without
rewriting the user's saved global or per-game preferences, or replacing the
existing Xbox core/Vulkan renderer.

## Implemented in this source revision

- Added `hp_kentang_mode_enabled`, off by default, to the existing Android
  SharedPreferences file. The switch changes only this mode flag.
- The effective settings passed to a game while the mode is active are:
  - render scale: `0.5x`;
  - uncapped presentation: disabled;
  - FXAA: disabled;
  - upscaling: bilinear;
  - cached-shader prebuild: enabled;
  - Android adaptive thermal handling: requested while the mode is active,
    with sustained-performance mode requested only if the device supports it.
- These are effective overrides. The prior global render scale, uncapped,
  FXAA, upscaler, shader preference, and saved per-game overrides are not
  rewritten. Turning the mode off makes the prior stored values effective
  again. The prior profile does not need a destructive reset or key-by-key
  restore because the mode never writes over those values.
- Existing per-game preferences still remain in their current storage and are
  shown as retained while a global low-load profile is active.
- The thermal listener keeps the HP profile's `0.5x` target when Android reports
  MODERATE or higher; the existing legacy adaptive-only profile continues to
  request `1x`. The existing native path applies runtime scale changes at the
  next HLE GPU `DEVICE_CREATE` / `DEVICE_RESET`, not necessarily immediately.
- The FPS overlay now labels HP Kentang mode when active. Existing FPS and
  frame-time measurements and thermal-level labels are retained.
- Device diagnostics include the HP Kentang mode state.
- Added a native header-only unit test for render-scale arithmetic, covering
  nonzero 0.5x extents, rounding, signed edges, coordinate conversion, supported
  scale values, and invalid-value fallback.

## Deliberately not forced

- Async shader behavior remains the user's saved choice because compiling
  asynchronously can trade stalls for temporarily skipped draws.
- No fake texture-cache, GPU-clock, CPU-clock, RAM-cleaning, or background-kill
  controls were added. The inspected Android settings do not expose safe,
  general-purpose controls for those things.
- No Xbox CPU emulation, HLE Vulkan renderer architecture, audio, input, disc
  parsing, save data, save states, game images, or package/namespace code was
  rewritten for this profile.

## Validation

- `tests/hle/test_render_scale.c` compiled with the available system C compiler
  using `-std=c11 -Wall -Wextra -Werror` and passed (`render scale helpers: ok`).
- Android XML parsing, resource-name validation, and source consistency checks
  are performed during the packaging pass for this revision.
- A full Android/Kotlin build and hardware runtime tests have **not** passed in
  this environment. The Gradle wrapper attempted to download Gradle 9.1.0 but
  failed with `UnknownHostException: services.gradle.org` before compilation.
- This archive's `android/app/src/main/jniLibs` does not contain the native
  application libraries needed for an installable APK. Build the native core
  with the documented FEX submodules and `NC_DEPS`, run
  `bash tools/native/app-libs.sh`, then build the Android APK.
- No physical-device measurements were available. FPS stability, actual device
  temperatures, game compatibility, and thermal recovery have not been
  benchmarked; no FPS or temperature improvement is claimed.

## Important limits

The profile reduces rendering workload in the supported HLE Vulkan scale path,
but a lower scale does not fix CPU emulation bottlenecks or unsupported games.
Android thermal status is a coarse status level rather than a Celsius reading.
Prebuilding shaders can increase startup time. Runtime scale changes are subject
to the existing HLE GPU device-reset mechanism, and the operating system/vendor
still controls actual CPU/GPU throttling.
