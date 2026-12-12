# RBAC Performance — Redis-Cached Role Resolution

## Problem

After applying RBAC access control, admin panel page navigation became
noticeably slow. Root cause: `resolveActiveRole()` made 2 DB queries per HTTP
request (payload-preferences lookup + rbac-roles findByID with depth:1). The
`req.context` cache only helped within a single request, but page navigation
fires multiple separate HTTP requests, each triggering the same DB queries.

## Solution

Added Redis-backed caching using the existing cache-manager (Keyv/Redis)
infrastructure. Two-layer approach:

1. **req.context** — per-request fast path (0ms, avoids even Redis round-trip)
2. **Redis** — cross-request deduplication (1-2ms vs 10-20ms per DB query)

Two cache keys:
- `cncms:v1:rbac:pref:{userId}` — active role preference (60s TTL)
- `cncms:v1:rbac:role:{roleId}` — resolved role with permissions (120s TTL)

## Invalidation

- **Role edit/delete**: `afterChange`/`afterDelete` hooks on `rbac-roles`
  invalidate the specific role cache entry.
- **Role switch**: `afterChange` hook on `payload-preferences` invalidates the
  user's preference cache when `key === 'active-role'`.
- **Permission edits**: TTL-based only (120s). Permission key changes are
  extremely rare admin-only operations — not worth pattern-delete complexity.

## Files Changed

- `src/access/rbac/role-cache.ts` — cache helpers + `tryGetCacheManager`
- `src/access/rbac/role-cache-invalidation.ts` — invalidation hooks
- `src/access/rbac/resolve-active-role.ts` — two-layer cache integration
- `src/collections/RbacRoles/index.ts` — registered invalidation hooks
- `src/plugins/rbac-publish-button.ts` — appended preference hook to
  `payload-preferences` (internal collection, requires plugin pattern)
- `tests/int/rbac/role-cache.int.spec.ts` — 8 integration tests

## Notes

- Evaluated CASL.js — would not help since the bottleneck is DB queries for
  role resolution, not the permission check itself (already O(1) via Set.has).
- Evaluated in-memory LRU (Option 3) vs Redis (Option 4). Chose Redis for
  consistency with existing cache-manager patterns and cross-instance
  invalidation in multi-instance deployments.
- `Set<string>` does not serialize to JSON — cache layer converts to/from
  `string[]` via `SerializedResolvedRole`.
- Graceful fallback: if Redis is unavailable, falls back to direct DB queries.
