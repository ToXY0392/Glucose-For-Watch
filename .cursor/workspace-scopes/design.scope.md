# Scope — sandbox/design

| Field | Value |
|-------|-------|
| **Branch** | `sandbox/design` |
| **Status** | active (permanent) |
| **Skill** | `glucose-for-watch-design-scope` |

## Allowed paths

- `design/**` (mockup export in `design/mockup/`)
- `docs/design/**`

## Routage

- other docs → `sandbox/documentation`
- app code → short-lived `feat/bloc-*` branch

## Verify

```bash
python3 scripts/dev/check_docs_links.py
```
