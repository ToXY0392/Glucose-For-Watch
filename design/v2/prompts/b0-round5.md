# Consigne Copilot — V2, tour 5 : épurer. Sobre ET impressionnant.

Retour du propriétaire : **beaucoup trop chargé**. Il veut un écran **sobre et impressionnant à la fois**. On garde l'essentiel, on enlève tout le reste. Refais la mise en page de `design/v2/` en conséquence (mêmes limites qu'avant : n'écris que dans `design/v2/`, pas de git, pas de npm).

## On garde (aimé)
- L'**anneau qui tourne** autour du noyau : c'est la signature moderne.
- La **glycémie au milieu** de l'anneau (valeur AGP + unité + tendance), rien de plus.

## Composition (impérative)
- Le **grand cercle avec la glycémie est exactement au centre de l'écran** (centre horizontal et vertical du cadre 390 × 844). C'est le point central, le plus grand élément, tout le reste gravite autour.
- Trois **nœuds** autour, reliés au noyau par une seule branche nerveuse fine chacun (pas de réseau touffu) :
  - **capteur en bas à gauche** ;
  - **téléphone en haut à droite** ;
  - **montre** : place-la là où la composition est la plus équilibrée (par ex. en haut à gauche ou en bas à droite), en diagonale ou en triangle harmonieux avec les deux autres.
- Les nœuds sont de petits cercles avec une icône et **un seul mot** dessous (Capteur, Téléphone, Montre). Pas de numéro, pas de pourcentage visibles au repos (ils apparaissent quand on touche le nœud).

## Pulsation
- Chaque nœud **pulse** doucement (halo qui respire, ~2–3 s par cycle), décalé dans le temps les uns des autres.
- Le **cercle central pulse aussi**, plus lentement et plus amplement : c'est le cœur.
- L'influx le long des branches reste, mais discret : une seule impulsion par lecture.
- **Couleur d'état** (seule couleur autorisée hors valeur de glycémie pour l'instant) : quand **tout va bien**, l'anneau central, les pulsations et les branches sont **verts** (`#008000`, même vert que la plage cible AGP). Quand un maillon tombe, sa branche et son nœud passent en **gris éteint** et l'anneau perd son vert ; n'utilise **jamais le rouge** (réservé à l'hypoglycémie).

## On enlève / on réduit
- La grande **carte « État du système » est supprimée**. À la place : **une seule ligne de texte courte** sous le noyau (ex. « Tout fonctionne · il y a 2 min »), ou, en cas de problème, la consigne (« Rapprochez le capteur »). Petite, centrée, sans cadre.
- Supprime les tuiles Arrière-plan et Dexcom Share de l'écran principal : elles vont dans le tiroir des réglages.
- Supprime la ligne de console du haut, les télémétries d'angle (ALT, RX, LINK, horloge), les cercles concentriques de fond, les filaments décoratifs en trop. Fond sombre uni, au plus un très léger halo derrière le noyau.
- **Synchroniser** : une seule touche ronde, discrète, en bas au centre, à portée de pouce. Les réglages : une petite touche ronde en haut à droite… sauf si le nœud téléphone y est : alors place les réglages là où il reste de la place, ou ouvre-les en touchant le nœud téléphone.
- Toujours **aucune forme carrée ou rectangulaire** (sauf le cadre du téléphone) : tout est cercle, anneau, arc.

## À garder
- Le **sélecteur d'état de démo** hors du téléphone (il avait disparu) : Tout va bien, Capteur perdu, Montre hors ligne, Bluetooth coupé — en pastilles rondes.
- Ergonomie : l'état se lit en moins d'une seconde, chaque action à un geste ou une touche, cibles ≥ 48 px, `prefers-reduced-motion`.
- Couleurs du diabète (AGP) intactes pour la valeur de glycémie.

À la fin, en français : ce que tu as supprimé, la nouvelle composition, et les pulsations.
