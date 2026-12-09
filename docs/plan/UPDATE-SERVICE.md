# Update service

> **Status: in place (2026-12-08).** Branch `sandbox/updates`, Dependabot target, patch auto-merge, Monday scan. Skill: `glucose-for-watch-updates-scope`.

One place where **every** update of the app and its tools arrives, is checked, and leaves as a single, tested batch towards `develop/integration`. Before it, updates arrived scattered: Dependabot PRs straight on `develop/integration`, manual toolchain bumps, pinned agent skills updated by hand.

## What it covers

| Family | Examples | Source of truth | Watched by |
|--------|----------|-----------------|-------|
| Libraries and plugins | AndroidX, Compose BOM, Wear, OkHttp, kadb, Guava | [gradle/libs.versions.toml](../../gradle/libs.versions.toml) | Dependabot, weekly |
| Toolchain | Kotlin, KSP, AGP | `libs.versions.toml` (`kotlin-toolchain` group) | Dependabot + `glucose-for-watch-dependency-advisor` |
| Build system | Gradle wrapper | `gradle/wrapper/gradle-wrapper.properties` | weekly scan |
| Android platform | `compileSdk` / `targetSdk`, build tools | `mobile/` and `wear/` `build.gradle.kts` | weekly scan |
| JDK | JBR 21 used by Gradle | [dev/setup.md](../dev/setup.md) | weekly scan |
| CI | GitHub Actions versions | `.github/workflows/` | Dependabot, weekly |
| Agent skills (third-party) | android/skills, obra/superpowers | `SOURCE.md` pinned commit in each skill folder | weekly scan |
| Vendors and security | Dexcom Share behaviour, CVEs, Play policy | `glucose-for-watch-vendor-security-watch` | on demand |

## Infrastructure

```text
Dependabot (gradle, github-actions) ──┐
weekly "update scan" workflow ────────┼──→ sandbox/updates ──weekly batch PR──→ develop/integration ──release/…──→ main
manual bumps (advisor, skills) ───────┘        │
                                               └── CI: build + all unit tests + lints on every push
```

1. **Branch `sandbox/updates`** (fifth permanent branch, same prefix as the other lanes). Brought up to date from `develop/integration` after each merge, like the other sandboxes.
2. **Dependabot** ([dependabot.yml](../../.github/dependabot.yml)) `target-branch: sandbox/updates` for both ecosystems; groups kept (`test`, `kotlin-toolchain`, `androidx`). Dependabot reads this file from `main`.
3. **CI and patch auto-merge** ([updates-sandbox.yml](../../.github/workflows/updates-sandbox.yml)): every PR into `sandbox/updates` runs the full [CI](../../.github/workflows/ci.yml) (called as a reusable workflow). When CI passes and the PR is a Dependabot **patch** (`dependabot/fetch-metadata`, highest change of a group), the job merges it. Minor and major updates wait for triage (`glucose-for-watch-dependabot-triage`). No repository setting is needed: the job merges directly.
4. **Weekly update scan** ([updates-weekly.yml](../../.github/workflows/updates-weekly.yml), Monday 09:00 UTC, also `workflow_dispatch`) runs [update_scan.sh](../../scripts/dev/update_scan.sh) and opens one issue `[updates] week N`:
   - Gradle wrapper vs the current Gradle release;
   - `compileSdk` vs the newest **stable** Android platform, newest stable build tools;
   - newest JBR 21 release;
   - for each third-party skill, files changed upstream under its folder since the `SOURCE.md` pin;
   - how far `sandbox/updates` is ahead of `develop/integration`, with the link that opens the batch PR.

   The scan only reports; it never edits. Run it locally with `bash scripts/dev/update_scan.sh`.
5. **Weekly batch PR** `chore(updates): week N` from `sandbox/updates` to `develop/integration`, opened from the issue link by the agent or the owner (a PR opened by the Actions token would not run CI). Majors and toolchain jumps stay out of the batch and get their own `chore/deps-*` PR after `glucose-for-watch-dependency-advisor`.
6. **Copilot triage (optional, weekly)**: [copilot_weekly_updates.ps1](../../scripts/dev/copilot_weekly_updates.ps1) collects the open PRs into `sandbox/updates` and the latest scan issue with `gh`, then asks GitHub Copilot CLI (owner's included quota) for a triage report in `build/copilot/`. Copilot gets no shell and no write tool. When `sandbox/updates` holds changes and no batch PR is open, the script (owner's `gh` login, so CI runs) opens `chore(updates): week N` to `develop/integration` with the report as body and a banner: ⚠️ important (major, toolchain or pre-release) or ✅ routine. The owner reviews and merges; nothing merges on its own. Scheduled locally every Monday 11:00 (Windows task `GlucoseForWatch-CopilotWeekly`, PC on and session open). Needs `npm install -g @github/copilot` and `copilot /login`.
7. **Agent side**: `glucose-for-watch-updates-scope` locks the branch to update files; `glucose-for-watch-maintenance-run full` (advisor + compat matrix, doc drift, vendor/security changelog) runs before a batch.

## Rules

- No feature or design work on `sandbox/updates`; one concern per commit.
- Every batch passes: `:mobile:assembleDebug :wear:assembleDebug test`, `scripts/dev/verify_ci.sh`, skills `--check` / `--lint`, docs links.
- `CHANGELOG.md` gets one "Dependencies" line per batch.
- No install on devices without an explicit request (soak rule unchanged).

## Decisions (owner, 2026-12-08)

1. Batch cadence: **every week**.
2. Scope: **tools only**; no user-side "new version available" notice in the apps.
3. Dependabot **patch** updates merge into `sandbox/updates` on their own when CI is green; everything else by hand.
