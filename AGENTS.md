Android Project — Agent Guide (AGENTS.md)

Scope
- This file applies to the entire repository rooted here.
- Follow these instructions for any file you add or modify.

General Principles
- Make minimal, surgical changes aligned with the task.
- Keep existing structure and naming unless the task requires change.
- Prefer clarity and simplicity over cleverness.
- Fix root causes, not symptoms, when feasible within scope.
- Update docs when behavior or usage changes.
- Run :app:assembleDebug after every change to verify build.

Code Style & Conventions
- Language: Kotlin (Jetpack Compose, Material 3).
- Prefer immutable data and pure functions.
- Hoist state: pass state down, events up; avoid hidden side‑effects.
- Use `remember`/`derivedStateOf` appropriately; avoid unnecessary recomposition.
- Keep composables small and focused; extract reusable UI as needed.
- Name composables with nouns (screens) or verb phrases (actions) consistently.
- Avoid one-letter variable names; keep naming descriptive and consistent.
- No inline comments unless explicitly requested; write self‑documenting code.

Android/Compose Specifics
- Strings: never hardcode user‑visible text; add to `app/src/main/res/values/strings.xml`.
- Dimensions/colors: prefer theme and tokens; avoid magic numbers in layout.
- Theming: use Material 3 and project theme; support dark mode where relevant.
- Accessibility: provide `contentDescription` for images/icons; keep tap targets >= 48dp.
- Navigation: keep routes centralized and type‑safe; avoid deep coupling between screens.
- ViewModels: use `@HiltViewModel` where DI is used; expose `StateFlow`/`UiState` only.
- Coroutines/Flow: avoid blocking the main thread; use structured concurrency.
- Persistence: if touching Room/DataStore, add/verify migrations and defaults.

Project Structure (observed)
- Package root: `com.newton.notifix`.
- App module: `app/` with Compose UI under `presentation/` (e.g., `settings/SettingsScreen.kt`).
- Keep new files within the established package folders: `presentation`, `domain`, `data`, etc., matching existing patterns.

Build & Run
- Android Studio: open project, sync Gradle, and Run.
- CLI builds (if needed):
  - Debug APK: `./gradlew :app:assembleDebug`
  - Unit tests: `./gradlew :app:testDebugUnitTest`
  - Lint (if configured): `./gradlew :app:lint`
- Do not modify signing configs or CI without explicit instruction.

Resources & Assets
- Place images in `app/src/main/res/drawable(-*)` with clear names (snake_case).
- Use vector drawables when possible; prefer `ImageVector`/`Icons` for common glyphs.
- Add new strings/dimens/colors via resources and reference them in code.

Testing
- Unit tests: `app/src/test/...` for JVM tests.
- Instrumented/UI tests: `app/src/androidTest/...` for device/emulator.
- For Compose UI, use `compose-ui-test` if tests exist; avoid adding new frameworks.
- Write focused tests near changed logic; do not broadly refactor tests.

Performance
- Avoid heavy work in composables; push to ViewModel/use cases.
- Use `Lazy*` components for lists; provide stable keys where applicable.
- Memoize expensive calculations with `remember` or move them out of composition.

Dependencies & Gradle
- Add dependencies in the appropriate Gradle files using existing version catalogs/patterns.
- Keep versions consistent; avoid upgrading toolchains unless requested.
- Sync and verify builds locally after dependency changes.

Version Control Expectations
- Keep changes minimal and atomic per task.
- Do not reformat unrelated files or reorder imports globally.
- Do not add license headers or banners unless asked.

Security & Privacy
- Do not log sensitive data from notifications or user content.
- Follow Android permission best practices; gate features behind clear user consent.

When Editing UI Screens (e.g., SettingsScreen)
- Keep settings items using consistent components (Switch/List/Navigation items).
- Use `Modifier.semantics` and `contentDescription` for accessibility where needed.
- Read/update preferences via a ViewModel; avoid reading DataStore directly in UI.

How to Propose Changes
- If a change requires broader refactor (routing, theme, DB schema), document rationale briefly in PR/commit message and adjust related docs (README/this file).

Out of Scope
- Do not alter app name, package, or signing unless explicitly requested.
- Do not introduce new modules or architectures beyond current patterns.

Contact Points (implicit)
- Use README.md for environment and release steps.
- Prefer enhancing this AGENTS.md with any new recurring patterns you implement.

