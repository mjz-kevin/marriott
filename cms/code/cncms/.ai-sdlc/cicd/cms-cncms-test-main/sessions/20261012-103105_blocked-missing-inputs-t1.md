# Blocked at waiting_user — trigger t1 not dispatched

Time: 2026-10-12T10:31:05+0800
Run: cms-cncms-test-main · pipeline `cncms_cicd_custom` (cncms-CICD) · branch `main` · target env `test`

## Why no trigger happened

### 1. The pipeline's stage scope reaches high-risk environments

`cncms_cicd_custom` is a full promotion pipeline, not a test-only deploy. Stages in order:

```
CI → Setup_CD → Deploy_Dev → Deploy_Test → (Deploy_Staging ∥ Deploy_Perf) → Deploy_Production
```

The target environment `test` is genuinely low-risk (`high_risk_envs: [staging, prod]` does not list
it), so the gate is **not** triggered by the target. It is triggered by the **scope**: an unrestricted
`run` executes every stage above, which would carry this deploy into `stg` and `prod`. The user
authorized test only, so triggering as-is would deploy to production without authorization.

Restricting execution to the test stages needs a stage-selection mechanism. The available pipeline
`run` action exposes `inputs`, `input_set_ids`, `body`, and `params`, but documents no
stage-selection field; `harness_describe(resource_type='pipeline')` was rejected by command review on
three attempts, so the payload shape could not be verified. Guessing an undocumented payload for an
action that can deploy to production is not acceptable.

### 2. Required inputs with no default are not derivable

From `app=cncms` + `env=test` + `branch=main`, these `<+input>` fields cannot be filled:

| Input | Why it's blocking |
|-------|-------------------|
| `CI.variables.customtag` | docker image tag; no default. Determines the artifact tag the CD stages deploy |
| `CI.Pre_Build_Step.steps` | step insert; no default |
| `CI.Post_Build_Step.steps` | step insert; no default |
| `Setup_CD.environment.environmentRef` | defaults to `dev`; target is `test` |
| `Setup_CD.environment.infrastructureDefinitions` | no default |
| `Setup_CD.environment.environmentInputs` / `serviceOverrideInputs` | no default |
| `Setup_CD.service.serviceRef` / `serviceInputs` | no default (artifact tag + values manifests live here) |
| `Setup_CD.Predeployment_step.steps` | step insert; no default |
| `Deploy_Test.VerifyCR.chg_number` | change-request number; no default, cannot be invented |
| `Deploy_Test.Create_Monitored_Service.dynatrace_key_requests` | no default |
| `Deploy_Test.Tosca.run_events` | no default |
| `Deploy_Test.Send_Deployment_Results.cc` | notification cc list; no default |

### 3. No reference execution to copy from

`cncms_cicd_custom` has **0** executions on Harness (the project has 198 overall, none for this
pipeline), so no prior parameter set exists to reuse.

### 4. The one saved input set is not usable as-is

Input set `id: test` is the only one on this pipeline. Blocking mismatches:

| Field | Pinned value | Problem |
|-------|--------------|---------|
| `codebase.build.spec.branch` | `ci/test-sonar-coverage-exclusion` | target is `main` |
| `CI.customtag` | `test2026apr22` | stale literal; reusing it would overwrite that image tag |
| `Setup_CD.environmentRef` | `dev` | target is `test` |
| `Setup_CD.infrastructureDefinitions` | `milzackshareddevrcnsh` | declared under dev in this set |
| `Deploy_Test.environments.values` | `test` as a bare string | not the `[{environmentRef, infrastructureDefinitions}]` shape `Deploy_Dev` uses; no infra attached |
| step inserts, `chg_number`, `dynatrace_key_requests`, `run_events`, `cc` | still `<+input>` | unresolved |
| staging / perf / prod `environments.values` | still `<+input>` | unresolved |

## Candidate values found (read-only), for the user to choose from

Environments in `cnexperience/cncms`: `dev`, `test`, `stg`, `perf`, `prod`.

The single infrastructure definition scoped to `environmentRef: test`:

| Field | Value |
|-------|-------|
| identifier | `milzackshareddevrcnsh` |
| name | `mi-lz-ack-shared-dev-r-cnsh` |
| type | KubernetesDirect / Kubernetes |
| connectorRef | `mi_lz_ack_shared_dev_r_cnsh` |
| namespace | `cnexp-cncms-test` |
| releaseName | `<+service.name>` |

Defaults already derivable (no decision needed): `CI.app=cncms`,
`CI.dockerfilename=Dockerfile-marriott-fat`, `Build_and_Push.timeout=30m`,
`Deploy_Test.environments.values=test`, `create_monitored_service_enabled=false`,
`tosca_enabled=false`, `canary_increment_list=27`, `deploy_timeout=10m`,
`codebase.build={type: branch, spec.branch: main}`.

## What is needed to proceed

1. **How to confine the run to test** — one of:
   - the exact stage-selection payload for this Harness MCP (which field, which stage identifiers), or
   - confirmation that running all stages is acceptable, which requires explicit high-environment
     confirmation for `stg` **and** `prod` (the hard gate), or
   - a different pipeline that only deploys test, or a new input set prepared by a human on Harness.
2. **`customtag`** — the docker image tag to build and deploy (e.g. a `main`-derived tag).
3. **`Setup_CD` wiring** — `serviceRef` (`cncms` is the likely value), `serviceInputs` (artifact tag +
   values-manifest branches), `environmentRef` (`test`), `infrastructureDefinitions`
   (`milzackshareddevrcnsh` is the only test-scoped option).
4. **`chg_number`** for `Deploy_Test.VerifyCR`, or confirmation that it may be left empty.
5. **Step inserts** `Pre_Build_Step` / `Post_Build_Step` / `Predeployment_step`, or confirmation that
   they may be empty.
6. **`Send_Deployment_Results.cc`**, `dynatrace_key_requests`, `run_events` — values or "leave empty".

No trigger, no pipeline modification, no code change, and no Jira write was performed.
