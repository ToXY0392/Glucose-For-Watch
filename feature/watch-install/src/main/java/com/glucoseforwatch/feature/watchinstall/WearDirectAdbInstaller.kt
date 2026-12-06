package com.glucoseforwatch.feature.watchinstall

import com.flyfishxu.kadb.Kadb
import java.io.File

/** Wireless ADB pair + install using the bundled wear APK over Wi-Fi. */
object WearDirectAdbInstaller {
    suspend fun pair(host: String, pairPort: Int, pairingCode: String) {
        Kadb.pair(host, pairPort, pairingCode)
    }

    suspend fun installApk(host: String, adbPort: Int, apkFile: File) {
        Kadb.create(host, adbPort).use { kadb ->
            kadb.install(apkFile)
        }
        disableWirelessDebugging(host, adbPort)
    }

    /**
     * Turns wireless debugging off on the watch once the app is in, so it does not stay open on the
     * Wi-Fi. It drops the connection, hence its own connection, last; a failure only leaves it on.
     */
    private suspend fun disableWirelessDebugging(host: String, adbPort: Int) {
        runCatching {
            Kadb.create(host, adbPort).use { kadb -> kadb.shell(DISABLE_WIRELESS_DEBUGGING) }
        }
    }

    private const val DISABLE_WIRELESS_DEBUGGING = "settings put global adb_wifi_enabled 0"
}
