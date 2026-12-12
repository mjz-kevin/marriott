# 2026-05-25 — Fix `modify_camp_template` Migration on dxp-dev

## Problem

`/admin` on dxp-dev returned 500. Migration job `cncms-db-migrate-*` was in `CrashLoopBackOff`. Three distinct issues, surfaced one at a time:

1. **`20260520_134833_add_api_keys` FK violation.** The auto-generated migration bundled an unrelated FK swap on `_camp_info_bar_v` (parent `_campaign_pages_v` → `_sandbox_pages_v`). Existing dev data with `_parent_id` pointing at old `_campaign_pages_v(2)` failed the new constraint because `_sandbox_pages_v` was empty.
2. **`seed_*_rbac` + `restrict_audience_params_editor` Payload-runtime queries.** These migrations called `payload.find/create/update`. Payload builds queries from the *current source's* collection model, joining `payload_locked_documents_rels` against every collection — including `camp_templates_id`, a column that wouldn't exist until migration #14 ran. Result: queries like `select … "camp_templates_id" = $5 …` errored with `column does not exist`.
3. **`20260525_052723_modify_camp_template` destructive without data migration.** Auto-generated as `DROP TABLE campaign_pages* CASCADE` + `CREATE TABLE camp_templates*` fresh. On dev with real data (4 `campaign_pages` rows, FK refs from `loyalty_pages_blks_campaign_pgnav_item`, `reviews_rels`, `workflows_rels`, `payload_locked_documents_rels`), the new FK constraints couldn't be added because the new tables were empty.

## Solutions

1. **(Colleague) Removed the stray FK swap** from `20260520_134833_add_api_keys.ts`.
2. **(Colleague) Rewrote `src/migrations/helpers/rbac-seed.ts`** to use raw `db.execute(sql\`…\`)` instead of `payload.find/create/update`. Updated all 5 seed migrations + `20260522_134100_restrict_audience_params_editor.ts` to pass `db` through.
3. **Rewrote `modify_camp_template.up()`** to use `ALTER TABLE … RENAME TO` / `ALTER TYPE … RENAME TO` / `ALTER INDEX … RENAME TO` / `RENAME COLUMN` for column-compatible parts (30 table renames, 11 type renames, 5 column renames, 3 index renames). Data preserved end-to-end. Kept `DROP TABLE` + `CREATE TABLE` for 5 truly restructured block tables (`camp_info_bar`, `benefit_card`, `navigation_item`, `promo_header`, `promo_card_content`) — accepted data loss for those blocks only. Down() left untouched.

## Pipeline gotcha

The first redeploy still didn't apply migrations: pipeline run #27 had `Setup_CD_Migration.serviceRef: cncms` instead of `cncmsmigration`, inherited from a prior run due to artifact tag re-use. The `cncmsmigration` service is the only one whose values file (`env/<env>/.../cncmsmigration.yaml`) sets `job.enabled: true` to render the migrate Job. Once the user re-ran with the correct service and a fresh tag, the Job ran and applied all 6 pending migrations cleanly.

Also: the pipeline rolls out the app pod *before* the migrate Job runs (~26 min gap on this run). The app booted against the old schema and errored at startup, but recovered transparently once migrations finished — no pod restart needed.

## Notes

- AGENTS.md: added rules **#11 (no Payload runtime in migrations)** and **#12 (filename order is source of truth for migration order, not `src/migrations/index.ts`)**, plus a pointer to `debug-cncms` for failed deployed migrations.
- `debug-cncms` skill: added "Cluster constraints" (don't spin up new pods, use existing `debug-*` pod) and "Cloning a deployed DB locally" pattern (gzip + `kubectl cp` workaround for `kubectl exec` stdout truncation; version-match `pg_dump`; fresh restore per iteration).
- `devops-harness` skill: added the resolved-input-set endpoint `GET /pipeline/api/pipelines/execution/{planExecutionId}/inputset` — pull this first when actual run behavior diverges from on-disk pipeline/input-set files.
- Final verification: `payload migrate:status` shows 15/15 applied (batches 1, 2, 3). `/admin` healthy, OAuth/SSO flow working.
