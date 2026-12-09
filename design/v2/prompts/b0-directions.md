# Consigne Copilot — V2 : maquette « un seul écran », full motion, futuriste

Tu es le designer **et** le développeur de la maquette V2 de l'appli téléphone **Glucose For Watch**. Tu construis tout toi-même, de A à Z. Lis d'abord :
- `mobile/src/main/res/values/strings.xml` (vrais textes FR) et `values-en/strings.xml` (EN) : ce sont les fonctions réelles de l'appli ;
- `docs/design/agp-medical-layer.md` (code couleur médical, voir plus bas).

## Le produit
L'appli reçoit en Bluetooth les lectures d'un capteur Dexcom G7 et les envoie à une montre Wear OS (tuile, complication). Le téléphone sert à **connecter et surveiller la liaison** : capteur trouvé ou perdu, montre connectée, batterie, synchro, envoi en arrière-plan, Dexcom Share en secours, réglages (unité, apparence, langue), documents légaux.

La V1 est une appli simple, écran par écran. **La V2 est l'opposé** : tout tient dans **un seul écran** compact, très dense mais lisible d'un coup d'œil, avec beaucoup d'interactions — tiroirs, panneaux qui se déplient, gestes (glisser, appui long, pincer), transitions continues. L'interface doit être **sensible** : elle réagit au toucher, au mouvement, à l'état de la liaison (capteur qui émet, données qui transitent vers la montre, montre qui accuse réception). Style **futuriste**, très décalé de la V1. Tu n'es pas tenu à Material 3 ni aux conventions Android.

## Ergonomie (priorité n° 1)
Le spectaculaire ne doit jamais ralentir l'usage. L'écran doit être **facile, fluide, rapide, efficace** ; on va à l'essentiel :
- l'information vitale (tout va bien ? sinon quoi, et quoi faire) se lit en **moins d'une seconde**, sans rien ouvrir ;
- toute action courante (synchroniser, réessayer, ouvrir un réglage) se fait en **un geste ou une touche**, atteignable au pouce (bas de l'écran) ;
- chaque geste a aussi une touche visible équivalente (pas de fonction cachée derrière un geste seul) ;
- les animations durent peu (≈ 150–400 ms), répondent immédiatement au doigt et peuvent être interrompues ;
- cibles tactiles d'au moins 48 px, texte lisible (≥ 14 px), contraste suffisant ;
- un problème dit toujours **ce qu'il faut faire** (« Activer le Bluetooth », « Rapprocher la montre »), pas seulement ce qui ne va pas.

## Couleurs
On ne choisit pas les couleurs maintenant : travaille en **niveaux de gris neutres**, toutes les couleurs dans des variables CSS en tête de fichier (`--c-bg`, `--c-surface`, `--c-accent`…) pour pouvoir les changer plus tard en une ligne. Seule exception, obligatoire : **tout le système de couleurs du diabète** (code AGP standard de `agp-medical-layer.md` : hypoglycémie sévère, hypoglycémie, cible, hyperglycémie, hyperglycémie sévère) est gardé tel quel, sans aucune modification de teinte, partout où une valeur ou une plage de glycémie apparaît. Le rouge est réservé à l'hypoglycémie : rien d'autre dans l'interface ne doit être rouge.

## Technique
Projet web dans `design/v2/` :
- `index.html` + `styles.css` + `main.js` (modules ES), ouvert tel quel dans un navigateur, cadre de téléphone 390 × 844 px centré.
- Bibliothèques autorisées, chargées par CDN (`https://cdn.jsdelivr.net/npm/...` ou `esm.sh`) :
  - **GSAP** (avec ScrollTrigger, Flip, Draggable, Observer, CustomEase) — orchestration et timelines ;
  - **Motion** (`motion`, ex-Framer Motion, version JS) — ressorts physiques ;
  - **Three.js** ou un **shader WebGL/GLSL** maison — fond ou élément vivant (ondes, particules de données) ;
  - **Lottie** (`lottie-web`) ou **Rive** (`@rive-app/canvas`) — micro-animations d'icônes, seulement si tu fournis toi-même le fichier ;
  - **@use-gesture/vanilla** — gestes.
  Prends celles qui servent vraiment ; justifie chaque choix dans un commentaire en tête de `main.js`.
- Chaque animation doit pouvoir être **refaite en Kotlin / Jetpack Compose** plus tard (ressorts, courbes, shaders AGSL) : évite ce qui n'a aucun équivalent natif, et note en commentaire l'équivalent Compose de chaque effet.
- Respecte `prefers-reduced-motion` (version calme de chaque effet).
- Icônes : choisis une bibliothèque d'icônes **moderne et stylée** par CDN — Phosphor Icons, Lucide, Tabler Icons ou Iconoir (Material Symbols seulement si aucune ne convient). Une seule bibliothèque pour tout l'écran ; aucune icône dessinée à la main.
- Fluide à 60 images/s : anime `transform` et `opacity`, pas la mise en page.

## Contenu de l'écran unique
Tout est sur l'écran, en état replié, et se déplie au besoin :
- l'état de la **liaison capteur → téléphone → montre** (vivant, animé selon l'état) ;
- **capteur** : `Dexcom G7`, n° `DXCMSIM`, dernière lecture il y a 2 min ;
- **montre** : `Pixel Watch 2`, connectée, batterie 80 %, bouton de synchro ;
- **envoi en arrière-plan** (actif / inactif), **Dexcom Share** (secours) ;
- un ou plusieurs **tiroirs** pour les réglages (unité mg/dL ou mmol/L, apparence, langue) et les documents (avertissement médical, conditions, confidentialité, notice) ;
- de quoi montrer les **états** : tout va bien, capteur perdu, montre hors ligne, Bluetooth coupé. Ajoute un petit sélecteur d'état **hors du cadre du téléphone** pour passer de l'un à l'autre pendant la démo.

Données fictives uniquement : aucun nom, e-mail ou vraie valeur.

## Idées
Crée aussi `design/v2/ideas.md` : **6 à 8 idées de nouvelles fonctions** pour la V2, utiles à une personne diabétique qui porte une montre. Pour chacune : le problème, l'idée en une phrase, où elle vit dans l'écran unique, un risque éventuel. Aucune idée ne donne de conseil médical ni ne remplace les alertes de l'appli Dexcom.

## Limites
- N'écris **que** dans `design/v2/`. Ne modifie rien d'autre : ni code de l'appli, ni doc, ni `design/mockup/`.
- Pas de git, pas de npm install, pas d'installation.
- À la fin, réponds en français : les fichiers créés, les bibliothèques choisies et pourquoi, la liste des interactions (geste → effet), et ce qui sera difficile à porter en Compose.
