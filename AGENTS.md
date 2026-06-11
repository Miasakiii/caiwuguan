# AGENTS.md

## Cursor Cloud specific instructions

This repo is an Android app (`财务官` / `com.caiwuguan`) — Kotlin + Jetpack Compose + Hilt + Room, built with the Gradle wrapper. Build/run commands live in `README.md`; notes below are only the non-obvious cloud caveats.

### Environment
- Android SDK is installed at `$HOME/android-sdk` (platform `android-35`, `build-tools;35.0.0`, `platform-tools`). `ANDROID_HOME` is exported in `~/.bashrc` for interactive shells.
- Gradle finds the SDK via `local.properties` (`sdk.dir=$HOME/android-sdk`). This file is git-ignored and is (re)written by the startup update script, so do not commit it.
- JDK 21 is the system Java and builds/tests pass with it, even though `README.md` says "JDK 17+". No separate JDK 17 install is needed.

### Build / test / lint
- Build debug APK: `./gradlew assembleDebug` (output: `app/build/outputs/apk/debug/app-debug.apk`).
- Unit tests (pure-JVM, exercise the notification parsers / auto-accounting engine): `./gradlew testDebugUnitTest`.
- Lint: `./gradlew lintDebug`. NOTE: lint currently fails with ~5 pre-existing errors in app code (e.g. `widget/FinanceWidget.kt` ResourceType). These are existing code issues, not environment problems; add a `lint-baseline.xml` if you need a clean lint gate.

### Running the app (important limitation)
- There is **no `/dev/kvm` and no CPU virtualization** in this VM, so the Android emulator cannot boot and there is no attached device. The GUI app cannot be launched/clicked here.
- To validate changes, rely on `./gradlew assembleDebug` (compiles + packages the full app) plus `./gradlew testDebugUnitTest`. The unit tests feed real WeChat/Alipay/bank payment-notification strings through the parsers and assert the extracted transaction — this is the app's core functionality running end-to-end on the JVM.
- `androidTest` (instrumented) tests require a device/emulator and therefore cannot run in this environment.
