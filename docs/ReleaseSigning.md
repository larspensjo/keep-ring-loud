# Release Signing Guide

This document explains how to create a signed release build for **Keep Ring Loud** and how to repeat the process for future releases.

The goal is to have one stable workflow instead of making a new detailed plan every time.

## When to Build Which Artifact

Use a signed release APK when you want to:

- install the app manually on your own phone
- test it as a normal app, outside the debug/developer workflow
- share it directly with a small number of testers

Use a signed release AAB when you want to:

- upload the app to Google Play
- use Play Internal Testing or production release tracks

For real-device validation, the most practical choice is usually a signed release APK.

## Important Concepts

Android requires release builds to be digitally signed.

There are two common models:

1. You manage the signing key yourself for direct APK distribution.
2. You use Google Play App Signing for Play releases.

If you later publish to Google Play, the recommended model is usually:

- you keep an `upload key`
- Google keeps the app signing key used for distribution

Official Android documentation:

- [Sign your app](https://developer.android.com/guide/publishing/app-signing.html)
- [Build your app for release to users](https://developer.android.com/build/build-for-release)

## Rules for This Project

- Never commit the keystore to Git.
- Never store passwords in the repo.
- Keep the keystore outside the project folder.
- Back up the keystore in at least two safe places.
- Store the passwords and key alias in a password manager.
- Reuse the same signing identity for updates to the same app.

If you lose the signing key and are distributing APKs yourself, you may lose the ability to publish updates that install as upgrades over the existing app.

For Google Play, Play App Signing provides recovery and key-management paths that do not exist for plain sideloaded APK distribution.

## First-Time Setup

Do this once.

### 1. Decide the immediate target

For now, use:

- signed release APK for manual install on your phone

Later, if publishing to Google Play:

- signed release AAB

### 2. Create a keystore

In Android Studio:

1. Open the project.
2. Click `Build > Generate Signed App Bundle or APK`.
3. Select `APK`.
4. Click `Next`.
5. In `Key store path`, click `Create new`.

Choose a keystore location outside the repo, for example somewhere under your personal documents or a dedicated secure folder. Do not place it under `KeepRingLoud/`.

You will be asked for:

- `Key store path`
- `Password`
- `Key alias`
- `Key password`
- certificate identity fields such as your name and organization

Practical advice:

- use a clear alias, for example `keepringloud-release`
- use strong passwords
- store all credentials immediately in a password manager

CLI alternative if Android Studio is unavailable:

```powershell
keytool -genkeypair -v -keystore keepringloud-release.jks -alias keepringloud-release -keyalg RSA -keysize 2048 -validity 10000
```

### 3. Back up the keystore

Back up:

- the keystore file itself
- the keystore password
- the key alias
- the key password

Recommended minimum backup pattern:

- one primary local copy
- one encrypted backup in cloud storage or external media

### 4. Build the first signed release APK

Continue in the same Android Studio flow:

1. Enter the keystore path, passwords, and key alias.
2. Click `Next`.
3. Choose build variant `release`.
4. Build the APK.

Android Studio will generate the signed APK under `app/build/outputs/apk/release/`.

## Repeat for Every Future Release

This is the reusable checklist.

### 1. Prepare the release

Before building:

- make sure the intended code is committed or otherwise clearly tracked
- increment `versionCode` to a strictly higher integer than the previous release
- update `versionName` as the user-visible version label
- run app verification for the release candidate

In this project, version values live in [app/build.gradle.kts](../app/build.gradle.kts).

### 2. Build a signed release APK

In Android Studio:

1. Click `Build > Generate Signed App Bundle or APK`.
2. Select `APK`.
3. Click `Next`.
4. Select the existing keystore file.
5. Enter:
   - keystore password
   - key alias
   - key password
6. Click `Next`.
7. Select build type `release`.
8. Build.

### 3. Install it on the phone

Transfer the APK from `app/build/outputs/apk/release/` to the phone and open it there.

You may need to allow installs from that source the first time.

When installing:

- if this is the first install, it installs as a new app
- if the app is already installed and signed with the same key, it should install as an update

Before installing, do a quick signature verification:

```powershell
apksigner verify --verbose app\build\outputs\apk\release\app-release.apk
```

### 4. Smoke-test the installed release

Check at least:

- app launches normally
- saved settings still work
- manual check works
- periodic monitoring still works
- update install works over the previous release build

Release behavior can differ from debug if minification or resource shrinking is enabled, so smoke-test real user flows and not just app launch.

## When You Want to Use Google Play

When you are ready for Play distribution:

1. Prefer `Build > Generate Signed App Bundle or APK`
2. Choose `Android App Bundle`
3. Sign it with your upload key
4. Use Play Console
5. Enable or configure Play App Signing as appropriate

For new apps, Play App Signing is the normal path.

Important:

- if you want consistent identity across multiple stores, think carefully before letting Google generate the only signing key
- if needed, provide your own signing key when setting up Play App Signing

## Optional Future Improvement

Later, we can configure release signing in Gradle or Android Studio project settings so release builds are signed more automatically.

Do not do that by storing passwords directly in version-controlled Gradle files.

If we automate this later, use one of these safer approaches:

- local `gradle.properties` not committed to Git
- environment variables
- Android Studio signing configuration stored locally

## Recovery Notes

If something goes wrong, check these first:

- Are you using the same keystore as the previous release?
- Are you using the same key alias?
- Did you enter the correct passwords?
- Did you increment `versionCode`?

Common failure cases:

- wrong key or alias: update install fails
- lost keystore: future updates become difficult or impossible outside Play-managed recovery paths
- unchanged `versionCode`: release/update problems

## Recommended Next Step for This Project

For Keep Ring Loud, the sensible next move is:

1. create one keystore
2. build one signed release APK
3. install it manually on your phone
4. use that build for real-device validation of the app's main user flows

After that, we can add a second document for the actual Play release workflow if and when you want internal testing or store publication.
