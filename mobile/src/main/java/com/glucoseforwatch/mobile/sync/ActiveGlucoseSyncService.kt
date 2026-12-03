package com.glucoseforwatch.mobile.sync

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import android.util.Log
import androidx.core.app.ServiceCompat
import com.glucoseforwatch.core.model.GlucoseReading
import com.glucoseforwatch.feature.sync.GlucosePollScheduler
import com.glucoseforwatch.feature.sync.SyncExecutionResult
import com.glucoseforwatch.mobile.BuildConfig
import com.glucoseforwatch.mobile.ble.G7CompanionListener
import com.glucoseforwatch.mobile.notifications.NotificationHelper
import com.glucoseforwatch.mobile.settings.AppSettingsStore
import com.glucoseforwatch.mobile.watch.WatchSyncHealthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeout
import kotlin.math.min

/**
 * Foreground service polling the glucose source (Dexcom Share in release, the Bluetooth sensor in
 * debug) and pushing readings to the watch.
 * Failed passes retry silently with exponential backoff before the failure
 * policy surfaces a notification.
 */
class ActiveGlucoseSyncService : Service() {
    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(serviceJob + Dispatchers.IO)
    private val syncMutex = Mutex()
    private var loopJob: Job? = null
    private var immediateSyncJob: Job? = null
    private var repairJob: Job? = null
    private var foregroundActive = false
    private var consecutiveSyncFailures = 0
    private lateinit var reconnectDetector: WatchReconnectDetector
    private var sensorListener: G7CompanionListener? = null

    override fun onCreate() {
        super.onCreate()
        reconnectDetector = WatchReconnectDetector(this)
        foregroundActive = promoteToForeground()
        if (!foregroundActive) {
            BackgroundSyncFallback.activate(this)
        }
        // Debug reads the real sensor in companion mode: a new reading is pushed at once.
        if (BuildConfig.DEBUG && foregroundActive) {
            sensorListener =
                G7CompanionListener(this) {
                    serviceScope.launch { runSyncPass(triggeredFromWatch = false, forcePushCurrentReading = false) }
                }.also { it.start() }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        isRunning = true
        if (!foregroundActive) {
            stopSelf()
            return START_NOT_STICKY
        }
        when (intent?.action ?: ACTION_START) {
            ACTION_START -> {
                Log.i(TAG, "service_action_start")
                AppSettingsStore(this).setActiveSyncEnabled(true)
                if (startLoop()) {
                    requestImmediateSync()
                }
            }

            ACTION_SYNC_NOW -> {
                Log.i(TAG, "service_action_sync_now")
                startLoop()
                requestImmediateSync()
            }

            ACTION_STOP -> {
                Log.i(TAG, "service_action_stop")
                stopActiveSync()
                return START_NOT_STICKY
            }
        }

        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        sensorListener?.stop()
        loopJob?.cancel()
        immediateSyncJob?.cancel()
        repairJob?.cancel()
        serviceJob.cancel()
        isRunning = false
        PhoneSyncStateStore(this).recordActiveServiceState("stopped")
        if (AppSettingsStore(this).isActiveSyncEnabled() && hasGlucoseSource()) {
            PhoneAutoSyncScheduler.schedule(this, delayMs = FALLBACK_RESTART_MS)
        }
        super.onDestroy()
    }

    /**
     * Android 15+ caps dataSync services at 6 h per 24 h. Stop as required, but keep the user's
     * active-sync choice: onDestroy schedules the alarm, which falls back to WorkManager while
     * the system refuses a new foreground start.
     */
    override fun onTimeout(startId: Int, fgsType: Int) {
        super.onTimeout(startId, fgsType)
        Log.w(TAG, "fgs_timeout startId=$startId fgsType=$fgsType stopping_keep_enabled")
        stopActiveSync(keepEnabled = true)
    }

    private fun startLoop(): Boolean {
        if (loopJob?.isActive == true) return false
        PhoneSyncStateStore(this).recordActiveServiceState("running")
        loopJob = serviceScope.launch {
            while (isActive) {
                runSyncPass(triggeredFromWatch = false, forcePushCurrentReading = false)
                delay(nextPollIntervalMs())
            }
        }
        return true
    }

    private fun requestImmediateSync() {
        immediateSyncJob?.cancel()
        immediateSyncJob = serviceScope.launch {
            runSyncPass(triggeredFromWatch = false, forcePushCurrentReading = true)
        }
    }

    private suspend fun runSyncPass(
        triggeredFromWatch: Boolean,
        forcePushCurrentReading: Boolean,
    ) {
        syncMutex.withLock {
            if (!hasGlucoseSource()) {
                stopActiveSync()
                return
            }

            reconnectDetector.onBeforeSyncPass {
                flushPendingOnReconnect()
            }

            PhoneSyncStateStore(this).recordActiveServiceState("syncing")
            val result = PhoneGlucoseSyncEngine(this).run(
                triggeredFromWatch = triggeredFromWatch,
                forcePushCurrentReading = forcePushCurrentReading,
            )
            consecutiveSyncFailures =
                if (result is SyncExecutionResult.Failure) consecutiveSyncFailures + 1 else 0
            Log.i(
                TAG,
                "sync_pass_result triggeredFromWatch=$triggeredFromWatch forcePush=$forcePushCurrentReading result=${result::class.simpleName}",
            )
            PhoneSyncStateStore(this).recordActiveServiceState("running")
        }
        scheduleUnackedRepair()
    }

    /** Re-push loop runs outside [syncMutex] so a watch refresh never waits behind its delays. */
    private fun scheduleUnackedRepair() {
        repairJob?.cancel()
        repairJob = serviceScope.launch { repairUnackedDelivery() }
    }

    private suspend fun flushPendingOnReconnect() {
        if (!PendingPushQueue(this).hasPending()) return
        Log.i(TAG, "reconnect_flush")
        PendingPushFlusher.flush(this)
    }

    private suspend fun repairUnackedDelivery() {
        val delays =
            if (isWatchInDegradedBatteryMode()) {
                longArrayOf(20_000L, 45_000L, 90_000L)
            } else {
                longArrayOf(10_000L, 30_000L, 60_000L, 120_000L)
            }
        for (delayMs in delays) {
            val state = PhoneSyncStateStore(this).load()
            if (state.lastPushSequenceId <= 0L || state.lastAckSequenceId == state.lastPushSequenceId) {
                return
            }

            delay(delayMs)
            val delayedState = PhoneSyncStateStore(this).load()
            if (delayedState.lastAckSequenceId == delayedState.lastPushSequenceId) return

            val reading = delayedState.toLastPushedReading() ?: return
            val nextRepushCount = delayedState.unackedRepushCount + 1
            val sequenceId = PhoneSyncStateStore(this).nextSequenceId()
            val pushed = try {
                withTimeout(WEAR_PUSH_TIMEOUT_MS) {
                    PhoneWearSyncService(this@ActiveGlucoseSyncService).pushLatest(reading, sequenceId)
                }
            } catch (e: TimeoutCancellationException) {
                // A push deadline is recoverable; cancellation of the service is not.
                if (!currentCoroutineContext().isActive) throw e
                PhoneSyncStateStore(this).recordPushFailure(e.message.orEmpty())
                Log.w(TAG, "repush_failed error=${e.message}", e)
                false
            } catch (e: CancellationException) {
                throw e
            } catch (error: Throwable) {
                PhoneSyncStateStore(this).recordPushFailure(error.message.orEmpty())
                Log.w(TAG, "repush_failed error=${error.message}", error)
                false
            }
            if (!pushed) {
                PhoneSyncStateStore(this).recordWearPushUndelivered()
                Log.w(TAG, "repush_skipped push_unavailable repushCount=$nextRepushCount")
                continue
            }
            PhoneSyncStateStore(this).recordPushSuccess(
                timestampEpochMs = reading.timestampEpochMs,
                sequenceId = sequenceId,
                valueMgDl = reading.valueMgDl,
                trend = reading.trend,
                deltaMgDl = reading.deltaMgDl,
                stale = reading.stale,
            )
            PhoneSyncStateStore(this).recordRepushAttempt(nextRepushCount)
            Log.i(
                TAG,
                "repush_success sequenceId=$sequenceId repushCount=$nextRepushCount readingTs=${reading.timestampEpochMs}",
            )
        }
    }

    private fun nextPollIntervalMs(): Long {
        if (consecutiveSyncFailures > 0) {
            val exponent = (consecutiveSyncFailures - 1).coerceAtMost(MAX_RETRY_BACKOFF_EXPONENT)
            return min(SYNC_RETRY_MAX_INTERVAL_MS, SYNC_RETRY_BASE_INTERVAL_MS * (1L shl exponent))
        }

        val health = WatchSyncHealthRepository(this).load()
        val overdueIntervalMs = WatchBatteryPolicy.pollIntervalMs(health)
        if (overdueIntervalMs == WatchBatteryPolicy.POLL_INTERVAL_DEGRADED_MS) {
            Log.i(TAG, "poll_interval_degraded intervalMs=$POLL_INTERVAL_DEGRADED_MS")
        }
        return GlucosePollScheduler.nextDelayMs(
            nowEpochMs = System.currentTimeMillis(),
            lastReadingTimestampEpochMs = PhoneSyncStateStore(this).load().lastFetchedReadingTimestampEpochMs,
            overdueIntervalMs = overdueIntervalMs,
        )
    }

    /** Release reads Dexcom Share only; debug reads the Bluetooth sensor and needs no account. */
    private fun hasGlucoseSource(): Boolean =
        BuildConfig.DEBUG || AppSettingsStore(this).loadDexcomSettings().isConfigured()

    private fun isWatchInDegradedBatteryMode(): Boolean {
        val health = WatchSyncHealthRepository(this).load()
        return WatchBatteryPolicy.isDegraded(health)
    }

    private fun PhoneSyncStateSnapshot.toLastPushedReading(): GlucoseReading? {
        val value = lastPushedValueMgDl ?: return null
        if (lastPushedReadingTimestampEpochMs <= 0L) return null
        return GlucoseReading(
            valueMgDl = value,
            trend = lastPushedTrend,
            deltaMgDl = lastPushedDeltaMgDl,
            timestampEpochMs = lastPushedReadingTimestampEpochMs,
            stale = lastPushedStale,
        )
    }

    private fun promoteToForeground(): Boolean {
        return ActiveGlucoseSyncForegroundGate.promote {
            PhoneSyncStateStore(this).recordActiveServiceState("starting")
            ServiceCompat.startForeground(
                this,
                NotificationHelper.ID_ACTIVE_SYNC,
                NotificationHelper(this).buildActiveSyncNotification(),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
            )
            PhoneSyncStateStore(this).recordActiveServiceState("running")
        }
    }

    private fun stopActiveSync(keepEnabled: Boolean = false) {
        if (!keepEnabled) {
            AppSettingsStore(this).setActiveSyncEnabled(false)
        }
        PhoneSyncStateStore(this).recordActiveServiceState("stopped")
        sensorListener?.stop()
        loopJob?.cancel()
        immediateSyncJob?.cancel()
        repairJob?.cancel()
        if (foregroundActive) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        }
        stopSelf()
    }

    companion object {
        private const val TAG = "WG7.ActiveSyncService"
        private const val ACTION_START = "com.glucoseforwatch.mobile.sync.action.START_ACTIVE_SYNC"
        private const val ACTION_SYNC_NOW = "com.glucoseforwatch.mobile.sync.action.SYNC_NOW"
        private const val ACTION_STOP = "com.glucoseforwatch.mobile.sync.action.STOP_ACTIVE_SYNC"
        private const val POLL_INTERVAL_DEGRADED_MS = WatchBatteryPolicy.POLL_INTERVAL_DEGRADED_MS
        private const val FALLBACK_RESTART_MS = 30_000L
        private const val WEAR_PUSH_TIMEOUT_MS = 8_000L
        private const val SYNC_RETRY_BASE_INTERVAL_MS = 15_000L
        private const val SYNC_RETRY_MAX_INTERVAL_MS = 5 * 60_000L
        private const val MAX_RETRY_BACKOFF_EXPONENT = 10

        /** True while the FGS instance is started; used to skip redundant WorkManager sync. */
        @Volatile
        var isRunning: Boolean = false

        fun startIntent(context: Context): Intent =
            Intent(context, ActiveGlucoseSyncService::class.java).setAction(ACTION_START)

        fun syncNowIntent(context: Context): Intent =
            Intent(context, ActiveGlucoseSyncService::class.java).setAction(ACTION_SYNC_NOW)

        fun stopIntent(context: Context): Intent =
            Intent(context, ActiveGlucoseSyncService::class.java).setAction(ACTION_STOP)
    }
}
