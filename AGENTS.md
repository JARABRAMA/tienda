# Tienda - Agent Instructions

## Project
- Android app (single Gradle module: `:app`)
- Kotlin, Jetpack Compose, Navigation Compose, Hilt, Supabase (PostgREST via Ktor OkHttp), JBCrypt
- Package: `com.jarabrama.tienda`
- Build: Gradle Kotlin DSL with version catalog (`gradle/libs.versions.toml`)

## Layout
- `app/src/main/java/com/jarabrama/tienda/ui/` - Compose screens, navigation (`TiendaNavHost`), theme, viewmodels, UI state/events
- `app/src/main/java/com/jarabrama/tienda/domain/` - models, ports, exceptions
- `app/src/main/java/com/jarabrama/tienda/usecases/` - business logic (authentication, user)
- `app/src/main/java/com/jarabrama/tienda/infrastructure/` - Supabase repositories/DTOs and security implementations
- `app/src/main/java/com/jarabrama/tienda/di/` - Hilt modules (`RepositoryModule`, `SupabaseModule`)
- `app/src/test/java/com/jarabrama/tienda/` - JVM unit tests (JUnit 4, MockK, kotlinx-coroutines-test)
- `app/src/androidTest/java/com/jarabrama/tienda/` - instrumentation tests (require device/emulator)

## Setup
- Requires an Android SDK; `local.properties` must set `sdk.dir`.
- `local.properties` must also provide `SUPABASE_URL` and `SUPABASE_ANON_KEY` (injected into `BuildConfig` by `app/build.gradle.kts`).
- Never commit secrets or `local.properties`.

## Commands
Run from the repo root (`C:\Users\brayan\dev\android\tienda`). On Windows use `gradlew.bat`.

```powershell
# Compile (fast smoke check)
.\gradlew.bat :app:compileDebugKotlin

# Unit tests (default verification signal)
.\gradlew.bat :app:testDebugUnitTest

# Run a single unit test
.\gradlew.bat :app:testDebugUnitTest --tests "com.jarabrama.tienda.usecases.authentication.LoginUseCaseTest"

# Lint
.\gradlew.bat :app:lintDebug

# Build debug APK
.\gradlew.bat :app:assembleDebug

# Instrumentation tests (requires connected device/emulator)
.\gradlew.bat :app:connectedDebugAndroidTest
```

## Reports
- Unit tests: `app/build/reports/tests/testDebugUnitTest/index.html`
- Lint: `app/build/reports/lint-results-debug.html`

## Conventions
- Keep changes consistent with existing package/layer boundaries: UI -> use cases -> domain ports; infrastructure implements ports; DI wires bindings.
- Follow existing Kotlin/Compose/Hilt patterns used in nearby files.
- For new behavior or bug fixes, create or update the relevant test class first to define the expected behavior, then implement the production code until the tests pass. Mock ports/dependencies with MockK.
- Do not hardcode secrets; read configuration via `BuildConfig` / local properties.
- Avoid committing generated/build outputs (`build/`, `.gradle/`, local IDE files are ignored).
