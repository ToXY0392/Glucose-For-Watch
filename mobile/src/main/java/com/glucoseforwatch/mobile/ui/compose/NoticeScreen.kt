package com.glucoseforwatch.mobile.ui.compose

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.glucoseforwatch.mobile.R

/** Notice d’utilisation. */
@Composable
fun NoticeScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LegalPageScreen(
        title = stringResource(R.string.legal_notice),
        sections = localized(SECTIONS, NOTICE_SECTIONS_EN),
        footnote = stringResource(R.string.legal_version_footnote),

        onBack = onBack,
        modifier = modifier,
    )
}

private val SECTIONS =
    listOf(
        LegalSection(
            heading = "Avant de commencer",
            blocks = listOf(
                LegalBlock.Bullets(
                    listOf(
                        "Un téléphone Android et une montre Wear OS déjà reliée à ce téléphone.",
                        "Un capteur Dexcom en service, utilisé par l’appli Dexcom sur ce téléphone.",
                        "Pour la configuration : montre et téléphone sur le même Wi-Fi.",
                    ),
                ),
            ),
        ),
        LegalSection(
            heading = "Première mise en route",
            blocks = listOf(
                LegalBlock.Bullets(
                    listOf(
                        "**Choisir ma montre** : touchez la montre qui recevra la glycémie.",
                        "**Configurer la montre** : sur la montre, activez les options pour les développeurs " +
                            "(Numéro de build, 7 fois), puis Débogage ADB et Débogage sans fil, puis « Associer un nouvel appareil ».",
                        "**Lire le code** : l’appli trouve la montre sur le Wi-Fi ; recopiez les 6 chiffres " +
                            "affichés sur la montre, puis touchez Configurer.",
                        "**Bluetooth** : autorisez la recherche, l’appli trouve le capteur en service.",
                        "**Dexcom Share** : facultatif, une deuxième source si le capteur est hors de portée.",
                        "**Après la configuration** : désactivez le Débogage sans fil sur la montre. Réactivez-le " +
                            "seulement pour reconfigurer la montre, toujours sur un Wi-Fi de confiance.",
                    ),
                ),
            ),
        ),
        LegalSection(
            heading = "Au quotidien",
            blocks = listOf(
                LegalBlock.Bullets(
                    listOf(
                        "L’accueil montre l’état de la montre (avec sa batterie) et du capteur.",
                        "Vert : tout va bien. Rouge : à traiter vite.",
                        "Ajoutez la tuile ou la complication Glucose For Watch depuis le cadran de la montre.",
                        "Laissez l’envoi automatique activé et la batterie non restreinte (menu ☰, Arrière-plan).",
                    ),
                ),
            ),
        ),
        LegalSection(
            heading = "En cas de problème",
            blocks = listOf(
                LegalBlock.Bullets(
                    listOf(
                        "**Capteur hors de portée** : rapprochez le téléphone du capteur.",
                        "**Bluetooth désactivé** : touchez « Activer le Bluetooth » sur l’accueil.",
                        "**Montre non connectée** : vérifiez qu’elle est allumée, près du téléphone, Bluetooth activé.",
                        "**La complication ne réagit plus au toucher** (après une réinstallation) : sur le cadran, " +
                            "retirez-la puis remettez-la.",
                        "**Valeur figée** : regardez l’heure de la dernière lecture et vérifiez dans l’appli Dexcom.",
                        "**Avant toute décision de soin** : vérifiez toujours dans l’appli Dexcom (voir l’avertissement " +
                            "médical).",
                    ),
                ),
            ),
        ),
    )
