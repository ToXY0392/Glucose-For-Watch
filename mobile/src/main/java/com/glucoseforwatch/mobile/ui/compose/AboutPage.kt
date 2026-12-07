package com.glucoseforwatch.mobile.ui.compose

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glucoseforwatch.mobile.R
import com.glucoseforwatch.mobile.ui.theme.BlePalette

/** Reading pages reachable from À propos. */
enum class LegalPage { MEDICAL_WARNING, NOTICE, TERMS, PRIVACY }

/** One library of the Licences page and the address of its licence text. */
data class OpenSourceLibrary(val name: String, val licence: String, val url: String)

private const val APACHE_2 = "https://www.apache.org/licenses/LICENSE-2.0"

/** Mockup « Licences open source » (2026-12-07). */
val OpenSourceLibraries =
    listOf(
        OpenSourceLibrary("AndroidX Activity", "Apache 2.0", APACHE_2),
        OpenSourceLibrary("AndroidX Compose Material 3", "Apache 2.0", APACHE_2),
        OpenSourceLibrary("AndroidX Core", "Apache 2.0", APACHE_2),
        OpenSourceLibrary("AndroidX Lifecycle", "Apache 2.0", APACHE_2),
        OpenSourceLibrary("AndroidX Security Crypto", "Apache 2.0", APACHE_2),
        OpenSourceLibrary("AndroidX Wear, Tiles, Complications", "Apache 2.0", APACHE_2),
        OpenSourceLibrary("AndroidX WorkManager", "Apache 2.0", APACHE_2),
        OpenSourceLibrary("Google Play services Wearable", "Licence Google", "https://developers.google.com/terms"),
        OpenSourceLibrary("Guava", "Apache 2.0", APACHE_2),
        OpenSourceLibrary("kadb", "Apache 2.0", APACHE_2),
        OpenSourceLibrary("Kotlin Coroutines", "Apache 2.0", APACHE_2),
        OpenSourceLibrary("OkHttp", "Apache 2.0", APACHE_2),
        OpenSourceLibrary("spake2-java", "GPL v3", "https://www.gnu.org/licenses/gpl-3.0.html"),
    )

/** À propos (mockup 2026-12-07): logo, name, version, then the documents and the licences. */
@Composable
fun AboutPage(
    versionName: String,
    onBack: () -> Unit,
    onOpenLegal: (LegalPage) -> Unit,
    onOpenLicences: () -> Unit,
    motionEnabled: Boolean = true,
) {
    SettingsScaffold(title = stringResource(R.string.about_title), onBack = onBack, motionEnabled = motionEnabled) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GSignalLogo(size = 88.dp)
            Wordmark(24.sp)
            Text(stringResource(R.string.about_version, versionName), style = TextStyle(fontSize = 14.sp, lineHeight = 20.sp), color = BlePalette.InkSecondary)
        }
        SettingsCard {
            SettingsRow(R.drawable.ic_menu_book_24, stringResource(R.string.legal_notice), onClick = { onOpenLegal(LegalPage.NOTICE) }, trailing = { Chevron() })
            CardDivider()
            SettingsRow(R.drawable.ic_health_and_safety_24, stringResource(R.string.legal_medical_warning), onClick = { onOpenLegal(LegalPage.MEDICAL_WARNING) }, trailing = { Chevron() })
            CardDivider()
            SettingsRow(R.drawable.ic_gavel_24, stringResource(R.string.legal_terms), onClick = { onOpenLegal(LegalPage.TERMS) }, trailing = { Chevron() })
            CardDivider()
            SettingsRow(R.drawable.ic_policy_24, stringResource(R.string.legal_privacy), onClick = { onOpenLegal(LegalPage.PRIVACY) }, trailing = { Chevron() })
            CardDivider()
            SettingsRow(R.drawable.ic_code_24, stringResource(R.string.licences_title), onClick = onOpenLicences, trailing = { Chevron() })
        }
    }
}

/** Licences open source: one row per library; a row opens its licence text. */
@Composable
fun LicencesPage(
    onBack: () -> Unit,
    onOpenLicence: (OpenSourceLibrary) -> Unit,
    motionEnabled: Boolean = true,
) {
    SettingsScaffold(title = stringResource(R.string.licences_title), onBack = onBack, motionEnabled = motionEnabled) {
        Text(
            stringResource(R.string.licences_intro),
            style = TextStyle(fontSize = 13.sp, lineHeight = 18.sp),
            color = BlePalette.InkSecondary,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
        )
        SettingsCard {
            OpenSourceLibraries.forEachIndexed { index, library ->
                if (index > 0) CardDivider()
                LibraryRow(library) { onOpenLicence(library) }
            }
        }
    }
}

/** One-line library row (name, licence on the right) so the 13 libraries fit without scrolling. */
@Composable
private fun LibraryRow(library: OpenSourceLibrary, onClick: () -> Unit) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onClick)
                .heightIn(min = 44.dp)
                .padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(library.name, style = TextStyle(fontSize = 15.sp, lineHeight = 20.sp), color = BlePalette.Ink, modifier = Modifier.weight(1f))
        Text(library.licence, style = TextStyle(fontSize = 13.sp, lineHeight = 18.sp), color = BlePalette.InkSecondary)
        Chevron()
    }
}
