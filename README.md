<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/assets/brand/logo-dark.svg">
  <img alt="Glucose For Watch" src="docs/assets/brand/logo-light.svg" width="440">
</picture>

**Your Dexcom glucose, at a glance on your Wear OS watch.**

**English** · [Français](README.fr.md)

<img alt="Version 1.0.0" src="https://img.shields.io/badge/version-1.0.0-34A853?style=for-the-badge">
<img alt="Free" src="https://img.shields.io/badge/price-free-34A853?style=for-the-badge">
<img alt="License GPL v3" src="https://img.shields.io/badge/license-GPL%20v3-4285F4?style=for-the-badge">
<img alt="Not a medical device" src="https://img.shields.io/badge/not%20a-medical%20device-EA4335?style=for-the-badge">

<a href="https://github.com/ToXY0392/Glucose-For-Watch/releases/latest"><img alt="Download the latest release" src="https://img.shields.io/badge/%E2%AC%87%EF%B8%8F%20Download-latest%20release-FBBC04?style=for-the-badge"></a>

<br>

<img alt="Phone app screens: welcome, watch setup, home, settings and dark mode" src="docs/assets/screenshots/showcase.png" width="100%">

</div>

> [!WARNING]
> **Not a medical device, no glucose alerts.** Values are a plain copy, for information only. Keep the Dexcom app and its alerts on, and check any value there before a care decision. [Medical disclaimer](docs/legal/medical-disclaimer.md).

## 📋 At a glance

| | |
|---|---|
| 🎯 **What it does** | Mirrors every **Dexcom G7** reading to your watch, in a tile and in watch-face complications. |
| 📡 **How** | The phone app listens to the sensor over Bluetooth, next to the Dexcom app, and sends each reading to the watch. |
| 📱 **What you install** | **One app**, on the phone. It installs the watch app itself. |
| 🧰 **Tools needed** | **None**: no Android Studio, no ADB, no account. |
| 💶 **Price** | Free, open source (GPL v3). Not on Google Play. |

## ⬇️ Install

| Step | Where | What to do |
|:---:|---|---|
| **1** | 💻 Computer | Download **`glucose-for-watch-phone-<version>.apk`** from the [latest release](https://github.com/ToXY0392/Glucose-For-Watch/releases/latest) (*Assets*). |
| **2** | 🔌 USB stick or cable | Copy the APK to a USB-C stick (or a USB stick with an OTG adapter), or over a cable to the phone's *Downloads* folder. |
| **3** | 📱 Phone | Open the **Files** app, tap the APK, then **Install**. |
| **4** | 📱 Phone | Open **Glucose For Watch** and follow the setup: warning, terms, watch, Bluetooth, background sending, Dexcom Share (optional). |
| **5** | ⌚ Watch | Add the **Glucose For Watch** tile or a complication to the watch face. |

> [!TIP]
> You can also download the APK straight from the phone's browser: then go to step 3.

### 🛡️ If Android blocks the install

The app does not come from Google Play, so Android may ask for a confirmation.

| Message | What to do |
|---|---|
| "For your security, your phone is not allowed to install unknown apps" | Tap **Settings**, turn on **Allow from this source** for Files, then go back. |
| Google Play Protect: "Unverified app" or "Unsafe app" | Tap **More details › Install anyway**. |

Do this only for the APK downloaded from this repository.

### ⌚ Watch setup

| | |
|---|---|
| 🔧 **During setup** | Turn on developer options and *Wireless debugging* on the watch, then type the 6-digit code it shows. The phone installs the watch app (about 1 minute). |
| 📶 **Wi-Fi** | Phone and watch on the **same trusted Wi-Fi**, during setup only. |
| 🔒 **Afterwards** | The app turns off *Wireless debugging*; check it is off. |
| 🔁 **After reinstalling** | If the complication no longer reacts to taps, remove it and add it again on the watch face. |

## ✅ Requirements

| Device | Minimum |
|---|---|
| 📱 Phone | Android **9** (API 28) or newer |
| ⌚ Watch | Wear OS, API **30** or newer, already paired with the phone |
| 🩸 Sensor | **Dexcom G7** in use with the official Dexcom app on the same phone |

## ✨ Features

| | Feature | Details |
|:---:|---|---|
| 📡 | **Sensor over Bluetooth** | Dexcom G7 readings in *companion mode*: the Dexcom app keeps the sensor, Glucose For Watch listens. |
| ☁️ | **Dexcom Share** | Optional second source when the sensor is out of range. |
| ⌚ | **Tile and complications** | Short text, long text, ranged value. `HI` above 400 mg/dL, `LOW` below 40. One tap on the complication syncs. |
| 🛠️ | **Guided setup** | Pick the watch, install the watch app from the phone, find the sensor. |
| 🎨 | **Your way** | mg/dL or mmol/L, light or dark theme, French or English. |
| 🔒 | **Privacy** | No server, no account with us, no ads, no analytics. |

The phone app does not show glucose: it shows whether the watch and the sensor are connected.

## ⚙️ How it works

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/assets/brand/how-it-works-dark.svg">
  <img alt="Dexcom G7 sends readings over Bluetooth to the phone app, which sends them to the Wear OS watch and gets a receipt back; Dexcom Share is an optional fallback." src="docs/assets/brand/how-it-works-light.svg" width="100%">
</picture>

## 🔒 Privacy and security

| | |
|---|---|
| 📍 **Your readings** | Stay on your phone and watch. The project has no server and receives no data. |
| 🔑 **Dexcom Share sign-in** | Encrypted on the phone with an Android key. |
| 📝 **Logs** | Never contain glucose values. |
| ✍️ **Signing** | APKs signed by the publisher, ToXY. Updates install over it; a key change requires an uninstall (local data erased). |

[Privacy policy](docs/legal/privacy-policy.md) (French) · [Security policy](SECURITY.md)

## 📚 Documentation

| | Document | Content |
|:---:|---|---|
| 👤 | [User guide](docs/guide/user.md) | Install, setup, daily use, troubleshooting |
| 🩸 | [Dexcom](docs/guide/dexcom.md) | Compatibility, Dexcom Share |
| ⚖️ | [Terms of use](docs/legal/terms-of-use.md) (French) | Also: [privacy](docs/legal/privacy-policy.md), [medical disclaimer](docs/legal/medical-disclaimer.md) |
| 📖 | In-app guide | Settings › About |
| 🗂️ | [Documentation index](docs/index.md) | Everything else |

## ⚖️ License

| | |
|---|---|
| 📜 **License** | [GPL v3](LICENSE): free to use, study, modify and redistribute under its terms. |
| 🏷️ **Name and logo** | A modified version is not official and must not use the Glucose For Watch name or logo to present itself as one. |
| ✉️ **Publisher** | ToXY · ToXY0392@outlook.fr |

Use of the app is also governed by the [terms of use](docs/legal/terms-of-use.md). Copyright © 2026 ToXY.

## 🛠️ Developers

<details>
<summary><b>Build from source</b> (not needed to install the app)</summary>

<img alt="Android 9+" src="https://img.shields.io/badge/Android-9%2B%20(API%2028)-3DDC84?style=flat-square&logo=android&logoColor=white"> <img alt="Wear OS API 30+" src="https://img.shields.io/badge/Wear%20OS-API%2030%2B-4285F4?style=flat-square&logo=wearos&logoColor=white"> <img alt="Kotlin 2.5.0" src="https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?style=flat-square&logo=kotlin&logoColor=white"> <img alt="Jetpack Compose Material 3" src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white">

You need Android Studio, the **Android SDK Platform 37** and a **JDK 17+** (JBR 21 recommended).

```bash
# local.properties at the repository root (never commit it): sdk.dir=/path/to/Android/sdk
./gradlew :mobile:assembleDebug :wear:assembleDebug     # Windows: .\gradlew.bat …
```

APKs: `mobile/build/outputs/apk/debug/mobile-debug.apk` (phone) and `wear/build/outputs/apk/debug/wear-debug.apk` (watch). The release build (`:mobile:assembleRelease`) is R8-optimized and embeds the release watch APK. The standalone watch APK (`glucose-for-watch-watch-<version>.apk`) is only for a manual install with ADB.

More commands: [developer setup](docs/dev/setup.md) · [architecture](docs/dev/architecture.md).

</details>

<details>
<summary><b>Project structure</b></summary>

| Folder | Role |
|---|---|
| `mobile/` | Phone app: Bluetooth sensor, setup, sync control |
| `wear/` | Wear OS app, tile and complications |
| `core/model/` | Shared glucose and sync models |
| `core/datalayer-contract/` | Phone → watch data contract |
| `feature/dexcom-share/` | Dexcom Share client |
| `feature/sync/` | Sync logic |
| `feature/watch-install/` | Watch app installation over wireless debugging |
| `docs/` | Guides, technical docs and policies |
| `scripts/` | Development and QA tools |

</details>

<details>
<summary><b>Contributing and roadmap</b></summary>

| | |
|---|---|
| 🤝 **Contributing** | Read [CONTRIBUTING.md](CONTRIBUTING.md). Never commit credentials, `local.properties`, keystores or real glucose readings. |
| 🎨 **Coming next** | Visual upgrade: drawn first on the mockup (`sandbox/design`), then ported to the app. |
| 🔄 **Updates** | Weekly batch of library and tool updates on `sandbox/updates`: [UPDATE-SERVICE.md](docs/plan/UPDATE-SERVICE.md). |

</details>

<sub>Dexcom, Dexcom G7 and Dexcom Share are trademarks of Dexcom, Inc.; Android and Wear OS are trademarks of Google LLC. This independent project is not affiliated with or endorsed by them.</sub>
