---
name: glucose-for-watch-mobile-app-scope
description: Path scope for phone app work in Glucose For Watch: mobile/ only, shared modules read-only, wear forbidden. Use when a change on any branch touches mobile/ only.
---

# Glucose For Watch Mobile App Scope

## Branch

Path scope: applies on a short-lived branch (`feat/`, `fix/`, …) whose changes touch `mobile/` only. `sandbox/mobile-app` was retired on 2026-12-08 — do not recreate it without an explicit decision.

Scope reference: [.cursor/workspace-scopes/mobile-app.scope.md](../../../.cursor/workspace-scopes/mobile-app.scope.md)

## Allowed

- `mobile/**`

## Read-only

- `core/**`, `feature/sync/**`, `feature/dexcom-share/**`, `feature/watch-install/**`

## Forbidden (hard block)

- `wear/**`
- `.github/**`, root Gradle files
- Changes to Dexcom credential storage without explicit user review

## Cross-boundary (B.4, sync)

If `feature/sync/**` must change → stop · use a `feat/bloc-*` branch with `glucose-for-watch-sync-platform-scope`.

## Verify

```bash
./gradlew :mobile:assembleDebug :mobile:test
```

## Security

- `EncryptedSharedPreferences` for Dexcom credentials — never log tokens or secrets
- Run `glucose-for-watch-repo-hygiene` before commit
- [privacy-policy.md](../../../docs/legal/privacy-policy.md)

## Hard constraints (soak)

Do not run `installGlucoseForWatchDebug` / `adb install` during active soak unless user explicitly asks.

## Output

Files touched · test result · sync-critical flag if applicable
