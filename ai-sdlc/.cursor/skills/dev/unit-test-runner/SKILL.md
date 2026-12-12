---
name: unit-test-runner
description: >-
  Run the unit-test commands declared in the team profile on the Feature branch, summarize the pass
  rate, failed-case list, and coverage, and rule pass or fail against the team's coverage threshold
  and the diff-coverage rule (every executable line and branch of the production files the Story
  changed is covered, except lines the DEV approved as untestable).
  Use when the verification step needs to run unit tests and tally the results;
  triggers: run unit tests / unit test runner / 跑单测 / 执行单元测试 / 单测执行 / 覆盖率统计.
metadata:
  agent: Dev Agent (D5)
---

# unit-test-runner — run unit tests and summarize results

Run the team-declared unit tests on the current Feature branch, rule **pass / fail / environment**, and report pass rate, failed cases, and coverage. It only runs and tallies; test code comes from `unit-test-authoring`.

| Item | Value |
|------|-------|
| Input | Feature-branch code + unit tests, `{profile}`, repo working directory, diff base SHA (the Feature branch's `baseline_sha`), optional DEV-approved untested lines (all from the caller) |
| Output | Verdict (`pass` / `fail` / `env`) + pass rate + failed cases + coverage + diff coverage with the list of uncovered `file:line` |
| Scope | Run and tally only. Does not write or change tests or business code |
| Prerequisite | `build-verify` has passed for the same end |

Verdicts follow `build-verify`: `env` is never a code failure and never consumes `retry_cap`.

## 1. Configuration

`{profile}` is passed in by the caller. If it is missing or the file does not exist → stop.

| Key | Use |
|-----|-----|
| `test.unit.{repo}.tool` | `xcodebuild` / `gradle` / `pnpm` / `pnpm-nx` |
| `test.unit.{repo}.*` | gradle `tasks`; xcodebuild `project` `scheme` `destination` `only_testing`, or `test_style: spm_module_scheme` + `modules_discovery`; pnpm `script`; pnpm-nx `nx.{command,targets,base_ref,head_ref}` |
| `test.unit.{repo}.needs_services` | Services that must be up first (e.g. postgres / redis via `docker compose up -d`) |
| `test.coverage.enabled` | Whether to collect and show coverage |
| `test.coverage.min_line` | Whole-package line coverage. `0` = report only; `> 0` = fail below the threshold |

A required key is missing or `TBD` → stop and name the key; never guess a command.

**Diff coverage (built-in AI SDLC policy, no profile key).** When `test.coverage.enabled: true`, every executable line and branch of the production files the Story adds or changes must be covered by a test (target 100%; file-level scope, S3b). The only exceptions are lines without executable code (they never appear in a coverage report) and lines the DEV approved as untestable (passed in by the caller). `min_line` keeps its whole-package meaning and is independent of this rule. Collection is derived from `tool` / `framework` (S1b); no new profile key is needed.

## 2. Workflow

```
S1 Assemble the command (+ S1b coverage flags) → S2 Run with log + watchdog → S3 Summarize (+ S3b diff coverage) → S4 Rule → S5 Report
```

### S1 Assemble the command

| tool | Command |
|------|---------|
| `xcodebuild` (single target) | `xcodebuild test -project {project} -scheme {scheme} -destination '{destination}' -only-testing:{only_testing}` |
| `xcodebuild` (`spm_module_scheme`) | Inside `package_dir`: `xcodebuild test -scheme {scheme} -destination '{destination}' -only-testing:{test_target}/{TestClass}` |
| `gradle` | `<wrapper> <tasks...>` |
| `pnpm` | `pnpm run {script}` |
| `pnpm-nx` | `pnpm exec nx {nx.command} -t {nx.targets...} --base {sha} --head {nx.head_ref}` |

**iOS modular discovery (`spm_module_scheme`)** — derive at runtime, never from a hand-written table:

1. Glob `modules_discovery.glob` (e.g. `Module/ios-dragon-*/Package.swift`).
2. `scheme` = the file's `packageName` (directory name ≠ package name; read the file).
3. `test_target` = `{scheme}Tests`; keep only packages that declare a `.testTarget`.
4. Run only the modules this change touches; scope `-only-testing` to this change's test classes.

Do not use the main-shell scheme (`DragonApp`) for module tests: its test plan does not include module test targets.

**pnpm-nx base SHA** — two steps, no `$(...)` (unsupported on Windows): ① `git merge-base HEAD {nx.base_ref}` (substitute `{base}` with `repos.{repo}.base` first); ② pass the SHA as `--base`.

**Platform rules** — apply `build-verify` §S1 as-is: iOS simulator destination, outside the sandbox, **no `-derivedDataPath` inside the repo**; Android offline convention.

### S1b Coverage flags (only when `test.coverage.enabled: true`)

**One run does both.** With coverage on, the S1 command plus the options below *is* the unit-test run: pass rate (S3), whole-package coverage, and diff coverage (S3b) all come from this single run. Don't split it per project or per file, and don't run the suite a second time without coverage. If the caller hands over the last `unit-test-authoring` self-check run and its recorded HEAD SHA and `git status --short` still match, reuse that run's log and reports instead of running again.

First resolve the **diff base**: `git merge-base {baseline_sha} HEAD`. Never diff from `baseline_sha` directly: when the baseline moved after the branch was cut (or the branch is reused), that would count the baseline's own later changes as this Story's. In the commands below `{base_sha}` is this merge-base.

Then list the **changed production files** with one `git diff --name-only --diff-filter=AMR {base_sha}..HEAD`, kept to source extensions of the end (`ts/tsx/js/jsx`, `kt/java`, `swift`) and dropped when they are tests (`__tests__/`, `*.spec.*`, `*.test.*`, `src/test/`, `*Tests/`), `*.d.ts`, tool / build config (`*.config.{js,cjs,mjs,ts}`, `.eslintrc*`, `build.gradle*`, `Package.swift`), generated or fixture directories. This file list is the only git comparison diff coverage needs (S3b).

| tool / framework | Added to the S1 command | Report read in S3b |
|------------------|-------------------------|--------------------|
| `pnpm-nx` + jest | Same `nx affected` command as S1, plus `--skipNxCache -- --coverage --coverageReporters=lcovonly --coverageReporters=text-summary --collectCoverageFrom='src/**/*.{ts,tsx,js,jsx}'` | `{coverageDirectory}/lcov.info` of each affected project, where `coverageDirectory` is read from that project's jest config |
| `pnpm` + vitest | `pnpm run {script} -- --coverage.enabled --coverage.reporter=lcovonly --coverage.all --coverage.include='src/**'` | `{coverage.reportsDirectory}/lcov.info` (vitest default `coverage/`) |
| `gradle` | Append the repo's existing XML report task (`jacocoTestReport` or `koverXmlReport`; check with `<wrapper> tasks --all`) | the task's XML report |
| `xcodebuild` | `-enableCodeCoverage YES -resultBundlePath {system temp}/{run}.xcresult` (never inside the repo); then `xcrun xccov view --file {abs file} {xcresult}` per changed file | xccov per-line counts (no branch data) |

Collecting from all of `src/**` (not just the files tests import) is mandatory: it puts changed files that no test imports into the report with zero hits, instead of silently leaving them out. No coverage task / report can be produced → `env — coverage unmeasurable` (S4), never a pass.

**Sandbox.** Run in the normal agent sandbox (tests and coverage write only inside the repo). Don't request elevated / outside-sandbox permission up front; only if the run itself fails with a permission error (`EPERM`, `EACCES`, `Operation not permitted`) re-run that one command with elevated permission, and say why.

### S2 Run with a log and a watchdog

Write the full output to the caller's log path with `tee`, and apply the `build-verify` §S2 hang rule and single retry.

### S3 Summarize

| Item | Content |
|------|---------|
| Pass rate | `passed / total`, skipped listed separately |
| Failed cases | Case name + assertion / error + file |
| Coverage | Line coverage, when `coverage.enabled` is `true` |

### S3b Diff coverage (only when `test.coverage.enabled: true`)

Read the S1b reports with `rg`; no script and no further git comparison is needed. **Scope is file-level**: every changed production file from S1b must be fully covered (all its executable lines and branches), not just the lines the Story touched. This keeps the check to one file list, and a touched legacy file gets its gaps closed on the way.

1. **Uncovered items per changed file** (only `SF:` / `<sourcefile>` entries that are in the S1b file list; others in the report are ignored)
   - lcov: `DA:{line},0` = uncovered line; `BRDA:{line},{block},{branch},0` or `,-` = uncovered branch on `{line}`.
   - JaCoCo XML: `<line nr="{line}" mi>0 ...>` = uncovered line; `mb>0` = uncovered branch on that line.
   - xccov: lines with execution count `0` = uncovered line (branch: `not measurable`).
2. **Changed file missing from every report**: if it has executable code (not type-only / pure re-export) → `uncovered — no test target` (§3).
3. **Drop** the lines the caller passed as DEV-approved untestable, and list them separately.
4. **Diff coverage** = covered / (covered + uncovered) over the kept executable lines (and over the kept branches). Count from the same report; never use the whole-package figure for this.
5. **Forbidden markers**: `git diff {base_sha}..HEAD | rg '^\+.*(istanbul ignore|c8 ignore|v8 ignore|@Generated|coverage:ignore|#if !COVERAGE|coverageThreshold|coveragePathIgnorePatterns|coverage\.exclude|enableCodeCoverage NO)'` → record each hit as `file:line` (a lowered / removed threshold or exclusion counts too).

A modified legacy file with a large existing gap may make file-level scope disproportionate. Then the caller may ask the DEV to switch **that file** to line-level: only uncovered items on lines added by `git diff -U0 {base_sha}..HEAD -- {file}` (`@@ -a,b +c,d @@` → lines `c .. c+d-1`) count. Record the DEV's choice with the file.

### S4 Rule the verdict

| Verdict | Condition |
|---------|-----------|
| `pass` | All cases pass (a `pre-existing failure` per §3 is reported, not counted), line coverage ≥ `min_line` when `min_line > 0`, and (when `coverage.enabled`) S3b leaves no uncovered line / branch and no forbidden marker |
| `fail` — case failure | Any case fails → send back to fix code or tests |
| `fail` — coverage | All cases pass but coverage < `min_line` → send back to add tests, not to change business code |
| `fail` — diff coverage | S3b leaves uncovered lines / branches → send back to add tests for exactly the listed `file:line`, not to change business code. A line that can't be tested without changing code is escalated by the caller to the DEV, never waived here |
| `fail` — forbidden marker | S3b found a coverage-suppression marker or a lowered threshold → remove it; never accepted as a way to pass |
| `env` — coverage unmeasurable | `coverage.enabled` but no report could be produced (no coverage task configured, tool error) → environment issue, report the missing piece; never a pass |
| `fail` — test target compile | Another test file in the same target fails to compile. XCTest / gradle compile the whole target even with `-only-testing`. List the broken files for the development step to sync |
| `env` | See §3 and `build-verify` §4 |

`min_line = 0` → coverage is reported only and never gates.

### S5 Report

```markdown
Unit tests: {repo} / {framework} — {Pass | Fail | Environment}

- **Command**: `{assembled command}`
- **Log**: `{log path}`  **Duration**: {mm:ss}
- **Pass rate**: {passed}/{total} (skipped {skipped})
- **Line coverage**: {cov}% (min_line={min})
- **Diff coverage** (base {base_sha short}): lines {covered}/{total} = {pct}% · branches {covered}/{total} = {pct}% | not measurable · DEV-approved untested {n}

(diff coverage gaps only)
| File | Uncovered lines | Uncovered branches (line) |
|------|-----------------|---------------------------|
| {file} | {12, 18-20} | {31, 44} |

(fail only)
| Failed case | File | Failure |
|-------------|------|---------|
| {case} | {file} | {assertion / error} |

- **Fail type**: {case failure | coverage | diff coverage | forbidden marker | test target compile}
- **Next**: {proceed to acceptance-check | send back to development | retry limit reached, DEV must step in | fix environment and re-run}
```

## 3. Environment issues specific to unit tests

Everything in `build-verify` §4 also applies. Additionally:

| Symptom | Cause | Action |
|---------|-------|--------|
| `Scheme ... is not currently configured for the test action` / test target `isn't a member of the specified test plan or scheme` | Wrong scheme for module tests | Run the module scheme inside `package_dir` (S1) |
| Main-shell `DragonAppTests` runs but hits no real tests | Placeholder target | Use the module scheme (S1) |
| A changed production file belongs to no test project | No test target covers its directory | Not a pass: list it as `uncovered — no test target` in S3b; the caller takes it to the DEV (add the test target, or approve it as untested) |
| Required service not reachable (database / cache) | `needs_services` not started | Start the services, then re-run |
| Tests fail in a project with no changed file (pulled in by `affected` through a shared file such as `package.json` / the lockfile) | Possibly a failure that already exists on the baseline | Re-run only that project's tests once at `{base_sha}` (e.g. in a temporary worktree). Fails there too → report it as `pre-existing failure`, not a failure of this Story, and don't count it against `retry_cap`. Passes there → it is this change's failure (S4 case failure) |

## 4. Related

- Upstream: `contract-diff` passed; test code from `unit-test-authoring`.
- Downstream: `pass` → `acceptance-check`; `fail` → development step; `env` → fix and re-run.
