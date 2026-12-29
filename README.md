# FLUID UI 2

Kotlin + Jetpack Compose Android customization platform, prioritizing Samsung One UI.

## Implemented source modules

- Winter glassmorphism application shell and persistent preferences.
- Live plasma snow view using Choreographer frame callbacks, perspective depth, rotation, gravity and deformed snowflake geometry.
- Legacy XposedBridge entry point intended for LSPosed, scoped to `com.android.systemui`.
- SystemUI volume-dialog hook for known AOSP-style `VolumeDialogImpl` classes.
- SystemUI-process glass volume overlay with Media, Ringtone and Alarm sliders backed by Android `AudioManager`.
- Fail-open behavior: the original panel is not suppressed unless the custom overlay attaches successfully.

## Important compatibility status

**Not yet verified on Samsung One UI or a physical device.** Samsung modifies SystemUI and may rename, move or change the volume-dialog class/method. The current hook tries known AOSP-style class names and deliberately leaves Samsung's original panel intact when no supported hook is found. The replacement uses privileged SystemUI window type 2020; it must be confirmed on the target firmware.

Physical volume buttons continue through Android's own audio policy and stream routing. This hook replaces the volume presentation when its SystemUI hook is reached; it does not globally steal key events from other apps. Slider changes use `AudioManager.setStreamVolume`.

The UI settings for blur and general animations are preferences only until their visual effects are connected. Snowflake visibility and particle intensity are connected to the renderer.

## LSPosed installation / test

1. Build and install the APK.
2. Open LSPosed Manager and enable FLUID UI 2.
3. Enable the module for **System UI** (`com.android.systemui`) only.
4. Reboot or restart System UI.
5. Press a physical volume key. If the hook is unsupported or the overlay cannot attach, Samsung's stock volume panel should remain available.
6. Check LSPosed logs for the `FluidUI2` tag and report the exact One UI / Android build if the stock panel remains.

Do not treat the hook as verified until tested on the target Galaxy S25 firmware.

## Build

Requires JDK 17 and Gradle 8.13:

```bash
gradle --no-daemon :app:assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

## Target

Kotlin, Jetpack Compose, Android API 29+, compile SDK 36. Galaxy S25 / Samsung One UI compatibility is the priority; device verification is pending.
