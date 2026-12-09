# Weekly update triage with GitHub Copilot CLI (read-only).
# This script collects the open Dependabot PRs into sandbox/updates and the latest
# "[updates] week N" issue with gh, then asks Copilot to triage them. Copilot gets
# no shell and no write tool: it only reads files and returns a report. The agent
# or the owner acts on the report.
#
# Usage (repository root):  .\scripts\dev\copilot_weekly_updates.ps1
# Output: build/copilot/weekly-updates-YYYY-MM-DD.md (git-ignored)

$ErrorActionPreference = 'Stop'
$env:Path = [Environment]::GetEnvironmentVariable('Path', 'User') + ';' + $env:Path

if (-not (Get-Command copilot.cmd -ErrorAction SilentlyContinue)) {
    throw 'GitHub Copilot CLI not found: npm install -g @github/copilot, then copilot /login'
}

$root = Resolve-Path (Join-Path $PSScriptRoot '..\..')
$outDir = Join-Path $root 'build\copilot'
New-Item -ItemType Directory -Force $outDir | Out-Null
$day = Get-Date -Format 'yyyy-MM-dd'
$context = Join-Path $outDir "weekly-context-$day.md"
$report = Join-Path $outDir "weekly-updates-$day.md"

# 1. Collect the facts with gh (read-only).
$lines = @("# Weekly update context ($day)", '')
$prs = gh pr list --base sandbox/updates --state open --json number,title,author --limit 50 | ConvertFrom-Json
$lines += "## Open PRs into sandbox/updates: $(@($prs).Count)"
foreach ($pr in $prs) {
    $lines += '', "### PR #$($pr.number) - $($pr.title) (author: $($pr.author.login))"
    $lines += '#### Checks', '```', (gh pr checks $pr.number 2>&1 | Out-String), '```'
    $diff = (gh pr diff $pr.number | Out-String)
    if ($diff.Length -gt 6000) { $diff = $diff.Substring(0, 6000) + "`n[diff truncated]" }
    $lines += '#### Diff', '```diff', $diff, '```'
}
$issue = gh issue list --state open --search '[updates] week in:title' --json number,title --limit 1 | ConvertFrom-Json
if ($issue) {
    $lines += '', "## Latest scan issue #$($issue[0].number) - $($issue[0].title)", ''
    $lines += (gh issue view $issue[0].number --json body --jq .body | Out-String)
} else {
    $lines += '', '## Latest scan issue: none open'
}
git -C $root fetch -q origin sandbox/updates develop/integration
# Files changed on sandbox/updates since it last took develop/integration (sync merges alone change nothing).
$batch = @(git -C $root diff --name-only origin/develop/integration...origin/sandbox/updates)
$lines += '', "## Batch: $($batch.Count) file(s) changed on sandbox/updates", '```', ($batch | Out-String), '```'
if ($batch.Count -gt 0) {
    $batchDiff = (git -C $root diff origin/develop/integration...origin/sandbox/updates | Out-String)
    if ($batchDiff.Length -gt 12000) { $batchDiff = $batchDiff.Substring(0, 12000) + "`n[diff truncated]" }
    $lines += '### Batch diff', '```diff', $batchDiff, '```'
}
$lines | Out-File -Encoding utf8 $context

# 2. Ask Copilot to triage (no shell, no write).
$rel = "build/copilot/weekly-context-$day.md"
$prompt = @"
You triage this week's dependency updates for the Glucose For Watch repository.
Read docs/plan/UPDATE-SERVICE.md, .claude/skills/glucose-for-watch-dependabot-triage/SKILL.md and $rel, and follow the rules of the first two.
For each PR in ${rel}: classify it patch, minor, major or actions-only; say whether it touches the toolchain (Kotlin, KSP, AGP, Gradle, compileSdk);
recommend merge in the batch, own chore/deps PR after dependency-advisor, or wait, with one line why.
Then summarise the scan issue findings and review the batch (commits already in sandbox/updates): list each updated dependency with old and new version, and flag any pre-release (alpha, beta, rc, dev, snapshot).
The very first line of your answer must be exactly VERDICT: IMPORTANT if the batch or a waiting PR contains a major update, a toolchain change or a pre-release, otherwise exactly VERDICT: ROUTINE.
Then answer in French, as a short Markdown report: one table of waiting PRs, then the batch content, then the scan findings, then a checklist of what the owner must verify before merging.
"@
# Windows PowerShell 5.1 breaks multi-line arguments to native tools: send one line.
$prompt = ($prompt -split "`r?`n" | Where-Object { $_ }) -join ' '

Push-Location $root
# Copilot prints warnings on stderr; do not let them stop the run.
$ErrorActionPreference = 'Continue'
try {
    copilot -p $prompt --silent --no-ask-user --deny-tool='shell' --deny-tool='write' |
        Out-File -Encoding utf8 $report
}
finally {
    Pop-Location
}

Write-Host "[gfw] Copilot weekly report: $report"

# 3. Propose the weekly batch PR (the owner reviews and merges it; nothing merges here).
if ($batch.Count -eq 0) {
    Write-Host '[gfw] sandbox/updates has nothing new: no batch PR.'
    return
}
$open = gh pr list --head sandbox/updates --base develop/integration --state open --json number | ConvertFrom-Json
if ($open) {
    Write-Host "[gfw] Batch PR already open: #$($open[0].number)"
    return
}
$text = Get-Content -Encoding utf8 $report
$verdict = $text | Where-Object { $_ -match '^VERDICT:' } | Select-Object -First 1
# Keep only the report itself: drop Copilot's progress lines before the verdict.
$at = [Array]::IndexOf($text, $verdict)
$reportBody = if ($at -ge 0) { $text[($at + 1)..($text.Count - 1)] } else { $text }
$banner = if ($verdict -match 'ROUTINE') {
    '> ✅ **Petits correctifs seulement.** Vérifiez la CI, puis fusionnez.'
} else {
    '> ⚠️ **Mise à jour importante** (version majeure, outillage ou pré-version, ou verdict Copilot absent). Lisez la liste de contrôle avant de fusionner.'
}
$week = (Get-Culture).Calendar.GetWeekOfYear((Get-Date), 'FirstFourDayWeek', 'Monday')
$body = @($banner, '', $reportBody, '',
    "_Rapport préparé par GitHub Copilot CLI (lecture seule), script ``scripts/dev/copilot_weekly_updates.ps1``. Rien n'est fusionné sans validation._") -join "`n"
$bodyFile = Join-Path $outDir "weekly-pr-body-$day.md"
[IO.File]::WriteAllText($bodyFile, $body, (New-Object System.Text.UTF8Encoding $false))
gh pr create --base develop/integration --head sandbox/updates --title "chore(updates): week $week" --body-file $bodyFile
