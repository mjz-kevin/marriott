/**
 * Integration tests for the "Request Changes" feedback validation flow.
 *
 * Verifies that the reviewBeforeChange hook correctly validates feedback
 * when transitioning review status to 'changesRequested':
 * - Feedback saved BEFORE status transition (our fix) → succeeds
 * - No feedback at all → fails with validation error
 * - Feedback included in the same update → succeeds
 *
 * Key constraints from the plugin's Reviews collection:
 * - `topic` field has `required: true` — empty strings fail Payload field validation
 * - Array items need an `id` property for Drizzle insertion
 * - The reviewer lock in reviewBeforeChange requires the assigned reviewer (or admin)
 */
import { describe, it, expect, beforeAll, afterAll } from 'vitest'
import type { Payload } from 'payload'
import getCMS from '@/utilities/getCMS'
import { parsePermissionKey } from '@/access/rbac/permission-keys'
import type { User, RbacRole, Review } from '@/generated/payload-types'

const SLUG_NS = 'rc-feedback'

let payload: Payload
let editorUser: User
let reviewerUser: User
let adminUser: User
let editorRole: RbacRole
let reviewerRole: RbacRole

beforeAll(async () => {
  payload = await getCMS()
  await cleanupTestData()

  // Seed permissions
  const permKeys = [
    'page-layouts:create',
    'page-layouts:read:own',
    'page-layouts:update:own-editable-draft',
    'page-layouts:submit',
    'page-layouts:approve:not-submitter-and-workflow-in-review',
    'page-layouts:read:workflow-in-review',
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
        // Unique constraint race
      }
    }
  }

  const allPerms = await payload.find({
    collection: 'rbac-permissions',
    limit: 200,
    pagination: false,
  })
  const permMap = new Map(allPerms.docs.map((p) => [p.key, p.id]))

  editorRole = await payload.create({
    collection: 'rbac-roles',
    data: {
      name: `${SLUG_NS}-Editor`,
      slug: `${SLUG_NS}-editor`,
      permissions: [
        permMap.get('page-layouts:create'),
        permMap.get('page-layouts:read:own'),
        permMap.get('page-layouts:update:own-editable-draft'),
        permMap.get('page-layouts:submit'),
      ].filter((id): id is number => id !== undefined),
      isDefault: false,
    },
  })

  reviewerRole = await payload.create({
    collection: 'rbac-roles',
    data: {
      name: `${SLUG_NS}-Reviewer`,
      slug: `${SLUG_NS}-reviewer`,
      permissions: [
        permMap.get('page-layouts:read:workflow-in-review'),
        permMap.get('page-layouts:approve:not-submitter-and-workflow-in-review'),
      ].filter((id): id is number => id !== undefined),
      isDefault: false,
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

  reviewerUser = await payload.create({
    collection: 'users',
    data: {
      email: `${SLUG_NS}-reviewer@test.com`,
      password: 'test-password-123',
      eid: `${SLUG_NS}-reviewer`,
      roles: [reviewerRole.id],
      isAdmin: false,
    },
  })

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
})

afterAll(async () => {
  await cleanupTestData()
})

async function cleanupTestData() {
  const pages = await payload.find({
    collection: 'page-layouts',
    where: { title: { like: `${SLUG_NS}%` } },
    limit: 50,
  })
  for (const page of pages.docs) {
    await payload.delete({ collection: 'page-layouts', id: page.id })
  }

  const users = await payload.find({
    collection: 'users',
    where: { email: { like: `${SLUG_NS}%` } },
    limit: 50,
  })
  for (const user of users.docs) {
    await payload.delete({ collection: 'users', id: user.id })
  }

  const roles = await payload.find({
    collection: 'rbac-roles',
    where: { slug: { like: `${SLUG_NS}%` } },
    limit: 50,
  })
  for (const role of roles.docs) {
    await payload.delete({ collection: 'rbac-roles', id: role.id })
  }
}

/**
 * Creates a page-layout, puts its review doc into 'inReview' state
 * with the given reviewer assigned, and returns the review doc.
 */
async function setupReviewInProgress(suffix: string): Promise<Review> {
  const page = await payload.create({
    collection: 'page-layouts',
    data: {
      title: `${SLUG_NS} ${suffix}`,
      slug: `${SLUG_NS}-${suffix}`,
      _status: 'draft',
    },
    user: editorUser,
    draft: true,
  })

  const reviews = await payload.find({
    collection: 'reviews',
    where: { 'relatedDoc.value': { equals: page.id } },
    limit: 1,
  })
  expect(reviews.docs.length).toBe(1)
  const reviewDoc = reviews.docs[0]

  // Transition to awaitingReview (resets lifecycle fields via hook)
  await payload.update({
    collection: 'reviews',
    id: reviewDoc.id,
    data: { status: 'awaitingReview' },
    overrideAccess: true,
  })

  // Simulate start-review: set reviewStatus=inReview and assign reviewer
  await payload.update({
    collection: 'reviews',
    id: reviewDoc.id,
    data: { reviewStatus: 'inReview', lastReviewedBy: reviewerUser.id },
    overrideAccess: true,
    context: { skipHooks: true },
  })

  return (await payload.findByID({
    collection: 'reviews',
    id: reviewDoc.id,
  })) as Review
}

// ---------------------------------------------------------------------------
// Tests
// ---------------------------------------------------------------------------

describe('Request Changes — Feedback Validation', () => {
  it('rejects status transition to changesRequested when no feedback exists', async () => {
    const reviewDoc = await setupReviewInProgress('no-feedback')

    // Attempt to transition to changesRequested without any feedback.
    // Use admin user to bypass reviewer lock but still trigger the hook validation.
    await expect(
      payload.update({
        collection: 'reviews',
        id: reviewDoc.id,
        data: { status: 'changesRequested' },
        user: adminUser,
        overrideAccess: false,
      }),
    ).rejects.toThrow('At least one feedback point with a non-blank topic is required')
  })

  it('rejects when feedback array is empty', async () => {
    const reviewDoc = await setupReviewInProgress('empty-array')

    // Explicitly pass an empty feedback array in the update
    await expect(
      payload.update({
        collection: 'reviews',
        id: reviewDoc.id,
        data: { status: 'changesRequested', feedback: [] },
        user: adminUser,
        overrideAccess: false,
      }),
    ).rejects.toThrow('At least one feedback point with a non-blank topic is required')
  })

  it('succeeds when feedback is saved to DB before status transition (submit-then-endpoint flow)', async () => {
    const reviewDoc = await setupReviewInProgress('pre-saved')

    // Step 1: Save feedback first (simulates form submit() while still inReview).
    // Use reviewer user since field access requires the assigned reviewer.
    await payload.update({
      collection: 'reviews',
      id: reviewDoc.id,
      data: { feedback: [{ id: 'rc-fb-1', topic: 'Hero image needs updating' }] },
      user: reviewerUser,
      overrideAccess: false,
    })

    // Step 2: Transition status (simulates endpoint call after submit).
    // data.feedback is NOT included — hook falls back to originalDoc.feedback.
    const updated = await payload.update({
      collection: 'reviews',
      id: reviewDoc.id,
      data: { status: 'changesRequested' },
      user: reviewerUser,
      overrideAccess: false,
    })

    expect(updated.status).toBe('changesRequested')
  })

  it('succeeds when feedback is included in the same update as status transition', async () => {
    const reviewDoc = await setupReviewInProgress('inline-feedback')

    // Single update with both feedback and status change, by the assigned reviewer
    const updated = await payload.update({
      collection: 'reviews',
      id: reviewDoc.id,
      data: {
        status: 'changesRequested',
        feedback: [{ id: 'rc-fb-2', topic: 'Fix the color contrast' }],
      },
      user: reviewerUser,
      overrideAccess: false,
    })

    expect(updated.status).toBe('changesRequested')
    expect(updated.feedback).toBeDefined()
    expect(updated.feedback!.length).toBe(1)
    expect(updated.feedback![0].topic).toBe('Fix the color contrast')
  })

  it('admin can request changes even if not the assigned reviewer', async () => {
    const reviewDoc = await setupReviewInProgress('admin-override')

    // Admin saves feedback and transitions in one update
    const updated = await payload.update({
      collection: 'reviews',
      id: reviewDoc.id,
      data: {
        status: 'changesRequested',
        feedback: [{ id: 'rc-fb-3', topic: 'Layout spacing needs work' }],
      },
      user: adminUser,
      overrideAccess: false,
    })

    expect(updated.status).toBe('changesRequested')
  })
})
