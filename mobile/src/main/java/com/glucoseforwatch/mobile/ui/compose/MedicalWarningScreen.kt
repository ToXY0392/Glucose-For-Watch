package com.glucoseforwatch.mobile.ui.compose

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Avertissement médical: draft text of the validated mockup (v96), to be proofread before release. */
@Composable
fun MedicalWarningScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LegalPageScreen(
        title = "Avertissement médical",
        sections = SECTIONS,
        footnote = "Brouillon — à faire relire avant publication.",
        onBack = onBackClick,
        modifier = modifier,
    )
}

private val SECTIONS =
    listOf(
        LegalSection(
            blocks = listOf(
                LegalBlock.Paragraph("**Glucose For Watch n’est pas un dispositif médical certifié.**"),
                LegalBlock.Paragraph(
                    "Les valeurs affichées sur le téléphone et la montre sont données à titre d’information. " +
                        "Elles ne doivent jamais servir seules à une décision de traitement.",
                ),
            ),
        ),
        LegalSection(
            heading = "Vérifiez toujours",
            blocks = listOf(
                LegalBlock.Bullets(
                    listOf(
                        "avec l’appli Dexcom officielle et son lecteur ;",
                        "avec les conseils de votre équipe soignante ;",
                        "en cas de doute, par une glycémie capillaire.",
                    ),
                ),
            ),
        ),
        LegalSection(
            heading = "Limites de l’appli",
            blocks = listOf(
                LegalBlock.Bullets(
                    listOf(
                        "Une valeur peut arriver en retard ou manquer : capteur hors de portée, Bluetooth coupé, " +
                            "montre déconnectée, téléphone qui met l’appli en veille.",
                        "Une valeur ancienne n’est pas une valeur actuelle : regardez toujours l’heure de la dernière lecture.",
                        "L’appli ne remplace pas les alertes Dexcom. Gardez-les activées dans l’appli Dexcom.",
                    ),
                ),
            ),
        ),
        LegalSection(
            blocks = listOf(
                LegalBlock.Paragraph(
                    "Glucose For Watch est un projet indépendant, sans lien avec Dexcom. Les développeurs ne sont pas " +
                        "responsables des décisions prises à partir de l’appli. Utilisation à vos risques.",
                ),
            ),
        ),
    )
