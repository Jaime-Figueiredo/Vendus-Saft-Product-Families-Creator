---
name: commit
description: 'Write and create a git commit that follows this project''s convention (English, imperative subject with no type prefix, first-person body), after a secrets/client-data check and a build. Use whenever the user asks to commit, or before committing any change in this repository.'
argument-hint: "[short hint about the change]"
allowed-tools: Bash(git status *) Bash(git diff *) Bash(git log *) Bash(git branch *) Bash(git add *) Bash(git restore --staged *) Bash(git commit *) Bash("/c/Program Files/JetBrains/IntelliJ IDEA 2024.3.2.2/plugins/maven/lib/maven3/bin/mvn" *)
---

# Commit

## Current state
- Branch: !`git branch --show-current`
- Status:
!`git status --short`
- Staged diff summary:
!`git diff --cached --stat`

Arguments from the user (may be empty): $ARGUMENTS

## 1. Check the branch
- Commits go on a `feature/<slug>` branch, not on `main`. On `main`, stop and propose `git switch -c feature/<slug>`.

## 2. Decide what goes into the commit
- If nothing is staged, propose which files belong together and stage them by path. Never `git add -A`,
  `git add .` or `git commit -a` without showing the list first.
- One commit = one logical change. Suggest splitting unrelated work.
- **Client data and secrets check.** Block the commit and ask to unstage if any of these is staged:
  - anything under `src/Files/`, any `*.xml` / `*.csv` / `*.old` SAF-T or category file, anything in `out/`
    other than `out/artifacts/SaftUtils_jar/Run.bat`;
  - `.idea/dataSources*`, `.idea/workspace.xml`, `.claude/settings.local.json`;
  - `target/`, `*.jar`, `*.class`;
  - diff content with real passwords, connection strings with credentials, real client names, NIFs or
    product data. Placeholders are fine.

## 3. Build
- If code or `pom.xml` is staged, run
  `"/c/Program Files/JetBrains/IntelliJ IDEA 2024.3.2.2/plugins/maven/lib/maven3/bin/mvn" package`
  (no `clean`). Docs-only: no build.
- If the build fails, show the error and ask. Never commit a failing build without consent. Never `--no-verify`.

## 4. Docs check
If behaviour changed, check that README, RUNBOOK and their PT twins were updated together (risk register and
"Planned changes" included). If not, point it out before committing.

## 5. Write the message
```
<Imperative summary>

<First-person explanation of what I changed and why, the risk ID or backlog
item it addresses, and any trade-offs. Wrap at 72 columns.>

Refs: #<issue>
```
- Subject: English, imperative ("Add", "Remove", "Fix"), capital letter, **no type prefix**, ≤ 72 chars,
  no trailing period.
- Body: **first person** ("I added…"). Explain why, not a file list. Mention risk IDs (e.g. "This fixes T2.").
  Say clearly if a change breaks existing setups.
- `Refs: #<issue>` only when a GitHub issue exists. Don't invent numbers.
- **No AI attribution**.

Good: `Skip products with a blank category` + "I changed … so that … This fixes B2."
Bad: `fix: skip blank category`, `fixed stuff`, `Update files.`, "This commit adds…"

## 6. Confirm and commit
1. Show the staged files and the full message. Wait for approval.
2. Commit with one `-m` per paragraph.
3. Show `git log -1 --stat`.
4. Do **not** push.
5. Never amend or rebase pushed commits.
