/**
 * Integration tests for the "Revert to Published" admin UI action.
 *
 * When an editor saves a draft on a published doc, then clicks "Revert to
 * Published", the admin UI PATCHes the doc with the published body (including
 * `_status: 'published'`). The publishWorkflowBeforeChange hook must NOT
 * block this as a publish attempt — the doc is already published.
 *
 * These tests verify:
 * 1. Editor (without publish permission) can revert to published state.
 * 2. Editor without publish permission still cannot publish a genuinely
 *    unpublished doc (defense-in-depth preserved).
 * 3. workflowStatus is set to 'published' after revert (consistent with
 *    the published state).
 */
import { afterAll, beforeAll, describe, expect, it } from 'vitest'

import type { Payload } from 'payload'

import type { PageLayout, RbacRole, User } from '@/generated/payload-types'
import { parsePermissionKey } from '@/access/rbac/permission-keys'
import getCMS from '@/utilities/getCMS'

const SLUG_NS = 'revert-pub-int'

let payload: Payload
let editorUser: User
let editorRole: RbacRole

beforeAll(async () => {
  payload = await getCMS()
  await cleanupTestData()

  // Seed permissions needed for the test
  const permKeys = [
    'page-layouts:create',
    'page-layouts:read:own',
    'page-layouts:read:published',
    'page-layouts:update:own-editable-draft',
    'page-layouts:update:published',
    'page-layouts:submit',
    'page-layouts:recall',
  ]

  for (const key of permKeys) {
    const existing = await payload.find({
      collection: 'rbac-permissions',
      where: { key: { equals: key } },
      limit: 1,
    })
    if (existing.docs.length === 0) {
      const parsed = parsePermissionKey(key)
      if (!parsed) throw new Error(`Invalid permission key: ${key}`)
      try {
        await payload.create({
          collection: 'rbac-permissions',
          data: {
            key,
            collection: parsed.collection,
            action: parsed.action,
            scope: parsed.scope ?? '',
          },
        })
      } catch {
        // Unique constraint race — another parallel test already created it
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

  // Editor role: can create, read, update drafts and published, submit, recall
  // Does NOT have publish or publishAny
  editorRole = await payload.create({
    collection: 'rbac-roles',
    data: {
      name: `${SLUG_NS}-Editor`,
      slug: `${SLUG_NS}-editor`,
      permissions: [
        permMap.get('page-layouts:create'),
        permMap.get('page-layouts:read:own'),
        permMap.get('page-layouts:read:published'),
        permMap.get('page-layouts:update:own-editable-draft'),
        permMap.get('page-layouts:update:published'),
        permMap.get('page-layouts:submit'),
        permMap.get('page-layouts:recall'),
      ].filter((id): id is number => id !== undefined),
      isDefault: false,
    },
  })

  // Create admin user FIRST so the Users beforeValidate hook (which forces
  // isAdmin=true for the very first user in an empty DB) doesn't hijack
  // subsequent non-admin test users.
  await payload.create({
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
})

afterAll(async () => {
  await cleanupTestData()
})

async function cleanupTestData() {
  const payload = await getCMS()

  await payload.delete({
    collection: 'page-layouts',
    where: { title: { like: SLUG_NS } },
    overrideAccess: true,
  })

  const users = await payload.find({
    collection: 'users',
    where: { email: { like: SLUG_NS } },
    limit: 50,
  })
  for (const user of users.docs) {
    await payload.delete({ collection: 'users', id: user.id })
  }

  const roles = await payload.find({
    collection: 'rbac-roles',
    where: { slug: { like: SLUG_NS } },
    limit: 50,
  })
  for (const role of roles.docs) {
    await payload.delete({ collection: 'rbac-roles', id: role.id })
  }
}

// ---------------------------------------------------------------------------
// Helpers
// ---------------------------------------------------------------------------

/**
 * Simulates the "Revert to Published" flow from the admin UI:
 * 1. Read the published doc (GET without draft=true → main table row)
 * 2. PATCH with that body (update with _status: 'published')
 */
async function revertToPublished(id: number, user: User): Promise<PageLayout> {
  // Step 1: Fetch published version (what the admin UI GET returns)
  const publishedDoc = await payload.findByID({
    collection: 'page-layouts',
    id,
    depth: 0,
    overrideAccess: true,
  })

  // Step 2: PATCH with published body (simulates the admin UI PATCH)
  // Uses overrideAccess: true to bypass Gate 1 (isolates the hook behavior)
  return payload.update({
    collection: 'page-layouts',
    id,
    data: {
      ...publishedDoc,
      _status: 'published',
    } as never,
    user,
    overrideAccess: true,
  })
}

/** Create a published page-layout (bypasses hooks via admin context). */
async function createPublishedPage(slugSuffix: string): Promise<PageLayout> {
  return payload.create({
    collection: 'page-layouts',
    data: {
      title: `${SLUG_NS} ${slugSuffix}`,
      slug: `${SLUG_NS}-${slugSuffix}`,
      _status: 'published',
      workflowStatus: 'published',
    },
    overrideAccess: true,
  })
}

// ---------------------------------------------------------------------------
// Tests
// ---------------------------------------------------------------------------

describe('Revert to Published — editor without publish permission', () => {
  it('editor can revert a published doc with draft changes back to published', async () => {
    // 1. Create a published page
    const page = await createPublishedPage('revert-ok')

    // 2. Editor saves a draft on top (simulates making changes)
    await payload.update({
      collection: 'page-layouts',
      id: page.id,
      data: { title: `${SLUG_NS} revert-ok-draft-edit` },
      user: editorUser,
      draft: true,
      overrideAccess: true,
    })

    // 3. Verify latest version is a draft
    const latestVersion = await payload.findByID({
      collection: 'page-layouts',
      id: page.id,
      draft: true,
      overrideAccess: true,
    })
    expect(latestVersion._status).toBe('draft')
    expect(latestVersion.title).toBe(`${SLUG_NS} revert-ok-draft-edit`)

    // 4. "Revert to Published" — should NOT throw
    const reverted = await revertToPublished(page.id, editorUser)
    expect(reverted._status).toBe('published')
    expect(reverted.title).toBe(`${SLUG_NS} revert-ok`)
  })

  it('workflowStatus is set to published after revert', async () => {
    const page = await createPublishedPage('revert-ws')

    // Save a draft
    await payload.update({
      collection: 'page-layouts',
      id: page.id,
      data: { title: `${SLUG_NS} revert-ws-draft` },
      user: editorUser,
      draft: true,
      overrideAccess: true,
    })

    // Revert
    const reverted = await revertToPublished(page.id, editorUser)
    expect(reverted.workflowStatus).toBe('published')
  })

  it('editor still cannot publish a genuinely unpublished doc', async () => {
    // Create a draft-only page (never published)
    const page = await payload.create({
      collection: 'page-layouts',
      data: {
        title: `${SLUG_NS} no-pub`,
        slug: `${SLUG_NS}-no-pub`,
        _status: 'draft',
        workflowStatus: 'approved',
      },
      user: editorUser,
      draft: true,
      overrideAccess: true,
    })

    // Editor tries to publish → should be denied
    await expect(
      payload.update({
        collection: 'page-layouts',
        id: page.id,
        data: { _status: 'published' },
        user: editorUser,
        overrideAccess: true, // bypass Gate 1 to isolate hook behavior
      }),
    ).rejects.toThrow(/do not have permission to publish/i)
  })

  it('editor cannot publish a doc whose main row is draft (even if has draft changes)', async () => {
    // Create a draft page
    const page = await payload.create({
      collection: 'page-layouts',
      data: {
        title: `${SLUG_NS} draft-only`,
        slug: `${SLUG_NS}-draft-only`,
        _status: 'draft',
        workflowStatus: 'approved',
      },
      user: editorUser,
      draft: true,
      overrideAccess: true,
    })

    // Save another draft version
    await payload.update({
      collection: 'page-layouts',
      id: page.id,
      data: { title: `${SLUG_NS} draft-only-v2` },
      user: editorUser,
      draft: true,
      overrideAccess: true,
    })

    // Attempt to set _status: published → should fail
    await expect(
      payload.update({
        collection: 'page-layouts',
        id: page.id,
        data: { _status: 'published' },
        user: editorUser,
        overrideAccess: true,
      }),
    ).rejects.toThrow(/do not have permission to publish/i)
  })
})
