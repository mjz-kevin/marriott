---
name: security-findings
description: >-
  CI build-failure triage for CMS pipelines (the skill keeps its historical name). When a Harness
  execution FAILS, scripts/findings.py finds the failed step, reads only its log (read-only REST,
  no harness_diagnose), classifies the cause - compile / type check, unit tests, lint, dependency
  install, Dockerfile instruction, hadolint, Sonar BLOCKER (STO Critical) or Sonar Quality Gate,
  pipeline input, registry credential, platform / infra, deployment (CD) - extracts the error
  lines and file:line locations, gives a fix suggestion, and says whether the Dev Agent can fix it
  in the repo or who else owns it. A successful run is not read, and scan results that don't fail
  the run (Aqua, Gitleaks, CAP, Base Image Check) are out of scope. Read-only: it never re-runs,
  exempts, changes a pipeline or prints a secret value. Used by the CI/CD Agent after a failed run
  and by the Dev Agent before fixing; triggers: build failed / pipeline failed / why did the
  pipeline fail / CI failure / fix the build / sonar quality gate / 构建失败 / 流水线失败 /
  流水线为什么失败 / 编译失败 / 单测失败 / 修复构建 / sonar 失败 / 安全扫描拦截.
metadata:
  agent: CI/CD Agent, Dev Agent
---

# security-findings — CI build-failure triage

Answers one question for a **failed** execution: *what broke, where, and what to change.* The name is historical (it started as a security-scan readout); its scope is now every failure that stops a CMS pipeline, security scans included.

`scripts/findings.py` (standard library only, macOS and Windows) reads straight from the Harness REST API, read-only, with the Harness MCP's own credentials, and does all the deterministic work: failed-step location, log cleanup and masking, classification, location extraction, fix suggestion, and the re-run comparison. Running `analyze` twice on the same input gives the same output.

| | |
|------|------|
| Input | Execution ID with org / project (or the execution URL), the caller's run directory, optionally the previous round's triage JSON |
| Output | `docs/BUILD-TRIAGE_{id}_{round}_{ts}.json` (+ `.md` on demand), and a one-line cause for the status card |
| Raw inputs | `inputs/{ts}_{round}_diagnose.json`; `inputs/{ts}_{round}_sto-steps.json` / `_sto-issues.json` only for a failed scan step |
| Writes | Local files only, inside the caller's run directory, append-only (new timestamped names, never overwritten) |

## Rules

1. **Failed runs only.** A `Success` / `IgnoreFailed` run is not read. The toolchain fixes what stops the pipeline, not what a scan reports without stopping it.
2. **Harness is read-only.** `findings.py logs` / `fetch` (GETs only), and `harness_list` / `harness_get` for a lookup. Never create, approve or reject STO exemptions, change a pipeline, template or failure strategy, re-run or abort an execution. You may draft an exemption justification for a person to submit.
3. **Secret values stay out of every output.** The script masks them in log lines; run `sensitive-data-guard` on the triage JSON / Markdown before passing them on. The raw `inputs/*.json` can contain log text: keep them in the run directory, never copy them into a card, Jira or a PR.
4. **Leave the logic to the script.** Don't classify by hand from a pasted log, and never retype a Harness response into a file. If no raw input can be saved, the verdict is `unavailable` with the re-read command; if the script misclassifies a case, report it and fix the script (with a test), don't override it in the conversation.
5. **Evidence first, suggestion second.** The card quotes the script's category, locations and error lines; the fix suggestion you add on top (e.g. *how* to fix a TS error) must cite those lines and never invent a cause the evidence doesn't show.

## What fails a CMS pipeline (2026-11, read from the templates)

Kept here so the triage reads in context; the script decides from **this execution's actual step statuses**, never from this table.

| Step (CI stage) | Fails the run when | Category |
|------|------|------|
| `Build_and_Push` (docker build, runs `pnpm i --frozen-lockfile` + the app build inside) | TS / Next.js type errors, lint, lockfile / install errors, a bad Dockerfile instruction, an invalid image tag | `compile` / `lint` / `dependency_install` / `docker_build` / `pipeline_input` |
| `unit_test` step group | a failing test or the coverage threshold | `unit_test` |
| `dockerfile_lint` (hadolint, `HADOLINT_FAILURE_THRESHOLD: error`) | any error-level rule | `dockerfile_lint` |
| `Sonarqube_Scan` — only where it runs: MBY-CICD-FE, Payment-Console-CICD, CN Console Unified (`build=true`), Camp-Utilities-CICD-FE, Campaign-Renderer-CICD-FE | an STO **Critical** issue (= SonarQube **BLOCKER**; SonarQube CRITICAL maps to STO High and does not fail `fail_on_severity: critical`), or the `Sonarqube_Quality_Gate` policy. High, coverage and code smells don't fail CI | `sonar_blocker` / `sonar_quality_gate` |
| `sign_image`, registry / artifact steps | a refused credential | `registry_auth` |
| any step | timeout, delegate, network, OOM | `infra` |
| CD stages (`Deploy_*`, `Migrate_*`, K8s steps) | anything | `deploy` (reported, not fixed here) |

Never fail the run (out of scope): Aqua (`MarkAsSuccess` step group), Gitleaks (no `fail_on_severity`), CAP (`exit 1` commented out, `Ignore`), Base Image Check (`Ignore`), Sonar on cncms-CICD-Migration / cncms-CICD-deprecated / DiDi-CICD-FE (step condition `"true" == "false"`). If GIS / DevOps change a failure strategy, the script follows the real step status automatically; update this table.

## Before you start

- The execution is identified. If not, ask.
- It has finished and **failed**. Still running → say so and stop. Succeeded → nothing to triage.
- The Harness MCP config can be read (the script uses its API key). If not, the verdict is `unavailable` with the reason.

## Workflow

```
F1  findings.py logs  (+ fetch when a failed step is a scan)  -> inputs/{ts}_{round}_diagnose.json [+ _sto-*.json]
F2  findings.py analyze                                        -> docs/BUILD-TRIAGE_{id}_{round}_{ts}.json [.md]
F3  Return the cause line, the per-failure suggestion and the file paths
```

`python3` stands for the AI SDLC interpreter (`~/.cursor/profiles/setup.json`, see `profile-select` "Offline runtime & tools"). `<skill>` is this skill's directory. `<run_dir>`, `{round}` (`t{n}` for a CI/CD trigger, `s{n}` for an ad-hoc read) and `{ts}` (`date +%Y%m%d-%H%M%S`, one value for all files of this read; same-second collision → `-2`) come from the caller.

### F1 Read the failure

**Already read by the wait?** For a CI/CD trigger the read-only wait (`harness-invoke` `stage_run.py --wait-execution … --run-dir --trigger`) runs this step the moment a failed verdict is on disk and records it in `tmp/t{n}_result.json` as `failure_inputs` (`ts`, `diagnose`, `logs_exit_code`, `needs_sto`, `steps`, `issues`, `exit_code`). With `logs_exit_code: 0` (and, when `needs_sto`, `exit_code: 0`) **skip F1** and use those files and that `ts`. Otherwise run (network: `required_permissions: ["full_network"]`):

```bash
python3 <skill>/scripts/findings.py logs --execution <id> --org <org> --project <project> \
  --out <run_dir>/inputs/{ts}_{round}_diagnose.json
```

It reads the execution graph once (every node's status, stage path and Harness failure message) and downloads the log of the **failed leaf steps only** (not their failed parent groups, not the ~150 other steps); each log is its own GET with its own retry, so one expired log only blanks that step (`log_errors`). It prints `failed_steps` and `needs_sto`. Exit 0 saved, 1 graph unreadable (nothing written; retry once, then report `unavailable`), 2 refusing to overwrite (new `{ts}`).

Only when `needs_sto` is `true` (a Sonar / security scan step failed — the scan log doesn't list its issues):

```bash
python3 <skill>/scripts/findings.py fetch --execution <id> --org <org> --project <project> \
  --out-steps <run_dir>/inputs/{ts}_{round}_sto-steps.json --out-issues <run_dir>/inputs/{ts}_{round}_sto-issues.json
```

Every STO issue page is saved as-is; 401 / 403 / 404 (STO not available) is saved with the reason and the Sonar failure is then reported as a Quality Gate failure with the STO link.

### F2 Analyze

```bash
python3 <skill>/scripts/findings.py analyze --diagnose <run_dir>/inputs/{ts}_{round}_diagnose.json \
  [--steps …_sto-steps.json --issues …_sto-issues.json] [--previous <previous round's triage JSON>] \
  --out-json <run_dir>/docs/BUILD-TRIAGE_{id}_{round}_{ts}.json [--out-md <run_dir>/docs/BUILD-TRIAGE_{id}_{round}_{ts}.md]
```

The Markdown is for a person who asks for it (or a Jira comment); the card and the Dev Agent read the JSON.

| Field | Meaning |
|------|------|
| `verdict` | `build_failed` (a CI step failed) · `deploy_failed` (only CD stages failed) · `not_failed` (the run didn't fail) · `unavailable` (graph not read, or a failed run with no failed step found) |
| `card_line` | One line: icon, stage › step, category, location count, and `→ /dev-agent` or the owner |
| `failures[]` | One per failed leaf step: `id` (B1…), `stage`, `step`, `phase` (ci / cd), `category`, `fixable` (`dev` / `human`), `owner`, `message` (Harness), `locations[]` (file, line, col, code, message), `codes` + `code_hints` (e.g. TS6305 = a project-reference build-order problem), `sonar_blockers[]`, `failing_instruction` (the Dockerfile lines BuildKit marks `>>>`), `evidence` (masked error lines, noise removed), `action`, `local_check`, `notes` |
| `vs_previous` | With `--previous`: `resolved` / `remaining` / `new` failure signatures (category + step + location). A re-run that succeeded resolves everything |
| `needs_sto` | `true` when a scan failure was analyzed without STO results: run `fetch`, then `analyze` again |

Classification (exact rules in the script and its tests): CD phase → `deploy`; `dockerfile_lint` → hadolint (error-level rules listed); Sonar step → first the scan log's own summary (the STO plugin prints `Scan Results` counts — `Critical` = SonarQube BLOCKER, `ExternalPolicyFailures` — and `fail_on_severity is set to critical, … reached / not reached`, plus the dashboard URL, all kept under `failures[].sonar`): a scanner error or timeout → `infra`; STO Critical issues **of the Sonar scan** in `fetch`, or a Critical count / "reached" in the log → `sonar_blocker` (without STO the note asks for `fetch` to list them); otherwise `sonar_quality_gate` (the gate condition is only on the Sonar dashboard); `unit_test` group → `unit_test`; then by log pattern: TS / Next.js errors → `compile`, ESLint → `lint`, `ERR_PNPM_*` / `npm ERR!` → `dependency_install` (or `registry_auth` on 401 / 403), Dockerfile instruction errors → `docker_build`, `invalid reference format` / bad input → `pipeline_input` (the bad tag and its illegal characters are named), credential refusals → `registry_auth`, timeouts / delegate / OOM → `infra`, else `unknown` with the evidence. Non-fatal noise (registry cache import warnings, the echoed `RUN` command, `git rev-parse` warnings) never decides a category.

### F3 Return

The `card_line`, then per failure: category, the top locations (file:line + code), the action, and who fixes it; the triage JSON path; any `notes` / `warnings` (they mean the data is incomplete — e.g. a log could not be read).

## Fix classes (for the Dev Agent)

| Category | Who | How to fix | Check locally |
|------|------|------|------|
| `compile` | Dev | Fix the listed errors. Group by code first: a code repeated across files usually has one root cause (TS6305 = a referenced lib not built first → tsconfig `references` / Nx `dependsOn`, or a stale `dist/out-tsc` path; TS6133 = remove the unused symbol) | `build-verify` (profile `code.build`) |
| `unit_test` | Dev | Fix the failing test or the code under test; coverage threshold → add tests (`unit-test-authoring`) | `unit-test-runner` |
| `lint` | Dev | Fix the listed rule violations | `build-verify` lint step |
| `dependency_install` | Dev | Regenerate the lockfile with the repo's own package-manager version, or fix the pinned version; never add a dependency the repo doesn't use | `build-verify` (`install --frozen-lockfile`) |
| `docker_build` | Dev | Fix the `>>>` instruction (missing file in the build context, wrong path or stage) | docker if available; else the re-run decides |
| `dockerfile_lint` | Dev | Fix the error-level hadolint rules; secrets via `RUN --mount=type=secret`, not `ARG` / `ENV` | `hadolint <Dockerfile>` if installed |
| `sonar_blocker` | Dev + reviewer | Fix each BLOCKER (STO link per issue); the change is reviewed in the PR | none; the re-run's scan decides |
| `sonar_quality_gate` | Dev | Open the Sonar project from the STO link, find the failed gate condition, fix that | none; the re-run decides |
| `security_scan` | Dev + security team | Another scan step failed the run (only if a failure strategy changes): read STO; an exemption is filed by a person | — |
| `pipeline_input` | the person triggering | Correct the input on the next trigger via `/cicd-agent` (e.g. a `customtag` with `/`); no code change | — |
| `registry_auth`, `infra` | DevOps (infra: re-run once first) | Not a code change | — |
| `deploy` | DevOps / TL | Reported with stage, step and message; not fixed by this toolchain | — |
| `unknown` | Dev decides | Read the evidence lines | — |

A failure counts as fixed only when a **new** run (a new trigger through the CI/CD Agent, inputs confirmed again) succeeds, or its triage with `--previous` lists it under `resolved`.

## Troubleshooting

| Symptom | What to do |
|------|------|
| `logs` exits 2 "refusing to overwrite" | Take a new `{ts}`; never delete the old file |
| `logs` exits 1 | Retry once; still failing → verdict `unavailable` with the re-read command. A Harness MCP without an API key in its env (hosted / OAuth) can't be used by the script |
| Note "step log not read" | That one log expired / timed out: the failure is classified from its Harness message only. Re-run `logs` with a new `{ts}` |
| Category `unknown` | Show the evidence lines; if the pattern recurs, add it to the script with a test |
| `needs_sto: true` in the analyze output | A scan failed and STO wasn't read: run `fetch`, then `analyze` with `--steps` / `--issues` |
| Sonar failed but `sonar_blockers` is empty | Quality Gate failure (no BLOCKER): the gate condition is on the Sonar project page, not in STO |
| `verdict: not_failed` | The run succeeded (or was ignored-failed): nothing to fix |
| APP pipelines | Not covered this phase (profile `mcp.harness.failure_triage: false`); S6's stage summary is the report |

## Files

- `scripts/findings.py`: `logs`, `fetch`, `analyze`
- `scripts/platform_paths.py`: Harness connection from the MCP config (an independent copy of `harness-invoke`'s; change them one by one)
- `tests/run_tests.py`: offline tests (`python .cursor/skills/cicd/security-findings/tests/run_tests.py`); fixtures are built in code, synthetic, shaped after real failed CMS executions

## Related

- Called by `cicd-agent` (node C4b after a failed run, and the read-only S entry for a pasted execution) and `dev-agent` (node D9, which fixes the Dev-fixable failures)
- Uses the Harness REST API (read-only GETs) and `sensitive-data-guard`
- After a fix: a new trigger through `cicd-agent` (`t{n+1}`, inputs confirmed again), triaged with `--previous` if it fails again
