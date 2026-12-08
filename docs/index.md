# Documentation — Glucose For Watch

Hub for all project documentation. Repository entry: [README.md](../README.md).

## User (sideload)

| Document | Description |
|----------|-------------|
| [guide/user.md](guide/user.md) | Install, daily use, troubleshooting |
| [guide/dexcom.md](guide/dexcom.md) | Dexcom G6/G7, Share API, regions |
| [guide/xdrip.md](guide/xdrip.md) | xDrip+ configuration, integrations, audit and troubleshooting |
| [legal/medical-disclaimer.md](legal/medical-disclaimer.md) | Medical disclaimer |
| [legal/privacy-policy.md](legal/privacy-policy.md) | Privacy policy |
| [legal/publication-checklist.md](legal/publication-checklist.md) | Pre-release legal review |

## Developer

| Document | Description |
|----------|-------------|
| [dev/setup.md](dev/setup.md) | Environment, build, QA scripts, dual IDE (WSL + Studio) |
| [dev/architecture.md](dev/architecture.md) | Modules, sync flow, Data Layer contract |
| [dev/vendor-references.md](dev/vendor-references.md) | Official Dexcom, Wear OS, Android and build documentation links |
| [../CONTRIBUTING.md](../CONTRIBUTING.md) | PR guidelines, sync tests, code style |
| [plan/ACTION-PLAN.md](plan/ACTION-PLAN.md) | Historical implementation plan (v0.5 → v0.6) |
| [plan/DIRECT-SENSOR-MIGRATION.md](plan/DIRECT-SENSOR-MIGRATION.md) | Audit and gated plan for direct G6/G7 collection with Share fallback |
| [plan/UPDATE-SERVICE.md](plan/UPDATE-SERVICE.md) | Update service: `sandbox/updates`, weekly scan and batch for every app and tool update |
| [plan/CREDENTIAL-STORAGE-MIGRATION.md](plan/CREDENTIAL-STORAGE-MIGRATION.md) | Plan: Dexcom credentials off deprecated `EncryptedSharedPreferences`, Keystore AES-GCM |
| [plan/PROGRESS.md](plan/PROGRESS.md) | Block status and scoreboard |
| [plan/STABILITY-GATES.md](plan/STABILITY-GATES.md) | Blocking release criteria |
| [plan/PR-CHECKLIST.md](plan/PR-CHECKLIST.md) | Copy-paste PR checklist |
| [../AGENTS.md](../AGENTS.md) | Agent guide (Claude Code + Cursor) · skills catalogue |
| [plan/GITHUB-SETUP.md](plan/GITHUB-SETUP.md) | GitHub repo + Project configuration plan |
| [plan/GITHUB-IMPORT-ISSUES.md](plan/GITHUB-IMPORT-ISSUES.md) | P0 issues + labels import checklist |
| [plan/GITHUB-PROJECT-UI-GUIDE.md](plan/GITHUB-PROJECT-UI-GUIDE.md) | Project board setup (UI step-by-step) |
| [plan/AUTOMATION-BACKLOG.md](plan/AUTOMATION-BACKLOG.md) | Doc/CI automation backlog (Showkase, previews) |
| [plan/DOC-BACKLOG.md](plan/DOC-BACKLOG.md) | Documentation backlog (living checklist · `@glucose-for-watch-doc-backlog-sync`) |
| [plan/DOCS-BRANCH.md](plan/DOCS-BRANCH.md) | Retired docs-only branch model (historical note) |
| [plan/WORKSPACE.md](plan/WORKSPACE.md) | Branch model: `main`, `develop/integration`, `sandbox/design`, `sandbox/documentation`, `sandbox/updates` · flow · scopes |
| [plan/SKILLS-PLAN.md](plan/SKILLS-PLAN.md) | Agent skills layout (`.claude/skills` + Cursor mirror), invocation policy, optimisation log |

## Design

| Document | Description |
|----------|-------------|
| [assets/glucose-for-watch-architecture.svg](assets/glucose-for-watch-architecture.svg) | Sync flow diagram (source) |
| [design/material-icons.md](design/material-icons.md) | Official Material icons import |
| [design/agp-medical-layer.md](design/agp-medical-layer.md) | AGP medical colors, staleness rule |
| [design/surfaces.md](design/surfaces.md) | Tile, complication, status screen, phone home |

## QA evidence (not a guide)

| Location | Description |
|----------|-------------|
| [qa/incidents/CRASH-REGISTRY.md](qa/incidents/CRASH-REGISTRY.md) | Known phone crashes · root causes · fixes |
| [qa/incidents/](qa/incidents/) | Per-incident reports (open/closed) |
| [qa/soak-runs/](qa/soak-runs/) | Soak test logs |
| [qa/sessions/](qa/sessions/) | Hardware QA sessions |
| [qa/stability-signoff-template.md](qa/stability-signoff-template.md) | Gate G-C sign-off template |

## Release

| Document | Description |
|----------|-------------|
| [../CHANGELOG.md](../CHANGELOG.md) | Version history |
| [plan/V1-RELEASE-READINESS.md](plan/V1-RELEASE-READINESS.md) | v1.0.0 candidate checklist and current release blockers |
