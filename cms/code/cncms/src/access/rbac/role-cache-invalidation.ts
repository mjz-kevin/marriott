/**
 * RBAC Role Cache Invalidation Hooks — clears cached role data from Redis
 * when roles or permissions change.
 *
 * Registered on:
 * - `rbac-roles` (afterChange, afterDelete) → invalidate specific role cache
 *
 * Note: Active-role preferences are NOT cached in Redis (always read from DB)
 * to ensure role switches take effect immediately without invalidation issues.
 * Permission changes (`rbac-permissions`) rely on TTL-based expiry (86400s)
 * rather than explicit invalidation — permission edits are extremely rare
 * admin-only operations.
 */

import type { CollectionAfterChangeHook, CollectionAfterDeleteHook, PayloadRequest } from 'payload'

import { invalidateResolvedRole, tryGetCacheManager } from './role-cache'

function warnOnError(req: PayloadRequest, context: string, error: unknown): void {
  req.payload.logger.warn(
    { module: 'rbac-cache-invalidation', error },
    `Failed to invalidate ${context}`,
  )
}

// ---------------------------------------------------------------------------
// rbac-roles hooks
// ---------------------------------------------------------------------------

/** Invalidates the resolved role cache entry when a role is edited. */
export const invalidateRoleCacheAfterChange: CollectionAfterChangeHook = async ({ doc, req }) => {
  const cache = tryGetCacheManager()
  if (!cache) return doc

  const roleId = typeof doc.id === 'number' ? doc.id : parseInt(String(doc.id), 10)
  if (isNaN(roleId)) return doc

  try {
    await invalidateResolvedRole(cache, roleId)
  } catch (error) {
    warnOnError(req, `role cache for role ${roleId}`, error)
  }

  return doc
}

/** Invalidates the resolved role cache entry when a role is deleted. */
export const invalidateRoleCacheAfterDelete: CollectionAfterDeleteHook = async ({
  doc,
  id,
  req,
}) => {
  const cache = tryGetCacheManager()
  if (!cache) return doc

  const roleId = typeof id === 'number' ? id : parseInt(String(id), 10)
  if (isNaN(roleId)) return doc

  try {
    await invalidateResolvedRole(cache, roleId)
  } catch (error) {
    warnOnError(req, `role cache for deleted role ${roleId}`, error)
  }

  return doc
}
