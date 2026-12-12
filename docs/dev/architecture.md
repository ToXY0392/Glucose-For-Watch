# Architecture

Glucose For Watch receives Dexcom G7 readings on the phone over Bluetooth (companion mode, optional Dexcom Share fallback) and syncs them to a Wear OS companion via the Wear Data Layer.

![Sync architecture](../assets/glucose-for-watch-architecture.png)

> Source (editable): [glucose-for-watch-architecture.svg](../assets/glucose-for-watch-architecture.svg) — regenerate PNG: `.\scripts\assets\export-architecture-diagram.ps1`

## Modules

| Module | Role |
|--------|------|
| `:mobile` | Phone UI, Dexcom fetch, sync orchestration |
| `:wear` | Cache, tile, complication, Data Layer listener, ack |
| `:core:model` | `GlucoseReading`, `SyncStatus` |
| `:core:datalayer-contract` | Wear Data Layer paths and keys |
| `:feature:sync` | `GlucoseSyncEngine`, publishers, policies |
| `:feature:dexcom-share` | Dexcom Share HTTP client |
| `:feature:watch-install` | Embedded Wear APK install support (debug) |

Phone and Wear release metadata (`gfwVersionName`, `gfwVersionCode`) is defined once in root `gradle.properties` and consumed by both application modules.

The modules have distinct source namespaces (`com.glucoseforwatch.mobile` and
`com.glucoseforwatch.wear`), but both APKs currently use the application ID
`com.glucoseforwatch.mobile`. Install the phone APK on the phone and the Wear
APK on the watch; they are not two installable packages for the same device.

## Sync flow

1. Phone gets the latest reading from the **Dexcom G7 over Bluetooth** (`G7CompanionListener`, companion mode); `FallbackGlucoseSource` uses **Dexcom Share** only when an account is configured and no fresh sensor reading exists
2. `GlucoseSyncEngine` decides whether to push
3. `WearSyncPublisher` writes `/glucose/latest` via Data Layer (`setUrgent()`)
4. Watch `WearDataLayerListenerService` saves `GlucoseCache`, refreshes tile/complication
5. Watch sends ack on `/glucose/watch/ack`
6. Phone records ack in `PhoneSyncStateStore`

### Key classes

**Phone:** `ActiveGlucoseSyncController`, `ActiveGlucoseSyncService`, `BackgroundSyncFallback`, `PhoneGlucoseSyncEngine`, `GlucoseSyncEngine`, `WearSyncPublisher`, `PhoneWearRefreshRequestService`, `PhoneSyncStateStore`

**Watch:** `WearDataLayerListenerService`, `GlucoseCache`, `GlucoseTileServiceV2`, `GlucoseComplicationServiceV2`, `GlucoseRefreshActivity`

### Scheduler ownership (B.3)

All periodic sync scheduling goes through **`ActiveGlucoseSyncController`** — the single entry point for starting/stopping sync on the phone.

| Trigger | Handler |
|---------|---------|
| Boot / app open / Dexcom connect | `ActiveGlucoseSyncController.start()` |
| Dexcom disconnect / user stop | `ActiveGlucoseSyncController.stop()` |
| Manual sync (home button, watch tile) | `ActiveGlucoseSyncController.syncNow()` |
| Foreground service tick | `ActiveGlucoseSyncService` → engine poll |
| FGS refused (background quota) | `BackgroundSyncFallback` (WorkManager + alarm) |

`PhoneAutoSyncScheduler` is **not** called directly from activities or receivers anymore — duplicate FGS starts were removed in Bloc X.

### Poll intervals

| Mode | Interval |
|------|----------|
| After a reading | Wait until the next reading is due: reading time + 5 min + 15 s (`GlucosePollScheduler`) |
| Reading overdue | 45 s (normal) or 120 s (low battery / `syncLimited`) until Dexcom publishes it |
| Consecutive sync failures | Exponential backoff from 15 s, capped at 5 min |
| Alarm fallback | 90 s; 5 min watchdog while the foreground service runs |

### Manual refresh

| Source | Mechanism |
|--------|-----------|
| Phone Sync button | One `PhoneGlucoseSyncEngine` pass, serialized with the service loop |
| Watch tile Sync | `GlucoseRefreshActivity` → message `/glucose/refresh/request` |

### Offline behavior

- Phone keeps fetching Dexcom regardless of watch connectivity
- Push fails silently when no connected nodes
- One staleness rule everywhere (`GlucoseFreshness`): a reading older than
  15 min is stale on the Dexcom fetch, the Wear cache, the tile, the
  complication and the watch app
- `PendingPushQueue` flushes on reconnect; WorkManager catch-up as fallback
- Unacked delivery: repush at 10/30/60/120 s (normal) or 20/45/90 s
  (degraded), outside the sync lock so a watch refresh never waits behind it
- With Bluetooth permission the service runs as `connectedDevice` (no time cap, the
  sensor is worn all day). Without it (Dexcom Share only) it runs as `dataSync`:
  Android 15+ stops it after 6 h per 24 h; active sync stays enabled and the
  alarm + WorkManager fallback takes over
- Interrupted-sync notification appears after 3 consecutive failures;
  Dexcom-auth notification appears after 2 consecutive authentication failures

### Dexcom Share authentication

The phone stores the user's Dexcom Share login details and region in encrypted
preferences. `US` uses `share2.dexcom.com`; `OUS` uses
`shareous1.dexcom.com`. A cached session is renewed once automatically when
Dexcom reports it expired. All Dexcom calls share one HTTP client and are
cancelled with the calling coroutine, so the 12 s fetch deadline is enforced.

## Data Layer contract

Source: `core/datalayer-contract/.../GlucoseDataLayerContract.kt`

### Paths

| Path | Direction | Purpose |
|------|-----------|---------|
| `/glucose/latest` | Phone → Watch | Latest glucose payload |
| `/glucose/refresh/request` | Watch → Phone | Manual refresh trigger |
| `/glucose/refresh/status` | Phone → Watch | Refresh progress |
| `/glucose/watch/ack` | Watch → Phone | Delivery confirmation |
| `/watch/status` | Watch → Phone | Battery, low-power, sync-limited |

### `/glucose/latest` keys

| Key | Type | Description |
|-----|------|-------------|
| `value_mg_dl` | int | Glucose value |
| `trend` | string | Normalized trend token |
| `delta` | int | Delta from previous |
| `timestamp_epoch_ms` | long | Reading timestamp |
| `sequence_id` | long | Monotonic push sequence |
| `stale` | boolean | Reading older than 15 min when fetched (`GlucoseFreshness`) |
| `displayUnit` | string | `MG_DL` or `MMOL_L` — display unit for tile/complication text (internal value stays mg/dL) |

### Ack keys

`sequence_id`, `received_at_epoch_ms` — phone compares `lastPushSequenceId` vs `lastAckSequenceId`.

## UI layers

| Layer | Standard | Scope |
|-------|----------|-------|
| Medical (glucose values) | AGP / TIR colors | Tile, complication, phone hero |
| Chrome | `wg7_*` / `gfw_*` resources, Compose color schemes | Backgrounds, buttons, navigation |

Spec: [design/agp-medical-layer.md](../design/agp-medical-layer.md)

## Design decisions

1. Dexcom Share HTTP (follower flow), not OAuth v3
2. Ack-based delivery verification
3. Foreground sync service for reliable polling
4. Embedded wear APK in debug mobile build
5. Protolayout tiles (Material Tiles 1.5 target)

## Verification

```powershell
.\gradlew.bat :mobile:assembleDebug :wear:assembleDebug
.\gradlew.bat installGlucoseForWatchDebug
```

- Phone and watch values match
- `lastAckSequenceId == lastPushSequenceId`
- Stale flag clears for fresh data (< 15 min) on phone, tile and complication
