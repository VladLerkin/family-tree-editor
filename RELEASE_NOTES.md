# Release Notes

This document contains the release history of the Family Tree Editor project, from the first commits to the current version 2.1.50. It highlights when new features were added, bug fixes, and CI/CD improvements.

## 2.1.x Versions (January 2027)

**v2.1.50** (2027-01-01) — Current release

* **Dependencies:** Updated Okio (`3.18.2` → `3.19.0`), AndroidX `activity-compose` (`1.13.0` → `1.13.1`), and Koog (`1.4.0` → `1.5.0`).
* **Documentation:** Updated Koog version in `README.md`.

## 2.1.x Versions (June - December 2026)

**v2.1.49** (2026-12-17)

* **Dependencies:** Updated Ktor from 3.6.2 to 3.6.3.
* **Documentation:** Updated Ktor version in `README.md`.

**v2.1.48** (2026-12-14)

* **Support the Project:** Added a "Support the Project" DonationAlerts button (opened in the system browser) to `AboutDialog` and `AboutScreen`, and added a DonationAlerts badge and section to `README.md`.
* **Maintenance:** Added `README.md` version sync check to the `update-dependencies` skill.

**v2.1.47** (2026-12-10)

* **Android Build Fix:** Configured `compileSdk` with `minorApiLevel = 1` (Android API `37.1`) in `:ui` and `:core` to satisfy Compose `1.13.0` AAR metadata checks in release builds.

**v2.1.46** (2026-12-10)

* **Android Updates & Play Protect Compatibility:** Removed `REQUEST_INSTALL_PACKAGES` permission, `FileProvider`, and in-app APK downloading on Android. In-app update checks, top-bar update chip, About dialog check button, and release notes dialog remain intact, while tapping **Download Update** now opens the APK / GitHub Release link directly in the system browser. Desktop (macOS/Windows/Linux) in-app download and installer launch remain unchanged.

**v2.1.45** (2026-12-10)

* **In-App Auto-Updates:** Added automatic GitHub Releases update checking on startup and manual checks in the About dialog/screen, with one-click download and installation support for macOS (`.dmg`), Windows (`.msi`), Linux (`.deb`), and Android (`.apk` via `FileProvider`), plus an update chip in the top bar and unit tests in `AppUpdaterTest`.
* **About Screen:** Fixed `AboutScreen` to display the actual `BuildConfig.APP_VERSION` instead of hardcoded `1.0.0`.
* **Documentation:** Added a **Quick Start (For Users)** section to `README.md` covering installation, creating/importing trees, and initial AI/Voice/Autoresearch setup, alongside a dedicated **Building from Source (For Developers)** section.

**v2.1.44** (2026-12-10)

* **Dependencies:** Updated Kotlin to 2.5.0, Compose Multiplatform to 1.13.0, and Android Compose BOM to 2026.12.00.
* **Documentation:** Updated dependency versions and badges in `README.md`.

**v2.1.43** (2026-12-01)

* **CI & Release Reliability:** Added a Gradle init script (`.github/gradle/00-maven-central-mirror.init.gradle`) to route Maven Central requests through Google's public Maven Central mirror first (with `repo.maven.apache.org` as fallback) across Android, Desktop, and iOS GitHub Actions jobs to avoid shared-IP 403/429 blocks and transient failures.
* **Workflow Diagnostics & Matrix Handling:** Enabled `fail-fast: false` for desktop matrix builds in CI and Release workflows, and added `--stacktrace` to Android and Desktop release Gradle tasks for clearer build error reporting.

**v2.1.42** (2026-12-01)

* **Google Gemini 4 Migration:** Replaced legacy `gemini-2.5-flash` and `gemini-3.8-flash` presets with **Gemini 4 Hydrogen** (`gemini-4-hydrogen`, `thinkingLevel=LOW`) and **Gemini 4 Neon** (`gemini-4-neon`, `thinkingLevel=MEDIUM`, `maxTokens=8192`). Existing saved configs using `gemini-2.5-flash` or `gemini-3.8-flash` are migrated automatically to `gemini-4-hydrogen`, and the Google STT connection test now uses `gemini-4-hydrogen`.
* **Gemini 4 Client Compatibility:** Updated `GoogleClient` to omit the deprecated `temperature` parameter on Gemini 4 models, send `generationConfig.thinkingConfig.thinkingLevel`, and filter out `thought` response parts when extracting text.
* **Dependencies:** Updated Android Gradle Plugin to 9.5.3, Android compileSdk to 37.1, Android Compose BOM to 2026.11.01, Ktor to 3.6.2, kotlinx-serialization to 1.13.0, and Koog to 1.4.0; updated versions table in `README.md`.

**v2.1.41** (2026-11-10)

* **Dependencies:** Updated Android Gradle Plugin to 9.5.1 and Ktor to 3.6.1.
* **Documentation:** Updated dependency versions in README.md.

**v2.1.40** (2026-10-23)

* **OpenAI Model Migration:** Replaced the retiring `gpt-4o-mini` (API shutdown 2027-01-14) with `gpt-6-luna` in the preset, defaults and connection test. Settings saved with `gpt-4o-mini` are migrated automatically on load, API keys are kept. OpenAI requests now send `reasoning_effort=none` (GPT-6 only) so tools keep working, and `max_completion_tokens` instead of `max_tokens`.
* **Android Voice Fix:** Google Speech recording on Android now uses `AudioRecord` (16 kHz mono WAV) instead of `MediaRecorder` with a non-existent FLAC encoder, which failed immediately with "Invalid audio encoder".
* **iOS Crash Fix:** Dropdown menus in the AI config dialog no longer crash in landscape (infinite height constraint); their height is now capped.
* **API Key Fields:** The soft keyboard no longer opens on Android/iOS when tapping an API key field; a paste button inserts the key from the clipboard.
* **Kotlin Refactoring:** Shared `WavAudio` helper replaces ~200 lines of duplicated CAF-to-WAV code in the Whisper and Google Speech clients; `Pair`/`Triple` replaced by `AiPreset` and a small data class; removed `!!` in Sherpa and web entry code; dropped an unneeded `@OptIn` for Base64.

**v2.1.39** (2026-10-21)

* **Dependencies:** Updated Compose Multiplatform to 1.12.2 and kotlinx-serialization to 1.12.0.
* **UI:** Migrated deprecated `TabRow` to `PrimaryTabRow` and `ClickableText` to `Text` with `LinkAnnotation` links in the AI config dialog, left sidebar and auto-search dialog; silenced remaining `LocalClipboardManager` deprecation warnings.
* **iOS:** Raised the deployment target to 18.5 to fix the linker version mismatch warning.
* **Agent Skills:** Linked `.claude/skills` to `.agents/skills`.

**v2.1.38** (2026-10-12)

* **CI/CD & GitHub Actions:** Updated GitHub Actions workflow steps across CI and Release to their latest major versions (`actions/checkout@v7`, `actions/setup-java@v6`, `actions/upload-artifact@v7`, `actions/download-artifact@v8`, and `softprops/action-gh-release@v3`).
* **Agent Skills:** Enhanced the `update-dependencies` skill to inspect and update GitHub Actions workflows alongside project dependencies, and removed obsolete references to `vosk`.

**v2.1.37** (2026-10-12)

* **Desktop & Build:** Prioritized Java 25 JMODs resolution for ProGuard build task, preventing incorrect fallback to Java 11 on GitHub Actions Ubuntu runners.
* **Desktop & ProGuard:** Suppressed duplicate resource and class information notes (`-dontnote **`) in desktop ProGuard configuration.

**v2.1.36** (2026-10-12)

* **AI & STT:** Completely removed Yandex AI (YandexGPT) and Yandex SpeechKit clients, configurations, and UI options from the project.

**v2.1.35** (2026-10-12)

* **Build:** Fixed Gradle 9.6+ deprecation warnings across modules (`by getting`, `by registering`, `androidLibrary`).
* **Build:** Removed deprecated `kotlin.mpp.androidSourceSetLayoutVersion` and added `kotlin.native.ignoreDisabledTargets=true` to suppress warnings on Linux CI.

**v2.1.34** (2026-10-11)

* **Dependencies:** Updated Gradle wrapper to 9.8.1.

**v2.1.33** (2026-10-11)

* **Dependencies:** Updated Kotlin to 2.4.21 and Koog to 1.3.0.

**v2.1.32** (2026-09-22)

* **CI/CD:** Fixed GitHub Actions build by updating `setup-android` to v4 to use the modern cmdline-tools.
* **Dependencies:** Updated JetBrains Compose to 1.12.1 and Android Gradle Plugin to 9.4.1.

**v2.1.31** (2026-09-22)

* **Documentation:** Update Ktor version to 3.6.0 in README.
* **Build:** Add wasmJs executable binary to UI module.

**v2.1.30** (2026-09-18)

* **Update:** Update gradle wrapper

**v2.1.29** (2026-09-14)

* **Bug Fix:** Fixed iOS compilation issue with ExperimentalForeignApi in ModelFileWriter and SherpaRecognizerManager.

**v2.1.28** (2026-09-14)

* **AI Models:** Renamed "Local Gemma 4 E4B QAT" preset to clearly indicate "Offline & Free".

**v2.1.27** (2026-09-13)

* **Feature:** Implemented robust resumable downloads for local LLM models and offline Sherpa-ONNX Voice models across platforms.
* **AI & Voice Input:** Cleaned up the AI models list by removing outdated/redundant models and properly mapping new Google Gemini versions.
* **Bug Fix:** Fixed Google Gemini API connection errors by forcing `v1` endpoint for current models.

**v2.1.26** (2026-09-11)

* **Bug Fix:** Fixed a UI freeze issue on older machines when pressing "Stop Recording". The heavy initialization of the Sherpa-ONNX model has been moved to a background thread to prevent blocking the UI.

**v2.1.25** (2026-09-11)

* **Bug Fix:** Fixed an issue where the desktop application's UI would freeze (deadlock) when stopping or cancelling voice recording.

**v2.1.24** (2026-09-11)

* **Performance:** Sped up Sherpa-ONNX model extraction on older Windows systems by adding stream buffering to the Java fallback extractor.

**v2.1.23** (2026-09-11)

* **Feature/Performance:** Implemented lightning-fast native `tar` extraction for Sherpa-ONNX Voice models across Android and Desktop, significantly reducing unpacking time.
* **UI/UX:** Enhanced the Voice Model download UI with a determinate progress bar (0-100%) during download, followed by an indeterminate "running wave" animation during extraction.
* **Bug Fix:** Fixed Desktop app hang during voice input by explicitly stopping `TargetDataLine` before thread interruption.
* **Bug Fix:** Added a robust `_SUCCESS` marker file check to the Sherpa model extraction process to prevent partial downloads from being recognized as complete.
* **Tooling:** Added `android-debug-launch` developer skill for correctly launching Android debug builds via ADB.

**v2.1.22** (2026-09-11)

* **Bug Fix:** Fixed an issue where Sherpa-ONNX Voice recognition crashed in release builds due to ProGuard/R8 obfuscating JNI fields. Added keep rules to `proguard-rules.pro`.

**v2.1.21** (2026-09-11)

* **Bug Fix:** Fixed an issue where Sherpa-ONNX model download interruptions would leave a corrupted model and silently fail.
* **Performance:** Replaced slow Java-based bzip2 compression with native `tar` extraction, reducing model extraction time from ~60 minutes to ~1 minute.
* **Bug Fix:** Fixed a crash on Android 11 (`NoSuchMethodError: removeFirst()`) in `AutoLayout.kt` by using `removeAt(0)`.

**v2.1.20** (2026-09-11)

* **Build:** Fixed Android compilation issues with Sherpa-ONNX SDK 1.13.8 by updating configuration parameters.

**v2.1.19** (2026-09-11)

* **Build:** Increased Gradle JVM heap size to 4GB to prevent R8 OutOfMemoryError during Android release builds.


**v2.1.18** (2026-09-11)

* **AI & Voice Input:** Migrated offline voice transcription from Vosk to the Sherpa-ONNX engine.
* **AI Models:** Added support for the highly optimized NVIDIA NeMo Fast Conformer CTC model for accurate Russian language recognition.
* **UI/UX:** Improved offline model download reliability and progress tracking for the Compose UI.


**v2.1.17** (2026-09-10)

* **Dependencies:** Updated `kotlin` (2.4.20), `compose` (1.12.0), `agp` (9.4.0), `okio` (3.18.2), `llamatik` (1.10.1), `compose-bom` (2026.09.00), and `koog` (1.2.0).
* **Documentation:** Updated dependency versions in README badges and tables.
* **Agent Skills:** Organized and updated agent skills according to the Agent Skills specification (`release-app`, `debug-tv`, and newly added `update-dependencies`). Added exceptions for `vosk`.

**v2.1.16** (2026-08-12)

* **Build:** Downgraded Gradle to 9.6.1.

**v2.1.15** (2026-08-12)

* **Documentation & Build:** Updated Gradle wrapper to 9.7.0 and synchronized README versions with `libs.versions.toml`.

**v2.1.14** (2026-08-12)

* **Dependencies:** Updated core libraries (Ktor to 3.5.2, Okio to 3.18.1, Llamatik to 1.10.0, and Koog to 1.1.1).

**v2.1.13** (2026-07-29)

* **UI & Mobile:** Fixed text wrapping of GitHub link and author email in the About dialog to prevent clipping on narrow screens. Fixed duplicate title, extra OK button, and double padding in Android native AlertDialog.

**v2.1.12** (2026-07-29)

* **AI & Voice Input:** Fixed Google Speech-to-Text v1 API integration by switching default model to `default` and ensuring `useEnhanced` is properly handled for v1 REST API.
* **AI Models & Presets:** Added modern Google Gemini models (`gemini-3.6-flash`, `gemini-3.5-flash`, `gemini-3.5-pro`, `gemini-2.5-flash`) to AI configuration presets.
* **AI Connection Testing:** Fixed STT connection test logic in settings dialog to test each provider using valid provider-specific models.

**v2.1.11** (2026-07-19)

* **Codebase Refactoring:** Replaced manual private backing properties with Kotlin 2.4 explicit backing fields (`field`) across the codebase.

**v2.1.10** (2026-07-19)

* **Documentation & Build:** Updated Gradle wrapper to the latest version and synchronized README versions with `libs.versions.toml`.

**v2.1.9** (2026-06-30)

* **Dependencies & Build:** Updated core dependencies (Ktor, Koin, Voyager, JNA, Llamatik, Compose BOM) to the latest stable versions. Updated Kotlin Wasm Yarn lock file to ensure successful Web builds.

**v2.1.3 - v2.1.7** (June 2026)

* Technical releases with minor improvements and fixes.

**v2.1.2** (2026-06-08)

**v2.1.1** (2026-06-08)

**v2.0.44** (2026-06-08)

* **AI & Improvements:** Fixed encoding in AI clients and optimized the performance of offline audio transcription (Vosk).

---

## 2.0.x Versions (April - June 2026)

A major update of the application's second generation, focusing on autonomous AI capabilities (including local models), improved integration, and platform stability.

**v2.0.41 - v2.0.43** (2026-06-07)

* **Fully Local AI:** Added fully offline (local AI) inference using **Llamatik** and **Metal GPU** hardware acceleration for processing texts and relationships without an internet connection.

**v2.0.40** (2026-06-05)

* **New AI Models:** Added a preset for the `Qwen 2.5 3B` model and finalized the offline audio transcription setup via Vosk.
* **Fix:** Resolved a JSON parser crash when receiving data from AI (`coerceInputValues`).

**v2.0.28 - v2.0.39** (2026-06-03 — 2026-06-04)

* **Build (Desktop/CI):** Configured a dynamic JMODs resolver for ProGuard, ensuring Java 25 support both in CI and locally. Removed `settings.json` from tracking and added a template.

**v2.0.8 - v2.0.27** (2026-04-22 — Late May 2026)

* **Genealogy Agent (AI Researcher):** Introduced deep integration with **FamilySearch** for autonomous genealogical research. Optimized profile matching, improved search precision and error handling, and increased the number of analysis iterations for the agent (2026-04-22).

---

## 1.4.x Versions (January - April 2026)

A period of architectural UI refactoring (introducing MVI/MVVM), dependency updates (Compose, Koin, Voyager), and the introduction of Markdown export.

**v1.4.37 - v1.4.44** (2026-04-12 — 2026-04-14)

* **Architecture:** A massive project refactoring, migrating to **Koin** for Dependency Injection across all platforms.
* **Build (iOS):** Fixed issues with launching iOS from Android Studio.
* **Build (Android):** Automated the synchronization of Android resources from common resources, upgraded AGP to 9.1.1.

**v1.4.20 - v1.4.36** (2026-04-03 — 2026-04-11)

* **UI Architecture:** Dialog windows were migrated to the MVI/MVVM architecture, and the **Voyager Navigator** navigation library was integrated (2026-04-03).
* **CI Stabilization:** Major fixes for Kotlin compiler warnings, introduced secure Keystore from GitHub Secrets, and removed deprecated Material 3 APIs. Improved the `[skip ci]` logic.

**v1.4.13 - v1.4.19** (2026-03-15 — 2026-04-02)

* **Feature (Export):** Implemented **family tree export to Markdown format** (2026-03-19).
* **UI Modularization:** The `MainScreen` interface and dialogs were extracted into separate Compose modules (2026-04-02).
* **Build:** Transitioned to `Version Catalog` for dependency management.

**v1.4.0 - v1.4.12** (2026-01-02 — 2026-02-12)

* **Platform Update:** Full update to Gradle 9.2.1/9.3.1, Kotlin 2.3.0, Java 25, and Compose 1.10.x.
* **Refactoring:** Applied the DRY principle to the AI configuration (AiConfigDialog, BaseAiClient) and the GEDCOM exporter. Improved UUID generation.

---

## 1.3.x Versions (November - December 2025)

The phase of adding Web support, Android TV, AI recognition integration, and significant UI improvements.

**v1.3.27** (2025-12-26)

* **New Platform (Web):** Added support for the Web platform (Wasm/JS) with native file dialogs and specific implementation for Wasm.

**v1.3.23 - v1.3.26** (2025-12-22 — 2025-12-24)

* **Android TV / Voice:** Fixed voice input on Android TV, improved Google Speech-to-Text integration. Removed Kotlin/Native-incompatible calls (System.gc) in the iOS build.

**v1.3.15 - v1.3.17** (2025-12-05 — 2025-12-06)

* **UI/UX:** Menu reorganization — all menu items were moved to the native **MenuBar** for Desktop, while mobile versions retained the "three-dot" menu (2025-12-06).
* **Improvements:** Updated platform icons, error messages, and download logic.

**v1.3.14** (2025-12-03)

* **Fix:** Fixed the voice recording stop button.

**v1.3.2 - v1.3.12** (2025-12-01 — 2025-12-02)

* A series of technical releases aimed at stabilizing the CI/CD build process for all platforms (iOS, Android, Desktop, Windows).

**New Features and Changes (between v1.3.0 and v1.3.2)**:

* **FamilySearch Integration (REL-55):** Added the architecture for the Search API and FamilySearch API integration (2025-12-01).
* **AI Audio Recognition (REL-52, REL-53, REL-54):** Added support for voice recognition in 90 languages (Yandex STT and LLMs) for Desktop and iOS, along with automatic family tree building based on audio (2025-11-22...2025-11-29).
* **AI Text Analysis (REL-51):** Added text import with automatic extraction of people and relationships (2025-11-19).
* **Interactive Canvas (REL-47, REL-45):** Added the ability to add/remove persons directly on the canvas and fixed person Drag & Drop (2025-11-16).
* **Project Management (REL-42, REL-44):** Added source records management and the loading of sample data (2025-11-15).
* **UI Improvements (REL-35, REL-39, REL-43):** Properties panel, Date Picker component, and "About" window.

**v1.3.0** (2025-11-10)

* **Feature:** GEDCOM support for the Kotlin-Multiplatform version (REL-34).
* **UI/UX:** iPhone support, added a canvas with transformations (pan & zoom) (REL-33).

---

## 1.2.x Versions (September - October 2025)

A period of active project migration from Java to Kotlin Multiplatform and setup of automated releases in GitHub CI/CD.

**v1.2.25** (2025-10-23)

* **Architecture:** Completed the project transfer from Java to Kotlin (REL-30).

**v1.2.23 - v1.2.24** (2025-10-16)

* **Feature:** Added full support for the GEDCOM 5.5.5 format (REL-29).

**v1.2.20 - v1.2.22** (2025-10-12)

* **Feature:** Complex date phrase input dialog (REL-026).
* **Feature:** Added a place field for events (REL-027).

**v1.2.0 - v1.2.19** (2025-10-10)

* **CI/CD & UI:** Intensive setup of GitHub Actions. Introduced Linux build support. Fixed media editing dialogs.

---

## Initial Releases and Prototypes (August - September 2025)

* **REL-008:** Added a custom import format (rel import format) (2025-09-28).
* **REL-006:** Basic support for GEDCOM 5.5 import and export (2025-09-26).
* **Project Start:** Initial commits (2025-08-21).
