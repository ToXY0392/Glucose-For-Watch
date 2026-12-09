<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/assets/brand/logo-dark.svg">
  <img alt="Glucose For Watch" src="docs/assets/brand/logo-light.svg" width="440">
</picture>

### Votre glycémie Dexcom, d’un coup d’œil sur votre montre.

[English](README.md) · **Français**

<img alt="Version 1.0.0" src="https://img.shields.io/badge/version-1.0.0-34A853?style=for-the-badge">
<img alt="Gratuit" src="https://img.shields.io/badge/prix-gratuit-5DAE4A?style=for-the-badge">
<img alt="Licence GPL v3" src="https://img.shields.io/badge/licence-GPL%20v3-7CB342?style=for-the-badge">
<img alt="Dexcom G7" src="https://img.shields.io/badge/capteur-Dexcom%20G7-C0CA33?style=for-the-badge">
<img alt="Wear OS" src="https://img.shields.io/badge/montre-Wear%20OS-F2B705?style=for-the-badge&logo=wearos&logoColor=white">
<img alt="Pas un dispositif médical" src="https://img.shields.io/badge/pas%20un-dispositif%20m%C3%A9dical-EA4335?style=for-the-badge">

<br><br>

<img alt="Une courbe de mesure va du capteur au téléphone puis à la montre" src="docs/assets/brand/readme-pulse.svg" width="100%">

<a href="https://github.com/ToXY0392/Glucose-For-Watch/releases/latest"><img alt="Télécharger" src="https://img.shields.io/badge/T%C3%A9l%C3%A9charger-v1.0.0-555?style=flat-square&logo=android&logoColor=white"></a>

</div>

> [!CAUTION]
> **⚕️ Pas un dispositif médical, aucune alerte de glycémie.**
> Les valeurs affichées sont une simple recopie, à titre d’information. Gardez l’appli Dexcom et ses alertes activées, et vérifiez-y toute valeur avant une décision de soin. → [Avertissement médical](docs/legal/medical-disclaimer.md)

<div align="center">
<img alt="Écrans de l’appli téléphone : bienvenue, configuration de la montre, accueil, réglages et mode sombre" src="docs/assets/screenshots/showcase-fr.svg" width="100%">
</div>

## 🩺 Ce que fait l’appli

Glucose For Watch recopie chaque lecture de votre **Dexcom G7** sur votre montre Wear OS, dans une **tuile** et dans les **complications** du cadran.

L’appli téléphone écoute le capteur en Bluetooth, à côté de l’appli Dexcom officielle, puis envoie chaque lecture à la montre. Vous n’installez **qu’une seule appli**, sur le téléphone : elle installe elle-même l’appli montre. **Aucun outil de développement** n’est nécessaire.

- 📡 **Capteur en Bluetooth**, en *mode compagnon* : l’appli Dexcom garde le capteur, Glucose For Watch écoute.
- ☁️ **Dexcom Share** en deuxième source facultative, quand le capteur est hors de portée.
- ⌚ **Tuile et complications** : `HI` au-dessus de 400 mg/dL, `LOW` au-dessous de 40. Un toucher sur la complication relance la synchro.
- 🎨 **mg/dL ou mmol/L**, thème clair ou sombre, français ou anglais.

## 📥 Installer

**Il vous faut :** un téléphone **Android 9+**, une montre **Wear OS** (API 30+) déjà reliée au téléphone, un **Dexcom G7** en service avec l’appli Dexcom sur ce même téléphone.

<img alt="Étape 1" src="https://img.shields.io/badge/1-T%C3%A9l%C3%A9charger-34A853?style=for-the-badge"><br>
💻 Sur un ordinateur, téléchargez **`glucose-for-watch-phone-<version>.apk`** dans la [dernière version](https://github.com/ToXY0392/Glucose-For-Watch/releases/latest) (*Assets*).

<img alt="Étape 2" src="https://img.shields.io/badge/2-Copier-5DAE4A?style=for-the-badge"><br>
🔌 Copiez-le sur une clé USB-C (ou une clé USB avec adaptateur OTG), ou par câble dans le dossier *Téléchargements* du téléphone.

<img alt="Étape 3" src="https://img.shields.io/badge/3-Installer-7CB342?style=for-the-badge"><br>
📱 Sur le téléphone, ouvrez l’appli **Fichiers**, touchez l’APK, puis **Installer**.

<img alt="Étape 4" src="https://img.shields.io/badge/4-Configurer-C0CA33?style=for-the-badge"><br>
🧭 Ouvrez **Glucose For Watch** et laissez-vous guider : montre, Bluetooth, envoi en arrière-plan, Dexcom Share (facultatif).

<img alt="Étape 5" src="https://img.shields.io/badge/5-Afficher%20sur%20la%20montre-F2B705?style=for-the-badge"><br>
⌚ Ajoutez la tuile ou une complication **Glucose For Watch** sur le cadran.

<details>
<summary>🛡️ <b>Android bloque l’installation ?</b></summary>

<br>

L’appli ne vient pas de Google Play, Android peut donc demander une confirmation :

- **« Votre téléphone n’est pas autorisé à installer des applis inconnues »** → touchez **Paramètres**, activez **Autoriser cette source** pour Fichiers, puis revenez.
- **Google Play Protect : « Application non vérifiée » ou « non sécurisée »** → touchez **Plus de détails › Installer quand même**.

Ne le faites que pour l’APK téléchargé depuis ce dépôt.

</details>

<details>
<summary>⌚ <b>Bon à savoir pour la montre</b></summary>

<br>

- Pendant la configuration, activez sur la montre les options pour les développeurs et le *Débogage sans fil*, puis tapez le code à 6 chiffres affiché. Le téléphone installe l’appli montre en une minute environ.
- Téléphone et montre doivent être sur le **même Wi-Fi de confiance**, seulement pendant la configuration. L’appli coupe ensuite le *Débogage sans fil* : vérifiez qu’il est bien désactivé.
- Après une réinstallation, si la complication ne réagit plus au toucher, retirez-la puis remettez-la sur le cadran.

</details>

## ⚙️ Comment ça marche

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/assets/brand/how-it-works-fr-dark.svg">
  <img alt="Le Dexcom G7 envoie ses lectures en Bluetooth à l’appli téléphone, qui les envoie à la montre Wear OS et reçoit un accusé de réception ; Dexcom Share sert de secours facultatif." src="docs/assets/brand/how-it-works-fr-light.svg" width="100%">
</picture>

L’appli téléphone n’affiche pas la glycémie : elle montre seulement si la montre et le capteur sont connectés.

## 🔒 Vos données restent chez vous

- 📍 Les lectures restent sur votre téléphone et votre montre. **Aucun serveur**, aucun compte chez nous, aucune publicité, aucune mesure d’audience.
- 🔑 Les identifiants Dexcom Share sont **chiffrés** sur le téléphone avec une clé Android.
- 📝 Les journaux ne contiennent jamais de valeur de glycémie.
- ✍️ Les APK sont signés par l’éditeur ToXY : les mises à jour s’installent par-dessus.

→ [Politique de confidentialité](docs/legal/privacy-policy.md) · [Politique de sécurité](SECURITY.md) (en anglais)

## 📚 Pour aller plus loin

[Guide utilisateur](docs/guide/user.md) · [Dexcom et Dexcom Share](docs/guide/dexcom.md) · [Conditions d’utilisation](docs/legal/terms-of-use.md) · [Avertissement médical](docs/legal/medical-disclaimer.md) · [Toute la documentation](docs/index.md)

La notice est aussi dans l’appli : **Réglages › À propos**.

## ⚖️ Licence

Logiciel libre sous **[GPL v3](LICENSE)** : vous pouvez l’utiliser, l’étudier, le modifier et le redistribuer selon ses conditions. Une version modifiée n’est pas officielle et ne doit pas utiliser le nom ni le logo de Glucose For Watch pour se présenter comme telle. L’utilisation de l’appli est aussi régie par les [conditions d’utilisation](docs/legal/terms-of-use.md).

Éditeur : **ToXY** · ToXY0392@outlook.fr · Copyright © 2026 ToXY.

## 🛠️ Développeurs

<details>
<summary><b>Compiler depuis les sources</b> (inutile pour installer l’appli)</summary>

<br>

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

<br>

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

<br>

- 🤝 Lisez [CONTRIBUTING.md](CONTRIBUTING.md) (en anglais). Ne commitez jamais d’identifiants, de `local.properties`, de keystore ni de vraies valeurs de glycémie.
- 🎨 À venir : évolution visuelle, dessinée d’abord sur la maquette (`sandbox/design`), puis portée dans l’appli.
- 🔄 Mises à jour : lot hebdomadaire des bibliothèques et outils sur `sandbox/updates` ([UPDATE-SERVICE.md](docs/plan/UPDATE-SERVICE.md), en anglais).

</details>

<br>

<sub>Dexcom, Dexcom G7 et Dexcom Share sont des marques de Dexcom, Inc. ; Android et Wear OS sont des marques de Google LLC. Ce projet indépendant n’est ni affilié à ces sociétés, ni approuvé par elles.</sub>
