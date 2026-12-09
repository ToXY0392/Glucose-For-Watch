package com.glucoseforwatch.mobile.ui.compose

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glucoseforwatch.core.model.GlucoseDisplayUnit
import com.glucoseforwatch.mobile.R
import com.glucoseforwatch.mobile.settings.AppearanceMode
import com.glucoseforwatch.mobile.ui.SettingsDrawerUiState
import com.glucoseforwatch.mobile.ui.labelRes
import com.glucoseforwatch.mobile.ui.theme.BlePalette
import com.glucoseforwatch.mobile.ui.theme.DarkBleColors
import com.glucoseforwatch.mobile.ui.theme.LocalBleColors
import com.glucoseforwatch.mobile.watch.ConnectedWatchNode

/** What the Réglages page can ask the activity to do. */
data class SettingsActions(
    val onBack: () -> Unit,
    val onSelectWatch: (ConnectedWatchNode) -> Unit,
    val onReconfigureWatch: () -> Unit,
    /** « Nouveau capteur »: forget the sensor in use, then search the new one. */
    val onChangeSensor: () -> Unit,
    val onUnitSelected: (GlucoseDisplayUnit) -> Unit,
    val onAppearanceSelected: (AppearanceMode) -> Unit,
    val onAutoSendChange: (Boolean) -> Unit,
    val onOpenBatterySettings: () -> Unit,
    val onDexcomLogin: () -> Unit,
    val onDexcomLogout: () -> Unit,
    val onOpenAbout: () -> Unit,
    /** App language ("fr" / "en"); null hides the picker (Android 12 and older: phone language only). */
    val onLanguageSelected: ((String) -> Unit)? = null,
)

/**
 * Full-screen Réglages page (mockup 2026-12-07, replaces the drawer): flat list in sections,
 * switches and choices right in the rows, À propos as a single row at the bottom. Back returns home.
 */
@Composable
fun SettingsPage(
    state: SettingsDrawerUiState?,
    actions: SettingsActions,
    motionEnabled: Boolean = true,
) {
    val res = LocalResources.current
    val headerAction: (@Composable () -> Unit)? = actions.onLanguageSelected?.let { onSelect -> { LanguagePill(onSelect) } }
    SettingsScaffold(
        title = stringResource(R.string.settings_title),
        topIcon = R.drawable.ic_close_24,
        onBack = actions.onBack,
        motionEnabled = motionEnabled,
        headerAction = headerAction,
    ) {
        if (state == null) return@SettingsScaffold
        SectionHeader(stringResource(R.string.settings_section_sensor))
        SettingsCard {
            SettingsRow(R.drawable.ic_sensors_24, state.sensorTitle(res), state.sensorStatus(res), dot = stateDot(state.sensorConnected), trailing = {
                Pill(stringResource(R.string.settings_change), actions.onChangeSensor, stringResource(R.string.settings_change_sensor))
            })
        }
        SectionHeader(stringResource(R.string.watch_title))
        SettingsCard {
            if (state.watches.size > 1) {
                Column(Modifier.selectableGroup()) {
                    state.watches.forEachIndexed { index, watch ->
                        val selected = watch.nodeId == state.selectedWatchId
                        if (index > 0) CardDivider()
                        SettingsRow(
                            icon = R.drawable.ic_watch_24,
                            title = watch.displayName,
                            subtitle = state.watchStatus(res),
                            dot = stateDot(true),
                            modifier = Modifier.selectable(selected, interactionSource = null, indication = null, role = Role.RadioButton) {
                                actions.onSelectWatch(watch)
                            },
                            trailing = {
                                RadioButton(
                                    selected = selected,
                                    onClick = null,
                                    colors = RadioButtonDefaults.colors(selectedColor = BlePalette.Icon, unselectedColor = BlePalette.InkSecondary),
                                )
                            },
                        )
                    }
                }
                CardDivider()
                SettingsRow(R.drawable.ic_tune_24, stringResource(R.string.settings_watch_setup), trailing = {
                    Pill(stringResource(R.string.settings_setup), actions.onReconfigureWatch, stringResource(R.string.settings_watch_setup))
                })
            } else {
                SettingsRow(R.drawable.ic_watch_24, state.watchTitle, state.watchStatus(res), dot = stateDot(state.watchConnected), trailing = {
                    Pill(stringResource(R.string.settings_setup), actions.onReconfigureWatch, stringResource(R.string.settings_watch_setup))
                })
            }
        }
        SectionHeader(stringResource(R.string.settings_section_background))
        SettingsCard {
            AutoSendRow(state.autoSendEnabled, actions.onAutoSendChange)
            CardDivider()
            SettingsRow(
                icon = R.drawable.ic_battery_full_24,
                title = stringResource(R.string.battery_title),
                subtitle = state.batteryLabel(res),
                dot = stateDot(state.batteryUnrestricted),
                onClick = actions.onOpenBatterySettings,
                trailing = { TrailingIcon(R.drawable.ic_open_in_new_24) },
            )
        }
        SectionHeader(stringResource(R.string.settings_section_display))
        SettingsCard {
            SettingsRow(R.drawable.ic_straighten_24, stringResource(R.string.settings_unit), trailing = {
                Segmented(
                    labels = listOf("mg/dL", "mmol/L"),
                    selectedIndex = if (state.unit == GlucoseDisplayUnit.MMOL_L) 1 else 0,
                    onSelect = { actions.onUnitSelected(if (it == 1) GlucoseDisplayUnit.MMOL_L else GlucoseDisplayUnit.MG_DL) },
                )
            })
            CardDivider()
            SettingsRow(R.drawable.ic_contrast_24, stringResource(R.string.settings_appearance), trailing = {
                Segmented(
                    labels = listOf(stringResource(AppearanceMode.LIGHT.labelRes), stringResource(AppearanceMode.DARK.labelRes)),
                    selectedIndex = if (state.appearance == AppearanceMode.DARK) 1 else 0,
                    onSelect = { actions.onAppearanceSelected(if (it == 1) AppearanceMode.DARK else AppearanceMode.LIGHT) },
                )
            })
        }
        SectionHeader("Dexcom Share")
        SettingsCard {
            SettingsRow(
                icon = R.drawable.ic_cloud_24,
                title = if (state.dexcomConnected) state.dexcomUsername else stringResource(R.string.dexcom_entry_title_account),
                subtitle = state.dexcomSummary(res),
                dot = stateDot(state.dexcomConnected),
                onClick = actions.onDexcomLogin,
                trailing = {
                    if (state.dexcomConnected) {
                        Pill(stringResource(R.string.settings_disconnect), actions.onDexcomLogout, stringResource(R.string.settings_share_logout))
                    } else {
                        Pill(stringResource(R.string.settings_connect), actions.onDexcomLogin, stringResource(R.string.settings_share_login))
                    }
                },
            )
        }
        SettingsCard {
            SettingsRow(R.drawable.ic_info_24, stringResource(R.string.about_title), onClick = actions.onOpenAbout, trailing = { Chevron() })
        }
    }
}

/** « Envoi automatique » with its green / red dot, Activé / Désactivé and a Material 3 switch. */
@Composable
internal fun AutoSendRow(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    SettingsRow(
        icon = R.drawable.ic_send_24,
        title = stringResource(R.string.settings_auto_send),
        subtitle = stringResource(if (checked) R.string.status_on else R.string.status_off),
        dot = stateDot(checked),
        modifier = Modifier.toggleable(checked, interactionSource = null, indication = null, role = Role.Switch, onValueChange = onCheckedChange),
        trailing = { M3Switch(checked) },
    )
}

/**
 * Page frame shared by Réglages, À propos and Licences: centered title, scrolling list, Retour bubble.
 * No background (the activity draws it once) and no entrance of its own: the page arrives in one
 * movement, the activity's slide.
 */
@Composable
internal fun SettingsScaffold(
    title: String,
    onBack: () -> Unit,
    motionEnabled: Boolean = true,
    /** Top-right button, where the home screen's settings button sits: close on Réglages, back on sub-pages. */
    @DrawableRes topIcon: Int = R.drawable.ic_arrow_back_24,
    /** Small control centered under the title (the language pill on Réglages). */
    headerAction: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    BackHandler(onBack = onBack)
    val motion = rememberHomeMotion(motionEnabled)
    MotionScope(motion) {
        BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            // Drawn at the mockup's 390 x 844 proportions, then scaled up to fill larger screens
            // (or a smaller "display size" setting) instead of leaving a gap under the last card.
            val density = LocalDensity.current
            val scale = minOf(maxWidth / MOCKUP_WIDTH, maxHeight / MOCKUP_HEIGHT).coerceAtLeast(1f)
            CompositionLocalProvider(LocalDensity provides Density(density.density * scale, density.fontScale)) {
                Column(Modifier.fillMaxSize()) {
                    if (headerAction == null) {
                        Box(Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 56.dp), contentAlignment = Alignment.Center) {
                            HeaderTitle(title)
                        }
                    } else {
                        // Réglages: the language pill sits centered under the title.
                        Column(
                            Modifier.fillMaxWidth().padding(start = 56.dp, top = 10.dp, end = 56.dp, bottom = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            HeaderTitle(title)
                            headerAction()
                        }
                    }
                    Column(
                        modifier =
                            Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        content = content,
                    )
                }
            }
            // Outside the scaled density: same size and place as the home settings button.
            GlassIconBubble(
                icon = topIcon,
                contentDescription =
                    stringResource(if (topIcon == R.drawable.ic_close_24) R.string.common_close else R.string.common_back),
                onClick = onBack,
                tint = BlePalette.Icon,
                modifier = Modifier.align(Alignment.TopEnd).padding(top = 16.dp, end = 16.dp),
            )
        }
    }
}

@Composable
private fun HeaderTitle(title: String) {
    Text(
        title,
        style = TextStyle(fontSize = 20.sp, lineHeight = 28.sp, textAlign = TextAlign.Center),
        color = BlePalette.Ink,
        modifier = Modifier.semantics { heading() },
    )
}

@Composable
internal fun SectionHeader(text: String) {
    Text(
        text,
        style = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.1.sp),
        color = BlePalette.InkSecondary,
        modifier = Modifier.padding(start = 6.dp, top = 8.dp, end = 6.dp).semantics { heading() },
    )
}

/** White glass card holding rows (same rim, glow and shadow as the home cards). */
@Composable
internal fun SettingsCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .glow(shape, BlePalette.Glow)
                .then(
                    if (BlePalette.Elevated) {
                        Modifier.shadow(12.dp, shape, ambientColor = BlePalette.Shadow, spotColor = BlePalette.ShadowSpot)
                    } else {
                        Modifier
                    },
                )
                .background(BlePalette.Glass, shape)
                .border(1.5.dp, BlePalette.Rim, shape),
        content = content,
    )
}

/** Thin line between two rows of a card (ink 8 % light, 10 % dark). */
@Composable
internal fun CardDivider() {
    HorizontalDivider(color = BlePalette.Ink.copy(alpha = if (LocalBleColors.current === DarkBleColors) 0.10f else 0.08f))
}

/** Green when [ok], red otherwise (connection states, not glucose colors). */
@Composable
internal fun stateDot(ok: Boolean): Color = if (ok) BlePalette.Connected else BlePalette.Disconnected

/**
 * One compact row (48 dp, the whole Réglages page fits without scrolling): icon, title, optional
 * subtitle with a state dot, optional trailing part. [onClick] makes the whole row a button.
 */
@Composable
internal fun SettingsRow(
    @DrawableRes icon: Int?,
    title: String,
    subtitle: String? = null,
    dot: Color? = null,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .then(
                    if (onClick != null) {
                        Modifier.clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onClick)
                    } else {
                        Modifier
                    },
                )
                .heightIn(min = 56.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (icon != null) Icon(painterResource(icon), contentDescription = null, tint = BlePalette.Icon)
        Column(Modifier.weight(1f)) {
            Text(title, style = RowTitle, color = BlePalette.Ink)
            if (subtitle != null) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (dot != null) Box(Modifier.size(8.dp).background(dot, CircleShape))
                    Text(subtitle, style = RowSub, color = BlePalette.InkSecondary)
                }
            }
        }
        trailing?.invoke()
    }
}

@Composable
internal fun Chevron() {
    TrailingIcon(R.drawable.ic_chevron_right_24)
}

@Composable
private fun TrailingIcon(@DrawableRes icon: Int) {
    Icon(painterResource(icon), contentDescription = null, tint = BlePalette.InkSecondary)
}

/** Material 3 switch look: outlined track and small grey knob off; filled track and big knob on. */
@Composable
private fun M3Switch(checked: Boolean) {
    val duration = if (LocalMotion.current) 200 else 0
    // Mockup: knob 6 px (off) or 22 px (on) inside the 2 px outline.
    val knobStart by animateDpAsState(if (checked) 24.dp else 8.dp, tween(duration), label = "knob-x")
    val knobSize by animateDpAsState(if (checked) 24.dp else 16.dp, tween(duration), label = "knob-size")
    val track by animateColorAsState(if (checked) BlePalette.Icon else Color.Transparent, tween(duration), label = "track")
    val knob by animateColorAsState(if (checked) BlePalette.SwitchThumb else BlePalette.InkSecondary, tween(duration), label = "knob")
    val outline = if (checked) BlePalette.Icon else BlePalette.InkSecondary
    Box(
        modifier =
            Modifier
                .size(width = 52.dp, height = 32.dp)
                .background(track, CircleShape)
                .border(2.dp, outline, CircleShape),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(Modifier.offset(x = knobStart).size(knobSize).background(knob, CircleShape))
    }
}

/** Two-choice segmented control: the chosen side is filled (buttons color), the other stays plain. */
@Composable
private fun Segmented(labels: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit) {
    val line = BlePalette.Ink.copy(alpha = if (LocalBleColors.current === DarkBleColors) 0.10f else 0.08f)
    Row(
        modifier = Modifier.selectableGroup().background(line, RoundedCornerShape(20.dp)).padding(3.dp),
    ) {
        labels.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Box(
                modifier =
                    Modifier
                        .size(width = 68.dp, height = 36.dp)
                        .background(if (selected) BlePalette.Icon else Color.Transparent, RoundedCornerShape(18.dp))
                        .selectable(selected, interactionSource = null, indication = null, role = Role.RadioButton) { onSelect(index) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    style = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium),
                    color = if (selected) BlePalette.SwitchThumb else BlePalette.InkSecondary,
                )
            }
        }
    }
}

/** Outlined pill on the right of a state row (« Changer », « Configuration », « Déconnecter »). */
@Composable
private fun Pill(text: String, onClick: () -> Unit, description: String) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier =
            Modifier
                .heightIn(min = 36.dp)
                .clip(shape)
                .border(1.5.dp, BlePalette.Icon, shape)
                .clickable(role = Role.Button, onClick = onClick)
                .semantics { contentDescription = description }
                .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium), color = BlePalette.Icon)
    }
}

/**
 * Language pill (mockup 2026-12-08): flag and FR / EN, opens a menu Français / English with
 * their flags and a check on the language in use.
 */
@Composable
private fun LanguagePill(onSelect: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val current = stringResource(R.string.content_language)
    val description = stringResource(R.string.settings_language, if (current == "en") "English" else "Français")
    val shape = RoundedCornerShape(16.dp)
    Box {
        Box(
            modifier =
                Modifier
                    .heightIn(min = 32.dp)
                    // Same glass, rim, glow and shadow as the settings cards.
                    .glow(shape, BlePalette.Glow)
                    .then(
                        if (BlePalette.Elevated) {
                            Modifier.shadow(12.dp, shape, ambientColor = BlePalette.Shadow, spotColor = BlePalette.ShadowSpot)
                        } else {
                            Modifier
                        },
                    )
                    .background(BlePalette.Glass, shape)
                    .border(1.5.dp, BlePalette.Rim, shape)
                    .clip(shape)
                    .clickable(role = Role.Button) { open = true }
                    .semantics { contentDescription = description }
                    .padding(horizontal = 12.dp),

            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(flagOf(current), style = TextStyle(fontSize = 16.sp, lineHeight = 18.sp))
                Text(
                    current.uppercase(),
                    style = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium),
                    color = BlePalette.Icon,
                )
            }
        }
        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            shape = RoundedCornerShape(16.dp),
            containerColor = BlePalette.Surface,
        ) {
            listOf("fr" to "Français", "en" to "English").forEach { (tag, name) ->
                DropdownMenuItem(
                    leadingIcon = { Text(flagOf(tag), style = TextStyle(fontSize = 18.sp, lineHeight = 20.sp)) },
                    text = { Text(name, style = RowTitle, color = BlePalette.Ink) },
                    trailingIcon = {
                        if (tag == current) {
                            Icon(painterResource(R.drawable.ic_check_24), contentDescription = null, tint = BlePalette.Icon)
                        }
                    },
                    onClick = {
                        open = false
                        if (tag != current) onSelect(tag)
                    },
                )
            }
        }
    }
}

/** Flag emoji of a language tag: France for French, United Kingdom for English. */
private fun flagOf(tag: String): String = if (tag == "en") "\uD83C\uDDEC\uD83C\uDDE7" else "\uD83C\uDDEB\uD83C\uDDF7"

/** Mockup frame the settings pages were drawn for. */
private val MOCKUP_WIDTH = 390.dp
private val MOCKUP_HEIGHT = 844.dp

private val RowTitle = TextStyle(fontSize = 15.sp, lineHeight = 20.sp)
private val RowSub = TextStyle(fontSize = 13.sp, lineHeight = 18.sp)
