<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/assets/brand/logo-dark.svg">
  <img alt="Glucose For Watch" src="docs/assets/brand/logo-light.svg" width="440">
</picture>

**Your Dexcom glucose, at a glance on your Wear OS watch.**

The phone app listens to your Dexcom G7 over Bluetooth and sends each reading to your watch,<br>
in a tile and in watch-face complications.

**English** · [Français](README.fr.md)

<img alt="Version 1.0.0" src="https://img.shields.io/badge/version-1.0.0-34A853?style=flat-square">
<img alt="Android 9+" src="https://img.shields.io/badge/Android-9%2B%20(API%2028)-3DDC84?style=flat-square&logo=android&logoColor=white">
<img alt="Wear OS API 30+" src="https://img.shields.io/badge/Wear%20OS-API%2030%2B-4285F4?style=flat-square&logo=wearos&logoColor=white">
<img alt="Kotlin 2.5.0" src="https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?style=flat-square&logo=kotlin&logoColor=white">
<img alt="Jetpack Compose Material 3" src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white">

[Download](#download) · [Features](#features) · [How it works](#how-it-works) · [Install](#install) · [Build](#build-from-source) · [Docs](#documentation)

<br>

<img alt="Phone app screens: welcome, watch setup, home, settings and dark mode" src="docs/assets/screenshots/showcase.png" width="100%">

<sub>The app interface is in French.</sub>

</div>

> [!WARNING]
> **Not a medical device.** Readings are a copy for information only and must never be the sole basis for a treatment decision. The app sends **no glucose alerts**: keep the alerts of the official Dexcom app turned on. Read the [medical disclaimer](docs/legal/medical-disclaimer.md) (French).

## Features

- 📡 **Bluetooth sensor**: receives **Dexcom G7** readings in *companion mode*. The official Dexcom app keeps the sensor; Glucose For Watch only listens.
- ☁️ **Dexcom Share, optional**: second source when the sensor is out of range.
- ⌚ **Phone → watch**: each reading goes to the watch over the Wear OS Data Layer, with a delivery receipt.
- 🧩 **On the watch**: a tile and short-text, long-text and ranged-value complications. `HI` above 400 mg/dL, `LOW` below 40.
- 🛠️ **Guided setup**: choose the watch, install the watch app from the phone over wireless debugging, find the sensor.
- 🎨 **mg/dL or mmol/L**, light or dark theme, **French or English** (follows the phone; switch in Settings on Android 13+).
- 🔒 **Private by design**: no server, no account with us, no analytics, no ads, no Android cloud backup.

The phone app does not show glucose: it shows whether the watch and the sensor are connected.

## How it works

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/assets/brand/how-it-works-dark.svg">
  <img alt="Dexcom G7 sends readings over Bluetooth to the phone app, which sends them to the Wear OS watch and gets a receipt back; Dexcom Share is an optional fallback." src="docs/assets/brand/how-it-works-light.svg" width="100%">
</picture>

More in the [architecture guide](docs/dev/architecture.md).

## Download

**[⬇️ Latest release](https://github.com/ToXY0392/Glucose-For-Watch/releases/latest)**, in the release *Assets*:

| File | What it is |
|---|---|
| `glucose-for-watch-phone-<version>.apk` | Phone app. It contains the watch app and installs it on the watch during setup. |
| `glucose-for-watch-watch-<version>.apk` | Watch app on its own, only if you prefer to install it yourself with ADB. |

> [!IMPORTANT]
> Not on Google Play: download only the releases published in this repository.
> - Signed with the publisher key (ToXY). An update installs only over an app signed with the same key; otherwise uninstall first, which erases the app's local data.
> - Download only from this repository's releases.

## Requirements

- Android phone, **Android 9 (API 28)** or later.
- Wear OS watch, **API 30** or later, already paired with the phone.
- **Dexcom G7** in use with the official Dexcom app on the same phone.
- Phone and watch on the same Wi-Fi network, for the watch setup only.

## Install

> [!NOTE]
> No developer tools: no Android Studio, no ADB. You install the phone app only; it installs the watch app during the setup.

1. Install the phone APK. Easiest, from a computer: download `glucose-for-watch-phone-<version>.apk` from the [latest release](https://github.com/ToXY0392/Glucose-For-Watch/releases/latest), copy it to a USB-C stick (or a USB stick with an OTG adapter) and plug it into the phone, or copy it over a cable to the phone's *Downloads* folder. On the phone, open the **Files** app, tap the APK and allow installs from Files. You can also download the APK straight from the phone's browser.
   *If Android blocks the install* (the app does not come from Google Play): allow **Files** to install unknown apps when Android offers it (or Settings › Apps › Special app access › Install unknown apps). If Google Play Protect shows "Unverified app" or "Unsafe app", tap **More details › Install anyway**. Do this only for the APK downloaded from this repository.
2. Open **Glucose For Watch**, read the warning, accept the terms of use and read the privacy policy.
3. Follow the setup: choose your watch, enable developer options and *Wireless debugging* on the watch, type the 6-digit pairing code shown on the watch. The phone installs the watch app (about 1 minute).
4. Allow Bluetooth (nearby devices): the app finds the sensor used by the Dexcom app.
5. Allow background sending, so readings keep reaching the watch with the screen off.
6. Optional: sign in to **Dexcom Share** as a second source, or skip.
7. On the watch, add the **Glucose For Watch** tile or a complication.

> [!TIP]
> Run the setup on a trusted Wi-Fi network only. The app turns off the watch's *Wireless debugging* once the install is done; check it is off.

Step by step: [user guide](docs/guide/user.md), or the guide in the app (menu ☰ › About).

## Build from source

_For developers only: not needed to install the app._

Needs Android Studio, **Android SDK Platform 37** and **JDK 17+** (JBR 21 recommended).

```bash
# local.properties at the repository root (never commit it): sdk.dir=/path/to/Android/sdk
./gradlew :mobile:assembleDebug :wear:assembleDebug     # Windows: .\gradlew.bat …
```

APKs: `mobile/build/outputs/apk/debug/mobile-debug.apk` (phone) and `wear/build/outputs/apk/debug/wear-debug.apk` (watch).
Debug and release are the same app; the release build (`:mobile:assembleRelease`) is optimized with R8 and embeds the release watch APK.
More commands in the [developer setup guide](docs/dev/setup.md).

<details>
<summary><b>Project structure</b></summary>

| Path | Purpose |
|------|---------|
| `mobile/` | Phone app: Bluetooth sensor, setup, sync control |
| `wear/` | Wear OS app, tile and complications |
| `core/model/` | Shared glucose and sync models |
| `core/datalayer-contract/` | Phone-to-watch data contract |
| `feature/dexcom-share/` | Dexcom Share client |
| `feature/sync/` | Synchronization logic |
| `feature/watch-install/` | Watch app installation over wireless debugging |
| `docs/` | User guides, technical documentation and policies |
| `scripts/` | Development and QA tools |

</details>

## Privacy and security

- Readings stay on your phone and watch; the project runs no server and receives no data.
- Dexcom Share credentials, if used, are stored **encrypted** on the phone.
- Logs never contain glucose values.

Details: [privacy policy](docs/legal/privacy-policy.md) (French) · [security policy](SECURITY.md)

## Documentation

| | |
|---|---|
| 👤 [User guide](docs/guide/user.md) | Setup and everyday use |
| 🩸 [Dexcom](docs/guide/dexcom.md) | Compatibility, Dexcom Share, outages |
| ⚖️ [Terms of use](docs/legal/terms-of-use.md) | Terms, [privacy](docs/legal/privacy-policy.md), [medical disclaimer](docs/legal/medical-disclaimer.md) (French) |
| 🛠️ [Developer setup](docs/dev/setup.md) | Toolchain and build commands |
| 🧭 [Architecture](docs/dev/architecture.md) | Modules and synchronization flow |
| 📚 [Documentation index](docs/index.md) | Everything else |

## Coming next

1. 🎨 **Visual upgrade**: a branch from `sandbox/design`, where the new look is drawn on the mockup first, then ported to the app.
2. 🔄 **Update service**: one branch where every update of the app and its tools (libraries, Kotlin/AGP/Gradle, Android SDK, JDK, CI actions, agent skills) is gathered, tested and sent as one batch. In place since 2026-12-08 (`sandbox/updates`, weekly): [docs/plan/UPDATE-SERVICE.md](docs/plan/UPDATE-SERVICE.md).

## Contributing

Read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a pull request. Never commit credentials, `local.properties`, keystores or real glucose readings.

## License

Free software under the [GPL v3](LICENSE): you may use, study, modify and redistribute it under its terms. A modified version is not an official release and must not use the Glucose For Watch name or logo to present itself as one. Use of the app is also governed by the [terms of use](docs/legal/terms-of-use.md).

Copyright © 2026 ToXY.

<sub>Dexcom, Dexcom G7 and Dexcom Share are trademarks of Dexcom, Inc.; Android and Wear OS are trademarks of Google LLC. This independent project is not affiliated with or endorsed by them.</sub>
