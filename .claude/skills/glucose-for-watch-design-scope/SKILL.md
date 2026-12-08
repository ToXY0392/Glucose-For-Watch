---
name: glucose-for-watch-design-scope
description: Path scope for design work in Glucose For Watch: the mockup export in design/ and the design rules in docs/design. Use when on sandbox/design, when saving the mockup at the end of a design session, or when a change touches design/ or docs/design/.
---

# Glucose For Watch — design scope

Branch: **`sandbox/design`** (permanent) · PR target: **`develop/integration`**

Read [.cursor/workspace-scopes/design.scope.md](../../../.cursor/workspace-scopes/design.scope.md).

## Allowed

- `design/**` (mockup export in `design/mockup/`)
- `docs/design/**`

## Forbidden

- App code (`mobile/`, `wear/`, `feature/`, `core/`): the mockup is ported to the app on a `feat/bloc-*` branch.

## End-of-session mockup save

1. Export the current mockup files to `design/mockup/` on `sandbox/design` (replace the previous export).
2. Commit `design: <screens changed>` and push `sandbox/design`.
3. PR to `develop/integration`.

Before commit: `glucose-for-watch-repo-hygiene` · `python3 scripts/dev/check_docs_links.py` when `docs/design/` changed.
