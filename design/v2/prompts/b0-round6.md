# Consigne Copilot — V2, tour 6 : finitions 

Retour du propriétaire sur le tour 5 : **c'est grossier**. La direction épurée est la bonne ; il faut maintenant de la précision. Mêmes limites qu'avant (n'écris que dans `design/v2/`, pas de git, pas de npm). Lis `design/v2/prompts/b0-round5.md` : tout y reste valable sauf ce qui est changé ici.

## Défauts à corriger
- **Les boutons cachent les écritures** : aucun nœud ne doit chevaucher l'anneau central, la valeur de glycémie, la ligne d'état ni un autre texte. Les branches ne traversent jamais la valeur 118 : elles s'arrêtent au bord extérieur de l'anneau.
- **Centrage réel** : icônes centrées au pixel dans leur cercle, libellés centrés sous leur nœud, valeur et unité centrées dans l'anneau (centre optique). Vérifie chaque élément.
- **Bouton Sync** : légèrement décalé → parfaitement centré horizontalement ; trop bas → remonte-le (au-dessus de la zone de geste système, environ 72–96 px du bas), libellé centré dessous.
- **Bouton Réglages** : il a disparu → remets une petite touche ronde **en haut à droite**, toujours visible. Si le nœud téléphone gêne, déplace le nœud téléphone (toujours en haut à droite de l'anneau, mais plus bas et plus près), pas le bouton.

## Couleurs
- Le vert AGP (`#008000`) **seulement pour les valeurs de glycémie** (et les autres couleurs AGP pour leurs plages). Il ne colore plus l'anneau, les branches, les nœuds ni les pulsations.
- Pour l'état « tout va bien » de l'interface, choisis une teinte d'accent propre à l'appli, différente du vert AGP et jamais rouge ; garde-la dans une variable CSS (`--c-accent`).

## Fond d'écran
Trouve un **fond d'écran** pour le téléphone : sombre, sobre, qui renforce l'impression futuriste sans charger (par ex. dégradé radial profond, très léger grain, halo diffus derrière l'anneau, ou motif organique quasi invisible). Généré en CSS ou canvas, pas d'image externe. Le texte doit rester parfaitement lisible.

## Bibliothèque de paramètres (à gauche, dans le téléphone)
Dans l'espace libre à gauche de l'écran, une **petite bibliothèque de paramètres** : une colonne discrète de petites pastilles rondes (icône seule, libellé au toucher ou à l'appui long) pour les réglages rapides : unité (mg/dL / mmol/L), apparence, langue, envoi en arrière-plan, Dexcom Share, documents. Un toucher ouvre le réglage dans un tiroir arrondi ou une bulle qui se déploie depuis la pastille. Elle ne doit chevaucher ni l'anneau ni les nœuds ; formes rondes uniquement.

À la fin, en français : chaque défaut corrigé et comment.
