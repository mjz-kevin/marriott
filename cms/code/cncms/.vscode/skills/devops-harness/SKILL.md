---
name: devops-harness
description: 'Query the Marriott Harness CI/CD platform via REST API to check pipeline execution status, drill into stage/step progress, and diagnose failures. Use when the user pastes a Harness URL (https://marriott.harness.io/...) or asks "how is the deployment going", "is the migration pipeline running", "what step is X stuck on", or otherwise wants live status of a Harness pipeline run.'
user-invocable: true
---

# DevOps — Harness

- **Auth**: `MARRIOTT_HARNESS_API_KEY` from `.env`, sent as `x-api-key` header. If missing, ask user to create one: https://marriott.harness.io → click your **email (bottom-left)** → **Profile Overview** → scroll to **My API Keys** → **+ API Key** → **+ Token** → copy value into `.env`. Never echo or commit it.
- **API host**: `https://app.harness.io` (the UI host `marriott.harness.io` returns HTML).
- **Execution summary**: `GET /pipeline/api/pipelines/execution/v2/{planExecutionId}?accountIdentifier=...&orgIdentifier=...&projectIdentifier=...` — returns top-level `status` and `layoutNodeMap` (stages keyed by `nodeUuid`).
- **Drill into a stage**: add `&stageNodeId={nodeUuid}` — response gains `executionGraph.nodeMap` with step-level `status`, `startTs`, `endTs`, `failureInfo`.
- **Compiled YAML (resolved inputs) for a run**: `GET /pipeline/api/pipelines/execution/{planExecutionId}/inputset?accountIdentifier=...&orgIdentifier=...&projectIdentifier=...` — returns raw YAML. Pull this first when actual run behavior diverges from on-disk pipeline/input-set files (Harness re-uses prior-run inputs on retriggers).
- **Read-only** — don't trigger or modify pipelines from this skill.
- **New deployments**: never offer to run a pipeline yourself. Ask the user to run it in the browser and link them to the main pipeline's executions page (see below).

## cncms pipeline info

- **accountIdentifier**: `v9v9EP_lQrehegNHrzmF9Q`
- **orgIdentifier**: `cnexperience`
- **projectIdentifier**: `cncms`
- **Main pipeline**: `cncms-CICD-Migration` (id `cncms_cicd_custom_migration`) — build, deploy to lower envs, and run DB migrations.
- **Pipelines list**: https://marriott.harness.io/ng/account/v9v9EP_lQrehegNHrzmF9Q/all/orgs/cnexperience/projects/cncms/pipelines
- **Main pipeline executions**: https://marriott.harness.io/ng/account/v9v9EP_lQrehegNHrzmF9Q/all/orgs/cnexperience/projects/cncms/pipelines/cncms_cicd_custom_migration/executions
