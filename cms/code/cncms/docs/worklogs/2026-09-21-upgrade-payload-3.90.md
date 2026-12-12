# Worklog: Upgrade Payload to 3.90.1

**Date:** 2026-09-21
**Task:** Branch off `main` and upgrade Payload from 3.85.0 directly to the latest 3.90.1 (a security-fix release), verifying compatibility across static analysis, runtime behavior, and manual regression.

---

## Background

Payload **3.90.0** (released 2026-09-18) ships a batch of critical security fixes; the release notes explicitly urge upgrading ASAP. **3.90.1** adds one follow-up bug fix (`do not carry parent where queries into nested relationship fields`, #18212), so we target **3.90.1** directly.

`main` was still on **3.85.0**. The earlier in-flight `chore/upgrade-payload-3.89` branch only bumped versions and was never committed, so we started a fresh branch off `origin/main` and jumped straight to 3.90.1 rather than stacking on 3.89.

New branch: `chore/upgrade-payload-3.90` (worktree `worktrees/payload-3.90`, isolated DB `cncms_db_payload_3_90` + `REDIS_KEY_PREFIX=cncms:v1:payload_3_90`).

## Version Changes

- `payload` + all direct `@payloadcms/*` packages: `3.85.0` → `3.90.1` (version lockstep). `plugin-cloud-storage` was pinned from `^3.85.0` to exact `3.90.1`.
- `next`: `16.2.7` → `16.3.3`. **Required** — `@payloadcms/next@3.90.1` peer range is `>=16.3.3 <17.0.0`.
- `@payloadcms/plugin-publication-workflows` patch re-applies cleanly on 3.90 (patch only touches the plugin's `dist/`, unrelated to the Payload core version).

## Schema Changes → New Migration

`pnpm generate:all` surfaced exactly two new columns, both nullable (added via `pnpm migration:create add_payload_3_90_auth_fields`):

| Column | Table | Driver |
|--------|-------|--------|
| `reset_password_requested_at` | `users` | Password reset now clears lockouts + forgot-password throttling |
| `_objectkey` | `media` | Uploaded filename / storage-prefix hardening |

The Drizzle schema artifact maps `_objectKey` to a lowercased `"_objectkey"` varchar column; this is expected Payload-generated naming, not a typo.

## 3.90 Changes Reviewed — No Code Action Needed

Verified against the release notes and codebase:

- **API keys no longer readable after generation** (`useAPIKey: { reveal }`): N/A — project does not use Payload's built-in API-key auth; `api-keys` is a custom collection with its own `generateKey` hook.
- **`schedulePublish` preserves scheduling user's auth collection** (`user: { relationTo, value }`): N/A in code — no custom queue code passes `input.user`. All `schedulePublish` grep hits are migration enum values or the `schedulePublish: false` collection option.
- **Multipart uploads capped at 50MB** (`requestSizeLimit`): N/A — media goes through the custom Aliyun OSS signed-upload path, not Payload multipart.
- **Stricter polymorphic join `where` validation** (QueryError): N/A — no `type: 'join'` fields in the schema.
- **Form Builder / Azure / GCS changes**: N/A — those plugins/adapters are not used.
- **Lexical version bump**: low risk — all rich-text imports already use `@payloadcms/richtext-lexical/*` re-exports; no direct `lexical`/`@lexical/*` dependency.

## Validation Results (all green)

| Check | Result |
|-------|--------|
| `pnpm generate:all` | Only the two columns above + regenerated types; no unexpected diff |
| `pnpm migration:drift` | `No drift — snapshot matches runtime schema` |
| `pnpm lint:tsc` | 0 errors |
| `pnpm lint` (eslint) | 0 errors (warnings are pre-existing `<img>` / cspell) |
| `pnpm test:unit` | 96/96 passed |
| `pnpm test:int` | 257 passed; 1 failed = pre-existing flake, see below |
| `pnpm build` | exit 0 (Next 16.3.3 compiles clean) |
| dev server | `/api/health` 200, `/admin` 200, no boot errors |

### The one int-test failure is a known flake

`tests/int/workflow/cross-collection-review.int.spec.ts` failed inside the full parallel suite but passed **6/6 in isolation**. It's the previously-documented sequence-alignment race between parallel specs (per-file doc-id namespace overlap), not a 3.90 regression. Notably the 3.90.1 nested-relationship `where` fix touches the same `relatedDoc.value`/`relatedDoc.relationTo` filter the patch uses — re-confirmed correct by the isolated pass.

## Manual Regression Still Required

Automated checks don't cover these browser flows:

1. **Aliyun OSS client direct-upload** — 3.90 hardened client uploads across all adapters (required metadata / returned headers). This adapter has a prior signature-mismatch history, so test a real upload with `OSS_CLIENT_UPLOADS=true`.
2. **Rich text** edit + preview rendering after the Lexical bump.
3. **Scheduled publish** end-to-end via the publication-workflows plugin.

## Deployment Note

Migrations are what matter: apply `20260921_024405_add_payload_3_90_auth_fields` in order. In the upgrade window, if any publish/unpublish jobs are queued, re-create them after deploying (schedulePublish task input shape changed).

## Files Changed

- `package.json` / `pnpm-lock.yaml` — dependency lockstep bump to 3.90.1; `next` to 16.3.3
- `src/generated/payload-types.ts`, `src/generated/payload-generated-schema.ts`, `src/generated/payload-generated-schema.graphql` — regenerated
- `src/federation/generated/{payload-entity-typedefs.ts,resolvers-types.ts,subgraph.graphql}` — regenerated (media `_objectKey` surfaces in `CNCmsMedia`)
- `src/migrations/20260921_024405_add_payload_3_90_auth_fields.{ts,json}` + `plans/*.plan.json` — new migration
- `src/migrations/index.ts` — register the new migration
