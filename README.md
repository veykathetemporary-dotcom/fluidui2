# FLUID UI 2

Kotlin + Jetpack Compose Android customization platform, prioritizing Samsung One UI.

## Current milestone
Phase 1 foundation: application shell, winter visual design system, System UI module navigation, and persistent settings.

**System integration is not active yet.** This APK is an application foundation, not a SystemUI replacement. Volume replacement requires a separately tested LSPosed module and version-specific Samsung SystemUI hooks.

## Build
Requires JDK 17 and Gradle 8.13: `gradle :app:assembleDebug`

APK: `app/build/outputs/apk/debug/app-debug.apk`

## Target
Kotlin, Jetpack Compose, Android API 29+, compile SDK 36. Galaxy S25 / Samsung One UI compatibility is a priority; device verification is pending.