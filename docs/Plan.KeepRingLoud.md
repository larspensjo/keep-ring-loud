# Keep Ring Loud — Detailed Implementation Plan

## Purpose

Build a simple Android app with the working name and published name **Keep Ring Loud**.

When the user explicitly enables the feature, the app should periodically check the ringtone volume and restore it to the desired level if it has been lowered. Version 1 should be as small, robust, and easy to understand as possible.

This updated plan matches the project that has already been generated:

- **UI toolkit:** classic Android **Views** (`AppCompat` + XML layout), not Compose
- **Minimum SDK:** **API 30**
- **Primary target device for testing:** real phone over USB
- **Development environment:** Windows, Android Studio, VS Code

---

## Current Starting Point

The initial Android project has now been created correctly and can be built and run on a real phone.

Confirmed so far:

- Android Studio installed
- SDK installed
- project generated correctly
- Gradle wrapper available
- app builds
- app installs and launches on the phone
- default starter screen runs successfully

This means implementation can now begin.

---

## High-Level Goals

Version 1 should deliver a small and clear Android app that:

- is **disabled by default**
- lets the user enable and disable monitoring
- checks the ringtone volume roughly every 15 minutes
- restores ringtone volume when it has dropped below the target
- uses a single simple screen
- is easy for ordinary users to understand
- can later be published for free on Google Play

---

## Non-Goals for Version 1

To keep the project small and reduce risk, version 1 should **not** include:

- a widget
- a Quick Settings tile
- Do Not Disturb features
- changing DND policy
- Samsung-specific code integrations
- foreground-service-based continuous monitoring
- backend services
- login/accounts
- ads or in-app purchases

---

## Product Definition

### App Name

- **Display name / Play title:** `Keep Ring Loud`
- **Suggested applicationId:** `se.pensjo.keepringloud`
- **Internal project name:** `keep-ring-loud`

### Short Product Description

Keep Ring Loud helps the user keep the ringtone volume at the desired level by checking it periodically and restoring it if it becomes too low.

### Target Audience

Primary:

- elderly users
- users who accidentally lower the ringtone volume
- relatives who want to make a phone more reliable

Secondary:

- any Android users who want simple ringtone monitoring without complexity

---

## Assumptions

This plan is based on the following assumptions:

1. The main problem concerns the **volume level**, not intentional DND use.
2. A check **every 15 minutes** is sufficient.
3. Exact timing is not required.
4. The app may be simple and explicit rather than “magical.”
5. Development is done on **Windows**, using **VS Code** as editor and **Android Studio** for Android tooling.
6. Primary testing is done on a real phone.

---

## Architecture for Version 1

Keep the architecture small but clean. Separate UI, storage, scheduling, and audio logic.

### Main Parts

#### 1. `MainActivity`
Responsibilities:

- host the main screen
- bind UI controls
- observe settings/status from repository
- delegate actions to simple controller logic

#### 2. `SettingsRepository`
Responsibilities:

- read and write user settings
- encapsulate DataStore
- expose **one single `Flow<AppSettings>`** that contains both settings and UI status

This is important so that:

- manual runs
- automatic worker runs
- UI refresh

all converge through the same storage path.

Do **not** add parallel state mechanisms such as ad hoc callbacks, separate SharedPreferences state, or unrelated LiveData channels.

#### 3. `VolumeEnforcer`
Responsibilities:

- read current ringtone volume
- read target volume
- compare values
- restore the volume when needed
- return a result object

This class should contain the core domain logic and should not know about the UI.

#### 4. `AudioGateway`
Responsibilities:

- abstract Android `AudioManager`
- make `VolumeEnforcer` easy to unit test
- isolate platform calls and exceptions

#### 5. `VolumeGuardWorker`
Responsibilities:

- run periodically via WorkManager
- read current settings
- call `VolumeEnforcer`
- update status in the repository

#### 6. `WorkScheduler`
Responsibilities:

- create, update, and cancel the unique periodic job
- hide WorkManager details from the UI layer

---

## Technical Stack

This section is now aligned with the generated project.

- **Language:** Kotlin
- **UI:** classic Android **Views** with XML layout
- **Background jobs:** WorkManager
- **Storage:** DataStore Preferences
- **Build system:** Gradle Kotlin DSL
- **Minimum SDK:** **API 30**
- **Target SDK:** current Play requirement when publishing
- **Version control:** Git

### Important Note About 15 Minutes

The “every 15 minutes” cadence is not just a design preference. It also aligns with **WorkManager’s minimum periodic interval**. Shorter periodic intervals are not the intended path for this version, and should not be designed around.

---

## Project Structure

A simple structure for this project should be:

```text
keep-ring-loud/
  app/
    src/main/
      java/se/pensjo/keepringloud/
        MainActivity.kt
        ui/
        domain/
          VolumeEnforcer.kt
          GuardResult.kt
          AudioGateway.kt
          AndroidAudioGateway.kt
        data/
          SettingsRepository.kt
          AppSettings.kt
        work/
          VolumeGuardWorker.kt
          WorkScheduler.kt
      res/
        layout/
          activity_main.xml
        values/
          strings.xml
        values-sv/
          strings.xml
      AndroidManifest.xml
    build.gradle.kts
  docs/
    Plan.KeepRingLoud.md
  build.gradle.kts
  gradle.properties
  settings.gradle.kts
```

### Notes

- **Do not add `App.kt`** unless a concrete need appears later.
- Keep package layout small and intentional.
- Avoid premature framework layers.

---

## Functional Requirements for Version 1

### F1. Enablement
The user must be able to enable and disable monitoring using a clear toggle.

### F2. Disabled by Default
Monitoring must be disabled the first time the app is installed.

### F3. Periodic Check
When monitoring is enabled, the app must schedule a periodic check roughly every 15 minutes.

### F4. Restore Ringtone Volume
If the ringtone volume is lower than the target volume, the app must raise it to the target volume when allowed.

### F5. Manual Check
The user must be able to start a manual check directly from the main screen.

### F6. Simple Status
The app must show at least:

- whether monitoring is active
- the last known check time
- whether the last check changed anything or not

### F7. Safe Disablement
When the user disables monitoring, the periodic job must be canceled.

### F8. Persistence
Settings must survive app restarts and phone reboots.

---

## Data Model

### `AppSettings`

Suggested fields:

```kotlin
data class AppSettings(
    val enabled: Boolean = false,
    val guardRingVolume: Boolean = true,
    val targetMode: TargetMode = TargetMode.MAX,
    val targetPercent: Int = 100, // ignored when targetMode == MAX
    val lastRunAtEpochMillis: Long? = null,
    val lastActionCode: String? = null
)
```

Use a locked set of action codes, for example:

- `"restored"`
- `"no_change"`
- `"error"`

Format human-readable text in the UI layer rather than storing localized messages in DataStore.

### `TargetMode`

```kotlin
enum class TargetMode {
    MAX,
    CUSTOM_PERCENT
}
```

### `GuardResult`

```kotlin
sealed class GuardResult {
    data object NoChange : GuardResult()
    data class VolumeRestored(
        val oldValue: Int,
        val newValue: Int
    ) : GuardResult()
    data class Error(
        val message: String
    ) : GuardResult()
}
```

---

## UI Plan

Version 1 should use **one single clear screen** implemented with classic Views.

### Suggested Main Screen

#### Title
`Keep Ring Loud`

#### Description
A short explanation, for example:

> The app checks the ringtone volume at regular intervals and restores it if it has become too low.

#### Main Controls

- Toggle: `Enable monitoring`
- Button: `Run check now`

#### Status Section

Show simple read-only information:

- `Monitoring: On/Off`
- `Last check: <timestamp>`
- `Last action: Restored volume / No change / Error`

### UI Principles

- large readable text
- clear labels
- no clutter
- no technical jargon visible to end users
- make the enabled state obvious
- avoid hidden behavior
- respect system font scaling
- provide accessibility descriptions for important controls
- test with TalkBack once before release

### Localization

Although localization was previously deferred, include **Swedish and English strings** in version 1. This is a small cost and fits the intended audience better.

---

## Audio Control Strategy

Keep the audio logic conservative in version 1.

### Recommended Scope

Handle:

- `STREAM_RING`

Avoid in version 1:

- explicit DND features
- changing DND policy
- broad ringer mode manipulation unless forced by real testing results

### Enforcement Logic

At each check:

1. Read current ringtone volume
2. Read maximum ringtone volume
3. Determine target volume
4. If current volume is below target, attempt to restore it
5. Record result for UI status

### Failure Modes

This must be handled explicitly.

#### Silent / Vibrate Edge Case
If the phone is in `RINGER_MODE_SILENT` or `RINGER_MODE_VIBRATE`, calling `setStreamVolume(STREAM_RING, ...)` may throw a `SecurityException`.

Version 1 must **catch this and return a controlled error result**, for example:

- `GuardResult.Error("Phone is on silent or vibrate")`

This prevents the app or worker from crashing and gives the UI a clear failure state.

#### Normal Volume-Lowered Case
If ringtone volume is low but the phone is still in normal ringer mode, the restore should work without special DND handling.

### Target Volume Recommendation

For version 1, default to:

- **Maximum ringtone volume**

This is the simplest and most robust behavior.

Later versions may support:

- a configurable percentage

---

## Background Execution Strategy

Version 1 should use **WorkManager** with a unique periodic job.

### Why WorkManager

Because the requirement is only a periodic check every 15 minutes, WorkManager is a good fit:

- supports periodic work
- survives reboots
- standard Android mechanism for deferrable background work
- simpler than a permanent foreground service

### Important Limitation

Periodic WorkManager jobs are **not exact**. The system may delay execution somewhat.

That is acceptable for this app because:

- the requirement is approximate
- the goal is practical reliability, not exact timing

### WorkScheduler Rules

Use **one unique periodic work item**, for example:

- unique name: `ring_volume_guard`

When monitoring is enabled:

- enqueue with `enqueueUniquePeriodicWork(...)`
- use **`ExistingPeriodicWorkPolicy.KEEP` or `UPDATE`**
- do **not** repeatedly recreate the work in a way that resets the interval unnecessarily

When monitoring is disabled:

- cancel the unique periodic job

### Reboot Persistence Note

Do **not** add a custom `BOOT_COMPLETED` receiver for version 1.

If WorkManager is correctly included as a dependency and the periodic work is scheduled properly, WorkManager handles its own rehydration after reboot.

---

## Testing Strategy

Testing should combine:

- baseline build/run validation
- manual device testing
- a small amount of focused JVM unit testing

### Unit Testing Plan

The most valuable unit tests in version 1 are for `VolumeEnforcer`, using `AudioGateway` fakes.

Cover at least:

1. below target → returns `VolumeRestored`
2. already at target → returns `NoChange`
3. gateway throws → returns `Error`

No large instrumented test suite is needed for version 1.

### Manual Test Cases

#### T1. Fresh Install
Expected:

- monitoring is off
- UI is clear
- app does not schedule work immediately

#### T2. Enable Monitoring
Expected:

- UI reflects enabled state
- periodic work is scheduled

#### T3. Disable Monitoring
Expected:

- periodic work is canceled
- UI reflects disabled state

#### T4. Manual Check with Low Volume
Expected:

- ringtone volume is raised
- status shows action taken

#### T5. Manual Check with Correct Volume
Expected:

- no change is made
- status shows no change

#### T6. App Restart
Expected:

- settings remain intact
- UI reflects stored state

#### T7. Phone Reboot
Expected:

- WorkManager restores scheduled work
- monitoring remains consistent

#### T8. Silent / Vibrate Mode
Expected:

- app does not crash
- status shows controlled error result

#### T9. Samsung Battery Behaviour
Expected:

- app remains functional under ordinary use
- if needed, user guidance is documented

#### T10. Accessibility Spot Check
Expected:

- key controls are readable and discoverable
- TalkBack can identify the main controls

---

## Risks and Mitigations

### Risk 1. Background execution is delayed
**Reason:** WorkManager is not exact.

**Mitigation:** Accept this in version 1 and describe behavior clearly.

### Risk 2. Volume changes fail in silent/vibrate mode
**Reason:** background or policy restrictions may block ringtone restoration.

**Mitigation:** catch exceptions and surface controlled error state instead of crashing.

### Risk 3. Samsung battery optimization interferes
**Reason:** Sleeping Apps / Deep Sleep may suppress background execution.

**Mitigation:** include explicit help text and test the behavior on real devices.

### Risk 4. User confusion
**Reason:** background behavior can feel invisible.

**Mitigation:** keep UI explicit and show status clearly.

---

## Samsung Battery Guidance

This is important enough to be part of the release plan.

For Samsung devices, version 1 release hardening should include a simple help text telling the user how to keep the app out of aggressive battery optimization paths, such as Sleeping Apps or Background Usage Limits.

This is documentation/help text only, not a Samsung-specific code integration.

---

## Logging and Diagnostics

Version 1 should include lightweight logging:

- worker started
- current ringtone volume
- target ringtone volume
- action taken
- any exception or failure reason

Keep logs simple and suitable for Logcat. Avoid building a custom logging framework for version 1.

---

## Step-by-Step Implementation Plan

This section is now updated to match the current situation.

### Step 0 — Commit the Clean Baseline
Goal:

- preserve the known-good generated project before changing anything

Actions:

1. verify the app still launches on the phone
2. add the English plan file under `docs/`
3. commit the clean baseline

Deliverable:

- a Git commit representing the generated starter app

### Step 1 — Replace the Starter UI
Status:

- completed

Result:

- the starter “Hello World” UI has been replaced with the intended one-screen shell
- `activity_main.xml` now contains the title, explanation text, enable-monitoring toggle, run-check-now button, and placeholder status labels
- placeholder values are still hardcoded for now, which is correct until step 2 moves them into resources
- the project builds successfully after the UI replacement

### Step 2 — Add String Resources
Goal:

- move visible text out of hardcoded layout values

Actions:

1. define English strings in `res/values/strings.xml`
2. define Swedish strings in `res/values-sv/strings.xml`
3. wire layout to string resources

Deliverable:

- the UI text comes from resources, ready for localization

### Step 3 — Add Settings Persistence with DataStore
Goal:

- persist enabled state and status

Actions:

1. add DataStore Preferences dependency
2. create `AppSettings.kt`
3. create `SettingsRepository.kt`
4. expose one `Flow<AppSettings>`
5. store:
   - enabled
   - last run time
   - last action code
6. connect UI controls to repository
7. verify app restart preserves state

Deliverable:

- toggle state survives restart

### Step 4 — Add Manual Check Logic
Goal:

- prove the core feature before adding background scheduling

Actions:

1. create `AudioGateway`
2. create `AndroidAudioGateway`
3. create `GuardResult`
4. create `VolumeEnforcer`
5. make the button trigger manual enforcement
6. update repository with result
7. display result in UI

Deliverable:

- pressing “Run check now” performs a real ringtone correction or controlled error

### Step 5 — Add Focused Unit Tests
Goal:

- lock down the core enforcement logic

Actions:

1. add fake implementation of `AudioGateway`
2. write JVM tests for:
   - below target
   - already at target
   - exception path
3. run the app module unit tests

Deliverable:

- `VolumeEnforcer` has basic automated coverage

### Step 6 — Add WorkManager Scheduling
Goal:

- run the same logic automatically

Actions:

1. add WorkManager dependency
2. create `VolumeGuardWorker`
3. create `WorkScheduler`
4. schedule unique periodic work when enabled
5. cancel it when disabled
6. use `KEEP` or `UPDATE`
7. do not add a boot receiver
8. update repository status from worker

Deliverable:

- automatic monitoring works when enabled

### Step 7 — Real Device Validation
Goal:

- prove that the app works under realistic conditions

Actions:

1. enable monitoring
2. lower ringtone volume manually
3. wait for next periodic run
4. confirm restoration
5. reboot phone and confirm persistence
6. try silent/vibrate mode and confirm controlled error
7. inspect Logcat for worker behavior

Deliverable:

- confidence that the app works on the real device

### Step 8 — Battery Optimization Guidance
Goal:

- reduce risk of background suppression on Samsung devices

Actions:

1. document the Samsung battery-optimization path
2. add simple in-app help text or dialog when enabling monitoring
3. keep the help text non-technical and short

Deliverable:

- users have actionable guidance if monitoring is suppressed

### Step 9 — Release Hardening
Goal:

- prepare a first release candidate

Actions:

1. clean UI text
2. finalize icon
3. review accessibility labels
4. check Swedish and English strings
5. review dependency versions before release
6. build release bundle
7. test release build on a real device

Deliverable:

- release candidate suitable for internal or Play testing

---

## Immediate Next Actions

Given the current state of the project, do exactly this next:

1. commit the basic UI shell
2. move the visible UI text into `res/values/strings.xml`
3. add Swedish translations in `res/values-sv/strings.xml`
4. wire the layout to string resources
5. then proceed to DataStore

Do **not** add WorkManager yet.
Do **not** add Samsung-specific code.
Do **not** jump directly to release packaging.

---

## Summary

The correct version 1 strategy is still:

- one screen
- one toggle
- one manual button
- persistent settings
- one periodic worker
- one focused audio enforcement class

The main changes in this updated plan are:

- aligned with **Views** instead of Compose
- fixed at **minSdk 30**
- explicit handling of silent/vibrate failure mode
- explicit WorkManager scheduling rules
- explicit unit tests for `VolumeEnforcer`
- explicit step-by-step implementation order from the current working baseline
