package com.glucoseforwatch.mobile.ui.compose

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.glucoseforwatch.mobile.R

/** Politique de confidentialité; same text as docs/legal/privacy-policy.md. */
@Composable
fun PrivacyPolicyScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LegalPageScreen(
        title = stringResource(R.string.legal_privacy),
        sections = privacySections(),
        footnote = stringResource(R.string.legal_version_footnote),

        onBack = onBackClick,
        modifier = modifier,
    )
}

internal val PRIVACY_SECTIONS =
    listOf(
        LegalSection(
            heading = "En bref",
            blocks = listOf(
                LegalBlock.Bullets(
                    listOf(
                        "Vos données restent sur votre téléphone et votre montre.",
                        "L’Éditeur n’exploite aucun serveur et ne reçoit, ne voit et ne conserve aucune de vos données.",
                        "Aucune publicité, aucun outil de mesure d’audience, aucun pistage, aucune revente.",
                        "Seule exception, à votre demande : Dexcom Share, qui se connecte aux serveurs de Dexcom.",
                    ),
                ),
            ),
        ),
        LegalSection(
            heading = "1. Qui est responsable",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "L’application Glucose For Watch (l’« Application ») est éditée par [Nom de l’éditeur] (l’« Éditeur »), " +
                        "contact : [adresse e-mail de contact]. Les traitements décrits ici sont réalisés par " +
                        "l’Application, sur vos propres appareils ; l’Éditeur n’y a pas accès.",
                ),
            ),
        ),
        LegalSection(
            heading = "2. Données utilisées",
            blocks = listOf(
                LegalBlock.Bullets(
                    listOf(
                        "**Lectures de glycémie** (valeur, tendance, heure) : reçues de votre capteur Dexcom en " +
                            "Bluetooth ou par Dexcom Share. Ce sont des données de santé.",
                        "**Capteur** : son nom Bluetooth et son numéro, pour le reconnaître.",
                        "**Montre** : son modèle, son nom, sa batterie, l’état de la connexion et la montre choisie.",
                        "**Identifiants Dexcom Share**, seulement si vous l’activez : chiffrés sur le téléphone.",
                        "**État de la synchronisation** : heures d’envoi, accusés de réception, erreurs.",
                        "**Configuration de la montre** : adresse de la montre sur le Wi-Fi local et code d’association, " +
                            "utilisés seulement pour installer l’appli sur la montre.",
                        "**Réglages** : unité de glycémie, envoi automatique, acceptation des conditions.",
                    ),
                ),
            ),
        ),
        LegalSection(
            heading = "3. Pourquoi",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "Ces données servent uniquement à faire fonctionner le service que vous demandez : afficher sur " +
                        "votre montre les lectures de votre capteur. Elles ne servent à aucune autre fin (pas de profil, " +
                        "pas de statistique, pas de publicité). Les données de santé ne sont utilisées que parce que " +
                        "vous choisissez d’installer et d’utiliser l’Application pour cela ; vous pouvez arrêter à tout " +
                        "moment en la désinstallant.",
                ),
            ),
        ),
        LegalSection(
            heading = "4. Où elles vont",
            blocks = listOf(
                LegalBlock.Bullets(
                    listOf(
                        "**Vers votre montre**, par la liaison Wear OS des services Google Play. Si la montre n’est pas " +
                            "à portée Bluetooth, Google peut faire passer ces échanges par ses serveurs, selon les " +
                            "règles de Google.",
                        "**Vers Dexcom**, seulement si vous activez Dexcom Share : vos identifiants sont envoyés aux " +
                            "serveurs de Dexcom (Dexcom, Inc., société américaine) pour récupérer vos lectures, selon la " +
                            "politique de confidentialité de Dexcom.",
                        "**Vers un cadran de montre d’un autre éditeur**, seulement si vous y affichez la complication " +
                            "Glucose For Watch : ce cadran reçoit alors la valeur affichée.",
                    ),
                ),
                LegalBlock.Paragraph("Aucune donnée n’est envoyée à l’Éditeur ni à aucun autre destinataire."),
            ),
        ),
        LegalSection(
            heading = "5. Autorisations demandées",
            blocks = listOf(
                LegalBlock.Bullets(
                    listOf(
                        "**Appareils à proximité (Bluetooth)** : trouver votre capteur et recevoir ses lectures. " +
                            "Elle n’est pas utilisée pour vous localiser.",
                        "**Réseau local** : trouver la montre sur le Wi-Fi pendant sa configuration.",
                        "**Internet** : Dexcom Share, si vous l’activez.",
                        "**Notifications** : afficher l’envoi en cours et signaler un problème de connexion.",
                        "**Fonctionnement en arrière-plan et au démarrage** : continuer l’envoi vers la montre quand " +
                            "l’écran est éteint et après un redémarrage du téléphone.",
                    ),
                ),
            ),
        ),
        LegalSection(
            heading = "6. Durée de conservation",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "Les données restent sur vos appareils tant que l’Application y est installée ; la dernière lecture " +
                        "est remplacée par la suivante. Les identifiants Dexcom Share sont effacés quand vous vous " +
                        "déconnectez. Désinstaller l’Application du téléphone et de la montre efface toutes ses données. " +
                        "La sauvegarde automatique d’Android est désactivée : elles ne sont pas copiées dans votre " +
                        "compte Google.",
                ),
            ),
        ),
        LegalSection(
            heading = "7. Sécurité",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "Les identifiants Dexcom Share sont chiffrés avec le coffre de clés d’Android. Les journaux " +
                        "techniques de l’Application ne contiennent aucune valeur de glycémie. La sécurité dépend aussi " +
                        "de vous : verrouillez votre téléphone et votre montre, et désactivez le débogage sans fil de " +
                        "la montre une fois sa configuration terminée.",
                ),
            ),
        ),
        LegalSection(
            heading = "8. Vos droits",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "Vous disposez des droits prévus par le Règlement général sur la protection des données (RGPD) " +
                        "et la loi Informatique et Libertés : accès, rectification, effacement, limitation, opposition " +
                        "et portabilité. Comme vos données restent sur vos appareils, vous les maîtrisez directement : " +
                        "vous pouvez les effacer à tout moment en désinstallant l’Application. Pour les " +
                        "données détenues par Dexcom, adressez-vous à Dexcom.",
                ),
                LegalBlock.Paragraph(
                    "Pour toute question, écrivez à l’Éditeur : [adresse e-mail de contact]. Vous pouvez aussi " +
                        "adresser une réclamation à la CNIL (www.cnil.fr).",
                ),
            ),
        ),
        LegalSection(
            heading = "9. Mineurs",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "Une personne mineure ne peut utiliser l’Application qu’avec l’accord et sous la surveillance d’un " +
                        "titulaire de l’autorité parentale.",
                ),
            ),
        ),
        LegalSection(
            heading = "10. Modifications",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "Cette politique peut évoluer, notamment si l’Application change. La nouvelle version est publiée " +
                        "dans l’Application avec sa date.",
                ),
            ),
        ),
    )
