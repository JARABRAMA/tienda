# Harness

This document is the local runbook for building and verifying the Tienda Android app.

## Prerequisites

- JDK compatible with the project's Android Gradle Plugin / Kotlin setup (use the JDK configured in Android Studio or `JAVA_HOME`).
- Android SDK installed.
- `local.properties` present at the repo root (gitignored).

## Local configuration

Create `local.properties` in the repo root with the required keys:

```properties
sdk.dir=C:\\Path\\To\\Android\\Sdk
SUPABASE_URL=https://your-project.supabase.co
SUPABASE_ANON_KEY=your-anon-key
```

Notes:
- `app/build.gradle.kts` reads `SUPABASE_URL` and `SUPABASE_ANON_KEY` and injects them into `BuildConfig`.
- Placeholder values are fine for local compile/unit-test verification when real Supabase access is not needed.
- Never commit real keys or `local.properties`.

## Canonical commands

Run from the repo root (`C:\Users\brayan\dev\android\tienda`). On Windows use `gradlew.bat`.

```powershell
# Compile (fast smoke check)
.\gradlew.bat :app:compileDebugKotlin

# Unit tests (default verification signal)
.\gradlew.bat :app:testDebugUnitTest

# Lint
.\gradlew.bat :app:lintDebug

# Build debug APK
.\gradlew.bat :app:assembleDebug

# Instrumentation tests (requires connected device/emulator)
.\gradlew.bat :app:connectedDebugAndroidTest
```

### Run a single unit test

```powershell
.\gradlew.bat :app:testDebugUnitTest --tests "com.jarabrama.tienda.usecases.authentication.LoginUseCaseTest"
```

## Reports

- Unit tests: `app/build/reports/tests/testDebugUnitTest/index.html`
- Lint: `app/build/reports/lint-results-debug.html`

## Baseline checklist

Run these on a clean checkout before making changes and record the result:

- [ ] `.\gradlew.bat :app:compileDebugKotlin`
- [ ] `.\gradlew.bat :app:testDebugUnitTest`
- [ ] `.\gradlew.bat :app:lintDebug`
- [ ] `.\gradlew.bat :app:assembleDebug` (optional)

Record any pre-existing failures (environment or code) so new regressions are easy to spot. If a failure is pre-existing, note it in the PR/issue context rather than hiding it in unrelated changes.

## Known notes

- Confirm the baseline on this machine: some existing tests may be out of sync with current production code (for example, verify `LoginUseCaseTest` against the current `LoginUseCase` constructor before relying on it as a green signal).
- `MainActivity` currently contains debug-only password encryption/printing on startup; avoid treating that as normal app behavior when evaluating runtime output.
