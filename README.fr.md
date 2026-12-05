<div align="center">

# Glucose For Watch

**Votre glycémie Dexcom, d’un coup d’œil sur votre montre Wear OS.**

Une appli pour téléphone Android qui récupère en Bluetooth les lectures de votre capteur Dexcom G7 et les envoie à votre
montre Wear OS — dans une tuile et dans les complications du cadran.

[English](README.md) · **Français**

<img alt="Version 1.0.0 bêta" src="https://img.shields.io/badge/version-1.0.0%20b%C3%AAta-FBBC04?style=flat-square">
<img alt="Android 9+" src="https://img.shields.io/badge/Android-9%2B%20(API%2028)-3DDC84?style=flat-square&logo=android&logoColor=white">
<img alt="Wear OS API 30+" src="https://img.shields.io/badge/Wear%20OS-API%2030%2B-4285F4?style=flat-square&logo=wearos&logoColor=white">
<br>
<img alt="Kotlin 2.4.21" src="https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?style=flat-square&logo=kotlin&logoColor=white">
<img alt="Jetpack Compose Material 3" src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white">

[Télécharger](#télécharger) · [Fonctionnalités](#fonctionnalités) · [Fonctionnement](#fonctionnement) · [Installation](#installation) · [Compiler](#compiler-depuis-les-sources) · [Documentation](#documentation)

</div>

> [!WARNING]
> **Pas un dispositif médical.** Les valeurs sont une simple recopie, à titre d’information, et ne doivent jamais servir seules à une décision de traitement. L’appli n’envoie **aucune alerte de glycémie** : gardez les alertes de l’appli Dexcom officielle activées. Lisez l’[avertissement médical](docs/legal/medical-disclaimer.md).

## Télécharger

**[⬇️ Dernière version](https://github.com/ToXY0392/Glucose-For-Watch/releases/latest)** — dans les *Assets* de la version :

| Fichier | Contenu |
|---|---|
| `glucose-for-watch-phone-<version>.apk` | Appli téléphone. Elle contient aussi l’appli montre et l’installe sur la montre pendant la configuration. |
| `glucose-for-watch-watch-<version>.apk` | Appli montre seule, uniquement si vous préférez l’installer vous-même avec ADB. |

> [!IMPORTANT]
> Versions de test, non diffusées sur Google Play, pour une installation personnelle uniquement (voir [Licence](#licence)).
> - Signées avec la **clé de debug** Android. Une mise à jour ne s’installe que par-dessus une appli signée avec la même clé ; sinon, désinstallez d’abord, ce qui efface les données locales de l’appli.
> - Téléchargez uniquement depuis les versions publiées de ce dépôt.

## Fonctionnalités

| | |
|---|---|
| 📡 **Capteur en Bluetooth** | Reçoit les lectures du **Dexcom G7** en *mode compagnon* : l’appli Dexcom officielle garde le capteur, Glucose For Watch se contente d’écouter |
| ☁️ **Dexcom Share (facultatif)** | Deuxième source quand le capteur est hors de portée |
| ⌚ **Téléphone → montre** | Envoie chaque lecture à la montre par la liaison Wear OS, avec accusé de réception |
| 🧩 **Sur la montre** | Tuile et complications (texte court, texte long, jauge) ; `HI` au-dessus de 400 mg/dL, `LOW` au-dessous de 40 |
| 🛠️ **Configuration guidée** | Choix de la montre, installation de l’appli montre depuis le téléphone par débogage sans fil, recherche du capteur |
| 📏 **Unités** | **mg/dL** ou **mmol/L** |
| 🔒 **Confidentialité** | Aucun serveur, aucun compte chez nous, aucune mesure d’audience, aucune publicité, aucune sauvegarde dans le cloud Android |

L’appli téléphone n’affiche pas la glycémie : elle montre si la montre et le capteur sont connectés.

## Fonctionnement

```mermaid
flowchart LR
    S["🩸 Dexcom G7<br/>(Bluetooth)"] -->|"mode compagnon,<br/>environ toutes les 5 min"| P["📱 Appli téléphone<br/>moteur de synchro"]
    D["☁️ Dexcom Share<br/>(facultatif)"] -.->|"secours"| P
    P -->|"/glucose/latest"| W["⌚ Appli Wear OS<br/>tuile · complications"]
    W -.->|"/glucose/watch/ack"| P
```

Plus de détails dans le [guide d’architecture](docs/dev/architecture.md) (en anglais).

## Prérequis

| Pour utiliser les applis | Pour compiler |
|---|---|
| Téléphone Android, **Android 9 (API 28)** ou plus récent | Android Studio avec le SDK Android |
| Montre Wear OS, **API 30** ou plus récente, déjà reliée au téléphone | **SDK Android Platform 37** |
| **Dexcom G7** en service avec l’appli Dexcom officielle sur le même téléphone | **JDK 17+** (JBR 21 recommandé) |
| Téléphone et montre sur le même Wi-Fi, seulement pour configurer la montre | |

## Installation

1. Installez l’APK téléphone depuis la [dernière version](https://github.com/ToXY0392/Glucose-For-Watch/releases/latest) (autorisez l’installation depuis votre navigateur ou votre gestionnaire de fichiers quand Android le demande).
2. Ouvrez **Glucose For Watch**, lisez l’avertissement et acceptez les conditions d’utilisation et la politique de confidentialité.
3. Suivez la configuration : choisissez votre montre, activez les options pour les développeurs et le *Débogage sans fil* sur la montre, tapez le code d’association affiché sur la montre. Le téléphone installe l’appli montre.
4. **Désactivez le *Débogage sans fil* sur la montre** une fois la configuration terminée. Configurez uniquement sur un Wi-Fi de confiance.
5. Autorisez le Bluetooth (appareils à proximité) : l’appli trouve le capteur utilisé par l’appli Dexcom.
6. Sur la montre, ajoutez la tuile ou une complication **Glucose For Watch**.

Pas à pas : [guide utilisateur](docs/guide/user.md) (en anglais) et notice dans l’appli (menu ☰ › À propos).

## Compiler depuis les sources

**1. Indiquez à Gradle votre SDK Android** dans un fichier `local.properties` à la racine du dépôt (ne le commitez jamais) :

```properties
sdk.dir=/chemin/vers/Android/sdk
```

**2. Compilez les deux APK de debug :**

```bash
./gradlew :mobile:assembleDebug :wear:assembleDebug     # Windows : .\gradlew.bat …
```

| APK | Emplacement |
|---|---|
| 📱 Téléphone | `mobile/build/outputs/apk/debug/mobile-debug.apk` |
| ⌚ Montre | `wear/build/outputs/apk/debug/wear-debug.apk` |

> [!NOTE]
> Les versions debug et release sont la même appli. La version **release** (`:mobile:assembleRelease`, qui embarque l’APK montre release) est optimisée par R8 et non débogable.

Autres commandes dans le [guide de configuration développeur](docs/dev/setup.md) (en anglais).

## Structure du projet

| Dossier | Rôle |
|------|---------|
| `mobile/` | Appli téléphone : capteur Bluetooth, configuration, pilotage de la synchro |
| `wear/` | Appli Wear OS, tuile et complications |
| `core/model/` | Modèles partagés de glycémie et de synchro |
| `core/datalayer-contract/` | Contrat de données téléphone → montre |
| `feature/dexcom-share/` | Client Dexcom Share |
| `feature/sync/` | Logique de synchronisation |
| `feature/watch-install/` | Installation de l’appli montre par débogage sans fil |
| `docs/` | Guides, documentation technique et politiques |
| `scripts/` | Outils de développement et de QA |

## Confidentialité et sécurité

- 📍 Les lectures restent sur votre téléphone et votre montre ; le projet n’exploite aucun serveur et ne reçoit aucune donnée.
- 🔐 Les identifiants Dexcom Share, si vous les utilisez, sont **chiffrés** sur le téléphone.
- 🙈 Les journaux ne contiennent jamais de valeur de glycémie.
- 🚫 Ne commitez jamais d’identifiants, de `local.properties`, de keystore ni de vraies valeurs de glycémie.

Détails : [politique de confidentialité](docs/legal/privacy-policy.md) · [politique de sécurité](SECURITY.md) (en anglais)

## Documentation

| Guide | |
|---|---|
| 👤 [Guide utilisateur](docs/guide/user.md) | Configuration et usage quotidien (en anglais) |
| 🩸 [Dexcom](docs/guide/dexcom.md) | Compatibilité, Dexcom Share, pannes (en anglais) |
| ⚖️ [Conditions d’utilisation](docs/legal/terms-of-use.md) | Conditions, [confidentialité](docs/legal/privacy-policy.md), [avertissement médical](docs/legal/medical-disclaimer.md) |
| 🛠️ [Configuration développeur](docs/dev/setup.md) | Outils et commandes de compilation (en anglais) |
| 🧭 [Architecture](docs/dev/architecture.md) | Modules et flux de synchronisation (en anglais) |
| 📚 [Index de la documentation](docs/index.md) | Tout le reste (en anglais) |

## Contribuer

Lisez [CONTRIBUTING.md](CONTRIBUTING.md) (en anglais) avant d’ouvrir une pull request. Les changements passent par des pull requests et par les vérifications automatiques du dépôt.

## Licence

La [licence](LICENSE) (en anglais) autorise à télécharger et installer les APK officiels publiés par le titulaire des droits dans ce dépôt, pour une **installation personnelle et non commerciale** sur des appareils qui vous appartiennent ou que vous contrôlez. Elle n’autorise ni la redistribution, ni la modification, ni l’usage commercial, ni la publication sur un magasin d’applications. L’utilisation de l’appli est aussi régie par les [conditions d’utilisation](docs/legal/terms-of-use.md).

Dexcom, Dexcom G7 et Dexcom Share sont des marques de Dexcom, Inc. ; Android et Wear OS sont des marques de Google LLC. Ce projet indépendant n’est ni affilié à ces sociétés, ni approuvé par elles.
