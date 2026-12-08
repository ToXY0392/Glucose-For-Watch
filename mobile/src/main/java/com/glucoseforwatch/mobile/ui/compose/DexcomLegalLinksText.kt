package com.glucoseforwatch.mobile.ui.compose

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp
import com.glucoseforwatch.mobile.R
import com.glucoseforwatch.mobile.ui.theme.BlePalette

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

    // App theme (mockup 2026-12-08): grey text, links in the button grey, medium weight, underlined.
    val bodyStyle = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, color = BlePalette.InkSecondary)
    val plainStyle = SpanStyle(color = BlePalette.InkSecondary)
    val linkStyle =
        SpanStyle(
            fontWeight = FontWeight.Medium,
            color = BlePalette.Icon,
            textDecoration = TextDecoration.Underline,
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
