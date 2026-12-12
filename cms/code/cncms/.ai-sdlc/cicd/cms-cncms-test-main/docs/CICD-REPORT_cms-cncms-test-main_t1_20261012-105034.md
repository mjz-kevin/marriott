# CICD-REPORT · cms-cncms-test-main · t1

| Item | Value |
|------|-------|
| Run | `cms-cncms-test-main` |
| Trigger attempt | t1 |
| Reported at | 2026-10-12T10:50:34+0800 |
| Profile | `cms-test` (team cms) |
| Pipeline | `cncms_cicd_custom` — cncms-CICD |
| Harness scope | `https://marriott.harness.io` · org `cnexperience` · project `cncms` |
| Source | branch `main` @ `f5377692ccd2960c8dbb7335caffb14830a06b6c` |
| Intended scope | `stagesToExecute: ["CI"]` — build + push only, no environment deploy |
| Image tag requested | `main-f537769` |
| Params log | `params/20261012-104421_t1_harness-invoke-params.yaml` |
| **Trigger result** | ❌ **Rejected by Harness at plan creation — no execution was created** |
| Execution handle | **none** (`execution.id` remains null) |
| Terminal result | n/a — nothing ran, so no success/failure verdict is given |
| Image tag / digest pushed | **none** — the CI stage never started |
| Environments touched | **none** |

## What happened

The `harness_execute(resource_type='pipeline', action='run', …)` call was dispatched with
`body: {"stagesToExecute": ["CI"]}` and the CI-only `inputs` YAML, exactly as logged in the params
file. Harness rejected the request while building the execution plan and returned:

```
Error creating Plan: Could not create plan for node [pipeline.stages.Deploy_Perf]: NullPointerException,
Could not create plan for node [pipeline.stages.Deploy_Dev]: ClassCastException: class java.lang.String cannot be cast to class java.util.Collection (java.lang.String and java.util.Collection are in module java.base of loader 'bootstrap'),
Could not create plan for node [pipeline.stages.Deploy_Production]: NullPointerException,
Could not create plan for node [pipeline.stages.Setup_CD]: Invalid request: At least one of serviceRef and useFromStage fields is required.,
Could not create plan for node [pipeline.stages.Deploy_Staging]: NullPointerException,
Could not create plan for node [pipeline.stages.Deploy_Test]: ClassCastException: class java.lang.String cannot be cast to class java.util.Collection (java.lang.String and java.util.Collection are in module java.base of loader 'bootstrap')
```

### Reading of the error (stage-level, no root-cause guessing beyond the evidence)

The decisive signal is **which nodes appear in the error**: `Setup_CD`, `Deploy_Dev`, `Deploy_Test`,
`Deploy_Staging`, `Deploy_Perf`, `Deploy_Production`. Harness attempted to build a plan for **every
stage**, not just `CI`. So the stage restriction **did not take effect** on this call — the request
was processed as a full-pipeline run, and it then failed because the deploy stages' required inputs
were absent (which is expected: they were deliberately not passed, since those stages were not
meant to run).

Two sub-signals worth keeping:

- `Setup_CD` → `At least one of serviceRef and useFromStage fields is required.` — the missing
  `serviceRef`.
- `Deploy_Dev` / `Deploy_Test` → `String cannot be cast to Collection` — `environments.values`
  arrived as a bare string where a list is required. This is the same shape defect already noted in
  the saved input set `test`, where `Deploy_Test.environments.values` is the scalar `test` rather
  than the `[{environmentRef, infrastructureDefinitions}]` form `Deploy_Dev` uses.

### Why `stagesToExecute` appears not to have been honored

Selective stage execution is real on this pipeline — execution `UuHYRDgXTr-Vx_kiWSZvSg` records
`allowStageExecutions: true`, `stagesExecution: true`,
`stagesExecuted: ["CI","Setup_CD","Deploy_Perf"]`. The open question is only **how the value must
reach the API on this MCP surface**. Evidence from this attempt: passing it as `body.stagesToExecute`
on `harness_execute` did not restrict the plan. The most likely explanation is that the MCP's
pipeline `run` handler composes its own request body from `inputs` / `input_set_ids` and does not
merge the caller-supplied `body` into it — but that is inference, not verified, and it is not
diagnosed further here.

## Safety / idempotency state

| Check | Result |
|-------|--------|
| Execution created | **No.** The failure is at plan creation, which precedes any execution record |
| Project execution total before dispatch | 198 |
| Project execution total after dispatch | 198 (unchanged) |
| Newest execution in project | `cncms_integrity` / `aAkSSzJvRzGvdDLpRMWIvw` — unrelated, pre-existing |
| `state.md` `execution.id` | still `null` |
| Anything deployed | **No environment was touched.** No deploy stage ever entered a plan |
| Image pushed | No — the CI stage never started, so no tag or digest was produced |
| Auto re-trigger | **Not performed.** A re-run is a human decision |

No pipeline definition was created or modified. No Harness secret was read. No code, branch, or tag
was touched. No PR was opened or merged. No Jira write-back (none requested).

## Per the standing instruction

The returned error is exactly the "missing input for an unselected stage" case, so **no values were
invented for `stg` / `prod` / any unselected stage**, and the verbatim error is carried back above.
This run stops at `waiting_user`.

## What is needed to proceed (human decision)

1. **The exact prior-art call shape.** The historical execution proves selective stage execution
   works here; what is needed is where `stagesToExecute` actually sat in the working call — e.g. a
   different argument than `body`, a key inside the `inputs` document, or a different tool/action.
   The raw original call from the historical session record would settle it.
2. **Or run it from the Harness UI** with "Run only selected stages" → `CI`, which applies the
   restriction server-side without this ambiguity.
3. **Or**, if a full-pipeline run is genuinely wanted, that compiles `Deploy_Staging` and
   `Deploy_Production` into the plan. That is a high-environment deploy and would require explicit
   human confirmation for `stg` **and** `prod`, plus the full deploy input set (`serviceRef`,
   `infrastructureDefinitions`, list-shaped `environments.values`, `chg_number`, …). Not done here,
   and not something this run will do on its own initiative.
