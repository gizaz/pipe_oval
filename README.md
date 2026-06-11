# Android app workspace

This workspace is ready to host an Android project.

## Local environment

Android Studio is installed at:

```powershell
C:\Program Files\Android\Android Studio
```

Android SDK is installed at:

```powershell
C:\Users\user\AppData\Local\Android\Sdk
```

To enable Android tools in the current PowerShell session, run:

```powershell
.\scripts\android-env.ps1
```

If PowerShell blocks local scripts, use Command Prompt instead:

```bat
scripts\android-env.cmd
```

Then check:

```powershell
java -version
adb version
```

## Recommended stack

- Kotlin
- Jetpack Compose
- Gradle wrapper from a generated Android Studio project
- Minimum SDK: 26 or newer unless the app needs older Android versions

## Current app

The project now contains a Kotlin + Jetpack Compose Android app for pipe assessment.

Screens:

1. Method selection screen with the "Овальность" button.
2. Ovality input and calculation screen.

Implemented ovality inputs:

- Dmax, mm
- Dmin, mm
- tн, mm
- tф, mm
- Dн, mm
- p, MPa
- Δt, °C
- strength class: К52, К56, К60, К65, Х56, Х60, Х65, Х70, Х80

The result shows:

- "Ремонтопригоден" when actual ovality is less than or equal to allowed ovality.
- "Вырезать" when the condition is not met.

## Working with Codex

Good prompts for this workspace:

- "Create a Kotlin Jetpack Compose Android project here."
- "Add a login screen and run the build."
- "Review the current Android code for bugs."
- "Connect this app to a REST API."
- "Add tests for the ViewModel."

For app creation, the fastest path is usually:

1. Create a new Android Studio project in this folder.
2. Use Kotlin and Jetpack Compose.
3. Commit the generated baseline.
4. Ask Codex to implement screens, navigation, storage, API calls, and tests step by step.
