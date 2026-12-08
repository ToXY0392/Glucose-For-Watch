#!/usr/bin/env bash
# Weekly update scan: what Dependabot cannot see (Gradle wrapper, Android SDK, JBR 21,
# third-party agent skills) and the state of the sandbox/updates batch.
# Prints a Markdown report on stdout. Reports only; never edits the repository.
# Needs: bash, curl, awk, gh (authenticated). Run from the repository root.
set -euo pipefail

repo="${GITHUB_REPOSITORY:-$(gh repo view --json nameWithOwner --jq .nameWithOwner)}"
tmp="$(mktemp)"
trap 'rm -f "$tmp"' EXIT

status() { if [ "$1" = "$2" ]; then echo "up to date"; else echo "**newer: $2**"; fi; }

# Gradle wrapper
gradle_cur="$(sed -n 's#^distributionUrl=.*gradle-\([0-9.]*\)-bin\.zip.*#\1#p' gradle/wrapper/gradle-wrapper.properties)"
gradle_new="$(curl -fsSL https://services.gradle.org/versions/current | grep -o '"version" *: *"[^"]*"' | head -1 | sed 's/.*"\([^"]*\)"$/\1/')"

# Android SDK: stable channel (channel-0) only
curl -fsSL https://dl.google.com/android/repository/repository2-3.xml -o "$tmp"
stable() {
  awk -v want="$1" '
    /<remotePackage /  { match($0, /path="[^"]+"/); p = substr($0, RSTART + 6, RLENGTH - 7) }
    /<channelRef /     { if (index($0, "\"channel-0\"") && index(p, want) == 1) print substr(p, length(want) + 1) }
  ' "$tmp" | grep -E '^[0-9.]+$' | sort -V | tail -1
}
platform_new="$(stable 'platforms;android-')"
build_tools_new="$(stable 'build-tools;')"
mobile_sdk="$(grep -oE 'release\([0-9]+\) \{ minorApiLevel = [0-9]+' mobile/build.gradle.kts | sed -E 's/release\(([0-9]+)\) \{ minorApiLevel = ([0-9]+)/\1.\2/' || true)"
wear_sdk="$(sed -n 's/^ *compileSdk = \([0-9]*\).*/\1/p' wear/build.gradle.kts)"

# JBR 21 (the JDK bundled with Android Studio, used by Gradle locally)
jbr_new="$(gh api 'repos/JetBrains/JetBrainsRuntime/releases?per_page=30' --jq '.[].tag_name' \
  | grep -E '^jbr-release-21\.' | sed 's/^jbr-release-//' | sort -V | tail -1)"

week="$(date -u +%G-W%V)"
echo "## Weekly update scan — $week"
echo
echo "What Dependabot does not cover. Bumps go on \`sandbox/updates\` (skill \`glucose-for-watch-updates-scope\`); this scan never edits."
echo
echo "| Item | Project | Latest stable | Status |"
echo "|------|---------|---------------|--------|"
echo "| Gradle wrapper | $gradle_cur | $gradle_new | $(status "$gradle_cur" "$gradle_new") |"
echo "| Android platform (\`compileSdk\`) | mobile ${mobile_sdk:-?} · wear ${wear_sdk:-?} | $platform_new | $(status "${mobile_sdk:-?}" "$platform_new") |"
echo "| Build tools | AGP default | $build_tools_new | check AGP release notes |"
echo "| JBR 21 | Android Studio bundle | $jbr_new | compare with \`java -version\` |"
echo
echo "### Third-party agent skills"
echo
echo "| Skill | Upstream | Pinned | Upstream files changed since pin |"
echo "|-------|----------|--------|----------------------------------|"
for src in .claude/skills/*/SOURCE.md; do
  url="$(grep -oE 'https://github\.com/[^)]+/tree/[0-9a-f]{40}/[^)]+' "$src" | head -1 || true)"
  [ -n "$url" ] || continue
  skill="$(basename "$(dirname "$src")")"
  upstream="$(sed -E 's#https://github\.com/([^/]+/[^/]+)/tree/.*#\1#' <<<"$url")"
  pin="$(sed -E 's#.*/tree/([0-9a-f]{40})/.*#\1#' <<<"$url")"
  path="$(sed -E 's#.*/tree/[0-9a-f]{40}/##' <<<"$url")"
  branch="$(gh api "repos/$upstream" --jq .default_branch)"
  changed="$(gh api "repos/$upstream/compare/$pin...$branch" \
    --jq "[.files[]?.filename | select(startswith(\"$path/\"))] | length")"
  if [ "$changed" = "0" ]; then changed="0 (up to date)"; else changed="**$changed**"; fi
  echo "| \`$skill\` | $upstream | \`${pin:0:7}\` | $changed |"
done
echo
echo "### Batch"
echo
ahead="$(gh api "repos/$repo/compare/develop/integration...sandbox/updates" --jq .ahead_by 2>/dev/null)" || ahead="?"
echo "- \`sandbox/updates\` is **$ahead** commit(s) ahead of \`develop/integration\`."
if [ "$ahead" != "0" ] && [ "$ahead" != "?" ]; then
  echo "- Open the batch PR \`chore(updates): week $week\`: https://github.com/$repo/compare/develop/integration...sandbox/updates?expand=1"
fi
echo
echo "- [ ] Dependabot PRs on \`sandbox/updates\` checked (patches merge on their own when CI is green)"
echo "- [ ] Rows marked **newer** bumped on \`sandbox/updates\`, or noted as deferred (majors and toolchain jumps: \`glucose-for-watch-dependency-advisor\`)"
echo "- [ ] Batch PR merged into \`develop/integration\` with one \`CHANGELOG.md\` \"Dependencies\" line; \`sandbox/updates\` brought back up to date"
