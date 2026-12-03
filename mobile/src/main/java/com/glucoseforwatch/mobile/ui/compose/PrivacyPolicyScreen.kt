package com.glucoseforwatch.mobile.ui.compose

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Politique de confidentialité: draft text of the validated mockup (v96), to be proofread before release. */
@Composable
fun PrivacyPolicyScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LegalPageScreen(
        title = "Politique de confidentialité",
        sections = SECTIONS,
        footnote = "Brouillon — à faire relire avant publication.",
        onBack = onBackClick,
        modifier = modifier,
    )
}

private val SECTIONS =
    listOf(
        LegalSection(
            heading = "Données utilisées",
            blocks = listOf(
                LegalBlock.Bullets(
                    listOf(
                        "Les lectures du capteur, reçues en Bluetooth par le téléphone.",
                        "Leur envoi à votre montre par la liaison Wear OS.",
                        "Vos identifiants Dexcom Share, si vous l’activez : chiffrés sur le téléphone.",
                        "L’état de la synchronisation : heures, accusés de réception, batterie.",
                        "La caméra, seulement pour photographier le code de la montre. " +
                            "La photo est effacée dès que les codes sont lus.",
                    ),
                ),
            ),
        ),
        LegalSection(
            heading = "Où elles restent",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "Sur votre téléphone et votre montre. Le projet n’exploite aucun serveur, n’affiche aucune publicité " +
                        "et n’intègre aucun outil de mesure d’audience. Si vous activez Dexcom Share, l’appli se connecte " +
                        "aux serveurs de Dexcom, qui ont leur propre politique.",
                ),
            ),
        ),
        LegalSection(
            heading = "De votre côté",
            blocks = listOf(
                LegalBlock.Bullets(
                    listOf(
                        "Verrouillez votre téléphone et votre montre.",
                        "Retirez l’accès Dexcom Share si vous arrêtez l’appli.",
                        "Ne publiez pas de captures avec de vraies valeurs de glycémie.",
                    ),
                ),
            ),
        ),
    )
