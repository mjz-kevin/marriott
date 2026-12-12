# Worklog: Disable Local Auth Strategy in Production

**Date:** 2026-07-08
**Task:** Disable email/password login in production so only Marriott SSO is available

---

## Problem

The CMS admin panel exposes local email/password login alongside SSO in all environments. In production, local auth should be disabled — SSO is the only sanctioned auth path. Password-related UI (login form, "Change Password" button, "Force Unlock" button) and APIs (`/login`, `/forgot-password`, `/reset-password`, `/unlock`) should all be disabled in prod.

## Solution

Used Payload's `disableLocalStrategy` option with `{ enableFields: true }` to disable local auth operations and UI while keeping DB columns (`hash`, `salt`, `email`, `lock_until`) intact for schema consistency across environments. Gated by a new `DISABLE_LOCAL_AUTH` env var set only in the prod deployment yamls.

## Issues and Solutions

### 1. Plugin overrides collection-level config

Setting `disableLocalStrategy` on the Users collection config has no effect — the `@payloadcms/plugin-oauth2` always overrides collection-level `auth` with its own `disableLocalStrategy` value (verified in plugin source: it spreads existing auth then sets `disableLocalStrategy`). The setting must live in the plugin config.

### 2. Bare `true` strips auth fields from schema

Setting `disableLocalStrategy: true` (bare boolean) on the plugin causes Payload to strip `email`, `hash`, `salt` from the internal schema. The DB column (`email NOT NULL`) still exists, so `payload.create` during SSO verify fails with `null value in column "email" violates not-null constraint`.

**Fix:** Use `{ enableFields: true }` instead of bare `true`. This disables login/password operations and UI but keeps the fields in Payload's schema so `payload.create` still writes `email`.

### 3. All environments use `NODE_ENV=production`

All deployed environments (dev/perf/stg/prod) run production builds with `NODE_ENV=production`, so `isProduction()` can't distinguish them. Introduced a dedicated `DISABLE_LOCAL_AUTH=true` env var, set only in the prod yamls.

### 4. "Force Unlock" button still visible

With `disableLocalStrategy: { enableFields: true }`, Payload keeps the auth fields section visible (that's what `enableFields` does). The unlock button only checks user permissions — it doesn't check `disableLocalStrategy`. The underlying API does return 403, but the button is confusing.

**Fix:** Set `maxLoginAttempts: 0` on the collection when `DISABLE_LOCAL_AUTH=true`. This disables the lock mechanism (meaningless when nobody can attempt password login) and removes the `unlock` permission from the document, hiding the button.

## What Gets Disabled

When `DISABLE_LOCAL_AUTH=true`:

| Concern | Status |
|---------|--------|
| Login form (email/password fields) | Hidden |
| "Change Password" button on user edit | Hidden |
| "Force Unlock" button on user edit | Hidden |
| `POST /api/users/login` | Returns 403 |
| `POST /api/users/forgot-password` | Returns 403 |
| `POST /api/users/reset-password` | Returns 403 |
| `POST /api/users/unlock` | Returns 403 |
| GraphQL login/forgotPassword/resetPassword/unlock mutations | Removed |
| Create-first-user page | Skipped (first SSO login auto-creates admin) |

## Files Changed

- `src/payload.config.ts` — oAuth2Plugin `disableLocalStrategy` reads `DISABLE_LOCAL_AUTH` env var
- `src/collections/Users.ts` — `maxLoginAttempts: 0` when `DISABLE_LOCAL_AUTH=true`
- `env/prod/mi-lz-ack-shared-prod-r-cnsh/cnexp-cncms-prod/cncms.yaml` — added `DISABLE_LOCAL_AUTH=true`
- `env/prod/mi-lz-ack-shared-prod-r-cnsz/cnexp-cncms-prod/cncms.yaml` — added `DISABLE_LOCAL_AUTH=true`
- `.env.example` — documented the new env var

## Notes

- First SSO login on empty DB auto-creates an admin user (existing `beforeValidate` hook sets `isAdmin: true` when `totalDocs === 0`).
- `{ enableFields: true }` keeps DB schema identical across environments — no env-specific migrations needed, and local auth can be re-enabled by removing the env var.
- Dev/perf/stg environments retain local password login for convenience and emergency access.
- To test locally: `DISABLE_LOCAL_AUTH=true NODE_ENV=production pnpm build && DISABLE_LOCAL_AUTH=true SSO_ENABLED=true pnpm start`.
