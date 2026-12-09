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
$lines | Out-File -Encoding utf8 $context

# 2. Ask Copilot to triage (no shell, no write).
$rel = "build/copilot/weekly-context-$day.md"
$prompt = @"
You triage this week's dependency updates for the Glucose For Watch repository.
Read docs/plan/UPDATE-SERVICE.md, .claude/skills/glucose-for-watch-dependabot-triage/SKILL.md and $rel, and follow the rules of the first two.
For each PR in ${rel}: classify it patch, minor, major or actions-only; say whether it touches the toolchain (Kotlin, KSP, AGP, Gradle, compileSdk);
recommend merge in the batch, own chore/deps PR after dependency-advisor, or wait, with one line why.
Then summarise the scan issue findings and propose the batch.
Answer in French, as a short Markdown report: one table of PRs, then the scan findings, then the recommended batch.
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
