package com.glucoseforwatch.mobile.watch

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import java.net.Inet4Address
import java.net.InetAddress

/** One wireless-debugging service a watch announces on the Wi-Fi (mDNS). */
data class AdbService(val name: String, val host: String, val port: Int)

/** A watch showing "Pair new device": where to pair, then where to connect for the install. */
data class WatchAdbTarget(val name: String, val host: String, val pairPort: Int, val connectPort: Int)

object WatchAdbMatcher {
    /**
     * The pairing service (only announced while the watch shows its code) with the connection
     * service of the same watch: both carry the same name (`adb-<serial>-<id>`) and host.
     */
    fun match(pairing: Collection<AdbService>, connect: Collection<AdbService>): WatchAdbTarget? =
        pairing.firstNotNullOfOrNull { pair ->
            connect
                .firstOrNull { it.name == pair.name && it.host == pair.host }
                ?.let { WatchAdbTarget(pair.name, pair.host, pair.port, it.port) }
        }
}

/**
 * Finds the watch's wireless-debugging services on the Wi-Fi, so nobody has to type an address or
 * a port. Android 17+ needs ACCESS_LOCAL_NETWORK granted first. [onChange] runs on the main thread.
 */
class WatchAdbDiscovery(context: Context, private val onChange: (WatchAdbTarget?) -> Unit) {
    private val appContext = context.applicationContext
    private val nsd = appContext.getSystemService(NsdManager::class.java)
    private val main = Handler(Looper.getMainLooper())
    private val pairing = HashMap<String, AdbService>()
    private val connect = HashMap<String, AdbService>()
    private val discoveries = mutableListOf<NsdManager.DiscoveryListener>()
    private val infoCallbacks = mutableListOf<NsdManager.ServiceInfoCallback>()
    private var running = false

    fun start() {
        stop()
        running = true
        discover(PAIRING_TYPE, pairing)
        discover(CONNECT_TYPE, connect)
    }

    fun stop() {
        running = false
        discoveries.forEach { runCatching { nsd.stopServiceDiscovery(it) } }
        discoveries.clear()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            infoCallbacks.forEach { runCatching { nsd.unregisterServiceInfoCallback(it) } }
        }
        infoCallbacks.clear()
        pairing.clear()
        connect.clear()
    }

    private fun discover(type: String, into: HashMap<String, AdbService>) {
        val listener =
            object : NsdManager.DiscoveryListener {
                override fun onServiceFound(info: NsdServiceInfo) {
                    main.post { if (running) resolve(info, into) }
                }

                override fun onServiceLost(info: NsdServiceInfo) {
                    main.post { if (running && into.remove(info.serviceName) != null) publish() }
                }

                override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) = Unit

                override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) = Unit

                override fun onDiscoveryStarted(serviceType: String) = Unit

                override fun onDiscoveryStopped(serviceType: String) = Unit
            }
        discoveries += listener
        runCatching { nsd.discoverServices(type, NsdManager.PROTOCOL_DNS_SD, listener) }
    }

    private fun resolve(found: NsdServiceInfo, into: HashMap<String, AdbService>) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val callback =
                object : NsdManager.ServiceInfoCallback {
                    override fun onServiceUpdated(info: NsdServiceInfo) {
                        if (running) store(info.serviceName, info.hostAddresses, info.port, into)
                    }

                    override fun onServiceLost() {
                        if (running && into.remove(found.serviceName) != null) publish()
                    }

                    override fun onServiceInfoCallbackRegistrationFailed(errorCode: Int) = Unit

                    override fun onServiceInfoCallbackUnregistered() = Unit
                }
            infoCallbacks += callback
            runCatching { nsd.registerServiceInfoCallback(found, ContextCompat.getMainExecutor(appContext), callback) }
        } else {
            resolveLegacy(found, into, attemptsLeft = 5)
        }
    }

    // Before Android 14 only one resolve runs at a time: retry while the other service resolves.
    @Suppress("DEPRECATION")
    private fun resolveLegacy(found: NsdServiceInfo, into: HashMap<String, AdbService>, attemptsLeft: Int) {
        nsd.resolveService(
            found,
            object : NsdManager.ResolveListener {
                override fun onServiceResolved(info: NsdServiceInfo) {
                    main.post { if (running) store(info.serviceName, info.host?.let(::listOf).orEmpty(), info.port, into) }
                }

                override fun onResolveFailed(info: NsdServiceInfo, errorCode: Int) {
                    if (errorCode == NsdManager.FAILURE_ALREADY_ACTIVE && attemptsLeft > 0) {
                        main.postDelayed({ if (running) resolveLegacy(found, into, attemptsLeft - 1) }, RETRY_MS)
                    }
                }
            },
        )
    }

    private fun store(name: String, addresses: List<InetAddress>, port: Int, into: HashMap<String, AdbService>) {
        val host = (addresses.firstOrNull { it is Inet4Address } ?: addresses.firstOrNull())?.hostAddress ?: return
        if (port <= 0) return
        into[name] = AdbService(name, host, port)
        publish()
    }

    private fun publish() {
        onChange(WatchAdbMatcher.match(pairing.values, connect.values))
    }

    private companion object {
        const val PAIRING_TYPE = "_adb-tls-pairing._tcp"
        const val CONNECT_TYPE = "_adb-tls-connect._tcp"
        const val RETRY_MS = 500L
    }
}
