package com.glucoseforwatch.mobile.ui.compose

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import com.glucoseforwatch.mobile.R

object DexcomLegalDocumentType {
    const val CGU = "cgu"
    const val PRIVACY = "privacy"
    const val MEDICAL = "medical"
}

@Composable
fun DexcomLegalLinksText(
    onDocumentClick: (String) -> Unit,
) {
    val cguLabel = stringResource(R.string.dexcom_entry_link_cgu)
    val privacyLabel = stringResource(R.string.dexcom_entry_link_privacy)
    val medicalLabel = stringResource(R.string.dexcom_entry_link_medical)
    val readPrefix = stringResource(R.string.dexcom_links_read)
    val betweenFirst = stringResource(R.string.dexcom_links_comma)
    val betweenLast = stringResource(R.string.dexcom_links_and)

    val bodyStyle =
        MaterialTheme.typography.bodyMedium.copy(
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    val plainStyle = SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)
    val linkStyle =
        SpanStyle(
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )

    val annotatedText =
        buildAnnotatedString {
            fun plain(text: String) {
                withStyle(plainStyle) {
                    append(text)
                }
            }

            fun link(
                label: String,
                documentType: String,
            ) {
                withLink(
                    LinkAnnotation.Clickable(tag = documentType) {
                        onDocumentClick(documentType)
                    },
                ) {
                    withStyle(linkStyle) {
                        append(label)
                    }
                }
            }

            plain(readPrefix)
            link(cguLabel, DexcomLegalDocumentType.CGU)
            plain(betweenFirst)
            link(privacyLabel, DexcomLegalDocumentType.PRIVACY)
            plain(betweenLast)

            link(medicalLabel, DexcomLegalDocumentType.MEDICAL)
            plain(".")
        }

    Text(
        text = annotatedText,
        style = bodyStyle,
    )
}
