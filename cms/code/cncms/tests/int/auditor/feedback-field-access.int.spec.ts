/**
 * Integration tests for review feedback field access control.
 *
 * Verifies that only the assigned reviewer (lastReviewedBy) can edit feedback
 * on a review doc in 'inReview' status. Another reviewer must "Take Over"
 * before they can edit feedback.
 */
import { describe, it, expect, beforeAll, afterAll } from 'vitest'
import type { Payload } from 'payload'
import getCMS from '@/utilities/getCMS'
import { parsePermissionKey } from '@/access/rbac/permission-keys'
import type { User, RbacRole } from '@/generated/payload-types'

const SLUG_NS = 'fb-access'

let payload: Payload
let reviewerUser: User
let otherReviewerUser: User
let editorUser: User
let adminUser: User
let reviewerRole: RbacRole
let editorRole: RbacRole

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

  // Create roles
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

  // Create users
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

  reviewerUser = await payload.create({
    collection: 'users',
    data: {
      email: `${SLUG_NS}-reviewer1@test.com`,
      password: 'test-password-123',
      eid: `${SLUG_NS}-reviewer1`,
      roles: [reviewerRole.id],
      isAdmin: false,
    },
  })

  otherReviewerUser = await payload.create({
    collection: 'users',
    data: {
      email: `${SLUG_NS}-reviewer2@test.com`,
      password: 'test-password-123',
      eid: `${SLUG_NS}-reviewer2`,
      roles: [reviewerRole.id],
      isAdmin: false,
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

// ---------------------------------------------------------------------------
// Tests
// ---------------------------------------------------------------------------

describe('Review Feedback Field Access — Reviewer Lock', () => {
  it('assigned reviewer can update feedback when reviewStatus is inReview', async () => {
    // Create a page and its review doc
    const page = await payload.create({
      collection: 'page-layouts',
      data: {
        title: `${SLUG_NS} feedback-assigned`,
        slug: `${SLUG_NS}-feedback-assigned`,
        _status: 'draft',
      },
      user: editorUser,
      draft: true,
    })

    // Find the auto-created review doc
    const reviews = await payload.find({
      collection: 'reviews',
      where: { 'relatedDoc.value': { equals: page.id } },
      limit: 1,
    })
    expect(reviews.docs.length).toBe(1)
    const reviewDoc = reviews.docs[0]

    // First transition status to awaitingReview (hook resets reviewStatus/lastReviewedBy)
    await payload.update({
      collection: 'reviews',
      id: reviewDoc.id,
      data: { status: 'awaitingReview' },
      overrideAccess: true,
    })

    // Then set reviewStatus and lastReviewedBy (simulates start-review endpoint)
    await payload.update({
      collection: 'reviews',
      id: reviewDoc.id,
      data: { reviewStatus: 'inReview', lastReviewedBy: reviewerUser.id },
      overrideAccess: true,
      context: { skipHooks: true },
    })

    // Assigned reviewer can update feedback
    const updated = await payload.update({
      collection: 'reviews',
      id: reviewDoc.id,
      data: { feedback: [{ id: 'fb-1', topic: 'Please fix the hero image' }] },
      user: reviewerUser,
      overrideAccess: false,
    })

    expect(updated.feedback).toBeDefined()
    expect(updated.feedback!.length).toBe(1)
    expect(updated.feedback![0].topic).toBe('Please fix the hero image')
  })

  it('non-assigned reviewer cannot update feedback (field is read-only)', async () => {
    const page = await payload.create({
      collection: 'page-layouts',
      data: {
        title: `${SLUG_NS} feedback-locked`,
        slug: `${SLUG_NS}-feedback-locked`,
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

    // First transition to awaitingReview (hook resets reviewStatus/lastReviewedBy)
    await payload.update({
      collection: 'reviews',
      id: reviewDoc.id,
      data: { status: 'awaitingReview' },
      overrideAccess: true,
    })

    // Simulate start-review: set reviewStatus and lastReviewedBy (skip hooks)
    await payload.update({
      collection: 'reviews',
      id: reviewDoc.id,
      data: { reviewStatus: 'inReview', lastReviewedBy: reviewerUser.id },
      overrideAccess: true,
      context: { skipHooks: true },
    })
    const updated = await payload.update({
      collection: 'reviews',
      id: reviewDoc.id,
      data: { feedback: [{ id: 'fb-2', topic: 'I should not be able to write this' }] },
      user: otherReviewerUser,
      overrideAccess: false,
    })

    // Feedback should NOT be updated (field-level access denied = field is silently stripped)
    expect(updated.feedback ?? []).toEqual([])
  })

  it('admin can always update feedback regardless of lastReviewedBy', async () => {
    const page = await payload.create({
      collection: 'page-layouts',
      data: {
        title: `${SLUG_NS} feedback-admin`,
        slug: `${SLUG_NS}-feedback-admin`,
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

    // First transition to awaitingReview (hook resets reviewStatus/lastReviewedBy)
    await payload.update({
      collection: 'reviews',
      id: reviewDoc.id,
      data: { status: 'awaitingReview' },
      overrideAccess: true,
    })

    // Simulate start-review: set reviewStatus and lastReviewedBy (skip hooks)
    await payload.update({
      collection: 'reviews',
      id: reviewDoc.id,
      data: { reviewStatus: 'inReview', lastReviewedBy: reviewerUser.id },
      overrideAccess: true,
      context: { skipHooks: true },
    })

    // Admin can update feedback regardless
    const updated = await payload.update({
      collection: 'reviews',
      id: reviewDoc.id,
      data: { feedback: [{ id: 'fb-3', topic: 'Admin override feedback' }] },
      user: adminUser,
      overrideAccess: false,
    })

    expect(updated.feedback).toBeDefined()
    expect(updated.feedback!.length).toBe(1)
    expect(updated.feedback![0].topic).toBe('Admin override feedback')
  })

  it('feedback is not editable when reviewStatus is not inReview', async () => {
    const page = await payload.create({
      collection: 'page-layouts',
      data: {
        title: `${SLUG_NS} feedback-not-in-review`,
        slug: `${SLUG_NS}-feedback-not-in-review`,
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

    // First transition to awaitingReview (hook resets reviewStatus/lastReviewedBy)
    await payload.update({
      collection: 'reviews',
      id: reviewDoc.id,
      data: { status: 'awaitingReview' },
      overrideAccess: true,
    })

    // Set lastReviewedBy but keep reviewStatus as awaitingReview (skip hooks)
    await payload.update({
      collection: 'reviews',
      id: reviewDoc.id,
      data: { reviewStatus: 'awaitingReview', lastReviewedBy: reviewerUser.id },
      overrideAccess: true,
      context: { skipHooks: true },
    })

    // Even the assigned reviewer cannot edit feedback when not inReview
    const updated = await payload.update({
      collection: 'reviews',
      id: reviewDoc.id,
      data: { feedback: [{ id: 'fb-4', topic: 'Should be denied' }] },
      user: reviewerUser,
      overrideAccess: false,
    })

    // Feedback should NOT be updated
    expect(updated.feedback ?? []).toEqual([])
  })
})
