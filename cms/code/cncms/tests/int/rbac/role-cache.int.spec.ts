/**
 * Integration tests for RBAC role caching — verifies Redis-backed caching
 * for resolved roles, including invalidation.
 */
import { describe, it, expect, beforeAll, afterAll } from 'vitest'
import type { Payload } from 'payload'
import getCMS from '@/utilities/getCMS'
import type { User, RbacRole } from '@/generated/payload-types'
import { resolveActiveRole, ACTIVE_ROLE_PREFERENCE_KEY } from '@/access/rbac/resolve-active-role'
import {
  buildRoleCacheKey,
  getCachedResolvedRole,
  tryGetCacheManager,
} from '@/access/rbac/role-cache'
import type { PayloadRequest } from 'payload'

const SLUG_NS = 'role-cache-test'

let payload: Payload
let editorRole: RbacRole
let reviewerRole: RbacRole
let editorUser: User
let adminUser: User
let noRoleUser: User

/** Creates a minimal PayloadRequest-like object for testing. */
function createMockReq(user: User | null): PayloadRequest {
  return {
    payload,
    user,
    context: {},
  } as unknown as PayloadRequest
}

beforeAll(async () => {
  payload = await getCMS()

  // Clean up any leftover test data
  await cleanupTestData()

  // Seed permissions
  const permKeys = [
    'page-layouts:create',
    'page-layouts:read:own',
    'page-layouts:update:own-editable-draft',
  ]

  const existingPerms = await payload.find({
    collection: 'rbac-permissions',
    where: { key: { in: permKeys } },
    limit: 100,
  })

  const existingPermKeys = new Set(existingPerms.docs.map((p) => p.key))
  for (const key of permKeys) {
    if (existingPermKeys.has(key)) continue
    const parts = key.split(':')
    try {
      await payload.create({
        collection: 'rbac-permissions',
        data: {
          key,
          collection: parts[0],
          action: parts[1] as 'create' | 'read' | 'update',
          scope: parts[2] ?? '',
        },
      })
    } catch {
      // Unique-constraint race: global keys a parallel spec or the seed migration may also create.
    }
  }

  const allPerms = await payload.find({
    collection: 'rbac-permissions',
    limit: 200,
    pagination: false,
  })
  const permMap = new Map(allPerms.docs.map((p) => [p.key, p.id]))

  // Create roles
  const editorPermIds = permKeys
    .map((k) => permMap.get(k))
    .filter((id): id is number => id !== undefined)

  editorRole = await payload.create({
    collection: 'rbac-roles',
    data: {
      name: `${SLUG_NS}-Editor`,
      slug: `${SLUG_NS}-editor`,
      permissions: editorPermIds,
      isDefault: false,
    },
  })

  reviewerRole = await payload.create({
    collection: 'rbac-roles',
    data: {
      name: `${SLUG_NS}-Reviewer`,
      slug: `${SLUG_NS}-reviewer`,
      permissions: [],
      isDefault: false,
    },
  })

  // Create admin user FIRST so the Users beforeValidate hook (which forces
  // isAdmin=true for the very first user in an empty DB) doesn't hijack
  // subsequent non-admin test users.
  adminUser = await payload.create({
    collection: 'users',
    data: {
      email: `${SLUG_NS}-admin@test.com`,
      password: 'test-password-123',
      eid: `${SLUG_NS}-admin`,
      roles: [],
      isAdmin: true,
    },
  })

  editorUser = await payload.create({
    collection: 'users',
    data: {
      email: `${SLUG_NS}-editor@test.com`,
      password: 'test-password-123',
      eid: `${SLUG_NS}-editor`,
      roles: [editorRole.id],
      isAdmin: false,
    },
  })

  noRoleUser = await payload.create({
    collection: 'users',
    data: {
      email: `${SLUG_NS}-norole@test.com`,
      password: 'test-password-123',
      eid: `${SLUG_NS}-norole`,
      roles: [],
      isAdmin: false,
    },
  })
})

afterAll(async () => {
  await cleanupTestData()
})

async function cleanupTestData() {
  const users = await payload.find({
    collection: 'users',
    where: { email: { like: `${SLUG_NS}%` } },
    limit: 100,
  })
  for (const u of users.docs) {
    // Clean preferences for this user
    const prefs = await payload.find({
      collection: 'payload-preferences',
      where: {
        and: [{ key: { equals: ACTIVE_ROLE_PREFERENCE_KEY } }, { 'user.value': { equals: u.id } }],
      },
      limit: 100,
    })
    for (const p of prefs.docs) {
      await payload.delete({ collection: 'payload-preferences', id: p.id })
    }
    await payload.delete({ collection: 'users', id: u.id })
  }

  const roles = await payload.find({
    collection: 'rbac-roles',
    where: { slug: { like: `${SLUG_NS}%` } },
    limit: 100,
  })
  for (const r of roles.docs) {
    await payload.delete({ collection: 'rbac-roles', id: r.id })
  }
}

describe('RBAC Role Cache', () => {
  describe('resolveActiveRole caches to Redis', () => {
    it('populates Redis cache on first call', async () => {
      const cache = tryGetCacheManager()
      if (!cache) {
        // Skip if no cache manager (e.g., no Redis configured)
        return
      }

      // Clear any existing cache entries
      const roleKey = buildRoleCacheKey(cache, editorRole.id)
      await cache.keyv.delete(roleKey)

      // First call — should query DB and populate cache
      const req = createMockReq(editorUser)
      const ctx = await resolveActiveRole(req)

      expect(ctx.isAdmin).toBe(false)
      expect(ctx.activeRole).not.toBeNull()
      expect(ctx.activeRole!.id).toBe(editorRole.id)
      expect(ctx.activeRole!.slug).toBe(`${SLUG_NS}-editor`)
      expect(ctx.activeRole!.permissions.size).toBeGreaterThan(0)

      // Verify role cache was populated
      const cachedRole = await getCachedResolvedRole(cache, editorRole.id)
      expect(cachedRole).not.toBeNull()
      expect(cachedRole!.id).toBe(editorRole.id)
      expect(cachedRole!.permissions).toBeInstanceOf(Set)
      expect(cachedRole!.permissions.has('page-layouts:create')).toBe(true)
    })

    it('returns cached result on subsequent call with fresh req', async () => {
      const cache = tryGetCacheManager()
      if (!cache) return

      // Call with a fresh req (no req.context cache)
      const req = createMockReq(editorUser)
      const ctx = await resolveActiveRole(req)

      // Should still resolve correctly (from Redis)
      expect(ctx.activeRole).not.toBeNull()
      expect(ctx.activeRole!.id).toBe(editorRole.id)
      expect(ctx.activeRole!.permissions.has('page-layouts:create')).toBe(true)
    })

    it('uses req.context cache within same request', async () => {
      const req = createMockReq(editorUser)

      // First call
      const ctx1 = await resolveActiveRole(req)
      // Second call — should use req.context, not even Redis
      const ctx2 = await resolveActiveRole(req)

      // Same object reference (req.context cache)
      expect(ctx1).toBe(ctx2)
    })
  })

  describe('admin and no-role users bypass cache', () => {
    it('admin user bypasses role resolution entirely', async () => {
      const req = createMockReq(adminUser)
      const ctx = await resolveActiveRole(req)

      expect(ctx.isAdmin).toBe(true)
      expect(ctx.activeRole).toBeNull()
    })

    it('unauthenticated request bypasses role resolution', async () => {
      const req = createMockReq(null)
      const ctx = await resolveActiveRole(req)

      expect(ctx.isAdmin).toBe(false)
      expect(ctx.activeRole).toBeNull()
    })

    it('user with no roles gets null activeRole', async () => {
      const req = createMockReq(noRoleUser)
      const ctx = await resolveActiveRole(req)

      expect(ctx.isAdmin).toBe(false)
      expect(ctx.activeRole).toBeNull()
    })
  })

  describe('serialization round-trip', () => {
    it('preserves all fields through cache serialization', async () => {
      const cache = tryGetCacheManager()
      if (!cache) return

      const cachedRole = await getCachedResolvedRole(cache, editorRole.id)
      expect(cachedRole).not.toBeNull()
      expect(cachedRole!.id).toBe(editorRole.id)
      expect(cachedRole!.name).toBe(`${SLUG_NS}-Editor`)
      expect(cachedRole!.slug).toBe(`${SLUG_NS}-editor`)
      expect(cachedRole!.permissions).toBeInstanceOf(Set)
      expect(cachedRole!.permissions.size).toBeGreaterThan(0)
    })
  })

  describe('invalidation on role change', () => {
    it('invalidates role cache when role is edited', async () => {
      const cache = tryGetCacheManager()
      if (!cache) return

      // Verify cache is populated
      const before = await getCachedResolvedRole(cache, editorRole.id)
      expect(before).not.toBeNull()

      // Edit the role — afterChange hook should invalidate cache
      await payload.update({
        collection: 'rbac-roles',
        id: editorRole.id,
        data: { name: `${SLUG_NS}-Editor-Updated` },
      })

      // Cache should be invalidated
      const after = await getCachedResolvedRole(cache, editorRole.id)
      expect(after).toBeUndefined()

      // Next resolveActiveRole should re-fetch from DB
      const req = createMockReq(editorUser)
      const ctx = await resolveActiveRole(req)
      expect(ctx.activeRole).not.toBeNull()
      expect(ctx.activeRole!.name).toBe(`${SLUG_NS}-Editor-Updated`)

      // Cache should be re-populated
      const repopulated = await getCachedResolvedRole(cache, editorRole.id)
      expect(repopulated).not.toBeNull()
      expect(repopulated!.name).toBe(`${SLUG_NS}-Editor-Updated`)

      // Restore original name
      await payload.update({
        collection: 'rbac-roles',
        id: editorRole.id,
        data: { name: `${SLUG_NS}-Editor` },
      })
    })
  })

  describe('role switch resolves from DB preference', () => {
    it('resolves correct role after preference is set (role switch)', async () => {
      // Assign both roles to editor user and re-fetch to get updated object
      const updatedUser = await payload.update({
        collection: 'users',
        id: editorUser.id,
        data: { roles: [editorRole.id, reviewerRole.id] },
      })

      // Set preference to reviewer role (simulates what RoleSwitcher does).
      // The `user` field is auto-populated from req.user via beforeValidate hook.
      const saveReq = createMockReq(updatedUser)
      // eslint-disable-next-line @typescript-eslint/no-unsafe-function-type -- payload.create typed for app collections; payload-preferences is internal
      await (payload.create as Function)({
        collection: 'payload-preferences',
        data: {
          key: ACTIVE_ROLE_PREFERENCE_KEY,
          value: reviewerRole.id,
        },
        req: saveReq,
      })

      // Resolve with a fresh req using the updated user — should pick reviewer from DB
      const req = createMockReq(updatedUser)
      const ctx = await resolveActiveRole(req)
      expect(ctx.activeRole).not.toBeNull()
      expect(ctx.activeRole!.id).toBe(reviewerRole.id)

      // Cleanup: remove preference and restore single role
      const prefs = await payload.find({
        collection: 'payload-preferences',
        where: {
          and: [
            { key: { equals: ACTIVE_ROLE_PREFERENCE_KEY } },
            { 'user.value': { equals: editorUser.id } },
          ],
        },
        limit: 10,
      })
      for (const p of prefs.docs) {
        await payload.delete({ collection: 'payload-preferences', id: p.id })
      }
      await payload.update({
        collection: 'users',
        id: editorUser.id,
        data: { roles: [editorRole.id] },
      })
    })
  })
})
