# Consigne Copilot — V2, tour 2 : refonte complète en interface holographique (HUD)

Le premier tour est refusé en bloc : c'est une liste de cartes sombres classiques, pas une interface futuriste. **Refais entièrement** `design/v2/index.html`, `styles.css` et `main.js` (garde la consigne de départ `build/copilot/prompts/b0-directions.md` : contenu, ergonomie, couleurs du diabète, limites, tout reste valable).

## Direction artistique
Une **interface holographique d'assistant IA**, comme un affichage tête haute (HUD) de film de science-fiction : un assistant personnel qui surveille la liaison en permanence. Crée ton propre langage visuel original (aucun logo, nom, personnage ni élément repris d'un film ou d'une marque).

Éléments attendus :
- **Un noyau central vivant** : un réacteur / orbe circulaire animé en permanence (anneaux concentriques qui tournent à des vitesses différentes, segments, graduations, pulsation lente). C'est le cœur de l'écran : son état reflète la liaison (calme et régulier quand tout va bien ; irrégulier, fragmenté, qui clignote quand un maillon tombe).
- **La liaison capteur → téléphone → montre** dessinée en lignes fines lumineuses avec des **paquets de données** qui voyagent le long des lignes à chaque lecture, et un **accusé de réception** qui revient de la montre.
- **Typographie technique** : police mono ou condensée (par ex. JetBrains Mono, Orbitron, Rajdhani, Share Tech Mono via Google Fonts), petites étiquettes en capitales, coordonnées et horodatages, chiffres qui défilent (effet « compteur ») quand une valeur change.
- **Panneaux en verre holographique** : traits fins (1 px), coins coupés ou crochets d'angle, lignes de balayage (scanlines), léger scintillement à l'apparition, grille de fond très discrète, halo (glow) sur les éléments actifs. **Pas de cartes arrondies classiques.**
- **Apparitions « assemblage »** : au chargement et à chaque changement d'état, les panneaux se dessinent trait par trait (stroke-dashoffset), le texte se tape caractère par caractère (effet console), les anneaux se déploient.
- **Réactivité** : au toucher, onde de choc depuis le point touché ; le noyau suit légèrement le doigt (parallaxe) ; un tiroir s'ouvre en se dépliant comme un panneau HUD, pas comme une feuille Android.
- **Voix de l'assistant** (texte, pas de son) : une ligne d'état en haut, style console : « LIAISON NOMINALE · DERNIÈRE LECTURE 00:02:11 », ou en cas de problème une consigne claire : « CAPTEUR PERDU · RAPPROCHEZ LE TÉLÉPHONE ».

Technique : un **shader WebGL / Three.js** est fortement conseillé pour le noyau et les particules ; GSAP pour l'assemblage, le texte tapé et les compteurs. Toujours 60 images/s, version calme avec `prefers-reduced-motion`.

## Couleurs
Toujours pas de choix de couleur : HUD **monochrome** (blanc / gris lumineux sur fond très sombre), tout en variables CSS. Exception inchangée : système de couleurs du diabète (AGP) intact pour toute valeur ou plage de glycémie, rouge réservé à l'hypoglycémie.

## Corrections obligatoires
- Le tiroir dépasse sous le cadre du téléphone : **tout** doit rester dans le cadre 390 × 844 px (`overflow: hidden` sur le téléphone).
- Garde ce qui marchait en ergonomie : état général lisible en premier, action principale en bas à portée de pouce, touches visibles pour chaque geste, consigne claire en cas de problème.

## Limites (inchangées)
N'écris que dans `design/v2/`. Pas de git, pas de npm, pas d'installation. À la fin, réponds en français : ce qui a changé, les bibliothèques utilisées, et la liste des animations.
