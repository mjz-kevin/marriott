/**
 * Active Role Resolution — resolves the user's active role and permission set.
 *
 * The active role is stored in payload-preferences (key: "active-role").
 *
 * Caching strategy:
 * 1. req.rbac — per-request (avoids repeated work within a single HTTP request)
 * 2. Redis — only for resolved roles (role ID → permissions). Preferences are
 *    always queried from DB (one lightweight query per request) to ensure role
 *    switches take effect immediately without invalidation complexity.
 */

import type { PayloadRequest } from 'payload'
import type { RbacPermission, RbacRole, User } from '@/generated/payload-types'
import type { CacheManager } from '@/plugins/cache-manager'
import { getCachedResolvedRole, setCachedResolvedRole, tryGetCacheManager } from './role-cache'
import type { RbacContext, ResolvedRole, RoleId } from './types'

const ACTIVE_ROLE_PREFERENCE_KEY = 'active-role'

/**
 * Resolves the user's active role and builds the permission set.
 * Result is cached on req.rbac for the request lifecycle, and
 * on Redis for cross-request deduplication.
 */
export async function resolveActiveRole(req: PayloadRequest): Promise<RbacContext> {
  // Layer 1: per-request cache (avoids even a Redis round-trip)
  if (req.rbac) {
    return req.rbac
  }

  const user = req.user as User | null | undefined

  // No user — unauthenticated request
  if (!user) {
    const ctx: RbacContext = { activeRole: null, isAdmin: false }
    req.rbac = ctx
    return ctx
  }

  // Admin bypass — no role resolution needed
  if (user.isAdmin) {
    const ctx: RbacContext = { activeRole: null, isAdmin: true }
    req.rbac = ctx
    return ctx
  }

  // No roles assigned
  const userRoles = user.roles
  if (!userRoles || userRoles.length === 0) {
    const ctx: RbacContext = { activeRole: null, isAdmin: false }
    req.rbac = ctx
    return ctx
  }

  // Layer 2: Redis cache for resolved role (role→permissions) only.
  // Preference is always fetched from DB to ensure immediate effect of role switches.
  const cache = tryGetCacheManager()

  // Get the user's preferred active role directly from DB
  const preferredRoleId = await getActiveRolePreference(req, user.id)

  // Resolve which role to use from cache or DB
  const resolvedRole = await resolveRoleFromPreference(req, userRoles, preferredRoleId, cache)

  const ctx: RbacContext = { activeRole: resolvedRole, isAdmin: false }
  req.rbac = ctx
  return ctx
}

/**
 * Check if the current user has a specific permission key via their active role.
 */
export async function hasPermission(req: PayloadRequest, key: string): Promise<boolean> {
  const ctx = await resolveActiveRole(req)
  if (ctx.isAdmin) return true
  if (!ctx.activeRole) return false
  return ctx.activeRole.permissions.has(key)
}

/**
 * Get the cached RBAC context from req, or null if not yet resolved.
 */
export function getRbacContext(req: PayloadRequest): RbacContext | null {
  return req.rbac ?? null
}

// ---------------------------------------------------------------------------
// Internal helpers
// ---------------------------------------------------------------------------

async function getActiveRolePreference(
  req: PayloadRequest,
  userId: User['id'],
): Promise<RoleId | null> {
  // Always query DB — preference changes must take effect immediately.
  // Per-request deduplication is handled by req.rbac at the caller level.
  let result: RoleId | null = null
  try {
    const prefs = await req.payload.find({
      collection: 'payload-preferences',
      where: {
        and: [
          { key: { equals: ACTIVE_ROLE_PREFERENCE_KEY } },
          { 'user.value': { equals: userId } },
          { 'user.relationTo': { equals: 'users' } },
        ],
      },
      limit: 1,
      depth: 0,
      req,
    })

    if (prefs.docs.length > 0) {
      const value = prefs.docs[0].value
      if (typeof value === 'number') result = value
      else if (typeof value === 'string') {
        const parsed = parseInt(value, 10)
        result = isNaN(parsed) ? null : parsed
      }
    }
  } catch {
    req.payload.logger.warn('Failed to read active-role preference')
  }

  return result
}

async function resolveRoleFromPreference(
  req: PayloadRequest,
  userRoles: (number | RbacRole)[],
  preferredRoleId: RoleId | null,
  cache: CacheManager | null,
): Promise<ResolvedRole | null> {
  // Extract role IDs from the user's assigned roles
  const assignedRoleIds = userRoles.map((r) => (typeof r === 'number' ? r : r.id))

  // Determine which role to use
  let targetRoleId: RoleId

  if (preferredRoleId !== null && assignedRoleIds.includes(preferredRoleId)) {
    // Preferred role is still assigned — use it
    targetRoleId = preferredRoleId
  } else {
    // No preference or preference is stale — use first assigned role
    targetRoleId = assignedRoleIds[0]
  }

  // Try Redis cache first
  if (cache) {
    try {
      const cached = await getCachedResolvedRole(cache, targetRoleId)
      if (cached !== undefined) {
        return cached
      }
    } catch {
      req.payload.logger.warn('RBAC role cache: failed to read resolved role from cache')
    }
  }

  // Cache miss — fetch from DB
  let resolvedRole: ResolvedRole | null = null
  try {
    const role = await req.payload.findByID({
      collection: 'rbac-roles',
      id: targetRoleId,
      depth: 1, // Populate permissions relationship
      req,
    })

    if (role) {
      // Build permission set from populated permissions
      const permissions = new Set<string>()
      if (role.permissions && Array.isArray(role.permissions)) {
        for (const perm of role.permissions) {
          if (typeof perm === 'number') continue
          const permission = perm as RbacPermission
          if (permission.key) {
            permissions.add(permission.key)
          }
        }
      }

      resolvedRole = {
        id: role.id,
        name: role.name,
        slug: role.slug,
        permissions,
      }
    }
  } catch {
    req.payload.logger.error(`Failed to resolve role ID ${targetRoleId}`)
  }

  // Write to cache (even null — indicates "role not found")
  if (cache) {
    try {
      await setCachedResolvedRole(cache, targetRoleId, resolvedRole)
    } catch {
      req.payload.logger.warn('RBAC role cache: failed to write resolved role to cache')
    }
  }

  return resolvedRole
}

export { ACTIVE_ROLE_PREFERENCE_KEY }
