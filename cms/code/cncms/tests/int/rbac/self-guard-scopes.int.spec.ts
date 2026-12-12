/**
 * Integration tests for RBAC self-guard scope constraints.
 *
 * Self-action guards (approve/publish own submission) are enforced by
 * scope constraints (not-submitter-and-workflow-*) at the access control level.
 */
import { describe, it, expect, beforeAll, afterAll } from 'vitest'
import type { AccessArgs, Payload, PayloadRequest } from 'payload'
import getCMS from '@/utilities/getCMS'
import { createCollectionAccess } from '@/access/rbac/gate1'
import { PERMISSION_KEYS } from '@/access/rbac/permission-keys'
import type { User } from '@/generated/payload-types'

/**
 * Narrowed view of the scope-constraint Where clauses these tests assert on.
 * Payload's `Where` indexes every field as `Where[] | WhereField`, so reading
 * specific operators (`not_equals`, `in`, `equals`) needs a precise local shape.
 */
interface ScopeConstraintWhere {
  and?: ScopeConstraintWhere[]
  submittedBy?: { not_equals?: number }
  workflowStatus?: { equals?: string; in?: string[] }
}

const SLUG_NS = 'rbac-g2-test'

let payload: Payload
let regularUser: User
let adminUser: User

beforeAll(async () => {
  payload = await getCMS()
  await cleanupTestData()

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

  regularUser = await payload.create({
    collection: 'users',
    data: {
      email: `${SLUG_NS}-regular@test.com`,
      password: 'test-password-123',
      eid: `${SLUG_NS}-regular`,
      roles: [],
      isAdmin: false,
    },
  })

  await payload.create({
    collection: 'users',
    data: {
      email: `${SLUG_NS}-other@test.com`,
      password: 'test-password-123',
      eid: `${SLUG_NS}-other`,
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
    limit: 50,
  })
  for (const user of users.docs) {
    await payload.delete({ collection: 'users', id: user.id })
  }

  // Clean up test roles
  const roles = await payload.find({
    collection: 'rbac-roles',
    where: { slug: { like: `${SLUG_NS}%` } },
    limit: 50,
  })
  for (const role of roles.docs) {
    await payload.delete({ collection: 'rbac-roles', id: role.id })
  }
}

describe('Gate 1 — self-guard scope constraints (not-submitter-and-workflow-*)', () => {
  const keys = PERMISSION_KEYS['page-layouts']

  beforeAll(async () => {
    // Find permission records for approve and publishAny keys
    const approveKey = keys.approve // not-submitter-and-workflow-in-review
    const publishAnyKey = keys.publishAny // workflow-approved (no self-guard)
    const publishKey = keys.publish // not-submitter-and-workflow-approved

    const allPerms = await payload.find({
      collection: 'rbac-permissions',
      where: {
        key: {
          in: [approveKey, publishAnyKey, publishKey],
        },
      },
      limit: 10,
    })
    const permMap = new Map<string, number>()
    for (const p of allPerms.docs) permMap.set(p.key, p.id)

    // Create reviewer role with self-guarded approve key
    const approvePermId = permMap.get(approveKey)
    if (approvePermId) {
      await payload.create({
        collection: 'rbac-roles',
        data: {
          name: `${SLUG_NS} Reviewer`,
          slug: `${SLUG_NS}-reviewer`,
          permissions: [approvePermId],
        },
      })
    }

    // Create publisher role with publishAny (no self-guard)
    const publishAnyPermId = permMap.get(publishAnyKey)
    if (publishAnyPermId) {
      await payload.create({
        collection: 'rbac-roles',
        data: {
          name: `${SLUG_NS} Publisher`,
          slug: `${SLUG_NS}-publisher`,
          permissions: [publishAnyPermId],
        },
      })
    }
  })

  it('approve:not-submitter-and-workflow-in-review scope filters out own submissions', async () => {
    const access = createCollectionAccess({
      update: [keys.approve],
    })

    const req = createMockReqWithRole(regularUser, new Set([keys.approve]))

    const result = await access.update({ req } satisfies AccessArgs)
    expect(result).not.toBe(true)
    expect(result).not.toBe(false)
    // Verify constraint includes submittedBy not_equals
    const where = result as unknown as ScopeConstraintWhere
    expect(where.and).toBeDefined()
    const submittedByCondition = where.and?.find((c) => c.submittedBy?.not_equals !== undefined)
    expect(submittedByCondition).toBeDefined()
    expect(submittedByCondition?.submittedBy?.not_equals).toBe(regularUser.id)
  })

  it('approve:workflow-in-review scope does NOT filter by submittedBy', async () => {
    const access = createCollectionAccess({
      update: [keys.approveAny],
    })

    const req = createMockReqWithRole(regularUser, new Set([keys.approveAny]))

    const result = await access.update({ req } satisfies AccessArgs)
    expect(result).not.toBe(true)
    expect(result).not.toBe(false)
    const where = result as unknown as ScopeConstraintWhere
    expect(where.workflowStatus).toBeDefined()
    expect(where.workflowStatus?.in).toEqual(['awaitingReview', 'inReview'])
  })

  it('publish:workflow-approved (publishAny) allows own submissions', async () => {
    const access = createCollectionAccess({
      update: [keys.publishAny],
    })

    const req = createMockReqWithRole(regularUser, new Set([keys.publishAny]))

    const result = await access.update({ req } satisfies AccessArgs)
    expect(result).not.toBe(true)
    expect(result).not.toBe(false)
    const where = result as unknown as ScopeConstraintWhere
    expect(where.workflowStatus).toBeDefined()
    expect(where.workflowStatus?.equals).toBe('approved')
  })

  it('publish:not-submitter-and-workflow-approved filters out own submissions', async () => {
    const access = createCollectionAccess({
      update: [keys.publish],
    })

    const req = createMockReqWithRole(regularUser, new Set([keys.publish]))

    const result = await access.update({ req } satisfies AccessArgs)
    expect(result).not.toBe(true)
    expect(result).not.toBe(false)
    const where = result as unknown as ScopeConstraintWhere
    expect(where.and).toBeDefined()
    const submittedByCondition = where.and?.find((c) => c.submittedBy?.not_equals !== undefined)
    expect(submittedByCondition).toBeDefined()
    expect(submittedByCondition?.submittedBy?.not_equals).toBe(regularUser.id)
  })

  it('admin user bypasses scope constraints entirely', async () => {
    const access = createCollectionAccess({
      update: [keys.approve],
    })

    const req = createMockReqWithRole(adminUser, new Set([keys.approve]), true)

    const result = await access.update({ req } satisfies AccessArgs)
    expect(result).toBe(true)
  })
})

// ---------------------------------------------------------------------------
// Helpers
// ---------------------------------------------------------------------------

function createMockReqWithRole(
  user: User,
  permissions: Set<string>,
  isAdmin = false,
): PayloadRequest {
  return {
    user: { ...user, collection: 'users' },
    payload,
    context: {},
    rbac: {
      isAdmin,
      activeRole: isAdmin
        ? null
        : {
            id: 999,
            name: 'test-role',
            slug: 'test-role',
            permissions,
          },
      matchedPermission: undefined,
    },
  } as unknown as PayloadRequest
}
