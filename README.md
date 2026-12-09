<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/assets/brand/logo-dark.svg">
  <img alt="Glucose For Watch" src="docs/assets/brand/logo-light.svg" width="440">
</picture>

### Your Dexcom glucose, at a glance on your watch.

**English** · [Français](README.fr.md)

<img alt="Version 1.0.0" src="https://img.shields.io/badge/version-1.0.0-34A853?style=for-the-badge">
<img alt="Free" src="https://img.shields.io/badge/price-free-5DAE4A?style=for-the-badge">
<img alt="GPL v3 licence" src="https://img.shields.io/badge/licence-GPL%20v3-7CB342?style=for-the-badge">
<img alt="Dexcom G7" src="https://img.shields.io/badge/sensor-Dexcom%20G7-C0CA33?style=for-the-badge">
<img alt="Wear OS" src="https://img.shields.io/badge/watch-Wear%20OS-F2B705?style=for-the-badge&logo=wearos&logoColor=white">
<img alt="Not a medical device" src="https://img.shields.io/badge/not%20a-medical%20device-EA4335?style=for-the-badge">

<br><br>

<img alt="A measurement curve runs from the sensor to the phone, then to the watch" src="docs/assets/brand/readme-pulse.svg" width="100%">

<a href="https://github.com/ToXY0392/Glucose-For-Watch/releases/latest"><img alt="Download" src="https://img.shields.io/badge/Download-v1.0.0-555?style=flat-square&logo=android&logoColor=white"></a>

</div>

> [!CAUTION]
> **⚕️ Not a medical device, no glucose alerts.**
> Values are a plain copy, for information only. Keep the Dexcom app and its alerts on, and check any value there before a care decision. → [Medical disclaimer](docs/legal/medical-disclaimer.md)

<div align="center">
<img alt="Phone app screens: welcome, watch setup, home, settings and dark mode" src="docs/assets/screenshots/showcase.svg" width="100%">
</div>

## 🩺 What the app does

Glucose For Watch mirrors every **Dexcom G7** reading to your Wear OS watch, in a **tile** and in watch-face **complications**.

The phone app listens to the sensor over Bluetooth, next to the official Dexcom app, then sends each reading to the watch. You install **one app only**, on the phone: it installs the watch app itself. **No developer tools** are needed.

- 📡 **Sensor over Bluetooth**, in *companion mode*: the Dexcom app keeps the sensor, Glucose For Watch listens.
- ☁️ **Dexcom Share** as an optional second source, when the sensor is out of range.
- ⌚ **Tile and complications**: `HI` above 400 mg/dL, `LOW` below 40. One tap on the complication syncs.
- 🎨 **mg/dL or mmol/L**, light or dark theme, French or English.

## 📥 Install

**You need:** an **Android 9+** phone, a **Wear OS** watch (API 30+) already paired with it, and a **Dexcom G7** in use with the Dexcom app on the same phone.

<img alt="Step 1" src="https://img.shields.io/badge/1-Download-34A853?style=for-the-badge"><br>
💻 On a computer, download **`glucose-for-watch-phone-<version>.apk`** from the [latest release](https://github.com/ToXY0392/Glucose-For-Watch/releases/latest) (*Assets*).

<img alt="Step 2" src="https://img.shields.io/badge/2-Copy-5DAE4A?style=for-the-badge"><br>
🔌 Copy it to a USB-C stick (or a USB stick with an OTG adapter), or over a cable to the phone's *Downloads* folder.

<img alt="Step 3" src="https://img.shields.io/badge/3-Install-7CB342?style=for-the-badge"><br>
📱 On the phone, open the **Files** app, tap the APK, then **Install**.

<img alt="Step 4" src="https://img.shields.io/badge/4-Set%20up-C0CA33?style=for-the-badge"><br>
🧭 Open **Glucose For Watch** and follow the guided setup: watch, Bluetooth, background sending, Dexcom Share (optional).

<img alt="Step 5" src="https://img.shields.io/badge/5-Show%20on%20the%20watch-F2B705?style=for-the-badge"><br>
⌚ Add the **Glucose For Watch** tile or a complication to the watch face.

<details>
<summary>🛡️ <b>Android blocks the install?</b></summary>

<br>

The app does not come from Google Play, so Android may ask for a confirmation:

- **"Your phone is not allowed to install unknown apps"** → tap **Settings**, turn on **Allow from this source** for Files, then go back.
- **Google Play Protect: "Unverified app" or "Unsafe app"** → tap **More details › Install anyway**.

Do this only for the APK downloaded from this repository.

</details>

<details>
<summary>⌚ <b>Good to know for the watch</b></summary>

<br>

- During setup, turn on developer options and *Wireless debugging* on the watch, then type the 6-digit code it shows. The phone installs the watch app in about a minute.
- Phone and watch must be on the **same trusted Wi-Fi**, during setup only. The app then turns off *Wireless debugging*: check it is off.
- After reinstalling, if the complication no longer reacts to taps, remove it and add it again on the watch face.

</details>

## ⚙️ How it works

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/assets/brand/how-it-works-dark.svg">
  <img alt="Dexcom G7 sends readings over Bluetooth to the phone app, which sends them to the Wear OS watch and gets a receipt back; Dexcom Share is an optional fallback." src="docs/assets/brand/how-it-works-light.svg" width="100%">
</picture>

The phone app does not show glucose: it only shows whether the watch and the sensor are connected.

## 🔒 Your data stays with you

- 📍 Readings stay on your phone and watch. **No server**, no account with us, no ads, no analytics.
- 🔑 Dexcom Share sign-in is **encrypted** on the phone with an Android key.
- 📝 Logs never contain glucose values.
- ✍️ APKs are signed by the publisher, ToXY: updates install over the previous version.

→ [Privacy policy](docs/legal/privacy-policy.md) (French) · [Security policy](SECURITY.md)

## 📚 Learn more

[User guide](docs/guide/user.md) · [Dexcom and Dexcom Share](docs/guide/dexcom.md) · [Terms of use](docs/legal/terms-of-use.md) (French) · [Medical disclaimer](docs/legal/medical-disclaimer.md) · [All documentation](docs/index.md)

The guide is also in the app: **Settings › About**.

## ⚖️ License

Free software under the **[GPL v3](LICENSE)**: you may use, study, modify and redistribute it under its terms. A modified version is not official and must not use the Glucose For Watch name or logo to present itself as one. Use of the app is also governed by the [terms of use](docs/legal/terms-of-use.md).

Publisher: **ToXY** · ToXY0392@outlook.fr · Copyright © 2026 ToXY.

## 🛠️ Developers

<details>
<summary><b>Build from source</b> (not needed to install the app)</summary>

<br>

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

<br>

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

<br>

- 🤝 Read [CONTRIBUTING.md](CONTRIBUTING.md). Never commit credentials, `local.properties`, keystores or real glucose readings.
- 🎨 Coming next: visual upgrade, drawn first on the mockup (`sandbox/design`), then ported to the app.
- 🔄 Updates: weekly batch of library and tool updates on `sandbox/updates` ([UPDATE-SERVICE.md](docs/plan/UPDATE-SERVICE.md)).

</details>

<br>

<sub>Dexcom, Dexcom G7 and Dexcom Share are trademarks of Dexcom, Inc.; Android and Wear OS are trademarks of Google LLC. This independent project is not affiliated with or endorsed by them.</sub>
