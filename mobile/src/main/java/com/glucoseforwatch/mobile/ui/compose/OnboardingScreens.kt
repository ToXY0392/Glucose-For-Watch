package com.glucoseforwatch.mobile.ui.compose

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glucoseforwatch.mobile.R
import com.glucoseforwatch.mobile.ui.OnboardingStep
import com.glucoseforwatch.mobile.ui.OnboardingUiState
import com.glucoseforwatch.mobile.ui.WatchPairingValidator
import com.glucoseforwatch.mobile.ui.theme.BlePalette
import com.glucoseforwatch.mobile.watch.ConnectedWatchNode

/** What the first-launch screens can ask the activity to do. */
data class OnboardingActions(
    val onBack: () -> Unit,
    val onUnderstoodChange: (Boolean) -> Unit,
    val onAcceptedChange: (Boolean) -> Unit,
    val onOpenTerms: () -> Unit,
    val onOpenPrivacy: () -> Unit,
    val onStart: () -> Unit,
    val onSelectWatch: (ConnectedWatchNode) -> Unit,
    val onWatchChosen: () -> Unit,
    val onWatchPrepared: () -> Unit,
    val onCodeChange: (String) -> Unit,
    val onConfigure: () -> Unit,
    val onCancelConfigure: () -> Unit,
    val onWatchDone: () -> Unit,
    val onAllowBluetooth: () -> Unit,
    val onBluetoothLater: () -> Unit,
    val onCancelSearch: () -> Unit,
    val onSensorContinue: () -> Unit,
    val onConnectDexcom: () -> Unit,
    val onSkipDexcom: () -> Unit,
)

/** First-launch flow (validated mockup v114), one screen per [OnboardingStep]. */
@Composable
fun OnboardingScreen(state: OnboardingUiState, actions: OnboardingActions) {
    when (state.step) {
        OnboardingStep.WELCOME -> WelcomeScreen(state, actions)
        OnboardingStep.CHOOSE_WATCH -> ChooseWatchScreen(state, actions)
        OnboardingStep.PREPARE_WATCH -> PrepareWatchScreen(actions)
        OnboardingStep.READ_CODE -> ReadCodeScreen(state, actions)
        OnboardingStep.CONFIGURING -> ConfiguringScreen(actions)
        OnboardingStep.WATCH_DONE -> WatchDoneScreen(state, actions)
        OnboardingStep.BLUETOOTH_PERMISSION -> BluetoothPermissionScreen(state, actions)
        OnboardingStep.SEARCHING -> SearchingScreen(actions)
        OnboardingStep.SENSOR_FOUND -> SensorFoundScreen(state, actions)
        OnboardingStep.SHARE_ACCOUNT -> DexcomShareScreen(actions)
    }
}

@Composable
private fun WelcomeScreen(state: OnboardingUiState, actions: OnboardingActions) {
    OnboardingPage(stepLabel = null, onBack = null, bottom = {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            CheckRow(checked = state.understood, onChange = actions.onUnderstoodChange) {
                Text("J’ai compris", style = BodySmall, color = BlePalette.Ink)
            }
            CheckRow(checked = state.accepted, onChange = actions.onAcceptedChange) {
                val linkStyle = TextLinkStyles(SpanStyle(fontWeight = FontWeight.Medium, textDecoration = TextDecoration.Underline))
                Text(
                    buildAnnotatedString {
                        append("J’accepte les ")
                        withLink(LinkAnnotation.Clickable("terms", linkStyle) { actions.onOpenTerms() }) {
                            append("conditions d’utilisation")
                        }
                        append(" et la ")
                        withLink(LinkAnnotation.Clickable("privacy", linkStyle) { actions.onOpenPrivacy() }) {
                            append("politique de confidentialité")
                        }
                    },
                    style = BodySmall,
                    color = BlePalette.Ink,
                )
            }
            WideButton("Commencer", actions.onStart, enabled = state.canStart, modifier = Modifier.padding(top = 12.dp))
        }
    }) {
        HeroDisc(R.drawable.ic_watch_24)
        Title("Votre glycémie sur votre montre")
        Body("L’appli récupère les lectures de votre capteur Dexcom en Bluetooth et les envoie à votre montre.")
        WhiteGlassCard(Modifier.fillMaxWidth()) {
            Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(painterResource(R.drawable.ic_health_and_safety_24), contentDescription = null, tint = BlePalette.Ink)
                Text(
                    "Glucose For Watch ne remplace pas votre appli Dexcom. Ne prenez pas de décision de traitement à partir de la montre.",
                    style = BodySmall,
                    color = BlePalette.InkSecondary,
                )
            }
        }
    }
}

@Composable
private fun ChooseWatchScreen(state: OnboardingUiState, actions: OnboardingActions) {
    OnboardingPage(
        stepLabel = state.step.stepLabel,
        onBack = actions.onBack,
        bottom = { WideButton("Continuer", actions.onWatchChosen) },
    ) {
        HeroDisc(R.drawable.ic_watch_24)
        Title("Choisir ma montre")
        Body("Montres reliées à ce téléphone.", small = true)
        if (state.watches.isNotEmpty()) {
            WhiteGlassCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(vertical = 8.dp).selectableGroup()) {
                    state.watches.forEach { watch ->
                        val selected = watch.nodeId == state.selectedWatchId
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 64.dp)
                                    .selectable(selected = selected, role = Role.RadioButton) { actions.onSelectWatch(watch) }
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            SmallDisc(R.drawable.ic_watch_24, BlePalette.Connected)
                            Column(Modifier.weight(1f)) {
                                Text(watch.displayName, style = TextStyle(fontSize = 18.sp, lineHeight = 24.sp), color = BlePalette.Ink)
                                Text("Reliée au téléphone", style = BodySmall, color = BlePalette.InkSecondary)
                            }
                            RadioButton(
                                selected = selected,
                                onClick = null,
                                colors = RadioButtonDefaults.colors(selectedColor = BlePalette.Ink, unselectedColor = BlePalette.InkSecondary),
                            )
                        }
                    }
                }
            }
        }
        IconNote(R.drawable.ic_info_24, "Votre montre n’apparaît pas ? Vérifiez qu’elle est allumée, près du téléphone, et que le Bluetooth est activé.")
    }
}

@Composable
private fun PrepareWatchScreen(actions: OnboardingActions) {
    OnboardingPage(
        stepLabel = OnboardingStep.PREPARE_WATCH.stepLabel,
        onBack = actions.onBack,
        bottom = { WideButton("C’est fait", actions.onWatchPrepared) },
    ) {
        HeroDisc(R.drawable.ic_watch_24)
        Title("Configurer la montre")
        SubTitle("1. Préparer la montre")
        Body("À faire une seule fois, sur la montre.", small = true)
        WhiteGlassCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(vertical = 8.dp)) {
                NumberedStep(1, "Paramètres › Système › À propos › Versions : touchez ", "Numéro de build", " 7 fois")
                NumberedStep(2, "Paramètres › ", "Options pour les développeurs", " : activez Débogage ADB et Débogage sans fil")
                NumberedStep(3, "Touchez ", "Associer un nouvel appareil", "")
            }
        }
        IconNote(R.drawable.ic_wifi_24, "Montre et téléphone sur le même Wi-Fi", centered = true)
    }
}

@Composable
private fun ReadCodeScreen(state: OnboardingUiState, actions: OnboardingActions) {
    OnboardingPage(
        stepLabel = state.step.stepLabel,
        onBack = actions.onBack,
        bottom = { WideButton("Configurer", actions.onConfigure) },
    ) {
        HeroDisc(R.drawable.ic_watch_24)
        Title("Configurer la montre")
        SubTitle("2. Taper le code de la montre")
        Body("Sur la montre, touchez « Associer un nouvel appareil », puis tapez ici le code à 6 chiffres affiché.", small = true)
        WhiteGlassCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                WatchSearchLine(state)
                Text(
                    "Code d’association",
                    style = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.5.sp),
                    color = BlePalette.InkSecondary,
                )
                CodeBoxes(state.code, actions.onCodeChange)
            }
        }
        state.message?.let { Message(it, state.messageIsError) }
    }
}

/** Searching, found (green) or not found (red, with what to check); the search goes on in all cases. */
@Composable
private fun WatchSearchLine(state: OnboardingUiState) {
    val watchName = state.watches.firstOrNull { it.nodeId == state.selectedWatchId }?.displayName ?: "Montre"
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
    ) {
        when {
            state.watchTarget != null -> {
                Icon(painterResource(R.drawable.ic_check_circle_24), contentDescription = null, tint = BlePalette.Connected, modifier = Modifier.size(20.dp))
                Text("$watchName trouvée sur le Wi-Fi", style = BodySmall, color = BlePalette.Ink)
            }
            state.watchNotFound -> {
                Icon(painterResource(R.drawable.ic_error_24), contentDescription = null, tint = BlePalette.Disconnected, modifier = Modifier.size(20.dp))
                Text(
                    "Montre introuvable : même Wi-Fi ? Débogage sans fil activé ? Code affiché sur la montre ?",
                    style = BodySmall,
                    color = BlePalette.Ink,
                )
            }
            else -> {
                CircularProgressIndicator(color = BlePalette.Ink, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                Text("Recherche de la montre sur le Wi-Fi…", style = BodySmall, color = BlePalette.InkSecondary)
            }
        }
    }
}

/** One field shown as 6 boxes: typing fills them left to right, the next box to fill is outlined. */
@Composable
private fun CodeBoxes(code: String, onChange: (String) -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val field = rememberTextFieldState(code)
    val latestOnChange by rememberUpdatedState(onChange)
    LaunchedEffect(field) { snapshotFlow { field.text.toString() }.collect { latestOnChange(it) } }
    BasicTextField(
        state = field,
        // Digits only, 6 at most: a pasted "48 29 13" becomes 482913.
        inputTransformation =
            InputTransformation {
                val typed = asCharSequence().toString()
                val clean = WatchPairingValidator.cleanCode(typed)
                if (clean != typed) replace(0, length, clean)
            },
        lineLimits = TextFieldLineLimits.SingleLine,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        interactionSource = interaction,
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Code d’association, 6 chiffres" },
        decorator = TextFieldDecorator { innerTextField ->
            val digits = field.text
            // 44 dp boxes at most, narrower on small screens so all 6 always fit.
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().wrapContentWidth().widthIn(max = 304.dp),
            ) {
                repeat(WatchPairingValidator.CODE_LENGTH) { index ->
                    val active = focused && index == digits.length.coerceAtMost(WatchPairingValidator.CODE_LENGTH - 1)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier =
                            Modifier
                                .weight(1f)
                                .height(56.dp)
                                .background(BlePalette.Surface, RoundedCornerShape(12.dp))
                                .border(1.5.dp, if (active) BlePalette.Ink else BlePalette.Ink.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
                    ) {
                        Text(digits.getOrNull(index)?.toString().orEmpty(), style = TextStyle(fontSize = 24.sp, lineHeight = 32.sp), color = BlePalette.Ink)
                    }
                }
            }
            // The real (invisible) field keeps keyboard input and accessibility working.
            Box(Modifier.size(1.dp).alpha(0f)) { innerTextField() }
        },
    )
}

@Composable
private fun ConfiguringScreen(actions: OnboardingActions) {
    OnboardingPage(
        stepLabel = OnboardingStep.CONFIGURING.stepLabel,
        onBack = actions.onBack,
        bottom = { WideButton("Annuler", actions.onCancelConfigure) },
    ) {
        Spinner()
        Text(
            "Configuration de la montre…",
            style = TitleStyle,
            color = BlePalette.Ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        Body("Cela prend en général moins d’une minute.")
        WhiteGlassCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                TipRow(R.drawable.ic_watch_24, "Gardez la montre allumée, près du téléphone.")
                TipRow(R.drawable.ic_wifi_24, "Restez sur le même Wi-Fi.")
                TipRow(R.drawable.ic_phonelink_lock_24, "Laissez le débogage sans fil activé sur la montre.")
            }
        }
    }
}

@Composable
private fun WatchDoneScreen(state: OnboardingUiState, actions: OnboardingActions) {
    OnboardingPage(
        stepLabel = state.step.stepLabel,
        onBack = actions.onBack,
        bottom = { WideButton("Continuer", actions.onWatchDone) },
    ) {
        HeroDisc(R.drawable.ic_check_circle_24)
        Title("Configuration de votre montre terminée")
        Text("Votre montre est prête.", style = BodyStyle, color = BlePalette.Ink, textAlign = TextAlign.Center)
        WhiteGlassCard(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                SmallDisc(R.drawable.ic_watch_24, BlePalette.Connected)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(state.doneWatchName, style = TextStyle(fontSize = 22.sp, lineHeight = 28.sp), color = BlePalette.Ink)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(Modifier.size(8.dp).background(BlePalette.Connected, CircleShape))
                        Text("Montre connectée", style = BodySmall, color = BlePalette.InkSecondary)
                    }
                }
            }
        }
        Body(
            "Ajoutez la tuile ou la complication Glucose For Watch sur votre cadran pour voir la valeur d’un coup d’œil.",
            small = true,
        )
    }
}

@Composable
private fun BluetoothPermissionScreen(state: OnboardingUiState, actions: OnboardingActions) {
    OnboardingPage(
        stepLabel = state.step.stepLabel,
        onBack = actions.onBack,
        bottom = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                WideButton("Autoriser", actions.onAllowBluetooth)
                WideButton("Plus tard", actions.onBluetoothLater)
            }
        },
    ) {
        HeroDisc(R.drawable.ic_bluetooth_searching_24)
        Title("Autoriser la recherche du capteur")
        Body("Android va vous demander l’autorisation « Appareils à proximité ». Elle sert uniquement à :")
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            BulletRow(R.drawable.ic_sensors_24, "trouver le capteur déjà appairé par l’appli Dexcom")
            BulletRow(R.drawable.ic_watch_24, "envoyer ses lectures à votre montre")
        }
        state.message?.let { Message(it, state.messageIsError) }
    }
}

@Composable
private fun SearchingScreen(actions: OnboardingActions) {
    OnboardingPage(
        stepLabel = OnboardingStep.SEARCHING.stepLabel,
        onBack = actions.onBack,
        bottom = { WideButton("Annuler", actions.onCancelSearch) },
    ) {
        Spinner()
        Text(
            "Recherche du capteur…",
            style = TitleStyle,
            color = BlePalette.Ink,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        Body("Cela peut prendre jusqu’à 5 minutes : le capteur apparaît quand l’appli Dexcom s’y connecte.")
        WhiteGlassCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                TipRow(R.drawable.ic_smartphone_24, "Gardez le téléphone près du capteur.")
                TipRow(R.drawable.ic_apps_24, "Laissez l’appli Dexcom installée et active.")
                TipRow(R.drawable.ic_bluetooth_24, "Gardez le Bluetooth activé.")
            }
        }
    }
}

@Composable
private fun SensorFoundScreen(state: OnboardingUiState, actions: OnboardingActions) {
    OnboardingPage(
        stepLabel = state.step.stepLabel,
        onBack = actions.onBack,
        bottom = { WideButton("Continuer", actions.onSensorContinue) },
    ) {
        HeroDisc(R.drawable.ic_check_circle_24)
        Title("Capteur trouvé")
        WhiteGlassCard(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                SmallDisc(R.drawable.ic_sensors_24, BlePalette.Connected)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(state.sensorTitle, style = TextStyle(fontSize = 22.sp, lineHeight = 28.sp), color = BlePalette.Ink)
                    Text("${state.sensorSerial} · appairé par l’appli Dexcom", style = BodySmall, color = BlePalette.InkSecondary)
                }
            }
        }
        IconNote(
            R.drawable.ic_info_24,
            "Seul le capteur en service est retenu. Les anciens capteurs encore enregistrés sur le téléphone sont ignorés.",
        )
    }
}

/** Optional Share account: the existing Dexcom screen does the sign-in (region, account check). */
@Composable
private fun DexcomShareScreen(actions: OnboardingActions) {
    OnboardingPage(
        stepLabel = OnboardingStep.SHARE_ACCOUNT.stepLabel,
        onBack = actions.onBack,
        bottom = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                WideButton("Connecter mon compte", actions.onConnectDexcom)
                WideButton("Passer", actions.onSkipDexcom)
            }
        },
    ) {
        HeroDisc(R.drawable.ic_cloud_24)
        Title("Dexcom Share")
        Body("Facultatif. Une deuxième source si le capteur est hors de portée du téléphone.")
    }
}

// --- Shared layout -------------------------------------------------------------------------

private val TitleStyle = TextStyle(fontSize = 28.sp, lineHeight = 36.sp, textAlign = TextAlign.Center)
private val BodyStyle = TextStyle(fontSize = 16.sp, lineHeight = 24.sp, textAlign = TextAlign.Center)
private val BodySmall = TextStyle(fontSize = 14.sp, lineHeight = 20.sp)

/**
 * Mockup page: "Étape x sur 3" on top, centered content, main button at the bottom of the
 * content, round Retour bubble at the very bottom. Welcome has neither label nor Retour.
 */
@Composable
private fun OnboardingPage(
    stepLabel: String?,
    onBack: (() -> Unit)?,
    bottom: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        BleBackground()
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            if (stepLabel != null) {
                Box(Modifier.fillMaxWidth().height(64.dp), contentAlignment = Alignment.Center) {
                    Text(stepLabel, style = BodySmall, color = BlePalette.InkSecondary)
                }
            }
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(start = 24.dp, end = 24.dp, top = if (stepLabel == null) 72.dp else 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    content = content,
                )
                Box(Modifier.padding(top = 24.dp)) { bottom() }
            }
            if (onBack != null) {
                Box(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 24.dp), contentAlignment = Alignment.Center) {
                    GlassIconBubble(R.drawable.ic_arrow_back_24, contentDescription = "Retour", onClick = onBack)
                }
            }
        }
    }
}

@Composable
private fun WideButton(text: String, onClick: () -> Unit, enabled: Boolean = true, modifier: Modifier = Modifier) {
    WhiteActionButton(text = text, onClick = onClick, enabled = enabled, modifier = modifier.fillMaxWidth().heightIn(min = 48.dp))
}

/** 96 dp white disc with a thin grey ring (mockup hero icon). */
@Composable
private fun HeroDisc(@DrawableRes icon: Int) {
    Box(
        modifier =
            Modifier
                .size(96.dp)
                .background(BlePalette.Surface, CircleShape)
                .border(2.dp, BlePalette.Ink.copy(alpha = 0.12f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = BlePalette.Ink, modifier = Modifier.size(48.dp))
    }
}

@Composable
private fun SmallDisc(@DrawableRes icon: Int, ring: Color) {
    Box(
        modifier = Modifier.size(48.dp).background(BlePalette.Surface, CircleShape).border(1.5.dp, ring, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = BlePalette.Ink)
    }
}

@Composable
private fun Title(text: String) {
    Text(text, style = TitleStyle, color = BlePalette.Ink, modifier = Modifier.semantics { heading() })
}

@Composable
private fun SubTitle(text: String) {
    Text(
        text,
        style = TextStyle(fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center),
        color = BlePalette.Ink,
        modifier = Modifier.padding(top = 0.dp),
    )
}

@Composable
private fun Body(text: String, small: Boolean = false) {
    Text(
        text,
        style = if (small) BodySmall.copy(textAlign = TextAlign.Center) else BodyStyle,
        color = BlePalette.InkSecondary,
    )
}

@Composable
private fun IconNote(@DrawableRes icon: Int, text: String, centered: Boolean = false) {
    Row(
        modifier = if (centered) Modifier else Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = if (centered) Alignment.CenterVertically else Alignment.Top,
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = BlePalette.InkSecondary, modifier = Modifier.size(20.dp))
        Text(text, style = BodySmall, color = BlePalette.InkSecondary)
    }
}

@Composable
private fun NumberedStep(number: Int, before: String, bold: String, after: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier.size(28.dp).background(BlePalette.Surface, CircleShape).border(2.dp, BlePalette.Ink.copy(alpha = 0.12f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text("$number", style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium), color = BlePalette.Ink)
        }
        Text(
            buildAnnotatedString {
                append(before)
                pushStyle(SpanStyle(fontWeight = FontWeight.Medium))
                append(bold)
                pop()
                append(after)
            },
            style = TextStyle(fontSize = 15.sp, lineHeight = 22.sp),
            color = BlePalette.Ink,
        )
    }
}

@Composable
private fun Spinner() {
    Box(Modifier.size(96.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            color = BlePalette.Ink,
            trackColor = BlePalette.Surface.copy(alpha = BlePalette.Surface.alpha * 0.6f),
            strokeWidth = 6.dp,
            modifier = Modifier.size(72.dp),
        )
    }
}

@Composable
private fun BulletRow(@DrawableRes icon: Int, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Icon(painterResource(icon), contentDescription = null, tint = BlePalette.Ink)
        Text(text, style = TextStyle(fontSize = 16.sp, lineHeight = 24.sp), color = BlePalette.Ink)
    }
}

@Composable
private fun TipRow(@DrawableRes icon: Int, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = BlePalette.Ink)
        Text(text, style = BodySmall, color = BlePalette.Ink)
    }
}

@Composable
private fun CheckRow(checked: Boolean, onChange: (Boolean) -> Unit, label: @Composable () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(value = checked, role = Role.Checkbox, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = null,
            colors = CheckboxDefaults.colors(checkedColor = BlePalette.Ink, uncheckedColor = BlePalette.InkSecondary, checkmarkColor = BlePalette.SwitchThumb),
        )
        label()
    }
}

/** Status line under the code card; errors use the red state color. */
@Composable
private fun Message(text: String, error: Boolean) {
    Text(
        text,
        style = BodySmall.copy(textAlign = TextAlign.Center),
        color = if (error) BlePalette.Disconnected else BlePalette.InkSecondary,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}
