/**
 * Integration tests for RBAC Gate 1 access control and role resolution.
 * Tests against a real Payload instance with seeded roles and permissions.
 */
import { describe, it, expect, beforeAll, afterAll } from 'vitest'
import type { Payload, PayloadRequest } from 'payload'
import getCMS from '@/utilities/getCMS'
import { buildAccessFn, createCollectionAccess } from '@/access/rbac/gate1'
import { resolveActiveRole } from '@/access/rbac/resolve-active-role'
import { PERMISSION_KEYS } from '@/access/rbac'
import type { User, RbacRole } from '@/generated/payload-types'

const SLUG_NS = 'rbac-test'

let payload: Payload
let editorRole: RbacRole
let editorUser: User
let adminUser: User
let noRoleUser: User

beforeAll(async () => {
  payload = await getCMS()

  // Clean up any leftover test data
  await cleanupTestData()

  // Create test permission entries if they don't exist
  const existingPerms = await payload.find({
    collection: 'rbac-permissions',
    where: { key: { equals: 'page-layouts:create' } },
    limit: 1,
  })

  if (existingPerms.docs.length === 0) {
    // Seed minimal permissions for testing
    const permKeys = [
      'page-layouts:create',
      'page-layouts:read:own',
      'page-layouts:read:published',
      'page-layouts:update:own-editable-draft',
      'page-layouts:approve:not-submitter-and-workflow-in-review',
      'media:read',
    ]

    for (const key of permKeys) {
      const parts = key.split(':')
      try {
        await payload.create({
          collection: 'rbac-permissions',
          data: {
            key,
            collection: parts[0],
            action: parts[1] as 'create' | 'read' | 'update' | 'delete' | 'approve',
            scope: parts[2] ?? '',
          },
        })
      } catch {
        // Unique-constraint race: global keys a parallel spec or the seed migration may also create.
      }
    }
  }

  // Fetch permission IDs
  const allPerms = await payload.find({
    collection: 'rbac-permissions',
    limit: 200,
    pagination: false,
  })

  const permMap = new Map(allPerms.docs.map((p) => [p.key, p.id]))

  // Create editor role
  const editorPermIds = [
    permMap.get('page-layouts:create'),
    permMap.get('page-layouts:read:own'),
    permMap.get('page-layouts:read:published'),
    permMap.get('page-layouts:update:own-editable-draft'),
    permMap.get('media:read'),
  ].filter((id): id is number => id !== undefined)

  editorRole = await payload.create({
    collection: 'rbac-roles',
    data: {
      name: `${SLUG_NS}-Editor`,
      slug: `${SLUG_NS}-editor`,
      permissions: editorPermIds,
      isDefault: false,
    },
  })

  // Create reviewer role
  const reviewerPermIds = [
    permMap.get('page-layouts:approve:not-submitter-and-workflow-in-review'),
    permMap.get('page-layouts:read:published'),
    permMap.get('media:read'),
  ].filter((id): id is number => id !== undefined)

  await payload.create({
    collection: 'rbac-roles',
    data: {
      name: `${SLUG_NS}-Reviewer`,
      slug: `${SLUG_NS}-reviewer`,
      permissions: reviewerPermIds,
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
  // Clean up users
  const users = await payload.find({
    collection: 'users',
    where: { email: { like: `${SLUG_NS}%` } },
    limit: 50,
  })
  for (const user of users.docs) {
    await payload.delete({ collection: 'users', id: user.id })
  }

  // Clean up roles
  const roles = await payload.find({
    collection: 'rbac-roles',
    where: { slug: { like: `${SLUG_NS}%` } },
    limit: 50,
  })
  for (const role of roles.docs) {
    await payload.delete({ collection: 'rbac-roles', id: role.id })
  }
}

describe('resolveActiveRole', () => {
  it('returns isAdmin=true for admin users', async () => {
    const req = createMockReq(adminUser)
    const ctx = await resolveActiveRole(req)
    expect(ctx.isAdmin).toBe(true)
    expect(ctx.activeRole).toBeNull()
  })

  it('resolves first assigned role when no preference set', async () => {
    const req = createMockReq(editorUser)
    const ctx = await resolveActiveRole(req)
    expect(ctx.isAdmin).toBe(false)
    expect(ctx.activeRole).not.toBeNull()
    expect(ctx.activeRole!.slug).toBe(`${SLUG_NS}-editor`)
  })

  it('returns null activeRole for user with no roles', async () => {
    const req = createMockReq(noRoleUser)
    const ctx = await resolveActiveRole(req)
    expect(ctx.isAdmin).toBe(false)
    expect(ctx.activeRole).toBeNull()
  })

  it('caches result on req.context', async () => {
    const req = createMockReq(editorUser)
    const ctx1 = await resolveActiveRole(req)
    const ctx2 = await resolveActiveRole(req)
    expect(ctx1).toBe(ctx2) // Same reference
  })

  it('resolves permission set correctly', async () => {
    const req = createMockReq(editorUser)
    const ctx = await resolveActiveRole(req)
    expect(ctx.activeRole!.permissions.has('page-layouts:create')).toBe(true)
    expect(ctx.activeRole!.permissions.has('page-layouts:read:own')).toBe(true)
    expect(
      ctx.activeRole!.permissions.has('page-layouts:approve:not-submitter-and-workflow-in-review'),
    ).toBe(false)
  })
})

describe('Gate 1 — createCollectionAccess', () => {
  const access = createCollectionAccess({
    create: [PERMISSION_KEYS['page-layouts'].create],
    read: [PERMISSION_KEYS['page-layouts'].readOwn, PERMISSION_KEYS['page-layouts'].readPublished],
    update: [PERMISSION_KEYS['page-layouts'].updateOwnEditableDraft],
    delete: [],
  })

  it('admin user gets unrestricted access (returns true)', async () => {
    const req = createMockReq(adminUser)
    const result = await access.create({ req })
    expect(result).toBe(true)
  })

  it('editor with matching unscoped key (create) gets true', async () => {
    const req = createMockReq(editorUser)
    const result = await access.create({ req })
    expect(result).toBe(true)
  })

  it('editor with scoped read keys gets OR constraint', async () => {
    const req = createMockReq(editorUser)
    const result = await access.read({ req })

    // Should return a Where object with OR conditions for :own and :published
    expect(result).not.toBe(true)
    expect(result).not.toBe(false)

    const where = result as Record<string, unknown>
    expect(where).toHaveProperty('or')
  })

  it('user without any matching key gets denied (returns false)', async () => {
    const req = createMockReq(noRoleUser)
    const result = await access.create({ req })
    expect(result).toBe(false)
  })

  it('unauthenticated request gets denied', async () => {
    const req = createMockReq(null)
    const result = await access.create({ req })
    expect(result).toBe(false)
  })

  it('user without matching delete key gets denied', async () => {
    const req = createMockReq(editorUser)
    // Delete has no keys configured, so no one gets access
    const result = await access.delete({ req })
    expect(result).toBe(false)
  })
})

describe('Gate 1 — buildAccessFn with scope constraints', () => {
  it(':own scope returns createdBy constraint', async () => {
    const fn = buildAccessFn(['page-layouts:read:own'])
    const req = createMockReq(editorUser)
    const result = await fn({ req })

    expect(result).not.toBe(true)
    expect(result).not.toBe(false)
    const where = result as Record<string, unknown>
    expect(where).toHaveProperty('createdBy')
  })

  it(':published scope returns _status + workflowStatus constraint', async () => {
    const fn = buildAccessFn(['page-layouts:read:published'])
    const req = createMockReq(editorUser)
    const result = await fn({ req })

    expect(result).not.toBe(true)
    expect(result).not.toBe(false)
    const where = result as { and: Array<Record<string, unknown>> }
    expect(where).toHaveProperty('and')
    expect(where.and).toEqual(
      expect.arrayContaining([
        expect.objectContaining({ _status: { equals: 'published' } }),
        expect.objectContaining({
          workflowStatus: { not_in: ['awaitingReview', 'inReview', 'approved'] },
        }),
      ]),
    )
  })

  it('unscoped key returns true (no constraint)', async () => {
    const fn = buildAccessFn(['media:read'])
    const req = createMockReq(editorUser)
    const result = await fn({ req })
    expect(result).toBe(true)
  })
})

// ---------------------------------------------------------------------------
// Helpers
// ---------------------------------------------------------------------------

function createMockReq(user: User | null): PayloadRequest {
  return {
    user: user ? { ...user, collection: 'users' } : null,
    payload,
    context: {},
  } as unknown as PayloadRequest
}
