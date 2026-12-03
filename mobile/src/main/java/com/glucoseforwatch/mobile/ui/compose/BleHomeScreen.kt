package com.glucoseforwatch.mobile.ui.compose

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.glucoseforwatch.mobile.R
import com.glucoseforwatch.mobile.ui.BleHomeUiState
import com.glucoseforwatch.mobile.ui.BleSensorAction

/** Bluetooth-first home in standard Material 3: sensor → link → watch, then settings. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BleHomeScreen(
    state: BleHomeUiState?,
    syncEnabled: Boolean,
    snackbarHostState: SnackbarHostState,
    onSensorActionClick: (BleSensorAction) -> Unit,
    onSyncClick: () -> Unit,
    onWatchClick: () -> Unit,
    onUnitClick: () -> Unit,
    onBatteryClick: () -> Unit,
    onAboutClick: () -> Unit,
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.app_name)) }) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        if (state == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DeviceCard(
                icon = R.drawable.ic_sensor_glucose,
                label = "Capteur",
                title = state.sensorTitle,
                status = state.sensorStatus,
            ) {
                state.sensorAction?.let { action ->
                    Button(onClick = { onSensorActionClick(action) }) {
                        Text(
                            when (action) {
                                BleSensorAction.ENABLE_BLUETOOTH -> "Activer le Bluetooth"
                                BleSensorAction.GRANT_PERMISSION -> "Autoriser"
                            },
                        )
                    }
                }
            }
            LinkRow(receives = state.watchReceives, label = state.linkLabel)
            DeviceCard(
                icon = R.drawable.ic_watch_24,
                label = "Montre",
                title = state.watchTitle,
                status = state.watchStatus,
            ) {
                OutlinedButton(onClick = onWatchClick) { Text("Configurer la montre") }
            }
            Button(
                onClick = onSyncClick,
                enabled = syncEnabled,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Envoyer à la montre")
            }
            HorizontalDivider()
            SettingsItem("Unité de glycémie", onUnitClick)
            SettingsItem("Batterie", onBatteryClick)
            SettingsItem("À propos", onAboutClick)
        }
    }
}

@Composable
private fun DeviceCard(
    @DrawableRes icon: Int,
    label: String,
    title: String,
    status: String,
    action: @Composable () -> Unit,
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp),
                )
                Column {
                    Text(label, style = MaterialTheme.typography.labelMedium)
                    Text(title, style = MaterialTheme.typography.titleLarge)
                    Text(
                        status,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            action()
        }
    }
}

@Composable
private fun LinkRow(receives: Boolean, label: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_bluetooth_24),
            contentDescription = null,
            tint = if (receives) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
        )
        Text(
            label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (receives) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error,
        )
    }
}

@Composable
private fun SettingsItem(text: String, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(text) },
        trailingContent = { Icon(painterResource(R.drawable.ic_chevron_forward_24), contentDescription = null) },
        modifier = Modifier.clickable(onClick = onClick),
    )
}
