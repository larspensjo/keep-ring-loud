# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

**Keep Ring Loud** — an Android app (applicationId `se.pensjo.keepringloud`) that periodically checks the ringtone volume and restores it when it has been lowered. Version 1 is intentionally minimal: one screen, one toggle, one manual button, one periodic worker. Development is on Windows with Android Studio + VS Code; primary test device is a real Samsung phone.

See [docs/Plan.KeepRingLoud.md](docs/Plan.KeepRingLoud.md) for the full product plan, phased milestones, and explicit non-goals. Treat the plan as the source of truth for scope — do not add features listed under "Non-Goals for Version 1" (widgets, QS tile, DnD handling, ringer-mode manipulation, Samsung-specific hacks, telemetry, accounts, ads).

## Current State vs. Target Architecture

The repository is currently at **Phase 0/1** of the plan: a freshly generated Android Studio project with a single empty `MainActivity` + `activity_main.xml` using AppCompat + ConstraintLayout (classic Views). The target architecture in the plan is Jetpack Compose + WorkManager + DataStore with packages `ui/`, `domain/`, `data/`, `work/` — **none of that exists yet**. When implementing, follow the phase order in the plan (UI skeleton → DataStore → `VolumeEnforcer` → `VolumeGuardWorker` + `WorkScheduler`), and keep `VolumeEnforcer` UI-agnostic so the scheduler can later be swapped for a foreground service if Android tightens background audio rules.

## Build Commands

Gradle wrapper is committed. From repo root (bash on Windows — use `./gradlew`, not `gradlew.bat`):

- Build debug APK: `./gradlew :app:assembleDebug`
- Install on connected device: `./gradlew :app:installDebug`
- Unit tests (JVM): `./gradlew :app:testDebugUnitTest`
- Single unit test: `./gradlew :app:testDebugUnitTest --tests "se.pensjo.keepringloud.ClassName.methodName"`
- Instrumented tests (needs device/emulator): `./gradlew :app:connectedDebugAndroidTest`
- Lint: `./gradlew :app:lintDebug`
- Clean: `./gradlew clean`

## Toolchain

- Kotlin, AGP `9.1.1`, Java 11 source/target, `minSdk = 30`, `targetSdk = 36`, `compileSdk = 36.1`.
- Dependency versions are centralised in [gradle/libs.versions.toml](gradle/libs.versions.toml) — add new libs there via the version catalog, not inline in `build.gradle.kts`.
- `local.properties` holds the local Android SDK path and is git-ignored; never commit it.
