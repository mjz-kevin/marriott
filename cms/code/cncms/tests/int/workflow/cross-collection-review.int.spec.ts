/**
 * Integration test: Cross-collection review isolation
 *
 * Verifies that the plugin's patched review lookups correctly scope by both
 * `relatedDoc.value` AND `relatedDoc.relationTo`, preventing cross-collection
 * review contamination when different collections share a numeric doc ID.
 *
 * See: pnpm patch for @payloadcms/plugin-publication-workflows
 *
 * Strategy: reset both collections' ID sequences to the same high value so the
 * next doc created in each collection gets the same numeric ID. This directly
 * reproduces the real-world scenario (per-table auto-increment overlap).
 */
import { describe, it, expect, beforeAll, afterAll } from 'vitest'
import type { Payload } from 'payload'
import { sql } from '@payloadcms/db-postgres'
import getCMS from '@/utilities/getCMS'
import type { User, Review, LoyaltyPage, PageLayout } from '@/generated/payload-types'

const SLUG_NS = 'xc-review'
const FORCED_ID_START = 90000 // high value unlikely to collide with other tests

let payload: Payload
let editorUser: User

beforeAll(async () => {
  payload = await getCMS()
  await cleanupTestData()

  editorUser = await payload.create({
    collection: 'users',
    data: {
      email: `${SLUG_NS}-editor@test.com`,
      password: 'test-password-123',
      eid: `${SLUG_NS}-editor`,
      roles: [],
      isAdmin: false,
    },
  })
})

afterAll(async () => {
  await cleanupTestData()
})

async function cleanupTestData() {
  // Clean up page-layouts
  const pages = await payload.find({
    collection: 'page-layouts',
    where: { title: { like: `${SLUG_NS}%` } },
    limit: 50,
  })
  for (const page of pages.docs) {
    await payload.delete({ collection: 'page-layouts', id: page.id })
  }

  // Clean up loyalty-pages
  const loyaltyPages = await payload.find({
    collection: 'loyalty-pages',
    where: { title: { like: `${SLUG_NS}%` } },
    limit: 50,
  })
  for (const lp of loyaltyPages.docs) {
    await payload.delete({ collection: 'loyalty-pages', id: lp.id })
  }

  // Clean up users
  const users = await payload.find({
    collection: 'users',
    where: { email: { like: `${SLUG_NS}%` } },
    limit: 50,
  })
  for (const user of users.docs) {
    await payload.delete({ collection: 'users', id: user.id })
  }
}

/**
 * Force both collections' ID sequences to the same starting value so the
 * next INSERT in each gets the same numeric ID.
 */
async function alignSequences(startValue: number) {
  const db = payload.db.drizzle
  await db.execute(
    sql`ALTER SEQUENCE page_layouts_id_seq RESTART WITH ${sql.raw(String(startValue))}`,
  )
  await db.execute(
    sql`ALTER SEQUENCE loyalty_pages_id_seq RESTART WITH ${sql.raw(String(startValue))}`,
  )
}

// ---------------------------------------------------------------------------
// Tests
// ---------------------------------------------------------------------------

describe('Cross-Collection Review Isolation — overlapping doc IDs', () => {
  let pageDoc: PageLayout
  let loyaltyDoc: LoyaltyPage
  let pageReview: Review
  let loyaltyReview: Review

  beforeAll(async () => {
    // Force both sequences to the same value so both docs get the same ID
    await alignSequences(FORCED_ID_START)

    // Create page-layouts doc first (gets ID = FORCED_ID_START)
    pageDoc = await payload.create({
      collection: 'page-layouts',
      data: {
        title: `${SLUG_NS} page-target`,
        slug: `${SLUG_NS}-page-target`,
        _status: 'draft',
      },
      user: editorUser,
      draft: true,
    })

    // Create loyalty-pages doc second (also gets ID = FORCED_ID_START)
    loyaltyDoc = await payload.create({
      collection: 'loyalty-pages',
      data: {
        title: `${SLUG_NS} loyalty-target`,
        slug: `${SLUG_NS}-loyalty-target`,
        _status: 'draft',
      },
      user: editorUser,
      draft: true,
    })

    // Both should have the same numeric ID
    expect(pageDoc.id).toBe(FORCED_ID_START)
    expect(loyaltyDoc.id).toBe(FORCED_ID_START)

    // Fetch their auto-created reviews
    const pageReviews = await payload.find({
      collection: 'reviews',
      where: {
        and: [
          { 'relatedDoc.value': { equals: pageDoc.id } },
          { 'relatedDoc.relationTo': { equals: 'page-layouts' } },
        ],
      },
      limit: 1,
    })
    expect(pageReviews.docs.length).toBe(1)
    pageReview = pageReviews.docs[0] as Review

    const loyaltyReviews = await payload.find({
      collection: 'reviews',
      where: {
        and: [
          { 'relatedDoc.value': { equals: loyaltyDoc.id } },
          { 'relatedDoc.relationTo': { equals: 'loyalty-pages' } },
        ],
      },
      limit: 1,
    })
    expect(loyaltyReviews.docs.length).toBe(1)
    loyaltyReview = loyaltyReviews.docs[0] as Review
  })

  it('value-only query returns the wrong review (demonstrates the bug pattern)', async () => {
    // Without relationTo filter, both reviews match — the newer one wins.
    // The loyalty-pages review was created second, so it has a later createdAt.
    const buggyResult = await payload.find({
      collection: 'reviews',
      depth: 0,
      limit: 1,
      sort: '-createdAt',
      where: {
        'relatedDoc.value': { equals: FORCED_ID_START },
      },
    })
    expect(buggyResult.docs.length).toBe(1)
    // Buggy query picks the loyalty-pages review (newer) even if we wanted page-layouts
    expect(buggyResult.docs[0].id).toBe(loyaltyReview.id)
  })

  it('value + relationTo query returns the correct page-layouts review (patched behavior)', async () => {
    const patchedResult = await payload.find({
      collection: 'reviews',
      depth: 0,
      limit: 1,
      sort: '-createdAt',
      where: {
        and: [
          { 'relatedDoc.value': { equals: FORCED_ID_START } },
          { 'relatedDoc.relationTo': { equals: 'page-layouts' } },
        ],
      },
    })
    expect(patchedResult.docs.length).toBe(1)
    expect(patchedResult.docs[0].id).toBe(pageReview.id)
  })

  it('value + relationTo query returns the correct loyalty-pages review (patched behavior)', async () => {
    const patchedResult = await payload.find({
      collection: 'reviews',
      depth: 0,
      limit: 1,
      sort: '-createdAt',
      where: {
        and: [
          { 'relatedDoc.value': { equals: FORCED_ID_START } },
          { 'relatedDoc.relationTo': { equals: 'loyalty-pages' } },
        ],
      },
    })
    expect(patchedResult.docs.length).toBe(1)
    expect(patchedResult.docs[0].id).toBe(loyaltyReview.id)
  })

  it('review count with value-only counts both collections (bug pattern)', async () => {
    const buggyCount = await payload.count({
      collection: 'reviews',
      where: {
        'relatedDoc.value': { equals: FORCED_ID_START },
      },
    })
    expect(buggyCount.totalDocs).toBe(2)
  })

  it('review count with value + relationTo counts only the correct collection (patched)', async () => {
    const patchedCount = await payload.count({
      collection: 'reviews',
      where: {
        and: [
          { 'relatedDoc.value': { equals: FORCED_ID_START } },
          { 'relatedDoc.relationTo': { equals: 'page-layouts' } },
        ],
      },
    })
    expect(patchedCount.totalDocs).toBe(1)
  })
})

describe('Cross-Collection Review Isolation — createWorkflow hook (Patch 3)', () => {
  it('updating a seed doc creates a review even when another collection has a review for the same doc ID', async () => {
    // Use a separate sequence range to avoid colliding with the test above
    const seedIdStart = FORCED_ID_START + 1000
    await alignSequences(seedIdStart)

    // 1. Create a page-layouts doc WITH a user (creates review automatically)
    const pageDoc = await payload.create({
      collection: 'page-layouts',
      data: {
        title: `${SLUG_NS} seed-page`,
        slug: `${SLUG_NS}-seed-page`,
        _status: 'draft',
      },
      user: editorUser,
      draft: true,
    })

    // 2. Create a loyalty-pages doc WITHOUT a user (simulates seed script)
    //    This skips review creation (onStepEntered bails when !req.user)
    const seedDoc = await payload.create({
      collection: 'loyalty-pages',
      data: {
        title: `${SLUG_NS} seed-loyalty`,
        slug: `${SLUG_NS}-seed-loyalty`,
        _status: 'draft',
      },
      draft: true,
      // No user — simulates seed script
    })

    // Both should share the same numeric ID (key condition for this test)
    expect(pageDoc.id).toBe(seedDoc.id)

    // 3. Verify: page-layouts has a review, loyalty-pages does not
    const sharedId = pageDoc.id
    const pageReviewCount = await payload.count({
      collection: 'reviews',
      where: {
        and: [
          { 'relatedDoc.value': { equals: sharedId } },
          { 'relatedDoc.relationTo': { equals: 'page-layouts' } },
        ],
      },
    })
    expect(pageReviewCount.totalDocs).toBe(1)

    const loyaltyReviewCount = await payload.count({
      collection: 'reviews',
      where: {
        and: [
          { 'relatedDoc.value': { equals: sharedId } },
          { 'relatedDoc.relationTo': { equals: 'loyalty-pages' } },
        ],
      },
    })
    expect(loyaltyReviewCount.totalDocs).toBe(0)

    // 4. Update the loyalty-pages doc WITH a user.
    //    The createWorkflow hook's count query runs here.
    //    BUG: value-only count finds the page-layouts review → skips creation.
    //    FIX: value + relationTo count finds 0 → creates loyalty-pages review.
    await payload.update({
      collection: 'loyalty-pages',
      id: seedDoc.id,
      data: { title: `${SLUG_NS} seed-loyalty-updated` },
      user: editorUser,
      draft: true,
    })

    // 5. Verify: loyalty-pages now has its own review
    const loyaltyReviewCountAfter = await payload.count({
      collection: 'reviews',
      where: {
        and: [
          { 'relatedDoc.value': { equals: sharedId } },
          { 'relatedDoc.relationTo': { equals: 'loyalty-pages' } },
        ],
      },
    })
    expect(loyaltyReviewCountAfter.totalDocs).toBe(1)
  })
})
