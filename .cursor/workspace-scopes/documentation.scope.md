# Scope — sandbox/documentation

| Field | Value |
|-------|-------|
| **Branch** | `sandbox/documentation` |
| **Status** | active (permanent) |
| **Skill** | `glucose-for-watch-documentation-scope` |

## Allowed paths

- `docs/plan/**`, `docs/dev/**`, `docs/guide/**`, `docs/legal/**`, `docs/index.md`
- `AGENTS.md`, `CONTRIBUTING.md`, `CHANGELOG.md`, `README.md`, `SECURITY.md`
- `.claude/skills/**` (canonical skills; `.cursor/skills/**` is the generated mirror), `.cursor/rules/**`, `.cursor/workspace-scopes/**`

## Routage

- `design/**`, `docs/design/**` → `sandbox/design`
- `docs/qa/**`, `scripts/qa/**` → short-lived `qa/` branch
- app code → short-lived `feat/bloc-*` branch

## Verify

```bash
python3 scripts/dev/check_docs_links.py
```
