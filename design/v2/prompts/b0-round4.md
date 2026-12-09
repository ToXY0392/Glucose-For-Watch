# Consigne Copilot — V2, tour 4 : touche « système nerveux » sur l'affichage principal

Garde tout le tour 2 et la correction du tour 3. Ajoute à l'affichage principal (le noyau central et la liaison) une **esthétique de système nerveux** : l'interface doit sembler vivante, comme un réseau de neurones qui perçoit et transmet.

## Ce qu'il faut ajouter
- **Réseau neuronal autour du noyau** : des filaments ramifiés (dendrites) partent du noyau vers les bords et vers les trois nœuds de la liaison (capteur, téléphone, montre). Lignes fines, organiques, légèrement courbes, qui ondulent très lentement. Génère-les en canvas 2D ou WebGL (courbes de Bézier ou croissance procédurale type L-system), pas en image.
- **Influx nerveux** : à chaque lecture (simule-en une toutes les 5 à 8 s), une impulsion lumineuse part du nœud capteur, court le long des filaments jusqu'au noyau (qui « s'allume » brièvement, comme une synapse qui s'active), puis repart vers la montre ; l'accusé de réception revient en impulsion plus faible.
- **Synapses** : petits points aux embranchements, qui scintillent quand l'influx passe.
- **Activité de fond** : quelques micro-impulsions aléatoires très discrètes dans le réseau, pour que tout ne soit jamais figé.
- **Réaction au toucher** : un appui envoie une impulsion depuis le point touché vers le filament le plus proche, qui se propage dans le réseau.
- **États** :
  - tout va bien → influx réguliers, réseau calme et fluide ;
  - capteur perdu → la branche du capteur s'éteint, ses filaments deviennent pointillés et ne transmettent plus ;
  - montre hors ligne → même chose côté montre, l'influx s'arrête au noyau ;
  - Bluetooth coupé → tout le réseau s'assombrit, seul le noyau garde une faible pulsation.

## Aucune forme carrée ou rectangulaire (exigence du propriétaire)
Supprime **tous** les éléments carrés ou rectangulaires de l'interface, y compris ceux du tour 2 : panneaux à coins coupés, crochets d'angle, boutons rectangulaires, cartes, cadres, barres, sélecteur d'état démo. Seul le cadre du téléphone lui-même reste (c'est l'appareil).
Remplace-les par un vocabulaire **circulaire et organique** :
- touches et nœuds : cercles, anneaux, pastilles ;
- panneaux d'information et tiroirs : **arcs de cercle** et secteurs disposés autour du noyau, ou bulles organiques (formes arrondies irrégulières, type cellule) qui se déploient depuis un nœud ;
- jauges : arcs et anneaux, pas de barres droites ;
- séparateurs : arcs ou filaments du réseau, pas de lignes droites horizontales ;
- grille de fond : remplace la grille carrée par des cercles concentriques / un champ radial.
Le texte reste horizontal et lisible ; il peut suivre un arc seulement pour de courtes étiquettes. Cibles tactiles toujours ≥ 48 px de diamètre.

## Règles
- Le réseau reste **en arrière-plan de l'information** : la ligne d'état, la consigne en cas de problème et les touches restent parfaitement lisibles par-dessus (contraste, pas de filament sous le texte important, ou un voile local).
- Monochrome (blanc / gris lumineux), variables CSS ; couleurs du diabète (AGP) intactes, rouge réservé à l'hypoglycémie.
- 60 images/s : limite le nombre de filaments et de particules ; version calme avec `prefers-reduced-motion` (réseau fixe, impulsions désactivées).
- Note en commentaire l'équivalent Jetpack Compose (Canvas + `drawPath`, `PathMeasure` pour l'influx, `rememberInfiniteTransition`).
- Mêmes limites : n'écris que dans `design/v2/`, pas de git, pas de npm. À la fin, en français : ce que tu as ajouté et comment chaque état se voit.

## Bug encore présent (vu dans un vrai Chrome, sans erreur console)
Après correction du tour 3, le noyau et la valeur 118 s'affichent, mais **toute la moitié basse du téléphone reste vide** : liaison capteur / téléphone / montre, console d'alerte, relais, bouton d'action du bas. Vérifie leur position (hors du cadre ? hauteur nulle ? masqués par `overflow`, `z-index` ou le canvas de la grille ?) et assure-toi qu'ils sont visibles dans le cadre 390 × 844 px, même sans animation.
