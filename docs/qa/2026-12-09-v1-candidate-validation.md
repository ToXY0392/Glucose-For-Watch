# v1.0.0 candidate — device validation (2026-12-09)

Redacted record: no glucose values, account data or device serials.

## Candidate

| Item | Value |
|------|-------|
| Version | 1.0.0 (code 26), phone and watch |
| Build | release (R8), from `develop/integration` after #257 |
| Signing | ToXY release key (`CN=ToXY, O=ToXY`), same certificate on phone and watch APKs |
| Phone | Pixel 8a, Android 17 (API 37.1) |
| Watch | Pixel Watch 2, Wear OS |

## Checks

| Check | Result |
|-------|--------|
| Fresh install (uninstall both, install phone APK only) | PASS |
| First launch: terms, privacy policy, medical warning, sensor, watch install from the phone | PASS |
| Watch app installed by the phone carries the ToXY certificate | PASS (`apksigner`) |
| Phone → watch sync (sensor over Bluetooth) | PASS |
| Complication tap → sync + vibration | PASS after removing and re-adding the complication (see note) |
| Dexcom Share sign-in, stored encrypted (C1), read back after a cold restart | PASS |
| Back on home keeps the app alive (no splash on reopen) | PASS |
| Settings close button, Dexcom fields readable in dark mode | PASS |
| BLE stability, 30-minute run on Android 17 | PASS ([2026-12-08 run](soak-runs/2026-12-08_2328-C6-BLE-soak.md)) |

**Note:** after an uninstall and reinstall the watch face keeps a preview of the complication that is no longer active, so taps do nothing until it is removed and added again. Documented in the in-app notice and the [user guide](../guide/user.md).
