package com.glucoseforwatch.mobile.ui.compose

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glucoseforwatch.core.model.GlucoseDisplayUnit
import com.glucoseforwatch.mobile.R
import com.glucoseforwatch.mobile.settings.AppearanceMode
import com.glucoseforwatch.mobile.ui.SettingsDrawerUiState
import com.glucoseforwatch.mobile.ui.label
import com.glucoseforwatch.mobile.ui.theme.BlePalette
import com.glucoseforwatch.mobile.watch.ConnectedWatchNode
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Reading pages reachable from the À propos card. */
enum class LegalPage { MEDICAL_WARNING, NOTICE, TERMS, PRIVACY }

/** What the drawer can ask the activity to do. */
data class SettingsDrawerActions(
    val onClose: () -> Unit,
    val onSelectWatch: (ConnectedWatchNode) -> Unit,
    val onReconfigureWatch: () -> Unit,
    /** « Changer de capteur »: forget the sensor in use, then search the new one. */
    val onChangeSensor: () -> Unit,
    val onUnitSelected: (GlucoseDisplayUnit) -> Unit,
    val onAppearanceSelected: (AppearanceMode) -> Unit,
    val onAutoSendChange: (Boolean) -> Unit,
    val onOpenBatterySettings: () -> Unit,
    val onDexcomLogin: () -> Unit,
    val onDexcomLogout: () -> Unit,
    val onOpenLegal: (LegalPage) -> Unit,
)

private enum class DrawerCard { SENSOR, WATCH, UNIT, BACKGROUND, APPEARANCE, DEXCOM, ABOUT }

/** Unit and Apparence cards close this long after a choice, so the user sees the segment move. */
private const val UNIT_CLOSE_DELAY_MS = 300L

/**
 * Full-screen settings drawer sliding in from the left (validated mockup v100). Cards come in
 * one by one and all start folded each time the drawer opens. Back closes it.
 */
@Composable
fun SettingsDrawer(
    visible: Boolean,
    state: SettingsDrawerUiState?,
    actions: SettingsDrawerActions,
    motionEnabled: Boolean = true,
    /** Previews only: opens with the Montre card unfolded, like the mockup board. */
    watchCardOpenAtStart: Boolean = false,
) {
    val motion = rememberHomeMotion(motionEnabled)
    BackHandler(enabled = visible, onBack = actions.onClose)
    AnimatedVisibility(
        visible = visible,
        enter = slideInHorizontally(tween(if (motion) 450 else 0, easing = GlassEasing)) { -it },
        exit = slideOutHorizontally(tween(if (motion) 450 else 0, easing = GlassEasing)) { -it },
    ) {
        // Recreated on each opening: every card starts folded.
        val open = remember { mutableStateMapOf<DrawerCard, Boolean>(DrawerCard.WATCH to watchCardOpenAtStart) }
        val scope = rememberCoroutineScope()
        fun toggle(card: DrawerCard) {
            open[card] = open[card] != true
        }
        Box(Modifier.fillMaxSize()) {
            // The mockup blurs the home behind a veil (white 38 % / dark 45 %): same look without a backdrop blur.
            BleBackground()
            Box(Modifier.fillMaxSize().background(BlePalette.DrawerVeil))
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .verticalScroll(rememberScrollState())
                        .padding(start = 12.dp, top = 16.dp, end = 12.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "Réglages",
                        style = TextStyle(fontSize = 24.sp, lineHeight = 32.sp),
                        color = BlePalette.Ink,
                        modifier = Modifier.weight(1f).semantics { heading() },
                    )
                    GlassIconBubble(R.drawable.ic_close_24, contentDescription = "Fermer les réglages", onClick = actions.onClose)
                }
                if (state != null) {
                    AccordionCard(
                        index = 0,
                        motion = motion,
                        icon = R.drawable.ic_sensors_24,
                        title = "Capteur",
                        summary = state.sensorSummary,
                        summaryDot = if (state.sensorConnected) BlePalette.Connected else BlePalette.Disconnected,
                        expanded = open[DrawerCard.SENSOR] == true,
                        onToggle = { toggle(DrawerCard.SENSOR) },
                    ) { SensorBody(actions) }
                    AccordionCard(
                        index = 1,
                        motion = motion,
                        icon = R.drawable.ic_watch_24,
                        title = "Montre",
                        summary = state.watchSummary,
                        summaryDot = if (state.watchConnected) BlePalette.Connected else BlePalette.Disconnected,
                        expanded = open[DrawerCard.WATCH] == true,
                        onToggle = { toggle(DrawerCard.WATCH) },
                    ) { WatchBody(state, actions) }
                    AccordionCard(
                        index = 2,
                        motion = motion,
                        icon = R.drawable.ic_straighten_24,
                        title = "Unité de glycémie",
                        summary = state.unitLabel,
                        expanded = open[DrawerCard.UNIT] == true,
                        onToggle = { toggle(DrawerCard.UNIT) },
                    ) {
                        UnitSelector(state.unit) { unit ->
                            actions.onUnitSelected(unit)
                            scope.launch {
                                delay(UNIT_CLOSE_DELAY_MS)
                                open[DrawerCard.UNIT] = false
                            }
                        }
                    }
                    AccordionCard(
                        index = 3,
                        motion = motion,
                        icon = R.drawable.ic_battery_full_24,
                        title = "Arrière-plan",
                        summary = state.backgroundSummary,
                        expanded = open[DrawerCard.BACKGROUND] == true,
                        onToggle = { toggle(DrawerCard.BACKGROUND) },
                    ) { BackgroundBody(state, actions) }
                    AccordionCard(
                        index = 4,
                        motion = motion,
                        icon = R.drawable.ic_contrast_24,
                        title = "Apparence",
                        summary = state.appearanceLabel,
                        expanded = open[DrawerCard.APPEARANCE] == true,
                        onToggle = { toggle(DrawerCard.APPEARANCE) },
                    ) {
                        AppearanceSelector(state.appearance) { mode ->
                            actions.onAppearanceSelected(mode)
                            scope.launch {
                                delay(UNIT_CLOSE_DELAY_MS)
                                open[DrawerCard.APPEARANCE] = false
                            }
                        }
                    }
                    AccordionCard(
                        index = 5,
                        motion = motion,
                        icon = R.drawable.ic_cloud_24,
                        title = "Dexcom Share",
                        summary = state.dexcomSummary,
                        summaryDot = if (state.dexcomConnected) BlePalette.Connected else BlePalette.Disconnected,
                        expanded = open[DrawerCard.DEXCOM] == true,
                        onToggle = { toggle(DrawerCard.DEXCOM) },
                    ) { DexcomBody(state, actions) }
                    AccordionCard(
                        index = 6,
                        motion = motion,
                        icon = R.drawable.ic_info_24,
                        title = "À propos",
                        summary = null,
                        expanded = open[DrawerCard.ABOUT] == true,
                        onToggle = { toggle(DrawerCard.ABOUT) },
                    ) { AboutBody(actions) }
                }
            }
        }
    }
}

/** White card with a tappable header (icon disc, title, summary, chevron) and an animated body. */
@Composable
private fun AccordionCard(
    index: Int,
    motion: Boolean,
    @DrawableRes icon: Int,
    title: String,
    summary: String?,
    expanded: Boolean,
    onToggle: () -> Unit,
    summaryDot: Color? = null,
    body: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    val chevron by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(if (motion) 400 else 0, easing = GlassEasing),
        label = "chevron",
    )
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .cardIn(index, motion)
                .then(
                    if (BlePalette.Elevated) {
                        Modifier.shadow(10.dp, shape, ambientColor = BlePalette.Shadow, spotColor = BlePalette.ShadowSpot)
                    } else {
                        Modifier
                    },
                )
                .background(BlePalette.Glass, shape)
                .border(1.dp, BlePalette.BubbleStroke, shape),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onToggle)
                    .semantics { stateDescription = if (expanded) "Déplié" else "Replié" }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier =
                    Modifier
                        .size(40.dp)
                        .background(BlePalette.Fill, CircleShape)
                        .border(1.dp, BlePalette.Ink.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(icon), contentDescription = null, tint = BlePalette.Icon, modifier = Modifier.size(22.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(title, style = TextStyle(fontSize = 16.sp, lineHeight = 22.sp), color = BlePalette.Ink)
                if (summary != null) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (summaryDot != null) {
                            Box(Modifier.size(8.dp).background(summaryDot, CircleShape))
                        }
                        Text(summary, style = SubtitleStyle, color = BlePalette.InkSecondary)
                    }
                }
            }
            Icon(
                painterResource(R.drawable.ic_expand_more_24),
                contentDescription = null,
                tint = BlePalette.Icon,
                modifier = Modifier.rotate(chevron),
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(tween(if (motion) 400 else 0, easing = GlassEasing)) +
                fadeIn(tween(if (motion) 300 else 0, delayMillis = if (motion) 80 else 0)),
            exit = shrinkVertically(tween(if (motion) 400 else 0, easing = GlassEasing)) + fadeOut(tween(if (motion) 200 else 0)),
        ) {
            Column {
                HorizontalDivider(color = BlePalette.Ink.copy(alpha = 0.08f))
                Column(
                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    content = body,
                )
            }
        }
    }
}

/** Entrance of a drawer card: from the left, 60 ms after the previous one. */
@Composable
private fun Modifier.cardIn(index: Int, motion: Boolean): Modifier {
    val progress = remember { Animatable(if (motion) 0f else 1f) }
    LaunchedEffect(motion) {
        if (motion) {
            delay(index * 60L)
            progress.animateTo(1f, tween(500, easing = GlassEasing))
        } else {
            progress.snapTo(1f)
        }
    }
    val shift = with(LocalDensity.current) { 24.dp.toPx() }
    return graphicsLayer {
        alpha = progress.value
        translationX = (progress.value - 1f) * shift
        val scale = 0.97f + 0.03f * progress.value
        scaleX = scale
        scaleY = scale
    }
}

@Composable
private fun WatchBody(state: SettingsDrawerUiState, actions: SettingsDrawerActions) {
    SectionLabel("Montre qui reçoit le capteur")
    if (state.watches.isEmpty()) {
        Text(
            "Aucune montre reliée au téléphone",
            style = TextStyle(fontSize = 15.sp, lineHeight = 20.sp),
            color = BlePalette.InkSecondary,
            modifier = Modifier.padding(vertical = 10.dp),
        )
    } else {
        Column(Modifier.selectableGroup()) {
            state.watches.forEach { watch ->
                val selected = watch.nodeId == state.selectedWatchId
                SettingRow(
                    icon = R.drawable.ic_watch_24,
                    title = watch.displayName,
                    subtitle = "Reliée au téléphone",
                    modifier = Modifier.selectable(selected = selected, interactionSource = null, indication = null, role = Role.RadioButton) { actions.onSelectWatch(watch) },
                ) {
                    RadioButton(
                        selected = selected,
                        onClick = null,
                        colors = RadioButtonDefaults.colors(selectedColor = BlePalette.Ink, unselectedColor = BlePalette.InkSecondary),
                    )
                }
            }
        }
    }
    SettingRow(R.drawable.ic_widgets_24, "Tuile et complication", "À ajouter depuis le cadran de la montre")
    CardButton("Reconfigurer la montre", actions.onReconfigureWatch)
}

/** Capteur card (mockup seq 276): how to switch to a new sensor. */
@Composable
private fun SensorBody(actions: SettingsDrawerActions) {
    SettingRow(
        R.drawable.ic_refresh_24,
        "Nouveau capteur ?",
        "Associez-le d’abord dans l’appli Dexcom, puis touchez « Changer de capteur ». " +
            "Les premières valeurs arrivent après le démarrage du capteur (environ 30 min).",
    )
    CardButton("Changer de capteur", actions.onChangeSensor)
    Text(
        "L’ancien capteur sera oublié.",
        style = SubtitleStyle,
        color = BlePalette.InkSecondary,
        modifier = Modifier.padding(top = 4.dp),
    )
}

/** Two-segment unit picker; the chosen segment is raised. */
@Composable
private fun UnitSelector(selected: GlucoseDisplayUnit, onSelect: (GlucoseDisplayUnit) -> Unit) {
    SegmentRow {
        UnitSegment("mg/dL", selected == GlucoseDisplayUnit.MG_DL) { onSelect(GlucoseDisplayUnit.MG_DL) }
        UnitSegment("mmol/L", selected == GlucoseDisplayUnit.MMOL_L) { onSelect(GlucoseDisplayUnit.MMOL_L) }
    }
}

/** Clair | Sombre picker, same look as the unit picker. */
@Composable
private fun AppearanceSelector(selected: AppearanceMode, onSelect: (AppearanceMode) -> Unit) {
    SegmentRow {
        AppearanceMode.entries.forEach { mode ->
            UnitSegment(mode.label, selected == mode) { onSelect(mode) }
        }
    }
}

@Composable
private fun SegmentRow(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier =
            Modifier
                .padding(top = 12.dp)
                .fillMaxWidth()
                .background(BlePalette.Ink.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
                .padding(3.dp)
                .selectableGroup(),
        content = content,
    )
}

@Composable
private fun RowScope.UnitSegment(label: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(17.dp)
    Box(
        modifier =
            Modifier
                .weight(1f)
                .height(34.dp)
                .then(if (selected) Modifier.then(if (BlePalette.Elevated) Modifier.shadow(2.dp, shape) else Modifier).background(BlePalette.SegmentSelected, shape) else Modifier)
                .selectable(selected = selected, interactionSource = null, indication = null, role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            style = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
            color = if (selected) BlePalette.Ink else BlePalette.InkSecondary,
        )
    }
}

@Composable
private fun BackgroundBody(state: SettingsDrawerUiState, actions: SettingsDrawerActions) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text("Envoi automatique", style = RowTitleStyle, color = BlePalette.Ink)
            Text("Chaque nouvelle lecture part vers la montre, même écran éteint.", style = SubtitleStyle, color = BlePalette.InkSecondary)
        }
        Switch(
            checked = state.autoSendEnabled,
            onCheckedChange = actions.onAutoSendChange,
            colors =
                SwitchDefaults.colors(
                    checkedTrackColor = BlePalette.Ink,
                    checkedThumbColor = BlePalette.SwitchThumb,
                    uncheckedTrackColor = BlePalette.Surface,
                    uncheckedThumbColor = BlePalette.InkSecondary,
                    uncheckedBorderColor = BlePalette.InkSecondary,
                ),
        )
    }
    SettingRow(
        icon = R.drawable.ic_battery_full_24,
        title = if (state.batteryUnrestricted) "Batterie : non restreinte" else "Batterie : restreinte",
        subtitle = if (state.batteryUnrestricted) "Android ne met pas l’appli en veille." else "Android peut retarder les envois.",
    ) {
        Icon(
            painterResource(if (state.batteryUnrestricted) R.drawable.ic_check_circle_24 else R.drawable.ic_error_24),
            contentDescription = if (state.batteryUnrestricted) "Réglage correct" else "À corriger",
            tint = BlePalette.Icon,
        )
    }
    SettingRow(R.drawable.ic_notifications_24, "Notification permanente", "Obligatoire tant que l’envoi automatique tourne.")
    CardButton("Ouvrir les réglages batterie", actions.onOpenBatterySettings)
}

@Composable
private fun DexcomBody(state: SettingsDrawerUiState, actions: SettingsDrawerActions) {
    Text(
        "Deuxième source si le capteur est hors de portée du téléphone.",
        style = SubtitleStyle,
        color = BlePalette.InkSecondary,
        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
    )
    if (state.dexcomConnected) {
        ReadOnlyField("Identifiant Dexcom", state.dexcomUsername)
        // The stored secret is never shown: a fixed mask only.
        ReadOnlyField("Mot de passe", "••••••••", masked = true)
        CardButton("Se déconnecter", actions.onDexcomLogout)
    } else {
        CardButton("Se connecter", actions.onDexcomLogin)
    }
}

@Composable
private fun AboutBody(actions: SettingsDrawerActions) {
    Column(Modifier.padding(top = 8.dp)) {
        LegalLink(R.drawable.ic_health_and_safety_24, "Avertissement médical") { actions.onOpenLegal(LegalPage.MEDICAL_WARNING) }
        LegalLink(R.drawable.ic_menu_book_24, "Notice d’utilisation") { actions.onOpenLegal(LegalPage.NOTICE) }
        LegalLink(R.drawable.ic_gavel_24, "Conditions d’utilisation") { actions.onOpenLegal(LegalPage.TERMS) }
        LegalLink(R.drawable.ic_policy_24, "Politique de confidentialité") { actions.onOpenLegal(LegalPage.PRIVACY) }
    }
}

private val SubtitleStyle = TextStyle(fontSize = 13.sp, lineHeight = 18.sp)
private val RowTitleStyle = TextStyle(fontSize = 15.sp, lineHeight = 20.sp)

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        style = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.5.sp),
        color = BlePalette.InkSecondary,
        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
    )
}

@Composable
private fun SettingRow(
    @DrawableRes icon: Int,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = BlePalette.Icon)
        Column(Modifier.weight(1f)) {
            Text(title, style = RowTitleStyle, color = BlePalette.Ink)
            Text(subtitle, style = SubtitleStyle, color = BlePalette.InkSecondary)
        }
        trailing?.invoke()
    }
}

@Composable
private fun CardButton(text: String, onClick: () -> Unit) {
    Box(Modifier.padding(top = 8.dp)) { WhiteActionButton(text = text, onClick = onClick) }
}

@Composable
private fun ReadOnlyField(label: String, value: String, masked: Boolean = false) {
    OutlinedTextField(
        value = value,
        onValueChange = {},
        readOnly = true,
        label = { Text(label) },
        singleLine = true,
        visualTransformation = if (masked) PasswordVisualTransformation() else VisualTransformation.None,
        colors =
            OutlinedTextFieldDefaults.colors(
                focusedContainerColor = BlePalette.Surface,
                unfocusedContainerColor = BlePalette.Surface,
                focusedBorderColor = BlePalette.Ink,
                unfocusedBorderColor = BlePalette.Ink.copy(alpha = 0.24f),
                focusedLabelColor = BlePalette.Ink,
                unfocusedLabelColor = BlePalette.InkSecondary,
                focusedTextColor = BlePalette.Ink,
                unfocusedTextColor = BlePalette.Ink,
            ),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun LegalLink(@DrawableRes icon: Int, text: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onClick).padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = BlePalette.Icon)
        Text(text, style = RowTitleStyle, color = BlePalette.Ink, modifier = Modifier.weight(1f))
        Icon(painterResource(R.drawable.ic_chevron_right_24), contentDescription = null, tint = BlePalette.Icon)
    }
}
