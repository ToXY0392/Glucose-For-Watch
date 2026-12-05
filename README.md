<div align="center">

# Glucose For Watch

**Your Dexcom glucose, at a glance on your Wear OS watch.**

An Android phone app that picks up your Dexcom G7 readings over Bluetooth and sends them to your Wear OS watch —
in a tile and watch-face complications.

**English** · [Français](README.fr.md)

<img alt="Version 1.0.0 beta" src="https://img.shields.io/badge/version-1.0.0%20beta-FBBC04?style=flat-square">
<img alt="Android 9+" src="https://img.shields.io/badge/Android-9%2B%20(API%2028)-3DDC84?style=flat-square&logo=android&logoColor=white">
<img alt="Wear OS API 30+" src="https://img.shields.io/badge/Wear%20OS-API%2030%2B-4285F4?style=flat-square&logo=wearos&logoColor=white">
<br>
<img alt="Kotlin 2.4.21" src="https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?style=flat-square&logo=kotlin&logoColor=white">
<img alt="Jetpack Compose Material 3" src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white">

[Download](#download) · [Features](#features) · [How it works](#how-it-works) · [Install](#install) · [Build from source](#build-from-source) · [Documentation](#documentation)

</div>

> [!WARNING]
> **Not a medical device.** Readings are a copy for information only and must never be the sole basis for a treatment decision. The app sends **no glucose alerts**: keep the alerts of the official Dexcom app turned on. Read the [medical disclaimer](docs/legal/medical-disclaimer.md) (French).

## Download

**[⬇️ Latest release](https://github.com/ToXY0392/Glucose-For-Watch/releases/latest)** — in the release *Assets*:

| File | What it is |
|---|---|
| `glucose-for-watch-phone-<version>.apk` | Phone app. It also contains the watch app and installs it on the watch during setup. |
| `glucose-for-watch-watch-<version>.apk` | Watch app on its own, only if you prefer to install it yourself with ADB. |

> [!IMPORTANT]
> Test builds, not distributed through Google Play, for personal sideloading only (see [License](#license)).
> - Signed with the Android **debug key**. An update installs only over an app signed with the same key; otherwise uninstall first, which erases the app's local data.
> - Download only from this repository's releases.

## Features

| | |
|---|---|
| 📡 **Bluetooth sensor** | Receives **Dexcom G7** readings in *companion mode*: the official Dexcom app keeps the sensor, Glucose For Watch only listens |
| ☁️ **Dexcom Share (optional)** | Second source when the sensor is out of range |
| ⌚ **Phone → watch** | Sends each reading to the watch over the Wear OS Data Layer, with a delivery receipt |
| 🧩 **Watch surfaces** | Tile, and short-text, long-text and ranged-value complications; `HI` above 400 mg/dL, `LOW` below 40 |
| 🛠️ **Guided setup** | Choose the watch, install the watch app from the phone over wireless debugging, find the sensor |
| 📏 **Units** | **mg/dL** or **mmol/L** |
| 🔒 **Private by design** | No server, no account with us, no analytics, no ads, no Android cloud backup |

The phone app does not show glucose: it shows whether the watch and the sensor are connected.

## How it works

```mermaid
flowchart LR
    S["🩸 Dexcom G7<br/>(Bluetooth)"] -->|"companion mode,<br/>about every 5 min"| P["📱 Phone app<br/>sync engine"]
    D["☁️ Dexcom Share<br/>(optional)"] -.->|"fallback"| P
    P -->|"/glucose/latest"| W["⌚ Wear OS app<br/>tile · complications"]
    W -.->|"/glucose/watch/ack"| P
```

More in the [architecture guide](docs/dev/architecture.md).

## Requirements

| To use the apps | To build from source |
|---|---|
| Android phone, **Android 9 (API 28)** or later | Android Studio with the Android SDK |
| Wear OS watch, **API 30** or later, already paired with the phone | **Android SDK Platform 37** |
| **Dexcom G7** in use with the official Dexcom app on the same phone | **JDK 17+** (JBR 21 recommended) |
| Phone and watch on the same Wi-Fi network, for the watch setup only | |

## Install

1. Install the phone APK from the [latest release](https://github.com/ToXY0392/Glucose-For-Watch/releases/latest) (allow installs from your browser or file manager when Android asks).
2. Open **Glucose For Watch**, read the warning and accept the terms of use and privacy policy.
3. Follow the setup: choose your watch, enable developer options and *Wireless debugging* on the watch, type the pairing code shown on the watch. The phone installs the watch app.
4. **Turn off *Wireless debugging* on the watch** once setup is done. Only use a trusted Wi-Fi network for setup.
5. Allow Bluetooth (nearby devices): the app finds the sensor used by the Dexcom app.
6. On the watch, add the **Glucose For Watch** tile or a complication.

Step-by-step guide: [user guide](docs/guide/user.md).

## Build from source

**1. Point Gradle to your Android SDK** in a `local.properties` file at the repository root (never commit it):

```properties
sdk.dir=/path/to/Android/sdk
```

**2. Build both debug APKs:**

```bash
./gradlew :mobile:assembleDebug :wear:assembleDebug     # Windows: .\gradlew.bat …
```

| APK | Output |
|---|---|
| 📱 Phone | `mobile/build/outputs/apk/debug/mobile-debug.apk` |
| ⌚ Watch | `wear/build/outputs/apk/debug/wear-debug.apk` |

> [!NOTE]
> Debug and release builds are the same app. The **release** build (`:mobile:assembleRelease`, which embeds the release watch APK) is optimized with R8 and not debuggable.

More commands in the [developer setup guide](docs/dev/setup.md).

## Project structure

| Path | Purpose |
|------|---------|
| `mobile/` | Android phone app: Bluetooth sensor, setup, sync control |
| `wear/` | Wear OS app, tile and complications |
| `core/model/` | Shared glucose and sync models |
| `core/datalayer-contract/` | Phone-to-watch data contract |
| `feature/dexcom-share/` | Dexcom Share client |
| `feature/sync/` | Synchronization logic |
| `feature/watch-install/` | Watch app installation over wireless debugging |
| `docs/` | User guides, technical documentation and policies |
| `scripts/` | Development and QA tools |

## Privacy and security

- 📍 Readings stay on your phone and watch; the project runs no server and receives no data.
- 🔐 Dexcom Share credentials, if used, are stored **encrypted** on the phone.
- 🙈 Logs never contain glucose values.
- 🚫 Never commit credentials, `local.properties`, keystores or real glucose readings.

Details: [privacy policy](docs/legal/privacy-policy.md) (French) · [security policy](SECURITY.md)

## Documentation

| Guide | |
|---|---|
| 👤 [User guide](docs/guide/user.md) | Setup and everyday use |
| 🩸 [Dexcom](docs/guide/dexcom.md) | Compatibility, Dexcom Share, outages |
| ⚖️ [Terms of use](docs/legal/terms-of-use.md) | Terms, [privacy](docs/legal/privacy-policy.md), [medical disclaimer](docs/legal/medical-disclaimer.md) (French) |
| 🛠️ [Developer setup](docs/dev/setup.md) | Toolchain and build commands |
| 🧭 [Architecture](docs/dev/architecture.md) | Modules and synchronization flow |
| 📚 [Documentation index](docs/index.md) | Everything else |

## Contributing

Read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a pull request. Changes are reviewed through pull requests and the repository's automated checks.

## License

The [license](LICENSE) allows downloading and installing official APKs published by the copyright holder in this repository, for **personal, non-commercial sideloading** on devices you own or control. It does not allow redistribution, modification, commercial use or app-store publication. Use of the app is also governed by the [terms of use](docs/legal/terms-of-use.md).

Dexcom, Dexcom G7 and Dexcom Share are trademarks of Dexcom, Inc.; Android and Wear OS are trademarks of Google LLC. This independent project is not affiliated with or endorsed by them.
