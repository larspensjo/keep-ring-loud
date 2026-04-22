# Keep Ring Loud

Keep Ring Loud is a simple Android app that helps make sure your phone still rings loudly for incoming calls.

It periodically checks the ringtone volume and restores it to the maximum level if it has been lowered. You can also enable or disable monitoring and run a manual check from the app.

## What It Does

- Monitors ringtone volume in the background
- Restores ringtone volume when it is too low
- Lets you run a manual check at any time
- Shows the last check time and last action in the UI

Note: periodic monitoring uses Android WorkManager, so the system-controlled background check interval is 15 minutes.

## Project Info

- Platform: Android
- Language: Kotlin
- Min SDK: 30
- Target SDK: 36

## Build In Android Studio

1. Open this folder in Android Studio.
2. Let Gradle sync finish.
3. Select a device or emulator.
4. Run the `app` configuration.

For a debug APK from Android Studio, you can also use `Build > Build Bundle(s) / APK(s) > Build APK(s)`.

## Build From PowerShell

If `JAVA_HOME` is not already configured, use Android Studio's bundled JDK:

```powershell
$env:JAVA_HOME='C:\Program Files\Android\Android Studio\jbr'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
$env:GRADLE_USER_HOME=(Join-Path (Get-Location) '.gradle-user-home')
.\gradlew.bat :app:assembleDebug
```

Run unit tests:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

## Release Builds

For signed release APK or AAB steps, see [docs/ReleaseSigning.md](docs/ReleaseSigning.md).
