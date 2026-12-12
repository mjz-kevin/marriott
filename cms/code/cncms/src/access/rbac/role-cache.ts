/**
 * RBAC Role Cache — Redis-backed caching for resolved roles to eliminate
 * redundant DB queries across HTTP requests.
 *
 * Cache layer:
 * - Resolved role: roleId → { id, name, slug, permissions[] } (configurable TTL)
 *
 * Note: Active-role preferences are NOT cached here — they're always read
 * from DB to ensure role switches take effect immediately.
 *
 * Uses the shared CacheManager (Keyv/Redis) singleton. Falls back gracefully
 * to DB queries if Redis is unavailable.
 */

import type { CacheManager } from '@/plugins/cache-manager'
import { getCacheManager } from '@/plugins/cache-manager'

import type { ResolvedRole, RoleId } from './types'

/** Returns the CacheManager singleton, or null if not yet configured. */
export function tryGetCacheManager(): CacheManager | null {
  try {
    return getCacheManager()
  } catch {
    // CacheManager not configured yet (e.g., during early boot)
    return null
  }
}

/** JSON-safe representation of ResolvedRole (Set → string[]) */
export interface SerializedResolvedRole {
  id: RoleId
  name: string
  slug: string
  permissions: string[]
}

// Cache key segment (appended after CacheManager's keyPrefix, e.g. cncms:v1)
const RBAC_ROLE_PREFIX = 'rbac:role' // cncms:v1:rbac:role:{roleId}

export const RBAC_ROLE_TTL_SECONDS = parseTtlEnv('RBAC_ROLE_CACHE_TTL', 86400)

function parseTtlEnv(envVar: string, defaultValue: number): number {
  const raw = process.env[envVar]
  if (!raw) return defaultValue
  const parsed = parseInt(raw, 10)
  return Number.isFinite(parsed) && parsed > 0 ? parsed : defaultValue
}

// ---------------------------------------------------------------------------
// Key builders
// ---------------------------------------------------------------------------

export function buildRoleCacheKey(cache: CacheManager, roleId: RoleId): string {
  return cache.buildKey({ keyParts: [RBAC_ROLE_PREFIX, roleId] })
}

// ---------------------------------------------------------------------------
// Serialization helpers
// ---------------------------------------------------------------------------

function serializeRole(role: ResolvedRole): SerializedResolvedRole {
  return {
    id: role.id,
    name: role.name,
    slug: role.slug,
    permissions: [...role.permissions],
  }
}

function deserializeRole(data: SerializedResolvedRole): ResolvedRole {
  return {
    id: data.id,
    name: data.name,
    slug: data.slug,
    permissions: new Set(data.permissions),
  }
}

// ---------------------------------------------------------------------------
// Resolved role cache
// ---------------------------------------------------------------------------

/**
 * Returns the cached resolved role for a role ID.
 * - `undefined` = cache miss (no entry)
 * - `null` = cached "role not found"
 * - `ResolvedRole` = cached role with permissions as Set<string>
 */
export async function getCachedResolvedRole(
  cache: CacheManager,
  roleId: RoleId,
): Promise<null | ResolvedRole | undefined> {
  const key = buildRoleCacheKey(cache, roleId)
  const value = await cache.keyv.get<null | SerializedResolvedRole>(key)

  if (value === undefined) return undefined
  if (value === null) return null

  return deserializeRole(value)
}

export async function setCachedResolvedRole(
  cache: CacheManager,
  roleId: RoleId,
  role: null | ResolvedRole,
): Promise<void> {
  const key = buildRoleCacheKey(cache, roleId)
  const serialized = role ? serializeRole(role) : null
  await cache.keyv.set(key, serialized, RBAC_ROLE_TTL_SECONDS * 1000)
}

export async function invalidateResolvedRole(cache: CacheManager, roleId: RoleId): Promise<void> {
  const key = buildRoleCacheKey(cache, roleId)
  await cache.keyv.delete(key)
}
