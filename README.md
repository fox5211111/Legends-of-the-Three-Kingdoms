# SanGuoSha — Unofficial Android WebView Client

**A personal Android WebView wrapper for the official SanGuoSha browser game.** Built with Kotlin and Jetpack Compose for a landscape, immersive experience on Android devices.

> **Unofficial project.** This app is not developed, endorsed, or authorized by SanGuoSha or its operators. It is maintained for personal learning and use; it does **not** host the game, replicate its backend, or include an offline version.

**Documentation languages:** **English** · [简体中文](docs/i18n/README.zh-CN.md) · [日本語](docs/i18n/README.ja-JP.md) · [한국어](docs/i18n/README.ko-KR.md) · [Español](docs/i18n/README.es-ES.md) · [Français](docs/i18n/README.fr-FR.md)

## Download the APK

Get the personal pre-release APK from the **Assets** section on [GitHub Releases](https://github.com/fox5211111/Legends-of-the-Three-Kingdoms/releases/tag/v1.0-personal).

## Overview

| Item | Details |
| --- | --- |
| Android app | SanGuoSha (三国杀) |
| Project type | Unofficial Android WebView wrapper |
| Language and UI | Kotlin, Jetpack Compose, Material 3 |
| Web engine | Android System WebView |
| Game website | [www.sanguosha.com](https://www.sanguosha.com/) |
| Minimum Android | Android 7.0 (API 24) |
| Configured version | `versionName = "1.0"`, `versionCode = 1` |
| Application ID | `com.aistudio.sanguosha.webapp` |
| Intended use | Personal, experimental; not an official distribution |

## Features

- **Official web game access:** opens the official website inside WebView; external links are delegated to Android where applicable.
- **Landscape immersive mode:** full-screen Android experience with the existing WebView rendering configuration.
- **Custom Fox splash screen:** short startup animation with a fallback display when the video cannot play.
- **Notice and preferences:** first-use disclaimer and an optional “do not remind me again” preference saved locally.
- **Browser session support:** cookies, DOM Storage, and normal WebView caching; session persistence ultimately depends on the website.
- **Lifecycle-aware media handling:** pauses/resumes WebView timers and attempts to pause/resume HTML `<audio>` / `<video>` elements when the app is backgrounded or restored. This does not guarantee control of every Web Audio or iframe sound source.
- **Error handling:** distinguishes main-page network failures, TLS/SSL certificate problems, and renderer-process termination.
- **Renderer recovery:** on supported Android versions, safely discards a failed WebView and creates a new session **when the user taps Reload**.
- **Back navigation:** navigates WebView history or uses a double-back-to-exit confirmation at the root.

**Important:** Reloading after a renderer crash can lose an unfinished game session. The app cannot restore in-memory game state managed by the website.

## Architecture

- **Host:** one `MainActivity` with Compose-driven disclaimer, startup, and game screens.
- **WebView:** `AndroidView` embeds an Android `WebView`.
- **Lifecycle:** `WebViewLifecycleCoordinator` synchronizes foreground/background events, delayed JS callbacks, and cleanup.
- **Recovery:** `GameWebViewSessionManager` tracks session generations and error states to separate old callbacks from the current WebView.
- **Tests:** JUnit and Robolectric tests cover lifecycle and recovery state; Roborazzi is available for screenshot testing.

### Key files

```text
app/
├── build.gradle.kts
└── src/
    ├── main/
    │   ├── AndroidManifest.xml
    │   ├── java/com/example/
    │   │   ├── MainActivity.kt
    │   │   ├── ui/
    │   │   │   ├── components/ErrorOverlay.kt
    │   │   │   └── screens/
    │   │   │       ├── DisclaimerScreen.kt
    │   │   │       ├── FoxStartupScreen.kt
    │   │   │       └── GameScreen.kt
    │   │   └── util/
    │   │       ├── ImmersiveUtils.kt
    │   │       └── UrlUtils.kt
    │   └── res/raw/fox_intro.mp4
    └── test/java/com/example/ui/screens/
        └── WebViewLifecycleCoordinatorTest.kt
```

## Getting started

1. Install **Android Studio** and configure a compatible Android SDK, Gradle, and JDK toolchain.
2. Clone this repository:

   ```bash
   git clone https://github.com/fox5211111/Legends-of-the-Three-Kingdoms.git
   ```

3. Open the cloned directory as an Android Studio project and sync Gradle.
4. Confirm the **local Debug signing setup** described below.
5. Connect an Android 7.0+ device with USB debugging enabled, then build and run the **Debug** variant. Internet access to the official website is required.

### Build and test

On macOS/Linux or a compatible shell:

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```

**Windows:** the repository includes `gradlew` but does not currently include `gradlew.bat`. Use Android Studio’s Gradle tasks, a compatible shell, or a correctly configured local Gradle installation.

**Signing:** the current Debug variant is configured to use a project-root `debug.keystore`, which is intentionally not stored in Git. A fresh checkout may need a local debug keystore or an adjusted *local* build setup. To update an installed APK without uninstalling it, keep the same application ID and signing certificate. Do not commit keystores or passwords.

This repository is primarily used with **Debug builds for personal use**.

## Development notes

| Phase | Work completed |
| --- | --- |
| 1 | WebView lifecycle, background audio behavior, and cleanup |
| 2 | Removed unused Android/Gradle dependencies |
| 3A | On-device runtime observations and process-memory sampling |
| 3B | Renderer-termination handling, WebView session isolation, and error/retry flows |

A local Phase 2 comparison reported the Debug APK decreasing from about **21.72 MiB to 16.04 MiB** (approximately **26.12%**); this is a test-specific result, not a promised download size.

Testing on an **OPPO K13 Turbo** reported smooth gameplay, normal foreground/background transitions, and stable later main-process memory samples. These observations do not establish performance or compatibility on all Android devices.

Baseline reviewed commit: [`0dd22e5`](https://github.com/fox5211111/Legends-of-the-Three-Kingdoms/commit/0dd22e517298d2dd55bbdd962d5ecbfbe3bf7caa).

## Limitations

- Requires the official website, an Internet connection, and a functioning Android System WebView.
- Does not contain an offline game, official game server, or standalone gameplay implementation.
- Android's `onRenderProcessGone()` API begins at API 26; API 24–25 cannot use the same recovery callback.
- Reloading may lose unsaved web-game progress; authentication persistence is not guaranteed by the wrapper.
- This is a personal Debug-oriented project, **not** a fully validated production release.
- The language links above translate the **documentation only**; the Android app itself has **not** been localized into these languages.

## Disclaimer and rights

**This is not an official SanGuoSha application and is not affiliated with, sponsored by, or approved by the game's publisher or operators.** All relevant game names, trademarks, artwork, website content, and other third-party materials belong to their respective owners. Access and use of the official website are subject to its terms and applicable law.

**License:** No `LICENSE` file is currently present in this repository. Public source visibility does not itself grant permission to redistribute the code or third-party game assets.
