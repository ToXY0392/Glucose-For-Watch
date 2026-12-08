# Scope — sandbox/sync-platform

| Field | Value |
|-------|-------|
| **Branch** | short-lived `feat/bloc-*` / `fix/bloc-*` (no permanent sandbox) |
| **Status** | active (sync-critical) |
| **Skill** | `glucose-for-watch-sync-platform-scope` |

## Allowed paths

- `feature/sync/**`
- `core/datalayer-contract/**`
- `core/model/**`

## Read-only

- `mobile/**/sync/**`, `wear/**` — UI fixes on a separate `feat/bloc-*` or `fix/bloc-*` branch

## Forbidden

- `feature/dexcom-share/**`
- `.github/**`, root Gradle files without explicit review

## Verify

```bash
./gradlew :feature:sync:testDebugUnitTest :core:model:testDebugUnitTest
```
