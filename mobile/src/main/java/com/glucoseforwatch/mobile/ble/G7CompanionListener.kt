package com.glucoseforwatch.mobile.ble

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.core.content.IntentCompat
import com.glucoseforwatch.core.model.GlucoseReading
import java.util.UUID

/**
 * Companion mode: the Dexcom app keeps the sensor. Each time it connects (about every 5 min),
 * Android announces the link; for a sensor already bonded to the phone we open our own GATT
 * client on that link and listen to what the sensor sends. We never write to the sensor.
 * Method observed in the open-source xDrip+ project, written here from scratch.
 */
class G7CompanionListener(
    context: Context,
    private val onNewReading: (GlucoseReading) -> Unit,
) {
    private val appContext = context.applicationContext
    private val store = CompanionSensorStore(appContext)
    private var registered = false

    private val receiver =
        object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (intent.action != BluetoothDevice.ACTION_ACL_CONNECTED) return
                val device =
                    IntentCompat.getParcelableExtra(intent, BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                        ?: return
                onDeviceConnected(device)
            }
        }

    fun start() {
        if (registered) return
        ContextCompat.registerReceiver(
            appContext,
            receiver,
            IntentFilter(BluetoothDevice.ACTION_ACL_CONNECTED),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        registered = true
        Log.i(TAG, "listening")
    }

    fun stop() {
        if (!registered) return
        runCatching { appContext.unregisterReceiver(receiver) }
        registered = false
        Log.i(TAG, "stopped")
    }

    @SuppressLint("MissingPermission") // checked by hasConnectPermission
    private fun onDeviceConnected(device: BluetoothDevice) {
        if (!CompanionSensorLink.hasConnectPermission(appContext)) return
        val name = runCatching { device.name }.getOrNull() ?: return
        // Only a sensor the phone already trusts: the bond made by the Dexcom app.
        if (!name.startsWith(SENSOR_PREFIX) || device.bondState != BluetoothDevice.BOND_BONDED) return
        Log.i(TAG, "sensor_link name=$name")
        store.saveSensorSeen(name)
        device.connectGatt(appContext, false, GattListener(name), BluetoothDevice.TRANSPORT_LE)
    }

    @SuppressLint("MissingPermission") // only reached after onDeviceConnected checked the permission
    private inner class GattListener(private val sensorName: String) : BluetoothGattCallback() {
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            when (newState) {
                BluetoothProfile.STATE_CONNECTED -> gatt.discoverServices()
                BluetoothProfile.STATE_DISCONNECTED -> gatt.close()
            }
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            val service = gatt.getService(CGM_SERVICE) ?: return
            // Local routing only: the Dexcom app already switched the notifications on.
            for (uuid in LISTENED) {
                service.getCharacteristic(uuid)?.let { gatt.setCharacteristicNotification(it, true) }
            }
        }

        override fun onCharacteristicChanged(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            value: ByteArray,
        ) = handle(value)

        @Deprecated("Android 12 and older")
        override fun onCharacteristicChanged(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                @Suppress("DEPRECATION")
                characteristic.value?.let(::handle)
            }
        }

        private fun handle(value: ByteArray) {
            val message = G7GlucoseMessage.parse(value) ?: return
            val reading = store.record(sensorName, message, System.currentTimeMillis()) ?: return
            Log.i(TAG, "reading seq=${message.sequence} ageS=${message.ageSeconds}")
            onNewReading(reading)
        }
    }

    private companion object {
        const val TAG = "GFW.G7Companion"
        const val SENSOR_PREFIX = "DXC"
        val CGM_SERVICE: UUID = UUID.fromString("F8083532-849E-531C-C594-30F1F86A4EA5")
        val CONTROL: UUID = UUID.fromString("F8083534-849E-531C-C594-30F1F86A4EA5")
        val BACKFILL: UUID = UUID.fromString("F8083536-849E-531C-C594-30F1F86A4EA5")
        val LISTENED = listOf(CONTROL, BACKFILL)
    }
}
