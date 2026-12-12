# 2026-05-20 — API Key–Based Preview Draft Access

## Summary

Replaced the Authorization header + user whitelist approach with an API key–based
`previewSecret` query argument for subgraph draft preview access.

## Changes

- Created `api-keys` collection with auto-generated keys (`cncms_pk_*` prefix),
  active toggle, optional expiration, and last-used tracking.
- Changed all 6 draft-enabled query resolvers from `requestDraft: Boolean` to
  `previewSecret: String`.
- Removed `preview-access-whitelist` collection, `decodeToken.ts`,
  `assertDraftAccess.ts`, and Authorization header processing from the route.
- Added RBAC permission keys (`api-keys:create/read/update/delete`) assigned to
  the Reviewer role.
- Each key usage creates an audit log entry and updates `lastUsedAt`/`lastUsedInfo`
  on the key record (fire-and-forget, non-blocking).

## Problems & Solutions

| Problem | Solution |
|---------|----------|
| JWT/Basic tokens couldn't be verified without IdP signing keys | Replaced with direct API key lookup — no cryptographic verification needed |
| Authorization header requires gateway forwarding config | `previewSecret` travels inside the GraphQL operation body — transparent to gateways |
| No visibility into which keys are actively used | Added `lastUsedAt` field + audit log per usage |
| Old whitelist had no expiration support | New collection has optional `expiresAt` date field |

## Notes

- The `graphQL: false` setting on the collection prevents key values from being
  queryable via the admin GraphQL endpoint (security hardening).
- Old migration `20260519_130119_add_preview_access_whitelist` was removed since
  it was never deployed. Fresh migration `20260520_104759_add_api_keys` replaces it.
- `lastUsedAt` update is async (fire-and-forget) to avoid adding latency to
  preview queries.
