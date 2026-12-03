package com.glucoseforwatch.mobile.ui.compose

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Conditions d’utilisation: draft text of the validated mockup (v96), to be proofread before release. */
@Composable
fun CguScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LegalPageScreen(
        title = "Conditions d’utilisation",
        sections = SECTIONS,
        footnote = "Résumé de la licence du projet (fichier LICENSE). Brouillon — à faire relire avant publication.",
        onBack = onBackClick,
        modifier = modifier,
    )
}

private val SECTIONS =
    listOf(
        LegalSection(
            heading = "Ce que vous pouvez faire",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "Installer les APK officiels publiés sur le dépôt GitHub du projet, pour votre usage personnel et " +
                        "non commercial, sur des appareils qui vous appartiennent ou que vous contrôlez.",
                ),
            ),
        ),
        LegalSection(
            heading = "Ce qui n’est pas permis",
            blocks = listOf(
                LegalBlock.Bullets(
                    listOf(
                        "redistribuer, copier ailleurs, réempaqueter ou modifier l’appli ;",
                        "en faire un usage commercial ;",
                        "la publier sur un magasin d’applications.",
                    ),
                ),
                LegalBlock.Paragraph("Tout autre usage demande une autorisation écrite du titulaire des droits."),
            ),
        ),
        LegalSection(
            heading = "Versions de test",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "Les APK sont signés en mode debug et ne sont pas prêts pour la production. Une mise à jour peut " +
                        "demander de désinstaller l’appli, ce qui efface ses données locales (dont les identifiants Dexcom Share).",
                ),
            ),
        ),
        LegalSection(
            heading = "Santé et responsabilité",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "Glucose For Watch n’est pas un dispositif médical. Voir l’avertissement médical. " +
                        "L’appli est fournie telle quelle, sans garantie.",
                ),
            ),
        ),
    )
