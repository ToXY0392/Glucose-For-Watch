# Consigne Copilot — V2, tour 3 : l'écran reste à moitié vide (bug bloquant)

Testé dans Chrome (attente de 9 s après le chargement) : seuls la ligne de console du haut, la grille, le réticule et les graduations du noyau s'affichent. **Tout le reste reste invisible** : les anneaux `.orbit-*`, `.glucose-readout`, les `.link-node` / `.link-path` de la liaison, `.console-alert`, la rangée relais, le bouton d'action du bas. Dans le DOM ils gardent le style posé par `gsap.set` (`opacity: 0`, `scale(0.62)`, `translate(0, 10px)`) : la timeline d'assemblage ne se joue jamais (ou une erreur JavaScript l'interrompt avant).

À faire dans `design/v2/main.js` (et `index.html` si besoin) :
1. Trouve et corrige la cause : erreur JavaScript, ordre de chargement (GSAP chargé en `<script>` classique, `main.js` en module), timeline créée en pause, `prefers-reduced-motion` mal géré, `await` sur une ressource qui ne se résout pas, etc.
2. Rends l'écran **robuste** : l'état visible final doit être l'état par défaut du CSS ; l'animation d'assemblage part de cet état (`gsap.from`), pour que tout reste visible même si une animation échoue. Entoure l'intro d'un `try/catch` qui, en cas d'erreur, affiche tout immédiatement.
3. Relis tout `main.js` pour d'autres erreurs du même type (variables non définies, sélecteurs absents du HTML, appels Lucide avant chargement).

Ne change pas la direction artistique du tour 2. Mêmes limites : n'écris que dans `design/v2/`, pas de git, pas de npm. À la fin, en français : la cause trouvée et ce que tu as corrigé.
