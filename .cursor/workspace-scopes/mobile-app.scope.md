# Scope — sandbox/mobile-app

| Field | Value |
|-------|-------|
| **Branch** | short-lived `feat/bloc-*` / `fix/bloc-*` (`sandbox/mobile-app` retired 2026-12-08) |
| **Status** | path scope |
| **Skill** | `glucose-for-watch-mobile-app-scope` |

## Allowed paths

- `mobile/**`

## Read-only

- `core/**`
- `feature/sync/**`
- `feature/dexcom-share/**`
- `feature/watch-install/**`

## Forbidden

- `wear/**`
- `.github/**`, root `build.gradle.kts`, `settings.gradle.kts`
- `feature/dexcom-share/**` credential storage changes without explicit review

## Verify

```bash
./gradlew :mobile:assembleDebug :mobile:test
```
