/**
 * Integration tests for submit-for-review field validation.
 *
 * Verifies that custom field-level `validate` functions (e.g., URL validation)
 * are enforced during the submit-for-review workflow, regardless of whether the
 * document has been previously published.
 *
 * Background:
 * - `updateWorkflowMetadata` takes a different code path depending on publish
 *   state: `payload.update()` for draft-only docs (runs validation) vs.
 *   `payload.update({ draft: true })` for published docs (skips validation
 *   because `drafts.validate` is not enabled).
 * - The `SubmitForReviewButton` now uses server-side form validation via
 *   `getFormState({ skipValidation: false })` to close this gap on the client.
 * - These tests verify the server-side validation behavior that the client
 *   fix relies on, and document the published-page gap it addresses.
 */
import { afterAll, beforeAll, describe, expect, it } from 'vitest'

import type { Payload } from 'payload'

import getCMS from '@/utilities/getCMS'
import { updateWorkflowMetadata } from '@/workflows/updateWorkflowMetadata'

const SLUG_NS = 'submit-review-val'

let payload: Payload

beforeAll(async () => {
  payload = await getCMS()
  await cleanupTestData()
})

afterAll(async () => {
  await cleanupTestData()
})

async function cleanupTestData() {
  const cms = await getCMS()
  await cms.delete({
    collection: 'camp-templates',
    where: { slug: { like: SLUG_NS } },
    overrideAccess: true,
  })
}

// ---------------------------------------------------------------------------
// Helpers
// ---------------------------------------------------------------------------

/** Build camp-template data with a deeply nested CTA target URL. */
function buildCampTemplateData(slug: string, targetUrl: string) {
  return {
    title: `${SLUG_NS}-${slug}`,
    slug: `${SLUG_NS}-${slug}`,
    pageSections: [
      {
        blockType: 'promo-banner',
        promoBannerSections: [
          {
            blockType: 'promo-footer',
            promoFooterSections: [
              {
                blockType: 'cta-group',
                ctas: [{ target: targetUrl }],
              },
            ],
          },
        ],
      },
    ],
  }
}

/** Create a draft-only camp-template (never published). */
async function createDraftOnly(slug: string, targetUrl: string) {
  return payload.create({
    collection: 'camp-templates',
    data: buildCampTemplateData(slug, targetUrl) as never,
    draft: true,
    overrideAccess: true,
  })
}

/** Create a published camp-template, then save a draft with a different URL. */
async function createPublishedWithDraftUrl(slug: string, draftTargetUrl: string) {
  const doc = await payload.create({
    collection: 'camp-templates',
    data: {
      ...buildCampTemplateData(slug, 'https://example.com/valid'),
      _status: 'published',
    } as never,
    overrideAccess: true,
  })

  // Save a draft on top with the (potentially invalid) URL
  await payload.update({
    collection: 'camp-templates',
    id: doc.id,
    data: buildCampTemplateData(slug, draftTargetUrl) as never,
    draft: true,
    overrideAccess: true,
  })

  return doc
}

// ---------------------------------------------------------------------------
// Tests
// ---------------------------------------------------------------------------

describe('submit-for-review field validation', () => {
  describe('draft-only documents (never published)', () => {
    it('should reject updateWorkflowMetadata when draft has invalid URL', async () => {
      const doc = await createDraftOnly('draft-invalid', 'not a valid url')

      const req = { payload, transactionID: undefined, context: {} } as never
      await expect(
        updateWorkflowMetadata(req, 'camp-templates', doc.id, {
          workflowStatus: 'awaitingReview',
          submittedBy: null,
        }),
      ).rejects.toThrow()
    })

    it('should accept updateWorkflowMetadata when draft has valid URL', async () => {
      const doc = await createDraftOnly('draft-valid', 'https://example.com/valid')

      const req = { payload, transactionID: undefined, context: {} } as never
      await expect(
        updateWorkflowMetadata(req, 'camp-templates', doc.id, {
          workflowStatus: 'awaitingReview',
          submittedBy: null,
        }),
      ).resolves.toBeUndefined()
    })
  })

  describe('published documents', () => {
    it('should allow updateWorkflowMetadata even with invalid URL in draft (server-side gap)', async () => {
      // This test documents the server-side validation gap for published docs.
      // `updateWorkflowMetadata` uses `payload.update({ draft: true })` for
      // published docs, which skips validation. The SubmitForReviewButton's
      // client-side `getFormState({ skipValidation: false })` call closes
      // this gap before the endpoint is reached.
      const doc = await createPublishedWithDraftUrl('pub-invalid', 'not a valid url')

      const req = { payload, transactionID: undefined, context: {} } as never
      await expect(
        updateWorkflowMetadata(req, 'camp-templates', doc.id, {
          workflowStatus: 'awaitingReview',
          submittedBy: null,
        }),
      ).resolves.toBeUndefined()
    })
  })

  describe('payload.update validation behavior', () => {
    it('should reject non-draft update with invalid URL', async () => {
      // First create a valid draft doc
      const doc = await createDraftOnly('update-reject', 'https://example.com/valid')

      // Updating without draft: true should run validation and reject invalid URL
      await expect(
        payload.update({
          collection: 'camp-templates',
          id: doc.id,
          data: buildCampTemplateData('update-reject', 'invalid url') as never,
          overrideAccess: true,
        }),
      ).rejects.toThrow()
    })

    it('should skip validation for draft: true update with invalid URL', async () => {
      // This documents why published pages bypass validation:
      // `payload.update({ draft: true })` sets `skipValidation: true`
      // when `drafts.validate` is not enabled in the collection config.
      const doc = await createDraftOnly('update-skip', 'https://example.com/valid')

      await expect(
        payload.update({
          collection: 'camp-templates',
          id: doc.id,
          data: buildCampTemplateData('update-skip', 'invalid url') as never,
          draft: true,
          overrideAccess: true,
        }),
      ).resolves.toBeDefined()
    })
  })
})
