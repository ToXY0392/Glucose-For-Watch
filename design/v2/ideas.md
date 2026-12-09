# 7 idées V2

## 1. Historique de liaison compact
- **Problème :** une panne peut venir du capteur, du téléphone ou de la montre.
- **Idée :** conserver les trois derniers événements de liaison dans le tiroir « État », avec l’action exacte déjà attachée.
- **Où :** tapis d’alerte + tiroir « État ».
- **Risque :** trop de détails techniques peuvent masquer l’information vitale.

## 2. Alerte de fraîcheur
- **Problème :** une lecture ancienne peut paraître fiable.
- **Idée :** afficher un âge précis et une bannière grise quand la lecture dépasse quinze minutes.
- **Où :** carte lecture, avec valeur remplacée ou atténuée selon la fraicheur.
- **Risque :** ne jamais donner de conseil médical ni se substituer aux alertes Dexcom.

## 3. Prépare-réglage hors ligne
- **Problème :** un utilisateur découvre trop tard que l’envoi automatique est restreint.
- **Idée :** vérifier l’état Android connu et proposer directement « Sans restriction » ou le chemin système.
- **Où :** relais arrière-plan.
- **Risque :** les états système Android peuvent varier selon le fabricant.

## 4. Carte montre “dernier accusé”
- **Problème :** la montre peut être connectée sans recevoir la nouvelle glycémie.
- **Idée :** montrer l’heure du dernier accusé reçu après chaque synchronisation.
- **Où :** cellule montre et tiroir montre.
- **Risque :** un accusé absent ne doit pas être interprété comme une mesure incorrecte.

## 5. Reprise rapide après perte
- **Problème :** une perte de montre ou de Bluetooth oblige à refaire plusieurs actions.
- **Idée :** ajouter une action contextuelle unique sur l’alerte pour relancer le service puis synchroniser.
- **Où :** carte d’alerte en bas de la hiérarchie principale.
- **Risque :** une relance automatique trop fréquente peut augmenter la consommation.

## 6. Mode nuit simple
- **Problème :** l’écran plein peut être lumineux la nuit.
- **Idée :** fournir un contraste noir neutre avec seuils AGP conservés et sans nouvelle teinte rouge pour l’interface.
- **Où :** réglage apparence.
- **Risque :** trop de clarté basse peut réduire la lisibilité des cibles tactiles.

## 7. Rappel de préparation de montre
- **Problème :** la tuile ou la complication peut être absente du cadran.
- **Idée :** afficher une bannière unique menant aux étapes d’ajout de la tuile et de vérification de l’installation.
- **Où :** tiroir montre, puis bannière principale seulement si nécessaire.
- **Risque :** dépendance aux versions Wear OS et aux modèles de montres.
