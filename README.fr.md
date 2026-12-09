<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/assets/brand/logo-dark.svg">
  <img alt="Glucose For Watch" src="docs/assets/brand/logo-light.svg" width="440">
</picture>

**Votre glycémie Dexcom, d’un coup d’œil sur votre montre Wear OS.**

L’appli téléphone écoute votre Dexcom G7 en Bluetooth et envoie chaque lecture à votre montre,<br>
dans une tuile et dans les complications du cadran.

[English](README.md) · **Français**

<img alt="Version 1.0.0" src="https://img.shields.io/badge/version-1.0.0-34A853?style=flat-square">
<img alt="Android 9+" src="https://img.shields.io/badge/Android-9%2B%20(API%2028)-3DDC84?style=flat-square&logo=android&logoColor=white">
<img alt="Wear OS API 30+" src="https://img.shields.io/badge/Wear%20OS-API%2030%2B-4285F4?style=flat-square&logo=wearos&logoColor=white">
<img alt="Kotlin 2.5.0" src="https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?style=flat-square&logo=kotlin&logoColor=white">
<img alt="Jetpack Compose Material 3" src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white">

[Télécharger](#télécharger) · [Fonctionnalités](#fonctionnalités) · [Fonctionnement](#fonctionnement) · [Installation](#installation) · [Compiler](#compiler-depuis-les-sources) · [Documentation](#documentation)

<br>

<img alt="Écrans de l’appli téléphone : bienvenue, configuration de la montre, accueil, réglages et mode sombre" src="docs/assets/screenshots/showcase-fr.png" width="100%">

</div>

> [!WARNING]
> **Pas un dispositif médical.** Les valeurs sont une simple recopie, à titre d’information, et ne doivent jamais servir seules à une décision de traitement. L’appli n’envoie **aucune alerte de glycémie** : gardez les alertes de l’appli Dexcom officielle activées. Lisez l’[avertissement médical](docs/legal/medical-disclaimer.md).

## Fonctionnalités

- 📡 **Capteur en Bluetooth** : reçoit les lectures du **Dexcom G7** en *mode compagnon*. L’appli Dexcom officielle garde le capteur ; Glucose For Watch se contente d’écouter.
- ☁️ **Dexcom Share, facultatif** : deuxième source quand le capteur est hors de portée.
- ⌚ **Téléphone → montre** : chaque lecture part vers la montre par la liaison Wear OS, avec accusé de réception.
- 🧩 **Sur la montre** : une tuile et des complications (texte court, texte long, jauge). `HI` au-dessus de 400 mg/dL, `LOW` au-dessous de 40.
- 🛠️ **Configuration guidée** : choix de la montre, installation de l’appli montre depuis le téléphone par débogage sans fil, recherche du capteur.
- 🎨 **mg/dL ou mmol/L**, thème clair ou sombre, **français ou anglais** (suit le téléphone ; réglable dans les Réglages sur Android 13+).
- 🔒 **Confidentialité** : aucun serveur, aucun compte chez nous, aucune mesure d’audience, aucune publicité, aucune sauvegarde dans le cloud Android.

L’appli téléphone n’affiche pas la glycémie : elle montre si la montre et le capteur sont connectés.

## Fonctionnement

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/assets/brand/how-it-works-fr-dark.svg">
  <img alt="Le Dexcom G7 envoie ses lectures en Bluetooth à l’appli téléphone, qui les envoie à la montre Wear OS et reçoit un accusé de réception ; Dexcom Share sert de secours facultatif." src="docs/assets/brand/how-it-works-fr-light.svg" width="100%">
</picture>

Plus de détails dans le [guide d’architecture](docs/dev/architecture.md) (en anglais).

## Télécharger

**[⬇️ Dernière version](https://github.com/ToXY0392/Glucose-For-Watch/releases/latest)**, dans les *Assets* de la version :

| Fichier | Contenu |
|---|---|
| `glucose-for-watch-phone-<version>.apk` | Appli téléphone. Elle contient l’appli montre et l’installe sur la montre pendant la configuration. |
| `glucose-for-watch-watch-<version>.apk` | Appli montre seule, uniquement si vous préférez l’installer vous-même avec ADB. |

> [!IMPORTANT]
> Hors Google Play : téléchargez uniquement les versions publiées de ce dépôt.
> - Signées avec la clé de l’éditeur ToXY. Une mise à jour ne s’installe que par-dessus une appli signée avec la même clé ; sinon, désinstallez d’abord, ce qui efface les données locales de l’appli.
> - Téléchargez uniquement depuis les versions publiées de ce dépôt.

## Prérequis

- Téléphone Android, **Android 9 (API 28)** ou plus récent.
- Montre Wear OS, **API 30** ou plus récente, déjà reliée au téléphone.
- **Dexcom G7** en service avec l’appli Dexcom officielle sur le même téléphone.
- Téléphone et montre sur le même Wi-Fi, seulement pour configurer la montre.

## Installation

> [!NOTE]
> Aucun outil de développement : ni Android Studio, ni ADB. Vous n’installez que l’appli téléphone ; c’est elle qui installe l’appli montre pendant la configuration.

1. Installez l’APK téléphone. Le plus simple, depuis un ordinateur : téléchargez `glucose-for-watch-phone-<version>.apk` dans la [dernière version](https://github.com/ToXY0392/Glucose-For-Watch/releases/latest), copiez-le sur une clé USB-C (ou une clé USB avec un adaptateur OTG) et branchez-la au téléphone, ou copiez-le par câble dans le dossier *Téléchargements* du téléphone. Sur le téléphone, ouvrez l’appli **Fichiers**, touchez l’APK puis autorisez l’installation depuis Fichiers. Vous pouvez aussi télécharger l’APK directement depuis le navigateur du téléphone.
   *Si Android bloque l’installation* (l’appli ne vient pas de Google Play) : autorisez **Fichiers** à installer des applis inconnues quand Android le propose (ou Paramètres › Applications › Accès spécifiques › Installer des applis inconnues). Si Google Play Protect affiche « Application non vérifiée » ou « non sécurisée », touchez **Plus de détails › Installer quand même**. Ne le faites que pour l’APK téléchargé depuis ce dépôt.
2. Ouvrez **Glucose For Watch**, lisez l’avertissement, acceptez les conditions d’utilisation et lisez la politique de confidentialité.
3. Suivez la configuration : choisissez votre montre, activez les options pour les développeurs et le *Débogage sans fil* sur la montre, tapez le code à 6 chiffres affiché sur la montre. Le téléphone installe l’appli montre (environ 1 minute).
4. Autorisez le Bluetooth (appareils à proximité) : l’appli trouve le capteur utilisé par l’appli Dexcom.
5. Autorisez l’envoi en arrière-plan, pour que les lectures arrivent sur la montre écran éteint.
6. Facultatif : connectez-vous à **Dexcom Share** comme deuxième source, ou passez.
7. Sur la montre, ajoutez la tuile ou une complication **Glucose For Watch**.

> [!TIP]
> Configurez uniquement sur un Wi-Fi de confiance. L’appli coupe le *Débogage sans fil* de la montre une fois l’installation faite ; vérifiez qu’il est bien désactivé.

Pas à pas : [guide utilisateur](docs/guide/user.md) (en anglais) ou notice dans l’appli (menu ☰ › À propos).

## Compiler depuis les sources

_Pour les développeurs seulement : inutile pour installer l’appli._

Il faut Android Studio, le **SDK Android Platform 37** et un **JDK 17+** (JBR 21 recommandé).

```bash
# local.properties à la racine du dépôt (ne jamais le commiter) : sdk.dir=/chemin/vers/Android/sdk
./gradlew :mobile:assembleDebug :wear:assembleDebug     # Windows : .\gradlew.bat …
```

APK : `mobile/build/outputs/apk/debug/mobile-debug.apk` (téléphone) et `wear/build/outputs/apk/debug/wear-debug.apk` (montre).
Debug et release sont la même appli ; la version release (`:mobile:assembleRelease`) est optimisée par R8 et embarque l’APK montre release.
Autres commandes dans le [guide de configuration développeur](docs/dev/setup.md) (en anglais).

<details>
<summary><b>Structure du projet</b></summary>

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

</details>

## Confidentialité et sécurité

- Les lectures restent sur votre téléphone et votre montre ; le projet n’exploite aucun serveur et ne reçoit aucune donnée.
- Les identifiants Dexcom Share, si vous les utilisez, sont **chiffrés** sur le téléphone.
- Les journaux ne contiennent jamais de valeur de glycémie.

Détails : [politique de confidentialité](docs/legal/privacy-policy.md) · [politique de sécurité](SECURITY.md) (en anglais)

## Documentation

| | |
|---|---|
| 👤 [Guide utilisateur](docs/guide/user.md) | Configuration et usage quotidien (en anglais) |
| 🩸 [Dexcom](docs/guide/dexcom.md) | Compatibilité, Dexcom Share, pannes (en anglais) |
| ⚖️ [Conditions d’utilisation](docs/legal/terms-of-use.md) | Conditions, [confidentialité](docs/legal/privacy-policy.md), [avertissement médical](docs/legal/medical-disclaimer.md) |
| 🛠️ [Configuration développeur](docs/dev/setup.md) | Outils et commandes de compilation (en anglais) |
| 🧭 [Architecture](docs/dev/architecture.md) | Modules et flux de synchronisation (en anglais) |
| 📚 [Index de la documentation](docs/index.md) | Tout le reste (en anglais) |

## À venir

1. 🎨 **Évolution visuelle** : une branche partie de `sandbox/design`, où le nouveau look est d’abord dessiné sur la maquette, puis porté dans l’appli.
2. 🔄 **Service de mise à jour** : une branche où arrivent toutes les mises à jour de l’appli et de ses outils (bibliothèques, Kotlin/AGP/Gradle, SDK Android, JDK, actions CI, skills des agents), testées puis envoyées en un seul lot. En place depuis le 2026-12-08 (`sandbox/updates`, chaque semaine) : [docs/plan/UPDATE-SERVICE.md](docs/plan/UPDATE-SERVICE.md) (en anglais).

## Contribuer

Lisez [CONTRIBUTING.md](CONTRIBUTING.md) (en anglais) avant d’ouvrir une pull request. Ne commitez jamais d’identifiants, de `local.properties`, de keystore ni de vraies valeurs de glycémie.

## Licence

Logiciel libre sous [licence GPL v3](LICENSE) (en anglais) : vous pouvez l’utiliser, l’étudier, le modifier et le redistribuer selon ses conditions. Une version modifiée n’est pas une version officielle et ne doit pas utiliser le nom ni le logo de Glucose For Watch pour se présenter comme telle. L’utilisation de l’appli est aussi régie par les [conditions d’utilisation](docs/legal/terms-of-use.md).

Copyright © 2026 ToXY.

<sub>Dexcom, Dexcom G7 et Dexcom Share sont des marques de Dexcom, Inc. ; Android et Wear OS sont des marques de Google LLC. Ce projet indépendant n’est ni affilié à ces sociétés, ni approuvé par elles.</sub>
