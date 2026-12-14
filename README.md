# 🌳 Family Tree Editor

> A cross-platform family tree editor built with Kotlin Multiplatform and Compose Multiplatform

[![Kotlin](https://img.shields.io/badge/Kotlin-2.5.0-blue.svg?logo=kotlin)](http://kotlinlang.org)
[![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-1.13.0-brightgreen)](https://www.jetbrains.com/lp/compose-multiplatform/)
[![Gradle](https://img.shields.io/badge/Gradle-9.8.1-02303A.svg?logo=gradle)](https://gradle.org)
[![Support the Project](https://img.shields.io/badge/Support%20the%20Project-DonationAlerts-F57507.svg)](https://www.donationalerts.com/r/vladlerkin)

## ✨ Features

- 📊 **Interactive Tree Visualization** - Pan, zoom, and navigate your family tree
- 💾 **JSON Persistence** - Save and load family trees in JSON format
- 📝 **Markdown Export** - Export your family tree to an easy-to-read Markdown document
- 🎨 **Modern UI** - Built with Compose Multiplatform for native look and feel
- 🔍 **Inspector Panel** - View and edit individual and family details
- 🤖 **AI Genealogy Agent** - Autonomous research and expansion using professional protocols ([Documentation](ui/src/commonMain/composeResources/files/autoresearch-genealogy/README.md))
- 🔄 **In-App Auto-Updates** - Automatic GitHub Releases update checks with one-click installers on macOS, Windows, Linux, and Android

## 📦 Download

**Ready-to-use distributions are available for free!**

Get the latest version for your platform:

<div align="center">

## [⬇️ Download Latest Release](https://github.com/VladLerkin/family-tree-editor/releases)

<br/>

*Looking for what's new?* <br/>
**[📄 View Release Notes (Changelog)](https://github.com/VladLerkin/family-tree-editor/blob/main/RELEASE_NOTES.md)**

</div>

**Available platforms:**
- 🖥️ **macOS** - Universal binary (Apple Silicon)
- 🐧 **Linux** - Debian package (.deb) and AppImage
- 🪟 **Windows** - MSI installer and portable .exe
- 📱 **Android** - APK for Android 8.0+
- 📺 **Android TV** - APK for Android TV
- 🍎 **iOS** - Developer's build

> 💡 No compilation needed! Just download and run for free.

## 👤 Quick Start (For Users)

### 1. Install the App
Download the installer for your platform from [GitHub Releases](https://github.com/VladLerkin/family-tree-editor/releases) and open **Family Tree Editor**:
- **macOS:** Open the `.dmg` and drag **Family Tree Editor** into **Applications**.
- **Windows:** Run the `.msi` installer.
- **Linux:** Install the `.deb` package (`sudo apt install ./familytree_*.deb`).
- **Android / Android TV:** Install the `.apk` (enable *Install unknown apps* if prompted).

> 🔄 **Automatic Updates:** The app checks GitHub Releases for new versions on startup and shows an **Update** chip in the top bar when a newer release is available. You can also check manually anytime in **Help → About → Check for Updates** (Desktop) or **⋮ → About → Check for Updates** (Android).

### 2. Create, Open, or Import a Family Tree
- **Start a new tree:** Open **File → New** (Desktop) or **⋮ → New** (Android), then add people and families and edit their details in the **Inspector** panel.
- **Open an existing project:** Use **File → Open** (or **⋮ → Open**) to open a `.ped` / `.json` tree file.
- **Import from other genealogy tools:** Use **File → Import** (or **⋮ → Import...**) to import **GEDCOM (`.ged`)** or **`.rel`** files.
- **Save & Export:** Save via **File → Save**, or export to **GEDCOM**, **Markdown Tree**, **SVG**, or **PNG** via **File → Export**.

### 3. Configure AI & Voice Settings *(Optional — needed for AI features)*
Open **AI Tools → AI Settings...** (Desktop) or **⋮ → AI Settings...** (Android) and click **Save (✓)** after configuring:
- **AI Model Preset (for AI Text Import & Autoresearch Agent):**
  - *Cloud (recommended):* Pick **OpenAI GPT-6 Luna** and paste your **OpenAI API Key** (`sk-...`), or pick **Google Gemini 4 Hydrogen / Neon** and paste your **Google AI API Key** (`AIza...`).
  - *Local / Offline (free, no API key):* Pick **Ollama Gemma 4 E4B (local)** (requires a running local [Ollama](https://ollama.com) server at `http://localhost:11434`) or **Local Gemma 4 E4B QAT (Offline & Free, ~4GB)** for on-device execution.
- **Voice Input (Speech-to-Text):** Select **OpenAI Whisper** (uses your OpenAI key), **Google Speech-to-Text** (uses your Google AI key), or **Sherpa-ONNX (local offline)**, and optionally set your spoken language ISO code (e.g., `en`, `ru`, `ka`). On Android, grant microphone permission when prompted.
- **Autoresearch Agent *(optional)*:** To enable web & archival research (**AI Tools → Autoresearch Agent...**), add a **Tavily API Key** for web search and optional session cookies for **Pamyat Naroda** or **FamilySearch**.

### 4. Explore & Expand Your Tree
- Pan and zoom around the canvas, or use **View → Auto Layout** and **View → Reset / Fit** to organize large trees.
- Use **AI Tools → Import AI Text** or **Voice Input 🎤** to paste or dictate family stories and automatically extract people and relationships into your tree.

## 💻 Building from Source (For Developers)

### Prerequisites
- **JDK 25** (Temurin / OpenJDK)
- **Android SDK** (only needed for Android builds)
- **Xcode** (only needed for iOS builds on macOS)

### Desktop
```bash
./gradlew :app-desktop:run
```

### Android
```bash
./gradlew :app-android:installDebug
```

### iOS
```bash
./gradlew :app-ios:linkDebugFrameworkIosSimulatorArm64
```

> 📖 **Detailed guides:** [Desktop](docs/BUILD_DESKTOP.md) • [Android](docs/BUILD_ANDROID.md) • [iOS](docs/BUILD_IOS.md)

## 🏗️ Architecture

```
├── core/                   # Shared domain models & serialization
├── ui/                     # Shared Compose UI components
├── app-desktop/            # Desktop application
├── app-android/            # Android application
├── app-ios/                # iOS application
└── gradle/
    └── libs.versions.toml  # Centralized Dependency Management (Version Catalog)
```

> 📐 **Full Technical Overview:** [Technical Implementation](https://github.com/VladLerkin/family-tree-editor/blob/main/docs/TECHNICAL_OVERVIEW.md)

## 🛠️ Tech Stack & Dependencies

The project uses **Gradle Version Catalog** for centralized dependency management. All versions are defined in `gradle/libs.versions.toml`.

| Component | Version |
|-----------|---------|
| Kotlin | 2.5.0 |
| Compose Multiplatform | 1.13.0 |
| Android Compose BOM | 2026.12.00 |
| Gradle | 9.8.1 |
| Android Gradle Plugin | 9.5.3 |
| Ktor | 3.6.2 |
| JDK | 25 |
| Koog | 1.4.0 |
| Android Target SDK | 37 |

## 🐛 Troubleshooting

<details>
<summary><b>JDK Version Issues</b></summary>

Ensure you're using JDK 25:
```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 25)
```
</details>

<details>
<summary><b>Android SDK Not Found</b></summary>

Create `local.properties`:
```properties
sdk.dir=/Users/<you>/Library/Android/sdk
```
</details>

<details>
<summary><b>iOS Build Issues</b></summary>

See [iOS Troubleshooting Guide](docs/iOS_TROUBLESHOOTING.md)
</details>

<details>
<summary><b>AI & Agents Issues</b></summary>

See [AI Troubleshooting Guide](docs/AI_TROUBLESHOOTING.md)
</details>

## ❤️ Support the Project

**Family Tree Editor** is a free, open-source project built and maintained to help people research, preserve, and visualize their family history.

If you find this project useful and would like to support its ongoing development, you can make a donation via DonationAlerts:

[![Support via DonationAlerts](https://img.shields.io/badge/Support%20via%20DonationAlerts-F57507?style=for-the-badge)](https://www.donationalerts.com/r/vladlerkin)

👉 [https://www.donationalerts.com/r/vladlerkin](https://www.donationalerts.com/r/vladlerkin)

Thank you for supporting open-source! 🙏

## 📝 License

This project is licensed under the MIT License - see the LICENSE file for details.

---

<p align="center">Made with ❤️ using Kotlin Multiplatform</p>
