# XBX16 Dashboard UI — Stage 5 Notes

## Scope
- Added `android/app/src/main/java/com/rfandango/haku_x/ui/DashboardHomeScreen.kt` as a new Jetpack Compose home/dashboard presentation.
- Updated `ui/HakuXApp.kt` to use the new Home screen after migration/setup and route existing cards to the pre-existing Library and Settings screens.
- Left native emulation, rendering, audio, controllers, ISO/XISO, saves, game scanning and existing Library/Settings screen implementations untouched by this dashboard UI change.

## Dashboard presentation
- Green Xbox-inspired gradient background with custom Canvas wave shapes.
- XBX16 identity mark, top navigation, profile area, main five-card row, three lower information panels, controller hint labels, live system clock and battery level.
- `Play Game`, `My Games`, and `Game Library` open the existing game library. `Settings` opens the existing settings page.
- `Favorites` and `Media` are not separate implemented features in this source tree; taps display a notice rather than inventing a fake screen or fake data.
- Profile label is local and does not invent an Xbox Live account or gamerscore. Version reads the app's actual `BuildConfig.VERSION_NAME`.

## Validation status
- Source-level changes are limited to the new dashboard file, route update and this note.
- Gradle compilation was attempted with `./gradlew :app:compileDebugKotlin --offline`, but the wrapper attempted to download Gradle 9.1.0 and failed because `services.gradle.org` could not be resolved. Therefore Kotlin compilation, APK creation, on-device visual comparison and regression testing remain unverified.
- This archive must not be treated as a verified APK build.
