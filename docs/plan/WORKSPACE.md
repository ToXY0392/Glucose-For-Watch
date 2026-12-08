# Branch model — Glucose For Watch

Five permanent branches. Everything goes through **`develop/integration`** before it reaches **`main`**.

## Model

| Branch | Role |
|--------|------|
| **`main`** | Tagged releases; protected. Fed only by `release/…` PRs from `develop/integration` |
| **`develop/integration`** | The hub: daily integration and CI; protected. Every change lands here first |
| [`sandbox/design`](WORKSPACE-design.md) | All design: the mockup (`design/mockup/`) and the design rules (`docs/design/`) |
| [`sandbox/documentation`](WORKSPACE-documentation.md) | All other documentation |
| [`sandbox/updates`](UPDATE-SERVICE.md) | Update service: every library, toolchain, SDK, CI action and third-party skill bump; one batch PR a week |

Short-lived work uses `{feat|fix|chore|docs|test|qa}/bloc-*` from `develop/integration`. Mobile, wear, sync and QA have scope guides but no permanent branch.

Naming: a permanent branch never takes a bare short-lived prefix (`docs`, `feat`…): Git cannot hold `docs` next to `docs/bloc-…`.

## Flow

```text
feat/… fix/… (code + its doc) ──PR──┐
sandbox/documentation ─────────PR──┤
sandbox/updates (weekly batch) ─PR──┤
sandbox/design ────────────────PR──┴─→ develop/integration ──release/… PR──→ main
        ↑                                      │
        └──── brought up to date after each merge
```

1. Start from an up-to-date `develop/integration`.
2. A code PR carries its own doc update, so `develop/integration` is never behind the code.
3. Documentation work happens on `sandbox/documentation`; design work on `sandbox/design`; version bumps on `sandbox/updates` (Dependabot targets it). All three open PRs to `develop/integration`.
4. The mockup is exported to `sandbox/design` (`design/mockup/`) **at the end of each design session**, then sent to `develop/integration` by PR.
5. After each merge into `develop/integration`, bring the three sandboxes up to date (no rebase, no force-push):

   ```bash
   git fetch origin
   git switch sandbox/documentation && git merge --ff-only origin/develop/integration || git merge origin/develop/integration
   git push origin sandbox/documentation
   # same for sandbox/design and sandbox/updates
   ```

6. Release: `release/…` from `develop/integration` → PR to `main` → then fast-forward `develop/integration` to `main`.
7. Run `@glucose-for-watch-sandbox-guard` before editing; pass CI and `@glucose-for-watch-pr-gatekeeper` before merge.
8. Delete short-lived branches after merge. Never delete or force-push the five permanent branches. A sandbox merged by PR may be deleted by GitHub's "delete head branch" setting: re-create it from `develop/integration` (`git push origin origin/develop/integration:refs/heads/sandbox/<name>`).

## GitHub Project

Single board: [Project #1](https://github.com/users/ToXY0392/projects/1) · ritual: `@glucose-for-watch-github-project-sync`

See [GITHUB-SETUP.md](GITHUB-SETUP.md) · [AGENTS.md](../../AGENTS.md)
