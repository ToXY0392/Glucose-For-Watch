---
name: glucose-for-watch-dependabot-triage
description: Triages Dependabot PRs for Glucose For Watch: classifies patch/minor/major/actions-only, keeps one concern per PR and routes toolchain bumps to glucose-for-watch-dependency-advisor. Use when Dependabot opens a PR or when reviewing a dependency upgrade PR.
---

# Glucose For Watch Dependabot Triage

## Config

[.github/dependabot.yml](../../../.github/dependabot.yml) — Gradle + GitHub Actions, weekly, labels `area:infra` + `bloc-s`. PRs target **`sandbox/updates`**: [updates-sandbox.yml](../../../.github/workflows/updates-sandbox.yml) runs CI and merges **patch** updates on its own; triage the rest. The sandbox reaches `develop/integration` in the weekly batch PR (`glucose-for-watch-updates-scope`).

## Rules

1. **One concern per PR** — never merge Dependabot with feature bloc work.
2. **AGP / Gradle / Kotlin major bumps** — invoke `glucose-for-watch-dependency-advisor` first (it also checks the compat matrix).
3. **GitHub Actions bumps** — run `verify_ci.sh` after merge; check workflow breaking changes.
4. **Transitive only** — prefer merge if CI green and no AGP conflict.
5. During **soak C.7** — merge low-risk PRs only if CI green; no local install required for CI-only deps.

## Triage workflow

1. Read Dependabot PR title and release notes link.
2. Classify: **patch** / **minor** / **major** / **actions-only**.
3. Run:
   ```bash
   bash scripts/dev/verify_ci.sh
   ```
4. For major AGP/Gradle: defer until dedicated `chore/deps-*` branch window.
5. Label PR `bloc-s`, milestone none or current patch release.

## Output

| PR | Risk | Recommendation |
|----|------|----------------|
| #N | low/medium/high | merge / defer / needs advisor |
