# CLAUDE.md

Guidance for Android Studio / Gradle Android projects.

## Working Rules

- Follow the existing project structure and conventions.

## Gradle

- Use the Gradle wrapper from the repo root.
- Prefer `./gradlew` in bash and `.\gradlew.bat` in PowerShell.
- Run `:app:assembleDebug` after meaningful changes to Kotlin, XML, resources, manifest, or Gradle files.
- If verification could not be run, say so explicitly.

Common commands:

- `./gradlew :app:assembleDebug`
- `./gradlew :app:testDebugUnitTest`
- `./gradlew :app:lintDebug`
- `./gradlew :app:installDebug`

## PowerShell

If `JAVA_HOME` is not already configured, use Android Studio's bundled JDK:

```powershell
$env:JAVA_HOME='C:\Program Files\Android\Android Studio\jbr'
$env:Path="$env:JAVA_HOME\\bin;$env:Path"
$env:GRADLE_USER_HOME=(Join-Path (Get-Location) '.gradle-user-home')
.\gradlew.bat :app:assembleDebug
```

Cleanup after the build if you used a repo-local Gradle cache:

```powershell
$env:JAVA_HOME='C:\Program Files\Android\Android Studio\jbr'
$env:Path="$env:JAVA_HOME\\bin;$env:Path"
$env:GRADLE_USER_HOME=(Join-Path (Get-Location) '.gradle-user-home')
.\gradlew.bat --stop
Start-Sleep -Seconds 5
if (Test-Path '.gradle-user-home') {
    Remove-Item -LiteralPath (Resolve-Path '.gradle-user-home') -Recurse -Force
}
```
