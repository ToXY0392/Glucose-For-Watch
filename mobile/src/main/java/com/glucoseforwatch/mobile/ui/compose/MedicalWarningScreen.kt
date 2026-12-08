package com.glucoseforwatch.mobile.ui.compose

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.glucoseforwatch.mobile.R

/** Avertissement médical; same text as docs/legal/medical-disclaimer.md. */
@Composable
fun MedicalWarningScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LegalPageScreen(
        title = stringResource(R.string.legal_medical_warning),
        sections = localized(SECTIONS, MEDICAL_WARNING_SECTIONS_EN),
        footnote = stringResource(R.string.legal_version_footnote),

        onBack = onBackClick,
        modifier = modifier,
    )
}

private val SECTIONS =
    listOf(
        LegalSection(
            blocks = listOf(
                LegalBlock.Paragraph("**Glucose For Watch n’est pas un dispositif médical.**"),
                LegalBlock.Paragraph(
                    "Elle n’a fait l’objet d’aucun marquage CE, d’aucune autorisation ni d’aucune évaluation par une " +
                        "autorité de santé. Elle n’est pas destinée à diagnostiquer, surveiller, prévenir ou traiter " +
                        "une maladie. Elle recopie sur votre montre, à titre d’information, les lectures de votre " +
                        "capteur Dexcom.",
                ),
            ),
        ),
        LegalSection(
            heading = "Ne décidez jamais d’un traitement avec l’appli",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "Une dose d’insuline, une prise de sucre ou tout autre geste de soin ne doit jamais reposer sur " +
                        "une valeur affichée par Glucose For Watch. Avant toute décision :",
                ),
                LegalBlock.Bullets(
                    listOf(
                        "vérifiez la valeur dans l’appli Dexcom officielle ou sur son lecteur ;",
                        "suivez les consignes de votre équipe soignante ;",
                        "si la valeur ne correspond pas à ce que vous ressentez, ou en cas de doute, faites une " +
                            "glycémie capillaire.",
                    ),
                ),
            ),
        ),
        LegalSection(
            heading = "Aucune alerte",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "Glucose For Watch ne vous prévient pas en cas d’hypoglycémie ou d’hyperglycémie. Ses messages " +
                        "sur l’état de la connexion ne remplacent pas les alertes de perte de signal de Dexcom. " +
                        "**Gardez les alertes de l’appli Dexcom activées** et ne les remplacez jamais par la montre.",
                ),
            ),
        ),
        LegalSection(
            heading = "Limites de l’appli",
            blocks = listOf(
                LegalBlock.Bullets(
                    listOf(
                        "Une valeur peut arriver en retard, manquer ou être fausse : capteur hors de portée, Bluetooth " +
                            "coupé, montre déconnectée, téléphone qui met l’appli en veille, mise à jour de Dexcom, " +
                            "de Google ou d’Android, erreur de l’appli.",
                        "Une valeur ancienne n’est pas une valeur actuelle : regardez toujours l’heure de la dernière " +
                            "lecture.",
                        "« HI » veut dire au-dessus de 400 mg/dL (22,2 mmol/L) et « LOW » au-dessous de 40 mg/dL " +
                            "(2,2 mmol/L) : la valeur exacte n’est pas connue.",
                    ),
                ),
            ),
        ),
        LegalSection(
            heading = "En cas d’urgence",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "En cas de malaise ou de symptômes inhabituels, suivez votre plan de soins et appelez les secours " +
                        "(15 ou 112) sans attendre la montre.",
                ),
            ),
        ),
        LegalSection(
            blocks = listOf(
                LegalBlock.Paragraph(
                    "Glucose For Watch est un projet indépendant, sans lien avec Dexcom, Inc. ni Google LLC. Vous " +
                        "l’utilisez sous votre seule responsabilité, dans les conditions prévues par les conditions " +
                        "d’utilisation.",
                ),
            ),
        ),
    )
