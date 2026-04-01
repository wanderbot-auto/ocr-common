# Repository Guidelines

## Project Structure & Module Organization
- `app/` is the Android application module. Main Java sources live in `app/src/main/java/io/github/subhamtyagi/ocr/` and are split by responsibility: `flow/` for screen orchestration, `ocr/` for engine access, `model/` for trained-data management, `repository/` for persistence, `image/` for preprocessing, and `input/` for image selection.
- UI resources are in `app/src/main/res/` with layouts in `layout/`, preferences in `xml/`, menus in `menu/`, and translations under `values-*`.
- `cropper/` is the bundled image-cropper module.
- Unit tests live in `app/src/test/java/`; add new tests beside the package they cover.
- Supporting material lives in `docs/`, `scripts/`, `fastlane/`, and `.github/workflows/`.

## Build, Test, and Development Commands
- `./gradlew.bat :app:compileDebugJavaWithJavac` - quick compile check for app Java sources.
- `./gradlew.bat :app:assembleDebug` - build a debug APK.
- `./gradlew.bat :app:testDebugUnitTest` - run JVM unit tests in `app/src/test/java`.
- `./gradlew.bat :app:lintDebug` - run Android lint for the debug variant.
- When sandboxed locally, set writable homes first if needed:
  ` $env:GRADLE_USER_HOME='.gradle-cli'; $env:ANDROID_USER_HOME='.android-home'`

## Coding Style & Naming Conventions
- Use 4-space indentation and keep Java compatible with source/target 8.
- Follow existing package naming by feature (`flow`, `ocr`, `settings`, etc.) and keep classes single-purpose.
- Class names use `UpperCamelCase`; methods and fields use `lowerCamelCase`; constants use `UPPER_SNAKE_CASE`.
- Prefer small state/effect objects over pushing more logic into `MainActivity`.
- No formatter is enforced in-repo, so match existing style and keep imports tidy.

## Testing Guidelines
- Use JUnit 4 for unit tests.
- Name test files `*Test.java` and test methods with behavior-focused names like `ensureModelReady_returnsBlockedWhenNetworkUnavailable`.
- Prioritize tests for `flow/` and other business-logic seams before UI-only code.
- Keep Android framework dependencies behind interfaces (`MainFlowRuntime`, `OcrEngine`, `ModelDataManager`) so tests can use fakes.

## Commit & Pull Request Guidelines
- Recent history favors short, imperative summaries (`Add ...`, `Fix ...`, `Refactor ...`); keep the subject line concise.
- Separate refactors from behavior changes when practical.
- PRs should include: purpose, key files touched, validation performed (`compileDebugJavaWithJavac`, `testDebugUnitTest`, etc.), and screenshots for UI/resource changes.
- Link related issues and call out translation or trained-data changes explicitly.
