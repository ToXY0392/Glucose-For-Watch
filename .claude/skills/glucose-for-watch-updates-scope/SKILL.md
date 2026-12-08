---
name: glucose-for-watch-updates-scope
description: Path scope for the update service in Glucose For Watch: dependency, toolchain, SDK, CI action and third-party skill bumps on sandbox/updates, sent to develop/integration in one weekly batch. Use when on sandbox/updates, when handling the weekly "[updates] week N" issue, or when bumping a version.
---

# Glucose For Watch — updates scope

Branch: **`sandbox/updates`** (permanent) · PR target: **`develop/integration`** (weekly batch) · Plan: [UPDATE-SERVICE.md](../../../docs/plan/UPDATE-SERVICE.md)

Read [.cursor/workspace-scopes/updates.scope.md](../../../.cursor/workspace-scopes/updates.scope.md).

## Allowed

- `gradle/libs.versions.toml`, `gradle/wrapper/**`
- `compileSdk` / `targetSdk` lines in `mobile/build.gradle.kts` and `wear/build.gradle.kts`
- `.github/workflows/**` action versions, `.github/dependabot.yml`
- third-party skill folders (those with a `SOURCE.md`) + `.cursor/skills/**` via `sync_skills.py`
- `CHANGELOG.md` "Dependencies" line, version numbers in `README*.md`, `CLAUDE.md`, `docs/dev/setup.md`

## Forbidden

- Feature, design or doc work; app code beyond what a bump forces (that goes on a `fix/` or `chore/deps-*` branch).
- Device installs without an explicit request.

## Weekly cycle

1. Monday: Dependabot PRs land on `sandbox/updates`; patches merge on their own once CI is green ([updates-sandbox.yml](../../../.github/workflows/updates-sandbox.yml)). Triage the rest with `glucose-for-watch-dependabot-triage`.
2. Monday: [updates-weekly.yml](../../../.github/workflows/updates-weekly.yml) opens issue `[updates] week N` (Gradle wrapper, Android SDK, JBR 21, third-party skills, batch state). Bump rows marked **newer** through a PR into `sandbox/updates`, one concern per commit. Majors and toolchain jumps: `glucose-for-watch-dependency-advisor`, own `chore/deps-*` PR to `develop/integration`.
3. Open the batch PR `chore(updates): week N` from the issue link (`sandbox/updates` → `develop/integration`), add one `CHANGELOG.md` "Dependencies" line, merge when CI is green.
4. Bring `sandbox/updates` back to `develop/integration` (re-created if GitHub deleted it on merge):

   ```bash
   git fetch origin
   git push origin origin/develop/integration:refs/heads/sandbox/updates
   ```

Before commit: `glucose-for-watch-repo-hygiene` · skills changed → `python3 scripts/dev/sync_skills.py` then `--lint`.
