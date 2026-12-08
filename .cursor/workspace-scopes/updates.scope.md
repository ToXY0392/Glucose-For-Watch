# Scope — sandbox/updates

| Field | Value |
|-------|-------|
| **Branch** | `sandbox/updates` |
| **Status** | active (permanent) |
| **Skill** | `glucose-for-watch-updates-scope` |

## Allowed paths

- `gradle/libs.versions.toml`, `gradle/wrapper/**`
- `compileSdk` / `targetSdk` in `mobile/build.gradle.kts`, `wear/build.gradle.kts`
- `.github/workflows/**`, `.github/dependabot.yml`
- third-party skill folders (with `SOURCE.md`), `.cursor/skills/**` (generated)
- `CHANGELOG.md` "Dependencies" line, version numbers in `README*.md`, `CLAUDE.md`, `docs/dev/setup.md`

## Routage

- feature or fix forced by a bump → `fix/` or `chore/deps-*` branch
- docs → `sandbox/documentation` · design → `sandbox/design`

## Verify

```bash
./gradlew :mobile:assembleDebug :wear:assembleDebug test
bash scripts/dev/verify_ci.sh
python3 scripts/dev/sync_skills.py --check && python3 scripts/dev/sync_skills.py --lint
```
