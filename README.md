# Luxe Widgets: Aesthetic Home

Aesthetic home-screen widgets companion to the LuxeVoid icon pack.

Package: `com.avero.luxewidgets`

## Widgets

- Chronos Clock
- Chronos Widget
- Battery Status
- Weather Widget
- Sunrise & Sunset
- Moon Phase
- Music Player
- Stats Widget

## Add a widget

1. Long-press the home screen and open **Widgets**.
2. Find **Luxe Widgets**.
3. Drag a widget onto the home screen and resize it as needed.

Music controls need notification access. Weather and sunrise use coarse location when granted, otherwise the device time zone.

## Build

```bash
./gradlew assembleDebug bundleRelease
```

Release signing is optional and reads `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD`. If those are unset, the release bundle is signed with the debug keystore so local builds still succeed. Do not commit a keystore or passwords.

## Tests

```bash
./gradlew testDebugUnitTest lintDebug
```
