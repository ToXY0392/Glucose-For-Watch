<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/assets/brand/logo-dark.svg">
  <img alt="Glucose For Watch" src="docs/assets/brand/logo-light.svg" width="440">
</picture>

**Votre glycémie Dexcom, d’un coup d’œil sur votre montre Wear OS.**

[English](README.md) · **Français**

<img alt="Version 1.0.0" src="https://img.shields.io/badge/version-1.0.0-34A853?style=for-the-badge">
<img alt="Gratuit" src="https://img.shields.io/badge/prix-gratuit-34A853?style=for-the-badge">
<img alt="Licence GPL v3" src="https://img.shields.io/badge/licence-GPL%20v3-4285F4?style=for-the-badge">
<img alt="Pas un dispositif médical" src="https://img.shields.io/badge/pas%20un-dispositif%20m%C3%A9dical-EA4335?style=for-the-badge">

<a href="https://github.com/ToXY0392/Glucose-For-Watch/releases/latest"><img alt="Télécharger la dernière version" src="https://img.shields.io/badge/%E2%AC%87%EF%B8%8F%20T%C3%A9l%C3%A9charger-derni%C3%A8re%20version-FBBC04?style=for-the-badge"></a>

<br>

<img alt="Écrans de l’appli téléphone : bienvenue, configuration de la montre, accueil, réglages et mode sombre" src="docs/assets/screenshots/showcase-fr.png" width="100%">

</div>

> [!WARNING]
> **Pas un dispositif médical, aucune alerte de glycémie.** Les valeurs sont une simple recopie, à titre d’information. Gardez l’appli Dexcom et ses alertes activées, et vérifiez-y toute valeur avant une décision de soin. [Avertissement médical](docs/legal/medical-disclaimer.md).

## 📋 En bref

| | |
|---|---|
| 🎯 **Ce que ça fait** | Recopie sur votre montre chaque lecture de votre **Dexcom G7**, dans une tuile et dans les complications du cadran. |
| 📡 **Comment** | L’appli téléphone écoute le capteur en Bluetooth, à côté de l’appli Dexcom, et envoie chaque lecture à la montre. |
| 📱 **Ce que vous installez** | **Une seule appli**, sur le téléphone. Elle installe elle-même l’appli montre. |
| 🧰 **Outils nécessaires** | **Aucun** : ni Android Studio, ni ADB, ni compte. |
| 💶 **Prix** | Gratuit, logiciel libre (GPL v3). Hors Google Play. |

## ⬇️ Installer

| Étape | Où | Quoi faire |
|:---:|---|---|
| **1** | 💻 Ordinateur | Téléchargez **`glucose-for-watch-phone-<version>.apk`** dans la [dernière version](https://github.com/ToXY0392/Glucose-For-Watch/releases/latest) (*Assets*). |
| **2** | 🔌 Clé USB ou câble | Copiez l’APK sur une clé USB-C (ou une clé USB avec adaptateur OTG), ou par câble dans le dossier *Téléchargements* du téléphone. |
| **3** | 📱 Téléphone | Ouvrez l’appli **Fichiers**, touchez l’APK, puis **Installer**. |
| **4** | 📱 Téléphone | Ouvrez **Glucose For Watch** et suivez la configuration : avertissement, conditions, montre, Bluetooth, envoi en arrière-plan, Dexcom Share (facultatif). |
| **5** | ⌚ Montre | Ajoutez la tuile ou une complication **Glucose For Watch** sur le cadran. |

> [!TIP]
> Vous pouvez aussi télécharger l’APK directement depuis le navigateur du téléphone : passez alors à l’étape 3.

### 🛡️ Si Android bloque l’installation

L’appli ne vient pas de Google Play, Android peut donc demander une confirmation.

| Message | Quoi faire |
|---|---|
| « Pour votre sécurité, votre téléphone n’est pas autorisé à installer des applis inconnues » | Touchez **Paramètres**, activez **Autoriser cette source** pour Fichiers, puis revenez. |
| Google Play Protect : « Application non vérifiée » ou « non sécurisée » | Touchez **Plus de détails › Installer quand même**. |

Ne le faites que pour l’APK téléchargé depuis ce dépôt.

### ⌚ Configuration de la montre

| | |
|---|---|
| 🔧 **Pendant la configuration** | Activez sur la montre les options pour les développeurs et le *Débogage sans fil*, puis tapez le code à 6 chiffres affiché. Le téléphone installe l’appli montre (environ 1 minute). |
| 📶 **Wi-Fi** | Téléphone et montre sur le **même Wi-Fi de confiance**, seulement pendant la configuration. |
| 🔒 **Après** | L’appli coupe le *Débogage sans fil* ; vérifiez qu’il est bien désactivé. |
| 🔁 **Après une réinstallation** | Si la complication ne réagit plus au toucher, retirez-la puis remettez-la sur le cadran. |

## ✅ Prérequis

| Appareil | Minimum |
|---|---|
| 📱 Téléphone | Android **9** (API 28) ou plus récent |
| ⌚ Montre | Wear OS, API **30** ou plus récente, déjà reliée au téléphone |
| 🩸 Capteur | **Dexcom G7** en service avec l’appli Dexcom officielle sur le même téléphone |

## ✨ Fonctionnalités

| | Fonction | Détail |
|:---:|---|---|
| 📡 | **Capteur en Bluetooth** | Lectures du Dexcom G7 en *mode compagnon* : l’appli Dexcom garde le capteur, Glucose For Watch écoute. |
| ☁️ | **Dexcom Share** | Deuxième source facultative quand le capteur est hors de portée. |
| ⌚ | **Tuile et complications** | Texte court, texte long, jauge. `HI` au-dessus de 400 mg/dL, `LOW` au-dessous de 40. Un toucher sur la complication relance la synchro. |
| 🛠️ | **Configuration guidée** | Choix de la montre, installation de l’appli montre depuis le téléphone, recherche du capteur. |
| 🎨 | **À votre goût** | mg/dL ou mmol/L, thème clair ou sombre, français ou anglais. |
| 🔒 | **Confidentialité** | Aucun serveur, aucun compte chez nous, aucune publicité, aucune mesure d’audience. |

L’appli téléphone n’affiche pas la glycémie : elle montre si la montre et le capteur sont connectés.

## ⚙️ Fonctionnement

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/assets/brand/how-it-works-fr-dark.svg">
  <img alt="Le Dexcom G7 envoie ses lectures en Bluetooth à l’appli téléphone, qui les envoie à la montre Wear OS et reçoit un accusé de réception ; Dexcom Share sert de secours facultatif." src="docs/assets/brand/how-it-works-fr-light.svg" width="100%">
</picture>

## 🔒 Confidentialité et sécurité

| | |
|---|---|
| 📍 **Vos lectures** | Restent sur votre téléphone et votre montre. Le projet n’a aucun serveur et ne reçoit aucune donnée. |
| 🔑 **Identifiants Dexcom Share** | Chiffrés sur le téléphone avec une clé Android. |
| 📝 **Journaux** | Ne contiennent jamais de valeur de glycémie. |
| ✍️ **Signature** | APK signés par l’éditeur ToXY. Une mise à jour s’installe par-dessus ; changer de clé oblige à désinstaller (données locales effacées). |

[Politique de confidentialité](docs/legal/privacy-policy.md) · [Politique de sécurité](SECURITY.md) (en anglais)

## 📚 Documentation

| | Document | Contenu |
|:---:|---|---|
| 👤 | [Guide utilisateur](docs/guide/user.md) | Installation, configuration, usage quotidien, pannes (en anglais) |
| 🩸 | [Dexcom](docs/guide/dexcom.md) | Compatibilité, Dexcom Share (en anglais) |
| ⚖️ | [Conditions d’utilisation](docs/legal/terms-of-use.md) | Aussi : [confidentialité](docs/legal/privacy-policy.md), [avertissement médical](docs/legal/medical-disclaimer.md) |
| 📖 | Notice dans l’appli | Réglages › À propos |
| 🗂️ | [Index de la documentation](docs/index.md) | Tout le reste (en anglais) |

## ⚖️ Licence

| | |
|---|---|
| 📜 **Licence** | [GPL v3](LICENSE) : utilisation, étude, modification et redistribution libres selon ses conditions. |
| 🏷️ **Nom et logo** | Une version modifiée n’est pas officielle et ne doit pas utiliser le nom ni le logo de Glucose For Watch pour se présenter comme telle. |
| ✉️ **Éditeur** | ToXY · ToXY0392@outlook.fr |

L’utilisation de l’appli est aussi régie par les [conditions d’utilisation](docs/legal/terms-of-use.md). Copyright © 2026 ToXY.

## 🛠️ Développeurs

<details>
<summary><b>Compiler depuis les sources</b> (inutile pour installer l’appli)</summary>

<img alt="Android 9+" src="https://img.shields.io/badge/Android-9%2B%20(API%2028)-3DDC84?style=flat-square&logo=android&logoColor=white"> <img alt="Wear OS API 30+" src="https://img.shields.io/badge/Wear%20OS-API%2030%2B-4285F4?style=flat-square&logo=wearos&logoColor=white"> <img alt="Kotlin 2.5.0" src="https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?style=flat-square&logo=kotlin&logoColor=white"> <img alt="Jetpack Compose Material 3" src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white">

Il faut Android Studio, le **SDK Android Platform 37** et un **JDK 17+** (JBR 21 recommandé).

```bash
# local.properties à la racine du dépôt (ne jamais le commiter) : sdk.dir=/chemin/vers/Android/sdk
./gradlew :mobile:assembleDebug :wear:assembleDebug     # Windows : .\gradlew.bat …
```

APK : `mobile/build/outputs/apk/debug/mobile-debug.apk` (téléphone) et `wear/build/outputs/apk/debug/wear-debug.apk` (montre). La version release (`:mobile:assembleRelease`) est optimisée par R8 et embarque l’APK montre release. L’APK montre seul (`glucose-for-watch-watch-<version>.apk`) ne sert qu’à une installation manuelle avec ADB.

Autres commandes : [guide de configuration développeur](docs/dev/setup.md) · [architecture](docs/dev/architecture.md) (en anglais).

</details>

<details>
<summary><b>Structure du projet</b></summary>

| Dossier | Rôle |
|---|---|
| `mobile/` | Appli téléphone : capteur Bluetooth, configuration, pilotage de la synchro |
| `wear/` | Appli Wear OS, tuile et complications |
| `core/model/` | Modèles partagés de glycémie et de synchro |
| `core/datalayer-contract/` | Contrat de données téléphone → montre |
| `feature/dexcom-share/` | Client Dexcom Share |
| `feature/sync/` | Logique de synchronisation |
| `feature/watch-install/` | Installation de l’appli montre par débogage sans fil |
| `docs/` | Guides, documentation technique et politiques |
| `scripts/` | Outils de développement et de QA |

</details>

<details>
<summary><b>Contribuer et feuille de route</b></summary>

| | |
|---|---|
| 🤝 **Contribuer** | Lisez [CONTRIBUTING.md](CONTRIBUTING.md) (en anglais). Ne commitez jamais d’identifiants, de `local.properties`, de keystore ni de vraies valeurs de glycémie. |
| 🎨 **À venir** | Évolution visuelle : dessinée d’abord sur la maquette (`sandbox/design`), puis portée dans l’appli. |
| 🔄 **Mises à jour** | Lot hebdomadaire des bibliothèques et outils sur `sandbox/updates` : [UPDATE-SERVICE.md](docs/plan/UPDATE-SERVICE.md) (en anglais). |

</details>

<sub>Dexcom, Dexcom G7 et Dexcom Share sont des marques de Dexcom, Inc. ; Android et Wear OS sont des marques de Google LLC. Ce projet indépendant n’est ni affilié à ces sociétés, ni approuvé par elles.</sub>
