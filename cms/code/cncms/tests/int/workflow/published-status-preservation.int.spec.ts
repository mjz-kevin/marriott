/**
 * Integration tests verifying that workflow transitions preserve the
 * published `_status` on the main collection row.
 *
 * When a document is published and an editor creates a new draft on top,
 * workflow metadata updates (submit, start-review, approve, request-changes,
 * recall) must keep the main row's `_status` as `'published'` so the
 * document stays accessible from the public subgraph.
 *
 * Also verifies that unpublish correctly transitions `_status` to `'draft'`.
 */
import { afterAll, beforeAll, describe, expect, it } from 'vitest'

import type { CollectionSlug, Payload } from 'payload'

import getCMS from '@/utilities/getCMS'
import { getSubgraphSchema } from '@/federation/subgraph'
import { executeSubgraph } from '@test-helpers/subgraph'
import { updateWorkflowMetadata } from '@/workflows/updateWorkflowMetadata'

const SLUG_NS = 'status-preserve-int'

/** IDs to clean up after the suite */
const createdDocIds: number[] = []

let payload: Payload

beforeAll(async () => {
  payload = await getCMS()
  await cleanupTestData()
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
}

// ---------------------------------------------------------------------------
// Helpers
// ---------------------------------------------------------------------------

/** Create a published more-choices-page and save a new draft on top. */
async function createPublishedPageWithDraft(slugSuffix: string) {
  const doc = await payload.create({
    collection: 'more-choices-pages',
    data: {
      title: `Published ${slugSuffix}`,
      slug: `${SLUG_NS}-${slugSuffix}`,
      _status: 'published',
    } as never,
    overrideAccess: true,
  })
  createdDocIds.push(doc.id)

  // Save a draft on top (simulates editor making changes)
  await payload.update({
    collection: 'more-choices-pages',
    id: doc.id,
    data: { title: `Draft ${slugSuffix}` } as never,
    draft: true,
    overrideAccess: true,
  })

  return doc
}

/** Read the main row's _status directly (no draft flag). */
async function readMainRowStatus(id: number): Promise<string | undefined> {
  const doc = await payload.findByID({
    collection: 'more-choices-pages',
    id,
    overrideAccess: true,
  })
  return (doc as { _status?: string })._status
}

/** Simulate a workflow metadata update using the actual helper. */
async function workflowUpdate(
  id: number,
  data: { workflowStatus: string; submittedBy?: number | null },
  collection: CollectionSlug = 'more-choices-pages',
) {
  // Build a minimal PayloadRequest-like object for the helper
  const req = { payload, transactionID: undefined, context: {} } as never
  await updateWorkflowMetadata(req, collection, id, {
    workflowStatus: data.workflowStatus as
      | 'draft'
      | 'awaitingReview'
      | 'inReview'
      | 'approved'
      | 'published',
    ...(data.submittedBy !== undefined ? { submittedBy: data.submittedBy } : {}),
  })
}

const MORE_CHOICES_QUERY = /* GraphQL */ `
  query MoreChoicesPage($slug: String!) {
    cncms {
      moreChoicesPage(slug: $slug) {
        title
        slug
      }
    }
  }
`

// ---------------------------------------------------------------------------
// Tests
// ---------------------------------------------------------------------------

describe('workflow transitions preserve published _status', () => {
  it('submit for review preserves published _status on main row', async () => {
    const doc = await createPublishedPageWithDraft('submit')

    // Simulate submit-for-review (what onBeforeRequestReview does)
    await workflowUpdate(doc.id, { workflowStatus: 'awaitingReview' })

    const status = await readMainRowStatus(doc.id)
    expect(status).toBe('published')
  }, 30_000)

  it('start review preserves published _status on main row', async () => {
    const doc = await createPublishedPageWithDraft('start-review')

    // Submit → start review
    await workflowUpdate(doc.id, { workflowStatus: 'awaitingReview' })
    await workflowUpdate(doc.id, { workflowStatus: 'inReview' })

    const status = await readMainRowStatus(doc.id)
    expect(status).toBe('published')
  }, 30_000)

  it('approve preserves published _status on main row', async () => {
    const doc = await createPublishedPageWithDraft('approve')

    // Submit → start review → approve
    await workflowUpdate(doc.id, { workflowStatus: 'awaitingReview' })
    await workflowUpdate(doc.id, { workflowStatus: 'inReview' })
    await workflowUpdate(doc.id, { workflowStatus: 'approved' })

    const status = await readMainRowStatus(doc.id)
    expect(status).toBe('published')
  }, 30_000)

  it('request changes preserves published _status on main row', async () => {
    const doc = await createPublishedPageWithDraft('req-changes')

    // Submit → start review → request changes (back to draft workflow)
    await workflowUpdate(doc.id, { workflowStatus: 'awaitingReview' })
    await workflowUpdate(doc.id, { workflowStatus: 'inReview' })
    await workflowUpdate(doc.id, { workflowStatus: 'draft' })

    const status = await readMainRowStatus(doc.id)
    expect(status).toBe('published')
  }, 30_000)

  it('recall preserves published _status on main row', async () => {
    const doc = await createPublishedPageWithDraft('recall')

    // Submit → recall
    await workflowUpdate(doc.id, { workflowStatus: 'awaitingReview' })
    await workflowUpdate(doc.id, { workflowStatus: 'draft' })

    const status = await readMainRowStatus(doc.id)
    expect(status).toBe('published')
  }, 30_000)

  it('workflow on never-published doc keeps _status as draft', async () => {
    const doc = await payload.create({
      collection: 'more-choices-pages',
      data: {
        title: `Draft-only ${SLUG_NS}`,
        slug: `${SLUG_NS}-never-published`,
      } as never,
      overrideAccess: true,
    })
    createdDocIds.push(doc.id)

    // Submit → start review → approve (all on a draft-only doc)
    await workflowUpdate(doc.id, { workflowStatus: 'awaitingReview' })
    await workflowUpdate(doc.id, { workflowStatus: 'inReview' })
    await workflowUpdate(doc.id, { workflowStatus: 'approved' })

    const status = await readMainRowStatus(doc.id)
    expect(status).toBe('draft')
  }, 30_000)
})

describe('unpublish correctly transitions _status to draft', () => {
  it('unpublish sets main row _status to draft', async () => {
    const doc = await payload.create({
      collection: 'more-choices-pages',
      data: {
        title: `Unpublish test ${SLUG_NS}`,
        slug: `${SLUG_NS}-unpublish`,
        _status: 'published',
      } as never,
      overrideAccess: true,
    })
    createdDocIds.push(doc.id)

    // Unpublish using the correct Payload API
    await payload.update({
      collection: 'more-choices-pages',
      id: doc.id,
      data: { _status: 'draft' } as never,
      unpublishAllLocales: true,
      overrideAccess: true,
    })

    const status = await readMainRowStatus(doc.id)
    expect(status).toBe('draft')
  }, 30_000)
})

describe('subgraph accessibility during workflow', () => {
  it('published page content is preserved via subgraph after submit + start-review', async () => {
    const doc = await createPublishedPageWithDraft('subgraph')
    const slug = doc.slug

    // Verify subgraph returns content before workflow
    const schema = getSubgraphSchema()
    const before = await executeSubgraph<{
      cncms: { moreChoicesPage: { title: string; slug: string } | null }
    }>(schema, MORE_CHOICES_QUERY, { slug })

    expect(before.errors).toBeUndefined()
    expect(before.data?.cncms.moreChoicesPage).not.toBeNull()
    expect(before.data?.cncms.moreChoicesPage?.title).toBe('Published subgraph')

    // Submit for review + start review
    await workflowUpdate(doc.id, { workflowStatus: 'awaitingReview' })
    await workflowUpdate(doc.id, { workflowStatus: 'inReview' })

    // Subgraph must return the PUBLISHED content (not draft content)
    const after = await executeSubgraph<{
      cncms: { moreChoicesPage: { title: string; slug: string } | null }
    }>(schema, MORE_CHOICES_QUERY, { slug })

    expect(after.errors).toBeUndefined()
    expect(after.data?.cncms.moreChoicesPage).not.toBeNull()
    // Content must be the original published title, not the draft title
    expect(after.data?.cncms.moreChoicesPage?.title).toBe('Published subgraph')
  }, 30_000)

  it('unpublished page is not accessible via subgraph', async () => {
    const doc = await payload.create({
      collection: 'more-choices-pages',
      data: {
        title: `Unpublish subgraph ${SLUG_NS}`,
        slug: `${SLUG_NS}-unpublish-subgraph`,
        _status: 'published',
      } as never,
      overrideAccess: true,
    })
    createdDocIds.push(doc.id)

    // Verify it's accessible
    const schema = getSubgraphSchema()
    const before = await executeSubgraph<{
      cncms: { moreChoicesPage: { title: string } | null }
    }>(schema, MORE_CHOICES_QUERY, { slug: doc.slug })

    expect(before.data?.cncms.moreChoicesPage).toBeDefined()

    // Unpublish
    await payload.update({
      collection: 'more-choices-pages',
      id: doc.id,
      data: { _status: 'draft' } as never,
      unpublishAllLocales: true,
      overrideAccess: true,
    })

    // Should no longer be accessible
    const after = await executeSubgraph<{
      cncms: { moreChoicesPage: { title: string } | null }
    }>(schema, MORE_CHOICES_QUERY, { slug: doc.slug })

    expect(after.errors).toBeUndefined()
    expect(after.data?.cncms.moreChoicesPage).toBeNull()
  }, 30_000)
})
