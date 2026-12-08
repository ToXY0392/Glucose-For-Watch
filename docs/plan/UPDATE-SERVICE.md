# Update service — design proposal

> **Status: proposal (2026-12-08), not built yet.** Needs the owner's go-ahead before the branch, workflow or config below are created.

One place where **every** update of the app and its tools arrives, is checked, and leaves as a single, tested batch towards `develop/integration`. Today updates arrive scattered: Dependabot PRs straight on `develop/integration`, manual toolchain bumps, pinned agent skills updated by hand.

## What it covers

| Family | Examples | Source of truth | Today |
|--------|----------|-----------------|-------|
| Libraries and plugins | AndroidX, Compose BOM, Wear, OkHttp, kadb, Guava | [gradle/libs.versions.toml](../../gradle/libs.versions.toml) | Dependabot, weekly |
| Toolchain | Kotlin, KSP, AGP | `libs.versions.toml` (`kotlin-toolchain` group) | Dependabot + `glucose-for-watch-dependency-advisor` |
| Build system | Gradle wrapper | `gradle/wrapper/gradle-wrapper.properties` | manual |
| Android platform | `compileSdk` / `targetSdk`, build tools | `mobile/` and `wear/` `build.gradle.kts` | manual |
| JDK | JBR 21 used by Gradle | [dev/setup.md](../dev/setup.md) | manual |
| CI | GitHub Actions versions | `.github/workflows/` | Dependabot, weekly |
| Agent skills (third-party) | android/skills, obra/superpowers | `SOURCE.md` pinned commit in each skill folder | manual |
| Vendors and security | Dexcom Share behaviour, CVEs, Play policy | `glucose-for-watch-vendor-security-watch` | on demand |

## Infrastructure

```text
Dependabot (gradle, github-actions) ──┐
weekly "update scan" workflow ────────┼──→ sandbox/updates ──weekly batch PR──→ develop/integration ──release/…──→ main
manual bumps (advisor, skills) ───────┘        │
                                               └── CI: build + all unit tests + lints on every push
```

1. **Branch `sandbox/updates`** (fifth permanent branch, same prefix as the other lanes). Brought up to date from `develop/integration` after each merge, like the other sandboxes.
2. **Dependabot** `target-branch: sandbox/updates` for both ecosystems; existing groups kept (`test`, `kotlin-toolchain`, `androidx`). Its PRs merge into the sandbox once CI is green, not into `develop/integration`.
3. **Weekly update scan** (new scheduled workflow, Monday, next to `doc-drift-weekly.yml`): reports what Dependabot cannot see and opens one issue `[updates] week N` with a checklist:
   - newer Gradle wrapper release;
   - newer stable Android API level / build tools;
   - newer JBR 21 build;
   - upstream commits newer than the `SOURCE.md` pin of each third-party skill.

   The scan only reports; it never edits.
4. **Weekly batch PR** `chore(updates): week N` from `sandbox/updates` to `develop/integration`, body listing every bump with its source. Majors and toolchain jumps stay out of the batch and get their own `chore/deps-*` PR after `glucose-for-watch-dependency-advisor`.
5. **Agent side**: `glucose-for-watch-maintenance-run full` runs on the sandbox (advisor + compat matrix, doc drift, vendor/security changelog); a new `glucose-for-watch-updates-scope` skill locks the branch to update files only (`libs.versions.toml`, wrapper, SDK levels, workflows, third-party skill folders + `sync_skills.py`).

## Rules

- No feature or design work on `sandbox/updates`; one concern per commit.
- Every batch passes: `:mobile:assembleDebug :wear:assembleDebug test`, `scripts/dev/verify_ci.sh`, skills `--check` / `--lint`, docs links.
- `CHANGELOG.md` gets one "Dependencies" line per batch.
- No install on devices without an explicit request (soak rule unchanged).

## Open decisions

1. Batch cadence: weekly, or only before a release?
2. Should the service also cover **user-side** updates (telling the phone and watch apps a newer APK exists), or only the developer toolchain?
3. Auto-merge of Dependabot patch updates into the sandbox when CI is green, or always by hand?
