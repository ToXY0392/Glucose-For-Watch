package com.glucoseforwatch.mobile.ui.compose

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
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
    val onPrivacyReadChange: (Boolean) -> Unit,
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
    val onAutoSendChange: (Boolean) -> Unit,
    val onAllowBattery: () -> Unit,
    val onBackgroundContinue: () -> Unit,
    val onConnectDexcom: () -> Unit,
    val onSkipDexcom: () -> Unit,
)

/**
 * First-launch flow (validated mockup v114, full motion seq 277), one screen per [OnboardingStep].
 * Each screen enters in a wave; [motionEnabled] = false for snapshot exports.
 */
@Composable
fun OnboardingScreen(state: OnboardingUiState, actions: OnboardingActions, motionEnabled: Boolean = true) {
    val motion = rememberHomeMotion(motionEnabled)
    key(state.step) {
        MotionScope(motion) { StepScreen(state, actions) }
    }
}

@Composable
private fun StepScreen(state: OnboardingUiState, actions: OnboardingActions) {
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
        OnboardingStep.BACKGROUND_SEND -> BackgroundSendScreen(state, actions)
        OnboardingStep.SHARE_ACCOUNT -> DexcomShareScreen(actions)
    }
}

/** Which legal text the Welcome reader sheet shows. */
private enum class LegalDoc(
    @param:DrawableRes val icon: Int,
    @param:StringRes val title: Int,
    @param:StringRes val done: Int,
    @param:StringRes val label: Int,
) {
    TERMS(R.drawable.ic_gavel_24, R.string.legal_terms, R.string.onboarding_terms_done, R.string.onboarding_terms_ack),
    PRIVACY(R.drawable.ic_policy_24, R.string.legal_privacy, R.string.onboarding_privacy_done, R.string.onboarding_privacy_ack),
}

@Composable
private fun WelcomeScreen(state: OnboardingUiState, actions: OnboardingActions) {
    var openDoc by rememberSaveable { mutableStateOf<LegalDoc?>(null) }
    val docDone = { doc: LegalDoc -> if (doc == LegalDoc.TERMS) state.accepted else state.privacyRead }
    Box(Modifier.fillMaxSize()) {
        OnboardingPage(stepLabel = null, onBack = null, bottom = {
            WideButton(stringResource(R.string.onboarding_start), actions.onStart, enabled = state.canStart)
        }) {
            Wordmark(24.sp, Modifier.wave())
            Title(stringResource(R.string.onboarding_welcome_title))
            Body(stringResource(R.string.onboarding_welcome_body))
            WhiteGlassCard(Modifier.fillMaxWidth().wave()) {
                Column(
                    Modifier.fillMaxWidth().padding(start = 16.dp, top = 18.dp, end = 16.dp, bottom = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(painterResource(R.drawable.ic_health_and_safety_24), contentDescription = null, tint = BlePalette.Icon, modifier = Modifier.size(28.dp))
                    Text(
                        brandText(stringResource(R.string.onboarding_welcome_warning)),
                        style = BodyStyle,
                        color = BlePalette.InkSecondary,
                    )
                    CheckChip(checked = state.understood, onChange = actions.onUnderstoodChange, label = stringResource(R.string.onboarding_understood))
                }
            }
            WhiteGlassCard(Modifier.fillMaxWidth().wave()) {
                Column(Modifier.fillMaxWidth()) {
                    LegalDoc.entries.forEachIndexed { index, doc ->
                        if (index > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(BlePalette.Ink.copy(alpha = 0.08f)))
                        DocRow(doc, done = docDone(doc)) { openDoc = doc }
                    }
                }
            }
        }
        LegalReaderSheet(
            doc = openDoc,
            done = openDoc?.let(docDone) ?: false,
            onDone = { doc, value ->
                if (doc == LegalDoc.TERMS) actions.onAcceptedChange(value) else actions.onPrivacyReadChange(value)
            },
            onClose = { openDoc = null },
        )
    }
}

/** « J’ai compris » pill: empty ring, then a green check that pops in. */
@Composable
private fun CheckChip(checked: Boolean, onChange: (Boolean) -> Unit, label: String, enabled: Boolean = true) {
    Row(
        modifier =
            Modifier
                .heightIn(min = 48.dp)
                .alpha(if (enabled) 1f else 0.5f)
                .background(BlePalette.Surface, CircleShape)
                .border(1.dp, if (checked) BlePalette.Connected else BlePalette.Ink.copy(alpha = 0.15f), CircleShape)
                .toggleable(value = checked, enabled = enabled, role = Role.Checkbox, onValueChange = onChange)
                .padding(start = 12.dp, end = 18.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (checked) {
            Icon(
                painterResource(R.drawable.ic_check_circle_24),
                contentDescription = null,
                tint = BlePalette.Connected,
                modifier = Modifier.size(22.dp).enter(0, Entrance.POP),
            )
        } else {
            Box(Modifier.padding(2.dp).size(18.dp).border(2.dp, BlePalette.InkSecondary, CircleShape))
        }
        Text(label, style = BodySmall.copy(fontWeight = FontWeight.Medium), color = BlePalette.Ink)
    }
}

/** One document row of the Welcome card: icon, title, then « Acceptées » / « Lue » and a green check once done. */
@Composable
private fun DocRow(doc: LegalDoc, done: Boolean, onOpen: () -> Unit) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = 72.dp)
                .clickable(role = Role.Button, onClick = onOpen)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            Modifier.size(40.dp).background(BlePalette.Fill, CircleShape).border(1.dp, BlePalette.Ink.copy(alpha = 0.12f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(doc.icon), contentDescription = null, tint = BlePalette.Icon, modifier = Modifier.size(22.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(stringResource(doc.title), style = TextStyle(fontSize = 16.sp, lineHeight = 22.sp), color = BlePalette.Ink)
            if (done) Text(stringResource(doc.done), style = TextStyle(fontSize = 13.sp, lineHeight = 18.sp), color = BlePalette.InkSecondary)
        }
        if (done) {
            Icon(
                painterResource(R.drawable.ic_check_circle_24),
                contentDescription = stringResource(R.string.onboarding_accepted),
                tint = BlePalette.Connected,
                modifier = Modifier.enter(0, Entrance.POP),
            )
        }
    }
}

/**
 * Full-screen reader that slides up over Welcome: reading progress bar (green at the end), the
 * legal cards, then the acknowledgement, enabled once the text has been scrolled to the bottom.
 * Checking it closes the sheet a moment later.
 */
@Composable
private fun LegalReaderSheet(
    doc: LegalDoc?,
    done: Boolean,
    onDone: (LegalDoc, Boolean) -> Unit,
    onClose: () -> Unit,
) {
    // Keeps the last document on screen while the sheet slides away.
    var shown by remember { mutableStateOf(doc) }
    if (doc != null) shown = doc
    AnimatedVisibility(
        visible = doc != null,
        enter = slideInVertically(tween(450, easing = GlassEasing)) { it },
        exit = slideOutVertically(tween(350, easing = GlassEasing)) { it },
    ) {
        val current = shown ?: return@AnimatedVisibility
        BackHandler(onBack = onClose)
        val scroll = rememberScrollState()
        val atEnd by remember { derivedStateOf { scroll.maxValue > 0 && scroll.value >= scroll.maxValue - 8 } }
        val canAck = atEnd || done || scroll.maxValue == 0 && scroll.viewportSize > 0
        val progress = if (canAck) 1f else if (scroll.maxValue > 0) scroll.value / scroll.maxValue.toFloat() else 0f
        val shownProgress by animateFloatAsState(progress, tween(200), label = "read")
        val scope = rememberCoroutineScope()
        Box(Modifier.fillMaxSize()) {
            BleBackground()
            Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                Box(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp)) {
                    Text(
                        stringResource(current.title),
                        style = TextStyle(fontSize = 20.sp, lineHeight = 28.sp, textAlign = TextAlign.Center),
                        color = BlePalette.Ink,
                        modifier = Modifier.align(Alignment.Center).padding(horizontal = 56.dp).semantics { heading() },
                    )
                    GlassIconBubble(R.drawable.ic_close_24, contentDescription = stringResource(R.string.common_close), onClick = onClose, modifier = Modifier.align(Alignment.CenterEnd))
                }
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val bar = if (canAck) BlePalette.Connected else BlePalette.Ink
                    val track = BlePalette.Ink.copy(alpha = 0.12f)
                    Canvas(
                        Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .semantics { progressBarRangeInfo = ProgressBarRangeInfo(shownProgress, 0f..1f) },
                    ) {
                        val radius = CornerRadius(size.height / 2f)
                        drawRoundRect(color = track, cornerRadius = radius)
                        drawRoundRect(color = bar, size = Size(size.width * shownProgress, size.height), cornerRadius = radius)
                    }
                    Text(stringResource(R.string.legal_version_date), style = TextStyle(fontSize = 12.sp, lineHeight = 16.sp), color = BlePalette.InkSecondary)
                }
                Column(
                    modifier = Modifier.weight(1f).verticalScroll(scroll).padding(start = 16.dp, top = 4.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    (if (current == LegalDoc.TERMS) cguSections() else privacySections()).forEach { SectionCard(it) }
                }
                Column(
                    Modifier.fillMaxWidth().padding(start = 24.dp, top = 12.dp, end = 24.dp, bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (!canAck) ScrollHint()
                    CheckChip(
                        checked = done,
                        enabled = canAck,
                        label = stringResource(current.label),
                        onChange = { value ->
                            onDone(current, value)
                            if (value) {
                                scope.launch {
                                    delay(450)
                                    onClose()
                                }
                            }
                        },
                    )
                }
            }
        }
    }
}

/** « Faites défiler » with a small bouncing down arrow. */
@Composable
private fun ScrollHint() {
    val bounce =
        if (LocalMotion.current) {
            val t = rememberInfiniteTransition(label = "hint")
            t.animateFloat(0f, 1f, infiniteRepeatable(tween(700, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "y").value
        } else {
            0f
        }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(
            painterResource(R.drawable.ic_arrow_back_24),
            contentDescription = null,
            tint = BlePalette.Icon,
            modifier = Modifier.size(16.dp).graphicsLayer { rotationZ = -90f; translationY = bounce * 3.dp.toPx() },
        )
        Text(stringResource(R.string.onboarding_scroll_hint), style = TextStyle(fontSize = 12.sp, lineHeight = 16.sp), color = BlePalette.InkSecondary)
    }
}

@Composable
private fun ChooseWatchScreen(state: OnboardingUiState, actions: OnboardingActions) {
    OnboardingPage(
        stepLabel = state.step.stepLabel,
        onBack = actions.onBack,
        bottom = { WideButton(stringResource(R.string.common_continue), actions.onWatchChosen) },
    ) {
        HeroDisc(R.drawable.ic_watch_24, alive = true)
        Title(stringResource(R.string.onboarding_choose_watch_title))
        Body(stringResource(R.string.onboarding_choose_watch_body))
        if (state.watches.isNotEmpty()) {
            WhiteGlassCard(Modifier.fillMaxWidth().wave()) {
                Column(Modifier.padding(vertical = 8.dp).selectableGroup()) {
                    state.watches.forEach { watch ->
                        val selected = watch.nodeId == state.selectedWatchId
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 72.dp)
                                    .selectable(selected = selected, role = Role.RadioButton) { actions.onSelectWatch(watch) }
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            SmallDisc(R.drawable.ic_watch_24, BlePalette.Connected)
                            Column(Modifier.weight(1f)) {
                                Text(watch.displayName, style = TextStyle(fontSize = 18.sp, lineHeight = 24.sp), color = BlePalette.Ink)
                                Text(stringResource(R.string.onboarding_watch_linked), style = BodySmall, color = BlePalette.InkSecondary)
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
        IconNote(R.drawable.ic_info_24, stringResource(R.string.onboarding_choose_watch_help))
    }
}

@Composable
private fun PrepareWatchScreen(actions: OnboardingActions) {
    OnboardingPage(
        stepLabel = OnboardingStep.PREPARE_WATCH.stepLabel,
        onBack = actions.onBack,
        bottom = { WideButton(stringResource(R.string.onboarding_done), actions.onWatchPrepared) },
    ) {
        HeroDisc(R.drawable.ic_watch_24, alive = true)
        Title(stringResource(R.string.onboarding_configure_title))
        SubTitle(stringResource(R.string.onboarding_prepare_subtitle))
        Body(stringResource(R.string.onboarding_prepare_body))
        WhiteGlassCard(Modifier.fillMaxWidth().wave()) {
            Column(Modifier.padding(vertical = 8.dp)) {
                NumberedStep(1, stringResource(R.string.onboarding_prepare_step1_a), stringResource(R.string.onboarding_prepare_step1_b), stringResource(R.string.onboarding_prepare_step1_c))
                NumberedStep(2, stringResource(R.string.onboarding_prepare_step2_a), stringResource(R.string.onboarding_prepare_step2_b), stringResource(R.string.onboarding_prepare_step2_c))
                NumberedStep(3, stringResource(R.string.onboarding_prepare_step3_a), stringResource(R.string.onboarding_prepare_step3_b), "")
            }
        }
        IconNote(R.drawable.ic_wifi_24, stringResource(R.string.onboarding_same_wifi), inline = true)
    }
}

@Composable
private fun ReadCodeScreen(state: OnboardingUiState, actions: OnboardingActions) {
    OnboardingPage(
        stepLabel = state.step.stepLabel,
        onBack = actions.onBack,
        bottom = { WideButton(stringResource(R.string.onboarding_configure), actions.onConfigure) },
    ) {
        HeroDisc(R.drawable.ic_watch_24, alive = true)
        Title(stringResource(R.string.onboarding_configure_title))
        SubTitle(stringResource(R.string.onboarding_code_subtitle))
        Body(stringResource(R.string.onboarding_code_body))
        WhiteGlassCard(Modifier.fillMaxWidth().wave()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                WatchSearchLine(state)
                Text(
                    stringResource(R.string.onboarding_code_label),
                    style = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.5.sp),
                    color = BlePalette.InkSecondary,
                )
                CodeBoxes(state.code, actions.onCodeChange, error = state.message.takeIf { state.messageIsError })
            }
        }
        state.message?.let { Message(it, state.messageIsError) }
    }
}

/** Searching, found (green) or not found (red, with what to check); the search goes on in all cases. */
@Composable
private fun WatchSearchLine(state: OnboardingUiState) {
    val watchName = state.watches.firstOrNull { it.nodeId == state.selectedWatchId }?.displayName ?: stringResource(R.string.watch_title)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
    ) {
        when {
            state.watchTarget != null -> {
                Icon(painterResource(R.drawable.ic_check_circle_24), contentDescription = null, tint = BlePalette.Connected, modifier = Modifier.size(20.dp))
                Text(stringResource(R.string.onboarding_watch_found_wifi, watchName), style = RowText, color = BlePalette.Ink)
            }
            state.watchNotFound -> {
                Icon(painterResource(R.drawable.ic_error_24), contentDescription = null, tint = BlePalette.Disconnected, modifier = Modifier.size(20.dp))
                Text(
                    stringResource(R.string.onboarding_watch_not_found),
                    style = BodySmall,
                    color = BlePalette.Ink,
                )
            }
            else -> {
                CircularProgressIndicator(color = BlePalette.Ink, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                Text(stringResource(R.string.onboarding_watch_searching_wifi), style = BodySmall, color = BlePalette.InkSecondary)
            }
        }
    }
}

/** One field shown as 6 boxes: typing fills them left to right, the next box to fill is outlined. */
@Composable
private fun CodeBoxes(code: String, onChange: (String) -> Unit, error: String? = null) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val field = rememberTextFieldState(code)
    val latestOnChange by rememberUpdatedState(onChange)
    val codeDescription = stringResource(R.string.onboarding_code_description)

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
        modifier = Modifier.fillMaxWidth().shake(error).semantics { contentDescription = codeDescription },
        decorator = TextFieldDecorator { innerTextField ->
            val digits = field.text
            // 44 dp boxes at most, narrower on small screens so all 6 always fit.
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().wrapContentWidth().widthIn(max = 304.dp),
            ) {
                repeat(WatchPairingValidator.CODE_LENGTH) { index ->
                    val active = focused && index == digits.length.coerceAtMost(WatchPairingValidator.CODE_LENGTH - 1)
                    val outline =
                        when {
                            error != null -> BlePalette.Disconnected
                            active -> BlePalette.Ink
                            else -> BlePalette.Ink.copy(alpha = 0.15f)
                        }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier =
                            Modifier
                                .weight(1f)
                                .enter(300 + index * 60, Entrance.DROP)
                                .height(60.dp)
                                .background(BlePalette.Surface, RoundedCornerShape(12.dp))
                                .border(1.5.dp, outline, RoundedCornerShape(12.dp)),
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
        bottom = { WideButton(stringResource(R.string.action_cancel), actions.onCancelConfigure) },
    ) {
        WorkingDisc(R.drawable.ic_watch_24)
        Text(
            stringResource(R.string.onboarding_configuring),
            style = TitleStyle,
            color = BlePalette.Ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.wave().semantics { liveRegion = LiveRegionMode.Polite },
        )
        Body(stringResource(R.string.onboarding_configuring_body))
        WhiteGlassCard(Modifier.fillMaxWidth().wave()) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                TipRow(R.drawable.ic_watch_24, stringResource(R.string.onboarding_tip_watch_on))
                TipRow(R.drawable.ic_wifi_24, stringResource(R.string.onboarding_tip_same_wifi))
                TipRow(R.drawable.ic_phonelink_lock_24, stringResource(R.string.onboarding_tip_wireless_debug))
            }
        }
    }
}

@Composable
private fun WatchDoneScreen(state: OnboardingUiState, actions: OnboardingActions) {
    OnboardingPage(
        stepLabel = state.step.stepLabel,
        onBack = actions.onBack,
        bottom = { WideButton(stringResource(R.string.common_continue), actions.onWatchDone) },
    ) {
        ValidatedBadge()
        Title(stringResource(R.string.onboarding_watch_done_title))
        Text(stringResource(R.string.onboarding_watch_done_body), style = BodyStyle, color = BlePalette.Ink, textAlign = TextAlign.Center, modifier = Modifier.wave())
        WhiteGlassCard(Modifier.fillMaxWidth().wave()) {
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
                        Text(stringResource(R.string.onboarding_watch_connected), style = BodySmall, color = BlePalette.InkSecondary)
                    }
                }
            }
        }
        Body(stringResource(R.string.onboarding_add_tile))
        state.message?.let { Message(it, state.messageIsError) }
    }
}

@Composable
private fun BluetoothPermissionScreen(state: OnboardingUiState, actions: OnboardingActions) {
    OnboardingPage(
        stepLabel = state.step.stepLabel,
        onBack = actions.onBack,
        bottom = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                WideButton(stringResource(R.string.action_allow), actions.onAllowBluetooth)
                WideButton(stringResource(R.string.action_later), actions.onBluetoothLater)
            }
        },
    ) {
        HeroDisc(R.drawable.ic_bluetooth_searching_24)
        Title(stringResource(R.string.onboarding_bluetooth_title))
        Body(stringResource(R.string.onboarding_bluetooth_body))
        Column(Modifier.fillMaxWidth().wave(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            BulletRow(R.drawable.ic_sensors_24, stringResource(R.string.onboarding_bluetooth_use_sensor))
            BulletRow(R.drawable.ic_watch_24, stringResource(R.string.onboarding_bluetooth_use_watch))
        }
        state.message?.let { Message(it, state.messageIsError) }
    }
}

@Composable
private fun SearchingScreen(actions: OnboardingActions) {
    OnboardingPage(
        stepLabel = OnboardingStep.SEARCHING.stepLabel,
        onBack = actions.onBack,
        bottom = { WideButton(stringResource(R.string.action_cancel), actions.onCancelSearch) },
    ) {
        Spinner()
        Text(
            stringResource(R.string.sensor_status_searching),
            style = TitleStyle,
            color = BlePalette.Ink,
            modifier = Modifier.wave().semantics { liveRegion = LiveRegionMode.Polite },
        )
        Body(stringResource(R.string.onboarding_search_body))
        WhiteGlassCard(Modifier.fillMaxWidth().wave()) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                TipRow(R.drawable.ic_smartphone_24, stringResource(R.string.onboarding_tip_phone_near))
                TipRow(R.drawable.ic_apps_24, stringResource(R.string.onboarding_tip_dexcom_app))
                TipRow(R.drawable.ic_bluetooth_24, stringResource(R.string.onboarding_tip_bluetooth_on))
            }
        }
    }
}

@Composable
private fun SensorFoundScreen(state: OnboardingUiState, actions: OnboardingActions) {
    OnboardingPage(
        stepLabel = state.step.stepLabel,
        onBack = actions.onBack,
        bottom = { WideButton(stringResource(R.string.common_continue), actions.onSensorContinue) },
    ) {
        ValidatedBadge()
        Title(stringResource(R.string.onboarding_sensor_found))
        WhiteGlassCard(Modifier.fillMaxWidth().wave()) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                SmallDisc(R.drawable.ic_sensors_24, BlePalette.Connected)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(state.sensorTitle, style = TextStyle(fontSize = 22.sp, lineHeight = 28.sp), color = BlePalette.Ink)
                    Text(stringResource(R.string.onboarding_sensor_paired, state.sensorSerial.orEmpty()), style = BodySmall, color = BlePalette.InkSecondary)
                }
            }
        }
        IconNote(
            R.drawable.ic_info_24,
            stringResource(R.string.onboarding_sensor_only_current),
        )
    }
}

/**
 * Background sending (mockup 2026-12-07): auto-send switch and battery exemption, explained here
 * once so the Réglages page stays short. « Autoriser » opens Android's dialog for this app.
 */
@Composable
private fun BackgroundSendScreen(state: OnboardingUiState, actions: OnboardingActions) {
    OnboardingPage(
        stepLabel = state.step.stepLabel,
        onBack = actions.onBack,
        bottom = { WideButton(stringResource(R.string.common_continue), actions.onBackgroundContinue) },
    ) {
        SendingDisc()
        Title(stringResource(R.string.onboarding_background_title))
        Body(stringResource(R.string.onboarding_background_body))
        SettingsCard(Modifier.wave()) {
            AutoSendRow(state.autoSendEnabled, actions.onAutoSendChange)
            CardDivider()
            SettingsRow(
                icon = R.drawable.ic_battery_full_24,
                title = stringResource(R.string.battery_title),
                subtitle = stringResource(if (state.batteryUnrestricted) R.string.battery_unrestricted else R.string.battery_restricted),
                dot = stateDot(state.batteryUnrestricted),
                trailing = if (state.batteryUnrestricted) null else { { WhiteActionButton(stringResource(R.string.action_allow), actions.onAllowBattery, inCard = true) } },
            )
        }
        Text(
            stringResource(R.string.onboarding_background_notification),
            style = BodySmall.copy(textAlign = TextAlign.Center),
            color = BlePalette.InkSecondary,
            modifier = Modifier.wave(),
        )
    }
}

/** 120 dp disc that floats; inside, the send icon flies out to the right and comes back from the left. */
@Composable
private fun SendingDisc() {
    val motion = LocalMotion.current
    val clock =
        if (motion) {
            rememberInfiniteTransition(label = "send")
                .animateFloat(0f, SEND_LOOP_MS, infiniteRepeatable(tween(SEND_LOOP_MS.toInt(), easing = LinearEasing)), label = "t")
        } else {
            null
        }
    val travel = with(LocalDensity.current) { 58.dp.toPx() }
    Box(
        modifier =
            Modifier
                .wave(Entrance.POP)
                .floating()
                .size(HeroSize)
                .glow(CircleShape, BlePalette.Glow)
                .clip(CircleShape)
                .background(BlePalette.Fill, CircleShape)
                .border(1.5.dp, BlePalette.Rim, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(R.drawable.ic_send_24),
            contentDescription = null,
            tint = BlePalette.Icon,
            modifier =
                Modifier.size(HeroIcon).graphicsLayer {
                    val (shift, visible) = sendFlight(clock?.value ?: 0f)
                    translationX = shift * travel
                    alpha = visible
                },
        )
    }
}

private const val SEND_LOOP_MS = 3_600f

/** Mockup keyframes (3.6 s): still until 50 %, out to the right by 66 %, back in from the left by 86 %. */
private fun sendFlight(t: Float): Pair<Float, Float> {
    val p = t / SEND_LOOP_MS
    return when {
        p < 0.50f -> 0f to 1f
        p < 0.66f -> FastOutSlowInEasing.transform((p - 0.50f) / 0.16f).let { it to 1f - it }
        p < 0.67f -> -1f to 0f
        p < 0.86f -> FastOutSlowInEasing.transform((p - 0.67f) / 0.19f).let { (it - 1f) to it }
        else -> 0f to 1f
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
                WideButton(stringResource(R.string.onboarding_connect_account), actions.onConnectDexcom)
                WideButton(stringResource(R.string.action_skip), actions.onSkipDexcom)
            }
        },
    ) {
        HeroDisc(R.drawable.ic_cloud_24)
        Title("Dexcom Share")
        Body(stringResource(R.string.onboarding_share_body))
    }
}

// --- Shared layout -------------------------------------------------------------------------

private val TitleStyle = TextStyle(fontSize = 32.sp, lineHeight = 40.sp, textAlign = TextAlign.Center)
private val BodyStyle = TextStyle(fontSize = 16.sp, lineHeight = 24.sp, textAlign = TextAlign.Center)
private val BodySmall = TextStyle(fontSize = 14.sp, lineHeight = 20.sp)
private val RowText = TextStyle(fontSize = 16.sp, lineHeight = 24.sp)
private val HeroSize = 120.dp
private val HeroIcon = 60.dp

/**
 * Mockup page (2026-12-07, denser): "Étape x sur 3" on top, content centered in the free space,
 * main button at the bottom, round Retour bubble at the very bottom. Welcome has neither label nor Retour.
 * Scrolls only when the content is taller than the screen.
 */
@Composable
private fun OnboardingPage(
    @StringRes stepLabel: Int?,

    onBack: (() -> Unit)?,
    bottom: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        BleBackground()
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            if (stepLabel != null) {
                Box(Modifier.fillMaxWidth().height(64.dp), contentAlignment = Alignment.Center) {
                    Text(stringResource(stepLabel), style = BodySmall, color = BlePalette.InkSecondary, modifier = Modifier.enter(0, Entrance.DROP))
                }
            }
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .heightIn(min = maxHeight)
                            .padding(start = 20.dp, end = 20.dp, top = if (stepLabel == null) 16.dp else 8.dp, bottom = 24.dp),
                ) {
                    // The two spacers share the free space (none when the content is taller: it scrolls).
                    Spacer(Modifier.weight(1f))
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(24.dp),
                        content = content,
                    )
                    Spacer(Modifier.weight(1f))
                    Box(Modifier.padding(top = 24.dp).wave()) { bottom() }
                }
            }
            if (onBack != null) {
                Box(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 24.dp), contentAlignment = Alignment.Center) {
                    GlassIconBubble(R.drawable.ic_arrow_back_24, contentDescription = stringResource(R.string.common_back), onClick = onBack, modifier = Modifier.wave())
                }
            }
        }
    }
}

@Composable
private fun WideButton(text: String, onClick: () -> Unit, enabled: Boolean = true, modifier: Modifier = Modifier) {
    WhiteActionButton(text = text, onClick = onClick, enabled = enabled, modifier = modifier.fillMaxWidth().heightIn(min = 48.dp))
}

/** 120 dp disc with a white rim and glow (mockup 2026-12-07). [alive]: the disc floats and the watch buzzes. */
@Composable
private fun HeroDisc(@DrawableRes icon: Int, alive: Boolean = false) {
    Box(
        modifier =
            Modifier
                .wave(Entrance.POP)
                .then(if (alive) Modifier.floating() else Modifier)
                .size(HeroSize)
                .glow(CircleShape, BlePalette.Glow)
                .background(BlePalette.Fill, CircleShape)
                .border(1.5.dp, BlePalette.Rim, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(icon),
            contentDescription = null,
            tint = BlePalette.Icon,
            modifier = Modifier.size(HeroIcon).then(if (alive) Modifier.buzz() else Modifier),
        )
    }
}

/** Big green 12-lobed cookie with a white check, bouncing in (watch ready, sensor found). */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ValidatedBadge() {
    Box(
        modifier =
            Modifier
                .wave(Entrance.POP)
                .size(136.dp)
                .background(BlePalette.Connected, MaterialShapes.Cookie12Sided.toShape()),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(R.drawable.ic_check_circle_24), contentDescription = null, tint = Color.White, modifier = Modifier.size(68.dp).enter(450, Entrance.POP))
    }
}

/** White 120 dp disc and its icon, with a thin arc turning around it while the work runs. */
@Composable
private fun WorkingDisc(@DrawableRes icon: Int) {
    val motion = LocalMotion.current
    val angle =
        if (motion) {
            val t = rememberInfiniteTransition(label = "arc")
            t.animateFloat(0f, 360f, infiniteRepeatable(tween(1400, easing = LinearEasing)), label = "angle").value
        } else {
            0f
        }
    val ink = BlePalette.Icon
    Box(Modifier.wave(Entrance.POP).size(136.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(136.dp)) {
            val stroke = 2.dp.toPx()
            drawArc(
                color = ink,
                startAngle = angle - 90f,
                sweepAngle = 90f,
                useCenter = false,
                topLeft = Offset(stroke / 2f, stroke / 2f),
                size = Size(size.width - stroke, size.height - stroke),
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
        Box(
            Modifier
                .size(HeroSize)
                .glow(CircleShape, BlePalette.Glow)
                .background(BlePalette.Fill, CircleShape)
                .border(1.5.dp, BlePalette.Rim, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(icon), contentDescription = null, tint = BlePalette.Icon, modifier = Modifier.size(HeroIcon))
        }
    }
}

@Composable
private fun SmallDisc(@DrawableRes icon: Int, ring: Color) {
    Box(
        modifier = Modifier.size(48.dp).background(BlePalette.Fill, CircleShape).border(1.5.dp, ring, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = BlePalette.Icon)
    }
}

@Composable
private fun Title(text: String) {
    Text(text, style = TitleStyle, color = BlePalette.Ink, modifier = Modifier.wave().semantics { heading() })
}

@Composable
private fun SubTitle(text: String) {
    Text(
        text,
        style = TextStyle(fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center),
        color = BlePalette.Ink,
        modifier = Modifier.wave(),
    )
}

@Composable
private fun Body(text: String) {
    Text(
        brandText(text),
        style = BodyStyle,
        color = BlePalette.InkSecondary,
        modifier = Modifier.wave(),
    )
}

/** Help note. [inline]: icon and one short line side by side; otherwise icon above a centered paragraph. */
@Composable
private fun IconNote(@DrawableRes icon: Int, text: String, inline: Boolean = false) {
    if (inline) {
        Row(
            modifier = Modifier.wave(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painterResource(icon), contentDescription = null, tint = BlePalette.Icon, modifier = Modifier.size(20.dp))
            Text(text, style = BodySmall, color = BlePalette.InkSecondary)
        }
    } else {
        Column(
            modifier = Modifier.fillMaxWidth().wave(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(painterResource(icon), contentDescription = null, tint = BlePalette.Icon)
            Text(text, style = BodyStyle, color = BlePalette.InkSecondary)
        }
    }
}

@Composable
private fun NumberedStep(number: Int, before: String, bold: String, after: String) {
    Row(
        modifier = Modifier.fillMaxWidth().wave().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier.size(32.dp).background(BlePalette.Surface, CircleShape).border(2.dp, BlePalette.Ink.copy(alpha = 0.12f), CircleShape),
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
            style = RowText,
            color = BlePalette.Ink,
        )
    }
}

@Composable
private fun Spinner() {
    Box(Modifier.wave(Entrance.POP).size(HeroSize), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            color = BlePalette.Ink,
            trackColor = BlePalette.Surface.copy(alpha = BlePalette.Surface.alpha * 0.6f),
            strokeWidth = 6.dp,
            modifier = Modifier.size(90.dp),
        )
    }
}

@Composable
private fun BulletRow(@DrawableRes icon: Int, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Icon(painterResource(icon), contentDescription = null, tint = BlePalette.Icon)
        Text(text, style = TextStyle(fontSize = 16.sp, lineHeight = 24.sp), color = BlePalette.Ink)
    }
}

@Composable
private fun TipRow(@DrawableRes icon: Int, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = BlePalette.Icon)
        Text(text, style = RowText, color = BlePalette.Ink)
    }
}

/** Status line under the code card; errors use the red state color. */
@Composable
private fun Message(text: String, error: Boolean) {
    Text(
        text,
        style = BodySmall.copy(textAlign = TextAlign.Center),
        color = if (error) BlePalette.Disconnected else BlePalette.InkSecondary,
        modifier = Modifier.enter(0).semantics { liveRegion = LiveRegionMode.Polite },
    )
}
