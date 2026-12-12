/**
 * Integration tests for the publish metadata fields:
 * - lastUpdatedBy: populated on every update with the acting user
 * - lastPublishedBy: populated when a doc transitions to published
 * - lastPublishedAt: populated when a doc transitions to published
 *
 * Also tests beforeDuplicate behavior (fields cleared on duplicate).
 */
import { afterAll, beforeAll, describe, expect, it } from 'vitest'

import type { Payload } from 'payload'
import type { User } from '@/generated/payload-types'

import getCMS from '@/utilities/getCMS'

const SLUG_NS = 'pub-meta-int'

let payload: Payload
let userA: User
let userB: User

beforeAll(async () => {
  payload = await getCMS()
  await cleanupTestData()

  // Create two users so we can distinguish who performed each action
  userA = await payload.create({
    collection: 'users',
    data: {
      email: `${SLUG_NS}-user-a@test.com`,
      password: 'test-password-123',
      eid: `${SLUG_NS}-user-a`,
      roles: [],
      isAdmin: true,
    },
    overrideAccess: true,
  })

  userB = await payload.create({
    collection: 'users',
    data: {
      email: `${SLUG_NS}-user-b@test.com`,
      password: 'test-password-123',
      eid: `${SLUG_NS}-user-b`,
      roles: [],
      isAdmin: true,
    },
    overrideAccess: true,
  })
})

afterAll(async () => {
  await cleanupTestData()
})

async function cleanupTestData() {
  const payload = await getCMS()
  await payload.delete({
    collection: 'more-choices-pages',
    where: { slug: { like: SLUG_NS } },
    overrideAccess: true,
  })
  await payload.delete({
    collection: 'users',
    where: { email: { like: SLUG_NS } },
    overrideAccess: true,
  })
}

// ---------------------------------------------------------------------------
// Helpers
// ---------------------------------------------------------------------------

type DocWithMeta = {
  id: number
  lastUpdatedBy?: number | { id: number } | null
  lastPublishedBy?: number | { id: number } | null
  lastPublishedAt?: string | null
}

function resolveRelId(val: number | { id: number } | null | undefined): number | null {
  if (val == null) return null
  if (typeof val === 'number') return val
  return val.id
}

// ---------------------------------------------------------------------------
// Tests: lastUpdatedBy
// ---------------------------------------------------------------------------

describe('lastUpdatedBy field', () => {
  it('is not set on create (only on update)', async () => {
    const doc = (await payload.create({
      collection: 'more-choices-pages',
      data: {
        title: `${SLUG_NS} create-no-update`,
        slug: `${SLUG_NS}-create-no-update`,
      } as never,
      overrideAccess: true,
      user: userA,
    })) as unknown as DocWithMeta

    expect(resolveRelId(doc.lastUpdatedBy)).toBeNull()
  }, 15_000)

  it('is set to acting user on update', async () => {
    const doc = await payload.create({
      collection: 'more-choices-pages',
      data: {
        title: `${SLUG_NS} update-by-a`,
        slug: `${SLUG_NS}-update-by-a`,
      } as never,
      overrideAccess: true,
    })

    const updated = (await payload.update({
      collection: 'more-choices-pages',
      id: doc.id,
      data: { title: `${SLUG_NS} update-by-a edited` } as never,
      overrideAccess: true,
      user: userA,
    })) as unknown as DocWithMeta

    expect(resolveRelId(updated.lastUpdatedBy)).toBe(userA.id)
  }, 15_000)

  it('reflects the latest user after multiple updates', async () => {
    const doc = await payload.create({
      collection: 'more-choices-pages',
      data: {
        title: `${SLUG_NS} multi-update`,
        slug: `${SLUG_NS}-multi-update`,
      } as never,
      overrideAccess: true,
    })

    await payload.update({
      collection: 'more-choices-pages',
      id: doc.id,
      data: { title: `${SLUG_NS} multi-update v2` } as never,
      overrideAccess: true,
      user: userA,
    })

    const final = (await payload.update({
      collection: 'more-choices-pages',
      id: doc.id,
      data: { title: `${SLUG_NS} multi-update v3` } as never,
      overrideAccess: true,
      user: userB,
    })) as unknown as DocWithMeta

    expect(resolveRelId(final.lastUpdatedBy)).toBe(userB.id)
  }, 15_000)
})

// ---------------------------------------------------------------------------
// Tests: lastPublishedBy & lastPublishedAt
// ---------------------------------------------------------------------------

describe('lastPublishedBy and lastPublishedAt fields', () => {
  it('are not set when creating a draft', async () => {
    const doc = (await payload.create({
      collection: 'more-choices-pages',
      data: {
        title: `${SLUG_NS} draft-only`,
        slug: `${SLUG_NS}-draft-only`,
      } as never,
      overrideAccess: true,
      user: userA,
    })) as unknown as DocWithMeta

    expect(resolveRelId(doc.lastPublishedBy)).toBeNull()
    expect(doc.lastPublishedAt).toBeNull()
  }, 15_000)

  it('are set when publishing a document', async () => {
    const doc = await payload.create({
      collection: 'more-choices-pages',
      data: {
        title: `${SLUG_NS} publish-test`,
        slug: `${SLUG_NS}-publish-test`,
      } as never,
      overrideAccess: true,
    })

    const beforePublish = Date.now()

    const published = (await payload.update({
      collection: 'more-choices-pages',
      id: doc.id,
      data: { _status: 'published' } as never,
      overrideAccess: true,
      user: userA,
    })) as unknown as DocWithMeta

    expect(resolveRelId(published.lastPublishedBy)).toBe(userA.id)
    expect(published.lastPublishedAt).not.toBeNull()

    const publishedTime = new Date(published.lastPublishedAt!).getTime()
    expect(publishedTime).toBeGreaterThanOrEqual(beforePublish - 1000)
    expect(publishedTime).toBeLessThanOrEqual(Date.now() + 1000)
  }, 15_000)

  it('are not overwritten on a non-publish update', async () => {
    const doc = await payload.create({
      collection: 'more-choices-pages',
      data: {
        title: `${SLUG_NS} no-overwrite`,
        slug: `${SLUG_NS}-no-overwrite`,
      } as never,
      overrideAccess: true,
    })

    // Publish with userA
    const published = (await payload.update({
      collection: 'more-choices-pages',
      id: doc.id,
      data: { _status: 'published' } as never,
      overrideAccess: true,
      user: userA,
    })) as unknown as DocWithMeta

    const originalPublishedAt = published.lastPublishedAt

    // Draft update with userB — should NOT change lastPublishedBy/At
    const draftUpdate = (await payload.update({
      collection: 'more-choices-pages',
      id: doc.id,
      data: { title: `${SLUG_NS} no-overwrite edited` } as never,
      draft: true,
      overrideAccess: true,
      user: userB,
    })) as unknown as DocWithMeta

    expect(resolveRelId(draftUpdate.lastPublishedBy)).toBe(userA.id)
    expect(draftUpdate.lastPublishedAt).toBe(originalPublishedAt)
  }, 15_000)

  it('are updated on re-publish (draft → published again)', async () => {
    const doc = await payload.create({
      collection: 'more-choices-pages',
      data: {
        title: `${SLUG_NS} re-publish`,
        slug: `${SLUG_NS}-re-publish`,
        _status: 'published',
      } as never,
      overrideAccess: true,
      user: userA,
    })

    // Unpublish
    await payload.update({
      collection: 'more-choices-pages',
      id: doc.id,
      data: { _status: 'draft' } as never,
      unpublishAllLocales: true,
      overrideAccess: true,
    })

    // Re-publish with userB
    const republished = (await payload.update({
      collection: 'more-choices-pages',
      id: doc.id,
      data: { _status: 'published' } as never,
      overrideAccess: true,
      user: userB,
    })) as unknown as DocWithMeta

    expect(resolveRelId(republished.lastPublishedBy)).toBe(userB.id)
    expect(republished.lastPublishedAt).not.toBeNull()
  }, 15_000)
})

// ---------------------------------------------------------------------------
// Tests: beforeDuplicate
// ---------------------------------------------------------------------------

describe('beforeDuplicate clears publish metadata fields', () => {
  it('clears all three fields when duplicating a published document', async () => {
    // Create and publish a doc so all metadata fields are populated
    const doc = await payload.create({
      collection: 'more-choices-pages',
      data: {
        title: `${SLUG_NS} dup-source`,
        slug: `${SLUG_NS}-dup-source`,
      } as never,
      overrideAccess: true,
    })

    await payload.update({
      collection: 'more-choices-pages',
      id: doc.id,
      data: { _status: 'published' } as never,
      overrideAccess: true,
      user: userA,
    })

    // Verify source has the fields set
    const source = (await payload.findByID({
      collection: 'more-choices-pages',
      id: doc.id,
      overrideAccess: true,
    })) as unknown as DocWithMeta

    expect(resolveRelId(source.lastUpdatedBy)).toBe(userA.id)
    expect(resolveRelId(source.lastPublishedBy)).toBe(userA.id)
    expect(source.lastPublishedAt).not.toBeNull()

    // Duplicate — provide a unique slug since the original's slug would collide
    const duplicate = (await payload.create({
      collection: 'more-choices-pages',
      data: { title: `${SLUG_NS} dup-copy`, slug: `${SLUG_NS}-dup-copy` } as never,
      overrideAccess: true,
      duplicateFromID: doc.id,
    })) as unknown as DocWithMeta

    expect(resolveRelId(duplicate.lastUpdatedBy)).toBeNull()
    expect(resolveRelId(duplicate.lastPublishedBy)).toBeNull()
    expect(duplicate.lastPublishedAt).toBeNull()
  }, 20_000)
})
