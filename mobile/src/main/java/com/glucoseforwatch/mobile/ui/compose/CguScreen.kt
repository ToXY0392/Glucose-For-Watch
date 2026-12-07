package com.glucoseforwatch.mobile.ui.compose

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.glucoseforwatch.mobile.R

/** Conditions d’utilisation; same text as docs/legal/terms-of-use.md. */
@Composable
fun CguScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LegalPageScreen(
        title = stringResource(R.string.legal_terms),
        sections = cguSections(),
        footnote = stringResource(R.string.legal_version_footnote),

        onBack = onBackClick,
        modifier = modifier,
    )
}

internal val CGU_SECTIONS =
    listOf(
        LegalSection(
            heading = "1. Éditeur",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "L’application Glucose For Watch (l’« Application ») est éditée par [Nom de l’éditeur], " +
                        "personne physique (l’« Éditeur »). Contact : [adresse e-mail de contact].",
                ),
            ),
        ),
        LegalSection(
            heading = "2. Objet",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "L’Application, composée d’une appli pour téléphone Android et d’une appli pour montre Wear OS, " +
                        "recopie sur votre montre les lectures de glycémie de votre capteur Dexcom, reçues par le " +
                        "téléphone en Bluetooth ou, si vous l’activez, par le service Dexcom Share. Elle est fournie " +
                        "gratuitement. Les présentes conditions d’utilisation (les « Conditions ») fixent les règles " +
                        "de son utilisation.",
                ),
            ),
        ),
        LegalSection(
            heading = "3. Acceptation",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "Vous acceptez les Conditions en cochant la case prévue au premier lancement. Cette acceptation " +
                        "est nécessaire pour utiliser l’Application. Si vous n’acceptez pas les Conditions, " +
                        "n’utilisez pas l’Application et désinstallez-la.",
                ),
            ),
        ),
        LegalSection(
            heading = "4. Ce que l’Application n’est pas",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "**L’Application n’est pas un dispositif médical.** Elle n’a fait l’objet d’aucun marquage CE, " +
                        "d’aucune autorisation ni d’aucune évaluation par une autorité de santé. Elle n’est pas destinée " +
                        "à diagnostiquer, surveiller, prévenir ou traiter une maladie.",
                ),
                LegalBlock.Paragraph(
                    "Les valeurs qu’elle affiche sont une simple recopie, à titre d’information. Elles peuvent être " +
                        "retardées, manquantes, anciennes ou erronées. Elles ne doivent jamais servir seules à une " +
                        "décision de traitement (dose d’insuline, prise de sucre…). L’Application n’émet aucune alerte " +
                        "d’hypoglycémie ou d’hyperglycémie. Lisez l’avertissement médical, qui fait partie des Conditions.",
                ),
            ),
        ),
        LegalSection(
            heading = "5. Licence d’utilisation",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "L’Éditeur vous accorde une autorisation personnelle, gratuite, non exclusive, non transférable " +
                        "et révocable d’installer et d’utiliser les versions officielles de l’Application diffusées par " +
                        "l’Éditeur, pour votre usage privé et non commercial, sur des appareils qui vous appartiennent " +
                        "ou dont vous avez le contrôle.",
                ),
                LegalBlock.Paragraph("Il vous est interdit, sauf accord écrit de l’Éditeur :"),
                LegalBlock.Bullets(
                    listOf(
                        "de copier, redistribuer, vendre, louer ou mettre à disposition l’Application ;",
                        "de la modifier, de la réempaqueter ou d’en publier une version dérivée ;",
                        "de la publier sur un magasin d’applications ou un site de téléchargement ;",
                        "d’en faire un usage commercial ou professionnel, notamment dans un cadre de soins ;",
                        "de contourner ses protections ou de l’utiliser d’une manière contraire à la loi.",
                    ),
                ),
                LegalBlock.Paragraph(
                    "L’Application, son code, ses textes, ses images et son nom restent la propriété de l’Éditeur. " +
                        "L’accès éventuel à son code source ne vous donne aucun droit supplémentaire.",
                ),
            ),
        ),
        LegalSection(
            heading = "6. Configuration de la montre",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "L’installation de l’appli sur la montre vous demande d’activer les options pour les développeurs " +
                        "et le débogage sans fil de la montre. Ces réglages, prévus par Google pour les développeurs, " +
                        "réduisent la sécurité de la montre : une personne sur le même réseau Wi-Fi pourrait tenter de " +
                        "s’y connecter.",
                ),
                LegalBlock.Paragraph(
                    "Vous les activez sous votre seule responsabilité. Faites la configuration uniquement sur un " +
                        "réseau Wi-Fi de confiance (jamais sur un Wi-Fi public) et désactivez le débogage sans fil " +
                        "une fois la configuration terminée.",
                ),
            ),
        ),
        LegalSection(
            heading = "7. Services et marques de tiers",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "L’Application est un projet indépendant. Elle n’est ni développée, ni approuvée, ni soutenue par " +
                        "Dexcom, Inc. ou Google LLC. Dexcom, Dexcom G7 et Dexcom Share sont des marques de Dexcom, Inc. ; " +
                        "Android, Wear OS et Pixel sont des marques de Google LLC. Ces noms sont cités uniquement pour " +
                        "indiquer avec quels produits l’Application fonctionne.",
                ),
                LegalBlock.Paragraph(
                    "L’Application s’appuie sur des fonctionnements de produits Dexcom qui ne sont pas documentés " +
                        "publiquement. Une mise à jour de Dexcom, de Google ou d’Android peut l’empêcher de fonctionner, " +
                        "à tout moment et sans préavis. Votre utilisation des services Dexcom, dont Dexcom Share, " +
                        "reste soumise aux conditions de Dexcom, que vous devez respecter.",
                ),
            ),
        ),
        LegalSection(
            heading = "8. Vos engagements",
            blocks = listOf(
                LegalBlock.Bullets(
                    listOf(
                        "Garder l’appli Dexcom officielle installée et ses alertes activées, et vous y référer pour " +
                            "toute décision.",
                        "Vérifier l’heure de la dernière lecture avant de vous fier à une valeur.",
                        "Protéger votre téléphone et votre montre par un verrouillage d’écran.",
                        "Ne pas utiliser l’Application si un professionnel de santé vous le déconseille.",
                    ),
                ),
            ),
        ),
        LegalSection(
            heading = "9. Mineurs",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "Une personne mineure ne peut utiliser l’Application qu’avec l’accord et sous la surveillance d’un " +
                        "titulaire de l’autorité parentale, qui accepte les Conditions en son nom et veille au respect " +
                        "de l’avertissement médical.",
                ),
            ),
        ),
        LegalSection(
            heading = "10. Absence de garantie",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "L’Application est fournie gratuitement, « en l’état » et « selon disponibilité ». Dans les " +
                        "limites permises par la loi, l’Éditeur ne garantit pas qu’elle soit exacte, complète, " +
                        "disponible en continu, sans erreur, compatible avec vos appareils, ni qu’elle continuera " +
                        "d’être maintenue. Une mise à jour peut demander de désinstaller l’Application, ce qui efface " +
                        "ses données locales.",
                ),
            ),
        ),
        LegalSection(
            heading = "11. Responsabilité",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "Vous restez seul juge des décisions que vous prenez pour votre santé. Dans les limites permises " +
                        "par la loi, l’Éditeur n’est pas responsable :",
                ),
                LegalBlock.Bullets(
                    listOf(
                        "des décisions prises, ou non prises, à partir des informations affichées ;",
                        "d’une valeur retardée, manquante, ancienne ou erronée, ou d’une interruption du service ;",
                        "d’un dysfonctionnement, d’une perte de données ou d’un problème de sécurité de vos appareils, " +
                            "notamment lié aux réglages de développeur ;",
                        "des produits et services de tiers (Dexcom, Google, fabricants d’appareils, éditeurs de " +
                            "cadrans de montre) ;",
                        "d’une utilisation contraire aux Conditions ou à l’avertissement médical.",
                    ),
                ),
                LegalBlock.Paragraph(
                    "Rien dans les Conditions n’exclut ni ne limite une responsabilité que la loi interdit d’exclure " +
                        "ou de limiter, en particulier en cas de faute lourde ou intentionnelle, ni les droits que " +
                        "vous tenez des règles impératives qui protègent les consommateurs.",
                ),
            ),
        ),
        LegalSection(
            heading = "12. Durée, arrêt et modification",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "Vous pouvez cesser d’utiliser l’Application à tout moment en la désinstallant du téléphone et de " +
                        "la montre. L’Éditeur peut, à tout moment, arrêter de diffuser ou de maintenir l’Application. " +
                        "Votre autorisation d’utilisation prend fin automatiquement si vous ne respectez pas les Conditions.",
                ),
                LegalBlock.Paragraph(
                    "L’Éditeur peut modifier les Conditions. La nouvelle version est publiée dans l’Application avec " +
                        "sa date. Si vous continuez à utiliser l’Application après sa publication, vous l’acceptez ; " +
                        "sinon, désinstallez l’Application.",
                ),
            ),
        ),
        LegalSection(
            heading = "13. Droit applicable et litiges",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "Les Conditions sont soumises au droit français. Si vous résidez dans un autre pays de l’Union " +
                        "européenne, vous gardez la protection des règles impératives de votre pays. En cas de " +
                        "désaccord, écrivez d’abord à l’Éditeur pour chercher une solution amiable. À défaut, le " +
                        "litige sera porté devant les tribunaux compétents selon les règles de droit commun.",
                ),
                LegalBlock.Paragraph(
                    "Si une clause des Conditions est jugée non valable, les autres clauses restent applicables.",
                ),
            ),
        ),
        LegalSection(
            heading = "14. Contact",
            blocks = listOf(
                LegalBlock.Paragraph("Pour toute question : [Nom de l’éditeur], [adresse e-mail de contact]."),
            ),
        ),
    )
