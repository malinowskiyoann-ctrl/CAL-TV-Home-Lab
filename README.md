# CAL · TV Home Lab

**A lightweight, customizable Android TV home screen for modest hardware.**

[English](README.md) · [Français](README.fr.md)

![CAL TV Home Lab home screen](docs/screenshots/accueil.jpg)

![Version](https://img.shields.io/badge/version-0.7.7-7C3AED) ![Platform](https://img.shields.io/badge/platform-Android%20TV-3DDC84) [![License: MIT](https://img.shields.io/badge/license-MIT-blue)](LICENSE)

## Overview

TV Home Lab is an experimental, family-oriented Android TV launcher built with Kotlin and Jetpack Compose for TV. It prioritizes remote-control navigation, visual personalization and rendering efficiency. The original Google launcher remains installed; changes are designed to be reversible.

**Status:** source snapshot 0.7.7 · tested on one Xiaomi MiTV-MSSP3 running Android TV 11. Wider compatibility is not yet established.

## Features

- Favorite applications and an all-apps view.
- Weather, weekly anime listings, Watch Next, HDMI inputs, recent apps and quick settings.
- CAL and neon wallpapers, plus a configurable local image carousel.
- CAL clock screensaver.
- Optional Home-button redirection through an accessibility service.

| Neon theme | CAL theme | Screensaver |
|---|---|---|
| ![](docs/screenshots/fond_neon.jpg) | ![](docs/screenshots/fond_cal.jpg) | ![](docs/screenshots/economiseur.jpg) |

## Performance-first design

The reference television has a Mali-470 GPU and approximately 1.8 GB of RAM. The design avoids expensive real-time blur, minimizes full-screen layers and uses pre-rendered wallpaper effects.

Historical measurements from the same device:

| Metric | Google launcher | TV Home Lab |
|---|---:|---:|
| Janky frames (0.6.0) | 19.6% | 8.2% |
| Foreground PSS (0.6.0) | — | 125 MB |
| Cold first display (0.5.7, compiled) | — | 0.7–0.9 s |

The jank reduction is approximately 58% relative to the baseline in that particular comparison. These are historical observations, not independently replicated results or benchmarks of 0.7.7. Memory in 0.6.0 exceeded the project's 120 MB budget.

See the [performance report](shared/reports/PERF_V0.1.md) for methods, versions and limitations.

## Build from source

Requirements: JDK 17, Android SDK with platform 36, and the included Gradle wrapper. Minimum SDK is 28; this does not establish compatibility with every Android TV device.

```bash
cd android
bash ./gradlew clean assembleRelease
```

On Windows use `gradlew.bat clean assembleRelease` from the same directory.

Output: `android/app/build/outputs/apk/release/app-release.apk`. The current release build uses local debug signing; it is not a production-signed distribution.

## Deploy and restore

Use only a television you control. Enable ADB temporarily and configure its address:

```powershell
$env:TVHOMELAB_TV = "<IP_TV>:5555"
.\tools\deployment\deploy.ps1
```

Preview launcher changes before applying:

```powershell
.\tools\deployment\enable-homelab.ps1
.\tools\deployment\enable-homelab.ps1 -Apply
```

Restore the original Google home screen:

```powershell
.\tools\rollback\restore-google.ps1 -Apply
```

See the [rollback plan](shared/reports/ROLLBACK_PLAN.md). No root is required. Disable network debugging when finished.

## Configuration and privacy

Weather city and coordinates are build-time settings in `android/gradle.properties`; Paris is the default. Weather and anime widgets use external services (Open-Meteo and AniList). The project is not fully offline. Optional accessibility, usage and media permissions support specific features; see the source and device documentation before granting them.

## Repository map

| Path | Purpose |
|---|---|
| `android/` | Kotlin application and build configuration |
| `tools/` | Deployment, rollback, diagnostics and design utilities |
| `shared/reports/` | Technical observations and historical benchmarks |
| `coordination/` | Development decisions and backlog |
| `research/` | Background research |
| `design/` | CAL design system |

[Current project state](ETAT_ACTUEL.md) (French) · [Contributing](CONTRIBUTING.md) · [Security](SECURITY.md) · [Roadmap](ROADMAP.md)

## Credits and license

Concept, design and testing: Yoann. Code, measurements and deployment executed with Claude Opus 5.5 in Claude Code. Public documentation maintained with ChatGPT assistance.

Based on [product-noob/android-tv-launcher](https://github.com/product-noob/android-tv-launcher) (MIT). Weather data by [Open-Meteo](https://open-meteo.com/); anime data via AniList. See [third-party notices](THIRD_PARTY_NOTICES.md) for component licenses and credits.

[MIT license](LICENSE). Third-party components retain their own licenses. Product names and logos belong to their owners. No affiliation with Google or Xiaomi.
