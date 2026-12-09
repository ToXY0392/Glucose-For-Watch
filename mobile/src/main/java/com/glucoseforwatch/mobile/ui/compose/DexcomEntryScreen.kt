package com.glucoseforwatch.mobile.ui.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.drop
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glucoseforwatch.mobile.R
import com.glucoseforwatch.mobile.ui.theme.BlePalette

data class DexcomEntryUiState(
    val isLoggedIn: Boolean = false,
    val username: String = "",
    val password: String = "",
    val serverLabel: String = "",
    val connectedUsername: String = "",
    val legalTermsAccepted: Boolean = false,
    val medicalWarningAccepted: Boolean = false,
    val isBusy: Boolean = false,
    val statusMessage: String = "",
    val showDisconnectDialog: Boolean = false,
    val connectButtonLabel: String = "",
)

private val TitleStyle = TextStyle(fontSize = 32.sp, lineHeight = 40.sp, textAlign = TextAlign.Center)
private val BodyStyle = TextStyle(fontSize = 16.sp, lineHeight = 24.sp, textAlign = TextAlign.Center)
private val SmallStyle = TextStyle(fontSize = 14.sp, lineHeight = 20.sp)
private val LabelStyle = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium)
private val FieldStyle = TextStyle(fontSize = 16.sp, lineHeight = 24.sp)
private val CheckStyle = TextStyle(fontSize = 15.sp, lineHeight = 22.sp)

/**
 * Dexcom Share sign-in, in the app theme (mockup "12 · Connexion Dexcom Share", 2026-12-08):
 * gradient background, a glass card for the account, a glass card for the legal consent, the card-style
 * button and the round Retour bubble.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DexcomEntryScreen(
    state: DexcomEntryUiState,
    serverOptions: List<String>,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onServerChange: (String) -> Unit,
    onLegalTermsChange: (Boolean) -> Unit,
    onMedicalWarningChange: (Boolean) -> Unit,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
    onConfirmDisconnect: () -> Unit,
    onDismissDisconnect: () -> Unit,
    onDocumentClick: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var credentialVisible by remember { mutableStateOf(false) }
    val enabled = !state.isBusy
    val connectEnabled = !state.isLoggedIn && state.legalTermsAccepted && state.medicalWarningAccepted && enabled

    Box(modifier.fillMaxSize()) {
        BleBackground()
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text("Dexcom Share", style = SmallStyle, color = BlePalette.InkSecondary)
                    Text(
                        stringResource(if (state.isLoggedIn) R.string.dexcom_entry_title_account else R.string.dexcom_entry_title_connect),
                        style = TitleStyle,
                        color = BlePalette.Ink,
                        modifier = Modifier.semantics { heading() },
                    )
                    if (!state.isLoggedIn) {
                        Text(stringResource(R.string.dexcom_entry_subtitle), style = BodyStyle, color = BlePalette.InkSecondary)
                    }
                }

                if (!state.isLoggedIn) {
                    WhiteGlassCard(Modifier.fillMaxWidth()) {
                        Column {
                            FieldRow(label = stringResource(R.string.dexcom_username_hint)) {
                                InputField(
                                    value = state.username,
                                    onValueChange = onUsernameChange,
                                    enabled = enabled,
                                    keyboardType = KeyboardType.Email,
                                )
                            }
                            DexcomDivider()
                            FieldRow(
                                label = stringResource(R.string.dexcom_password_hint),
                                trailing = {
                                    // Small eye: open = shown, crossed = hidden (mockup 2026-12-08).
                                    IconButton(onClick = { credentialVisible = !credentialVisible }) {
                                        Icon(
                                            painterResource(if (credentialVisible) R.drawable.ic_visibility_off_24 else R.drawable.ic_visibility_24),
                                            contentDescription =
                                                stringResource(if (credentialVisible) R.string.dexcom_password_hide else R.string.dexcom_password_show),
                                            tint = BlePalette.Icon,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                },
                            ) {
                                InputField(
                                    value = state.password,
                                    onValueChange = onPasswordChange,
                                    enabled = enabled,
                                    keyboardType = KeyboardType.Text,
                                    secret = true,
                                    revealed = credentialVisible,
                                )
                            }
                            DexcomDivider()
                            Row(
                                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(stringResource(R.string.dexcom_region_label), style = LabelStyle, color = BlePalette.InkSecondary, modifier = Modifier.weight(1f))
                                RegionSegments(serverOptions, state.serverLabel, enabled, onServerChange)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(painterResource(R.drawable.ic_lock_24), contentDescription = null, tint = BlePalette.Icon, modifier = Modifier.size(18.dp))
                        Text(stringResource(R.string.dexcom_encrypted_notice), style = SmallStyle, color = BlePalette.InkSecondary)
                    }

                    WhiteGlassCard(Modifier.fillMaxWidth()) {
                        Column {
                            Box(Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp)) {
                                DexcomLegalLinksText(onDocumentClick = onDocumentClick)
                            }
                            Text(
                                stringResource(R.string.dexcom_entry_credentials_notice),
                                style = LabelStyle.copy(fontWeight = FontWeight.Normal),
                                color = BlePalette.InkSecondary,
                                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 6.dp),
                            )
                            ConsentRow(
                                checked = state.legalTermsAccepted,
                                label = stringResource(R.string.dexcom_entry_legal_terms_checkbox),
                                enabled = enabled,
                                onCheckedChange = onLegalTermsChange,
                            )
                            DexcomDivider()
                            ConsentRow(
                                checked = state.medicalWarningAccepted,
                                label = stringResource(R.string.dexcom_entry_medical_checkbox),
                                enabled = enabled,
                                onCheckedChange = onMedicalWarningChange,
                            )
                        }
                    }

                    if (state.statusMessage.isNotBlank()) {
                        Text(
                            state.statusMessage,
                            style = SmallStyle.copy(textAlign = TextAlign.Center),
                            color = BlePalette.InkSecondary,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    WhiteActionButton(
                        text = state.connectButtonLabel.ifBlank { stringResource(R.string.dexcom_entry_connect) },
                        onClick = onConnect,
                        enabled = connectEnabled,
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    WhiteGlassCard(Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(painterResource(R.drawable.ic_cloud_done_24), contentDescription = null, tint = BlePalette.Icon)
                            Text(
                                stringResource(R.string.dexcom_entry_connected_account, state.connectedUsername),
                                style = FieldStyle.copy(fontWeight = FontWeight.Medium),
                                color = BlePalette.Ink,
                            )
                        }
                    }
                    WhiteActionButton(
                        text = stringResource(R.string.dexcom_entry_disconnect),
                        onClick = onDisconnect,
                        enabled = enabled,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            // Keyboard open: the Retour bubble steps aside so the form keeps the room (system back still works).
            if (!WindowInsets.isImeVisible) {
                Box(Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 12.dp), contentAlignment = Alignment.Center) {
                    GlassIconBubble(R.drawable.ic_arrow_back_24, contentDescription = stringResource(R.string.common_back), onClick = onBack)
                }
            }
        }
    }

    if (state.showDisconnectDialog) {
        AlertDialog(
            onDismissRequest = onDismissDisconnect,
            title = { Text(stringResource(R.string.home_dexcom_disconnect_title)) },
            text = { Text(stringResource(R.string.dexcom_entry_disconnect_message)) },
            confirmButton = {
                TextButton(onClick = onConfirmDisconnect) {
                    Text(stringResource(R.string.dexcom_entry_disconnect))
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDisconnect) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

/** A labelled line of the account card: small label above the value, optional action on the right. */
@Composable
private fun FieldRow(
    label: String,
    trailing: (@Composable () -> Unit)? = null,
    field: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(start = 16.dp, end = if (trailing != null) 4.dp else 16.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, style = LabelStyle, color = BlePalette.InkSecondary)
            field()
        }
        trailing?.invoke()
    }
}

@Composable
private fun InputField(
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    keyboardType: KeyboardType,
    secret: Boolean = false,
    revealed: Boolean = false,
) {
    val state = rememberTextFieldState(value)
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    // Texts this field reported and the caller has not echoed back yet. An echo can lag behind
    // fast typing; only a value that did not come from here (prefill, reset) replaces the text.
    val pending = remember { ArrayDeque<String>() }
    LaunchedEffect(value) {
        val echoed = pending.indexOf(value)
        if (echoed >= 0) {
            repeat(echoed + 1) { pending.removeFirst() }
        } else if (state.text.toString() != value) {
            pending.clear()
            state.setTextAndPlaceCursorAtEnd(value)
        }
    }
    LaunchedEffect(state) {
        // drop(1): the first emission is the initial text, not typing.
        snapshotFlow { state.text.toString() }.drop(1).collect { text ->
            pending.addLast(text)
            currentOnValueChange(text)
        }
    }
    val style = FieldStyle.copy(color = BlePalette.Ink)
    val cursor = SolidColor(BlePalette.Ink)
    val modifier = Modifier.fillMaxWidth().padding(top = 2.dp)
    if (secret) {
        BasicSecureTextField(
            state = state,
            enabled = enabled,
            textStyle = style,
            cursorBrush = cursor,
            textObfuscationMode = if (revealed) TextObfuscationMode.Visible else TextObfuscationMode.Hidden,
            modifier = modifier,
        )
    } else {
        BasicTextField(
            state = state,
            enabled = enabled,
            lineLimits = TextFieldLineLimits.SingleLine,
            textStyle = style,
            cursorBrush = cursor,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            modifier = modifier,
        )
    }
}

/** Europe / US as two segments on a light track (replaces the old drop-down). */
@Composable
private fun RegionSegments(
    options: List<String>,
    selected: String,
    enabled: Boolean,
    onSelect: (String) -> Unit,
) {
    Row(
        modifier = Modifier.background(BlePalette.Ink.copy(alpha = 0.08f), CircleShape).padding(4.dp).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        options.forEach { option ->
            val on = option == selected
            Box(
                modifier =
                    Modifier
                        .widthIn(min = 72.dp)
                        .heightIn(min = 32.dp)
                        .background(if (on) BlePalette.SegmentSelected else Color.Transparent, CircleShape)
                        .selectable(selected = on, enabled = enabled, role = Role.RadioButton, onClick = { onSelect(option) })
                        .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    option,
                    style = SmallStyle.copy(fontWeight = FontWeight.Medium),
                    color = if (on) BlePalette.Icon else BlePalette.InkSecondary,
                )
            }
        }
    }
}

/** Consent line: rounded grey box (filled with a check when ticked) and its sentence; the whole row toggles. */
@Composable
private fun ConsentRow(
    checked: Boolean,
    label: String,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val boxShape = RoundedCornerShape(6.dp)
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .toggleable(value = checked, enabled = enabled, role = Role.Checkbox, onValueChange = onCheckedChange)
                .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .size(22.dp)
                    .background(if (checked) BlePalette.Icon else Color.Transparent, boxShape)
                    .border(2.dp, BlePalette.Icon, boxShape),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) {
                // Light mode: white check on grey; dark mode: grey check on white (never black).
                Icon(
                    painterResource(R.drawable.ic_check_24),
                    contentDescription = null,
                    tint = if (BlePalette.Elevated) Color.White else Color(0xFF45494E),
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Text(label, style = CheckStyle, color = BlePalette.Ink, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun DexcomDivider() {
    HorizontalDivider(thickness = 1.dp, color = BlePalette.Ink.copy(alpha = 0.08f))
}
