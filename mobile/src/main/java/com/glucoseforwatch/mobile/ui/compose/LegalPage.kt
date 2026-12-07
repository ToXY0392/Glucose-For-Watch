package com.glucoseforwatch.mobile.ui.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.glucoseforwatch.mobile.R
import com.glucoseforwatch.mobile.ui.theme.BlePalette

/** One white card of a reading page: optional heading, then paragraphs and bullet lists. */
data class LegalSection(
    val heading: String? = null,
    val blocks: List<LegalBlock>,
)

/** Text inside a [LegalSection]. `**…**` marks a medium-weight part. */
sealed interface LegalBlock {
    data class Paragraph(val text: String) : LegalBlock

    data class Bullets(val items: List<String>) : LegalBlock
}

/** English text when the app runs in English (values-en), else the French original. */
@Composable
internal fun localized(fr: List<LegalSection>, en: List<LegalSection>): List<LegalSection> =
    if (stringResource(R.string.content_language) == "en") en else fr

@Composable
internal fun cguSections(): List<LegalSection> = localized(CGU_SECTIONS, CGU_SECTIONS_EN)

@Composable
internal fun privacySections(): List<LegalSection> = localized(PRIVACY_SECTIONS, PRIVACY_SECTIONS_EN)

/**
 * Reading page of the validated mockup (v96)
: centered title, scrolling white cards,
 * round Retour bubble centered at the bottom.
 */
@Composable
fun LegalPageScreen(
    title: String,
    sections: List<LegalSection>,
    footnote: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize()) {
        BleBackground()
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            Box(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 56.dp), contentAlignment = Alignment.Center) {
                Text(
                    title,
                    style = TextStyle(fontSize = 20.sp, lineHeight = 28.sp, textAlign = TextAlign.Center),
                    color = BlePalette.Ink,
                    modifier = Modifier.semantics { heading() },
                )
            }
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(start = 16.dp, top = 4.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                sections.forEach { section -> SectionCard(section) }
                Text(
                    footnote,
                    style = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, textAlign = TextAlign.Center),
                    color = BlePalette.InkSecondary,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Box(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 24.dp), contentAlignment = Alignment.Center) {
                GlassIconBubble(R.drawable.ic_arrow_back_24, contentDescription = stringResource(R.string.common_back), onClick = onBack)
            }
        }
    }
}

private val BodyStyle = TextStyle(fontSize = 14.sp, lineHeight = 21.sp)

@Composable
internal fun SectionCard(section: LegalSection) {
    WhiteGlassCard(Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            section.heading?.let {
                Text(
                    it,
                    style = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium),
                    color = BlePalette.Ink,
                    modifier = Modifier.semantics { heading() },
                )
            }
            section.blocks.forEach { block ->
                when (block) {
                    is LegalBlock.Paragraph -> Text(withBrandGradient(withBold(block.text)), style = BodyStyle, color = BlePalette.Ink)
                    is LegalBlock.Bullets ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            block.items.forEach { item ->
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("•", style = BodyStyle, color = BlePalette.Ink)
                                    Text(withBrandGradient(withBold(item)), style = BodyStyle, color = BlePalette.Ink)
                                }
                            }
                        }
                }
            }
        }
    }
}

/** Turns `**bold**` parts into medium weight; the rest stays regular. */
internal fun withBold(text: String): AnnotatedString =
    buildAnnotatedString {
        text.split("**").forEachIndexed { index, part ->
            if (index % 2 == 1) {
                pushStyle(SpanStyle(fontWeight = FontWeight.Medium))
                append(part)
                pop()
            } else {
                append(part)
            }
        }
    }
