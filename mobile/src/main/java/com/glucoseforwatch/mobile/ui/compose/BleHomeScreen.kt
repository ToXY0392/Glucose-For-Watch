package com.glucoseforwatch.mobile.ui.compose

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glucoseforwatch.mobile.R
import com.glucoseforwatch.mobile.ui.BleHomeUiState
import com.glucoseforwatch.mobile.ui.BleSensorAction
import com.glucoseforwatch.mobile.ui.BleSensorIcon
import com.glucoseforwatch.mobile.ui.SettingsDrawerUiState
import com.glucoseforwatch.mobile.ui.theme.BlePalette
import com.glucoseforwatch.mobile.ui.theme.DarkBleColors
import com.glucoseforwatch.mobile.ui.theme.LocalBleColors
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/** Battery level under which the watch battery turns red (validated mockup). */
private const val LOW_BATTERY_PERCENT = 20

/**
 * Bluetooth-first home (validated mockup v114): menu bubble and centered title, then the
 * watch card and the sensor card sharing the height, then the app version. No glucose value.
 * The menu bubble opens [SettingsDrawer] over it.
 */
@Composable
fun BleHomeScreen(
    state: BleHomeUiState?,
    syncEnabled: Boolean,
    versionName: String,
    snackbarHostState: SnackbarHostState,
    onMenuClick: () -> Unit,
    onSensorActionClick: (BleSensorAction) -> Unit,
    onSyncClick: () -> Unit,
    drawerVisible: Boolean,
    drawerState: SettingsDrawerUiState?,
    drawerActions: SettingsDrawerActions,
    motionEnabled: Boolean = true,
    watchCardOpenAtStart: Boolean = false,
) {
    val motion = rememberHomeMotion(motionEnabled)
    Box(Modifier.fillMaxSize()) {
        BleBackground()
        // Hidden under the drawer: the home stops its loops (rings, beat) so only the drawer animates.
        MotionScope(motion && !drawerVisible) {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                Box(
                    modifier = Modifier.fillMaxWidth().enter(0, Entrance.DROP).padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    GlassIconBubble(
                        icon = R.drawable.ic_menu_24,
                        contentDescription = "Ouvrir le menu",
                        onClick = onMenuClick,
                        tint = BlePalette.Icon,
                        modifier = Modifier.align(Alignment.CenterStart),
                    )
                    Wordmark(22.sp)
                }
                if (state == null) {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = BlePalette.Ink)
                    }
                } else {
                    Column(
                        modifier = Modifier.weight(1f).padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        WatchCard(state, syncEnabled, onSyncClick)
                        SensorCard(state, onSensorActionClick)
                    }
                }
                Text(
                    text = brandText("Glucose For Watch · version $versionName"),
                    style = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, textAlign = TextAlign.Center),
                    color = BlePalette.InkSecondary,
                    modifier = Modifier.fillMaxWidth().enter(500).padding(top = 8.dp, bottom = 24.dp),
                )
            }
        }
        }
        SettingsDrawer(
            visible = drawerVisible,
            state = drawerState,
            actions = drawerActions,
            motionEnabled = motionEnabled,
            watchCardOpenAtStart = watchCardOpenAtStart,
        )
    }
}

@Composable
private fun ColumnScope.WatchCard(state: BleHomeUiState, syncEnabled: Boolean, onSyncClick: () -> Unit) {
    DeviceCard(
        delayMs = 120,
        icon = if (state.watchOk) R.drawable.ic_watch_24 else R.drawable.ic_watch_off_24,
        ok = state.watchOk,
        label = "Montre",
        title = state.watchTitle,
        serial = null,
        status = state.watchStatus,
    ) {
        state.watchBatteryPercent?.let { BatteryChip(it) }
        if (state.watchConnected) SyncButton(syncEnabled, onSyncClick)
    }
}

@Composable
private fun ColumnScope.SensorCard(state: BleHomeUiState, onSensorActionClick: (BleSensorAction) -> Unit) {
    DeviceCard(
        delayMs = 240,
        icon = when (state.sensorIcon) {
            BleSensorIcon.SENSOR -> R.drawable.ic_sensors_24
            BleSensorIcon.SENSOR_OFF -> R.drawable.ic_sensors_off_24
            BleSensorIcon.BLUETOOTH_OFF -> R.drawable.ic_bluetooth_disabled_24
            BleSensorIcon.BLUETOOTH_SEARCHING -> R.drawable.ic_bluetooth_searching_24
        },
        ok = state.sensorOk,
        label = "Capteur",
        title = state.sensorTitle,
        serial = state.sensorSerial,
        status = state.sensorStatus,
    ) {
        state.relayStatus?.let { RelayChip(it) }
        state.sensorAction?.let { action ->
            WhiteActionButton(
                text = when (action) {
                    BleSensorAction.ENABLE_BLUETOOTH -> "Activer le Bluetooth"
                    BleSensorAction.GRANT_PERMISSION -> "Autoriser"
                },
                onClick = { onSensorActionClick(action) },
            )
        }
    }
}

/** Card stretched to its share of the height, content centered, state icon top-right. */
@Composable
private fun ColumnScope.DeviceCard(
    delayMs: Int,
    @DrawableRes icon: Int,
    ok: Boolean,
    label: String,
    title: String,
    serial: String?,
    status: String,
    extra: @Composable ColumnScope.() -> Unit,
) {
    WhiteGlassCard(Modifier.weight(1f).fillMaxWidth().enter(delayMs)) {
        // key: a state change pops the new icon in again.
        key(ok) {
            Icon(
                painter = painterResource(if (ok) R.drawable.ic_check_circle_24 else R.drawable.ic_error_24),
                contentDescription = if (ok) "OK" else "Problème",
                tint = if (ok) BlePalette.Connected else BlePalette.Disconnected,
                modifier =
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(20.dp)
                        .enter(delayMs + 350, Entrance.POP)
                        .then(if (ok) Modifier else Modifier.beat())
                        .size(24.dp),
            )
        }
        Column(
            modifier = Modifier.fillMaxSize().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            PulsingBox(
                ringColor = if (ok) BlePalette.Connected else BlePalette.Disconnected,
                periodMs = if (ok) 2_800 else 1_400,
                size = 72.dp,
            ) {
                StatusPastille(icon = icon, connected = ok, modifier = Modifier.enter(delayMs + 200, Entrance.POP))
            }
            Column(
                modifier = Modifier.enter(delayMs + 300),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    label,
                    style = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.5.sp),
                    color = BlePalette.InkSecondary,
                )
                Text(title, style = TextStyle(fontSize = 22.sp, lineHeight = 28.sp), color = BlePalette.Ink)
                serial?.let {
                    Text("N° $it", style = TextStyle(fontSize = 12.sp, lineHeight = 16.sp), color = BlePalette.InkSecondary)
                }
                Text(
                    status,
                    style = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, textAlign = TextAlign.Center),
                    color = BlePalette.InkSecondary,
                )
            }
            Column(
                modifier = Modifier.enter(delayMs + 420),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                content = extra,
            )
        }
    }
}

/** How long the green check stays on the Sync button after a sync. */
private const val SYNC_DONE_MS = 1_600L

/** « Sync »: the icon turns while the sync runs, then a green check for a moment. */
@Composable
private fun SyncButton(enabled: Boolean, onClick: () -> Unit) {
    val busy = !enabled
    var done by remember { mutableStateOf(false) }
    var wasBusy by remember { mutableStateOf(busy) }
    LaunchedEffect(busy) {
        if (wasBusy && !busy) {
            done = true
            delay(SYNC_DONE_MS)
            done = false
        }
        wasBusy = busy
    }
    WhiteActionButton(
        text = "Sync",
        onClick = onClick,
        enabled = enabled,
        icon = if (done) R.drawable.ic_check_circle_24 else R.drawable.ic_refresh_24,
        iconTint = if (done) BlePalette.Connected else null,
        iconModifier = Modifier.spinning(busy),
        inCard = true,
    )
}

/** Dexcom Share stands in for the sensor (mockup seq 136): green cloud and the reading age. */
@Composable
private fun RelayChip(age: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .background(BlePalette.Surface, RoundedCornerShape(16.dp))
            // Mockup --gfw-line15: ink 15 % light, 22 % dark.
            .border(1.dp, BlePalette.Ink.copy(alpha = if (LocalBleColors.current === DarkBleColors) 0.22f else 0.15f), RoundedCornerShape(16.dp))
            .padding(start = 10.dp, top = 6.dp, end = 14.dp, bottom = 6.dp)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_cloud_done_24),
            contentDescription = null,
            tint = BlePalette.Connected,
            modifier = Modifier.size(20.dp),
        )
        Column {
            Text(
                "Relais Dexcom Share",
                style = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium),
                color = BlePalette.Ink,
            )
            Text(age, style = TextStyle(fontSize = 12.sp, lineHeight = 16.sp), color = BlePalette.InkSecondary)
        }
    }
}

/** Colored battery icon (green ≥ 20 %, red below) and the percentage. */
@Composable
private fun BatteryChip(percent: Int) {
    val low = percent < LOW_BATTERY_PERCENT
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = "Batterie de la montre : $percent %" },
    ) {
        Icon(
            painter = painterResource(batteryIcon(percent)),
            contentDescription = null,
            tint = if (low) BlePalette.Disconnected else BlePalette.Connected,
            modifier = Modifier.size(22.dp),
        )
        Text(
            "$percent %",
            style = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
            color = BlePalette.Ink,
        )
    }
}

@DrawableRes
private fun batteryIcon(percent: Int): Int =
    when {
        percent < LOW_BATTERY_PERCENT -> R.drawable.ic_battery_alert_24
        percent >= 95 -> R.drawable.ic_battery_full_24
        else -> when ((percent * 6 / 100f).roundToInt().coerceIn(1, 6)) {
            1 -> R.drawable.ic_battery_1_bar_24
            2 -> R.drawable.ic_battery_2_bar_24
            3 -> R.drawable.ic_battery_3_bar_24
            4 -> R.drawable.ic_battery_4_bar_24
            5 -> R.drawable.ic_battery_5_bar_24
            else -> R.drawable.ic_battery_6_bar_24
        }
    }
