# Changelog

Toutes les modifications notables de ce projet seront documentées dans ce fichier.

Format basé sur [Keep a Changelog](https://keepachangelog.com/fr/1.1.0/).

## [Unreleased]

## [1.0.2] - 2026-12-23

### Corrigé

- Capteur : les Dexcom ONE+ (DX01…) et Stelo (DX02…) sont maintenant détectés, plus seulement le G7 (#279).
- Synchronisation : le service reste actif toute la journée quand le Bluetooth est autorisé, sans la limite de 6 h d’Android 15 ; un capteur oublié est repris s’il est le seul Dexcom appairé (#280, #282).
- Conditions d’utilisation : section « éditeur » reformulée en termes simples (#284).

### Mises à jour

- Gradle 9.9.4 (somme de contrôle vérifiée), KSP 2.3.16, AndroidX core-ktx 1.20.0 et fragment 1.9.2, plugin ktlint 15.0.1, action setup-gradle 6.5.0 (#291, #294, #287, #286).

## [1.0.1] - 2026-12-09

### Corrigé

- Accueil en anglais : les cartes affichent « Watch » et « Sensor » au lieu de « Montre » et « Capteur » (#271).

### Documentation

- README refait : badges vert-jaune, bandeau animé, étapes d’installation simples, captures de l’appli actuelle, schéma animé (#269, #272).

## [1.0.0] - 2026-12-09

> Première version stable, publiée sur GitHub. Logiciel libre sous licence GPL v3, éditeur ToXY, APK signés avec la clé ToXY.

### Ajouté (décembre 2026)

- Licence GPL v3 ; conditions d’utilisation : seules les versions officielles de ce dépôt engagent l’éditeur.
- Identifiants Dexcom Share chiffrés avec une clé du Keystore Android (migration automatique).
- Complication : un toucher relance la synchro, avec une petite vibration.
- Connexion Dexcom au style Material 3, lisible en mode sombre ; la carte Dexcom Share des Réglages ouvre la connexion.
- Réglages : bouton Fermer en haut à droite ; Retour depuis l’accueil garde l’appli en arrière-plan.
- Textes de la montre traduits (français / anglais) ; Bluetooth G7 avec l’API Android 17.

### Ajouté

- Gestion du renouvellement des jetons Dexcom Share et migration chiffrée des identifiants.
- Préparation de la compatibilité Android 17 (API 37) et améliorations des tuiles/complications Wear OS.
- Guide de configuration et de compatibilité xDrip+.
- Intro animée au démarrage (logo G vert → or qui se trace, contour qui fait le tour de la tuile), fondu vers l'accueil ; pas rejouée quand l'appli était seulement en arrière-plan.
- Tiroir : carte **Capteur** avec « Nouveau capteur » (l'ancien capteur est oublié définitivement, recherche du nouveau).
- Tiroir : unité et apparence en cartes fixes à interrupteur (« Unité de glycémie : mg/dL ⇄ mmol/L », « Apparence : Clair ⇄ Sombre »).
- Bienvenue : conditions et politique de confidentialité lues en plein écran jusqu'au bout avant de les accepter.
- Animations sobres sur l'accueil, le tiroir et le premier lancement (entrées en vague, anneaux synchronisés autour des pastilles, grand validé vert).

### Dépendances

- Lot 2026-W50 (service de mise à jour) : six skills d’agent android/skills mis à jour (`34c494c`).

### Modifié

- Le téléphone et la montre utilisent une source commune pour le nom et le code de version dans `gradle.properties`.
- Les critères v1.0 et validations appareil sont séparés des anciens jalons v0.5/v0.6.
- La licence autorise le téléchargement et l'installation personnelle des APK officiels publiés par le titulaire sur ce dépôt GitHub uniquement.
- Lecture Dexcom calée sur la cadence de 5 min des mesures : environ 15 requêtes par heure au lieu de 80 ; 45 s / 120 s seulement quand une mesure est en retard.
- Une seule règle « donnée périmée » (15 min) pour la lecture Dexcom, le cache montre, la tuile, la complication et l'app montre.
- Le cadran d'accueil du téléphone utilise la palette AGP (5 bandes) comme toutes les autres surfaces glycémie.
- OCR ML Kit en version Play Services : APK release téléphone de 50 Mo à 5,6 Mo.
- Catalogue de versions Gradle, cache de build, lint Android en CI.
- Nouveau logo « G-signal » (G d'un trait, dégradé vert → or) : icône d'appli téléphone vectorielle sur fond blanc, nom « Glucose For Watch » en couleur sur tous les écrans ; plus d'icône sur l'écran de démarrage Android 12+.
- Appli montre : même logo G-signal pour l'icône de lancement et l'icône du sélecteur de complication.
- Tiroir dans l'ordre Capteur, Montre, Unité, Arrière-plan, Apparence, Dexcom Share, À propos.
- Bouton « Tester l'envoi » renommé « Sync » (icône qui tourne pendant l'envoi, puis coche verte).
- Plus de voile gris au toucher dans toute l'appli téléphone.
- Nouvel accueil téléphone « Menthe & Citron » : tuiles de verre en Bento, fond menthe vers citron, police Plus Jakarta Sans, animations (entrée en cascade, chiffre qui défile, barre AGP 40–400, sync animée, retour visuel à l'appui).
- La carte glycémie de l'accueil utilise le code couleur AGP standard (rouge, vert, jaune, orange) pour le chiffre et la barre 40–400, sur le même verre clair que les autres tuiles.

### Corrigé

- Classification des réponses Dexcom Share et gestion des échecs/reprises de synchronisation.
- Affichage des complications Wear et règles de conservation R8 pour les builds release.
- La sync manuelle ne lance plus deux lectures Dexcom et deux envois montre par appui.
- Une demande de rafraîchissement depuis la montre n'attend plus derrière la boucle de réémission d'ack (jusqu'à 220 s).
- Le délai de 12 s d'une lecture Dexcom interrompt réellement l'appel HTTP ; un seul client HTTP pour toute l'app.
- Android 15+ : l'arrêt du service après 6 h ne désactive plus la sync active choisie par l'utilisateur.
- L'accueil se met à jour pendant qu'il est affiché et ne lit plus ses préférences sur le thread principal.
- Montre : l'ack est envoyé avant la fin du traitement de la mesure.
- Android 9 à 11 : plus de référence non protégée à une exception de l'API 31.
- L'accueil affiche une lecture de plus de 15 min en gris « Donnée ancienne » au lieu de sa couleur de plage.

### Supprimé

- Kit ToXY (`toxy-ux-kit/`), déconnecté de l'app ; règles AGP et surfaces dans `docs/design/`.
- Code d'authentification par jeton jamais utilisé, dépendances et 131 ressources non référencées, Material Components.
- Prototype de lecture du capteur directement par la montre (`wear/.../direct/`, jamais branché) et son plan `docs/plan/DIRECT-SENSOR-MIGRATION.md` : le Bluetooth reste côté téléphone.
- Ancien tableau GitHub Project #1 (post-v0.6) et tout ce qui l'alimentait : workflow « Project PR In Review », scripts `project_pr_in_review.sh`, `setup_github_project.ps1`, `update_github_project_board.ps1`, skill `glucose-for-watch-github-project-sync`, guide `GITHUB-PROJECT-UI-GUIDE.md`.

---

## [0.6.0] - 2026-05-26

### 🚀 Améliorations (Added & Changed)

- **[Wear] Refonte du bouton Synchro :** Design minimaliste sans fond avec texte d'accentuation et rééquilibrage de l'espace vertical.
- **[Phone/Core] Lisibilité accrue :** Intensification de la couleur rouge pour les alertes de glycémie (seuils `VERY_LOW` / `LOW` vers `#D32F2F`) pour un meilleur contraste en extérieur.
- **[Repo] Standardisation :** Refonte du `README.md`, ajout des templates GitHub (PR, Issues) et renforcement du `.gitignore`.

### 🐛 Corrections de bugs (Fixed)

- **[Wear] Fix Layout Flicker :** Figeage des dimensions dans le `ProtoLayout` de la tuile pour empêcher les recalculs visuels lors de la mise à jour des données.
- **[Wear] Caractère invalide :** La tendance manquante n'affiche plus un "?" (remplacement par une chaîne vide `""`).
- **[Phone] Insets (Edge-to-Edge) :** Suppression d'un double padding (`statusBarsPadding`) sur la `HomeScreen` mobile.

### 🛡️ Sécurité & Stabilité (Security & Performance)

- **[Tech] Compatibilité Android 16 (API 36) :** Typage explicite du Foreground Service (`FOREGROUND_SERVICE_TYPE_DATA_SYNC`).
- **[Tech] Optimisation Batterie/Quotas :** Le `WorkManager` (fallback) ne se lance plus si le service de synchronisation est déjà actif.
- **[Tech] Survie en Release :** Ajout de règles ProGuard spécifiques pour empêcher la suppression agressive du `WearableListenerService` (Data Layer) lors de la minification.

### Milestone Compose (2026-05-26 · G-M8)

- Phone UI Compose M3 : Legal, Notice, Dexcom, WatchSetup, Home
- `GlucoseForWatchTheme` + palette ToXY · Compose Gradle BOM
- Gates G-F0→F3 · sync smoke S1–S3 · tag `v0.6.0`

---

## [0.5.0] — 2026-05-26

Sideload milestone · gate **G-M7** · PC install only (`installGlucoseForWatchDebug`).

### Added

- Bloc C QA evidence pack (C.7 8 h soak PASS, G7 matrix 7/7 with documented waivers)
- QA automation scripts: `sample-c2/c3/c8-session.ps1`, `capture-c1-agp-session.ps1`
- English KDoc on public Kotlin APIs (developer comments; UI stays French)
- Draft `cgu.txt` for release build; Windows folder rename helper script

### Fixed

- FGS crash mitigated (Bloc X): fallback schedulers, deduplicated FGS starts
- CI release artifact verification accepts unsigned release APKs
- Wear status preview moved to debug source set for release builds

### Verified

- KPIs K1–K7 · incident [2026-05-25-app-crash](docs/qa/incidents/2026-05-25-app-crash.md) closed
- Tag `v0.5.0` on `develop/integration`

---

## [0.4.0] — 2026-05-23

### Added

- Wear status screen (Compose Material 3): AGP hero, sync button, battery, refresh state
- `PendingPushQueue` + flush on watch reconnect and WorkManager catch-up
- Offline/online sync scenario tests, pending push queue tests, reconnect detector tests
- GitHub CI workflow, PR template, issue templates
- Cursor skills: ToXY theme maintainer, sync health reviewer, AGP color guard

### Changed

- User-facing app name **ToXY** (phone + watch launcher labels)
- ToXY chrome tokens integrated; AGP colors on tile, phone hero, complication range
- Wear tile: sync button, 45 s freshness, centralized `ToxyTileTheme`
- Phone: watch unreachable badge, repush backoff 10/30/60/120 s
- `GlucoseRangeResolver` in `:core:model` with unit tests

### Fixed

- Complication display aligned with tile via `WearGlucoseSurfaceModelFactory`

---

## [0.3.1] — 2026-05-07

### Fixed

- Gradle IDE sync stability (JBR forced)
- Watch display frozen (UI cache refresh)

### Changed

- AGP 9.2.1 migration: embedded wear APK via `androidComponents` / `addGeneratedSourceDirectory`
- Gradle 9.4.1 wrapper

### Verified

- 30-minute continuous sync monitoring stable
- Clean mobile + wear reinstall validated

---

[Unreleased]: https://github.com/ToXY0392/Glucose-For-Watch/compare/v0.6.0...HEAD
[0.6.0]: https://github.com/ToXY0392/Glucose-For-Watch/compare/v0.5.0...v0.6.0
[0.5.0]: https://github.com/ToXY0392/Glucose-For-Watch/compare/v0.4.0...v0.5.0
[0.4.0]: https://github.com/ToXY0392/Glucose-For-Watch/compare/v0.3.1...v0.4.0
[0.3.1]: https://github.com/ToXY0392/Glucose-For-Watch/releases/tag/v0.3.1
