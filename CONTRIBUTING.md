# Contributing to PureTube

Thanks for your interest in improving **PureTube**! Before opening an issue or pull request, please keep PureTube's core philosophy in mind:

> **Just the video. Nothing else.**
> PureTube is intentionally link-only—no home feed, no search bar, no Shorts shelf, no comments feed, and no algorithmic recommendations.

---

## Development Setup

### Prerequisites
- **JDK 17** (Temurin / OpenJDK 17)
- **Android SDK** with platform **API 35** (`compileSdk = 35`, `minSdk = 24`)
- Android Studio (recommended) or command-line Gradle

### Build Locally

```bash
# macOS / Linux
./gradlew assembleDebug
./gradlew assembleRelease

# Windows
gradlew.bat assembleDebug
gradlew.bat assembleRelease
```

To sign release builds locally with your own keystore, copy [`keystore.properties.example`](keystore.properties.example) to `keystore.properties` (already gitignored) and fill in your keystore path and credentials.

---

## Project Standards

- **FOSS-only dependencies (F-Droid compliance):** Do not add proprietary SDKs, Google Play Services, Firebase, or analytics/telemetry libraries. Keep `dependenciesInfo` disabled in [`app/build.gradle.kts`](app/build.gradle.kts) and keep `distributionSha256Sum` pinned in [`gradle/wrapper/gradle-wrapper.properties`](gradle/wrapper/gradle-wrapper.properties).
- **Code style:** Follow official Kotlin formatting (`kotlin.code.style=official`) and the rules in [`.editorconfig`](.editorconfig).
- **UI & Design:** Use Jetpack Compose with Material 3 tonal surfaces and dynamic color tokens defined in [`Theme.kt`](app/src/main/java/com/puretube/player/ui/theme/Theme.kt).
- **Versioning:** PureTube uses `X.X.XXX` (`versionName`) with monotonically increasing `versionCode` in [`app/build.gradle.kts`](app/build.gradle.kts). Only bump versions in dedicated release commits alongside matching entries in [`PROJECT_LOG.md`](PROJECT_LOG.md) and [`AppReleaseNotes.kt`](app/src/main/java/com/puretube/player/updater/AppReleaseNotes.kt).

---

## Pull Requests

1. Fork the repository and create a focused branch from `main`.
2. Keep changes scoped and verify the app compiles cleanly (`./gradlew assembleRelease`).
3. Update documentation ([`README.md`](README.md) or [`docs/GUIDE.md`](docs/GUIDE.md)) if your change adds or modifies user-facing behavior.
4. Open a pull request describing the change and how you tested it.
