import { beforeEach, describe, expect, it, vi } from 'vitest'

import {
  buildFrontendRevalidationArgsForPublish,
  publishWorkflowAfterChange,
} from '@/hooks/workflow/publish-workflow'
import { revalidateFrontendAfterPublish } from '@/utilities/frontendRevalidation'

const CAMPAIGN_REVALIDATION_CONFIG = {
  requiresSlug: true,
  secretEnv: 'CAMPAIGN_PAGE_REVALIDATE_SECRET',
  urlEnv: 'CAMPAIGN_PAGE_REVALIDATE_URL',
}

const LEGAL_REVALIDATION_CONFIG = {
  requiresSlug: true,
  secretEnv: 'LEGAL_PAGE_REVALIDATE_SECRET',
  urlEnv: 'LEGAL_PAGE_REVALIDATE_URL',
}

vi.mock('@/utilities/frontendRevalidation', async (importOriginal) => {
  const actual = await importOriginal<typeof import('@/utilities/frontendRevalidation')>()
  return {
    ...actual,
    revalidateFrontendAfterPublish: vi.fn(),
  }
})

beforeEach(() => {
  vi.clearAllMocks()
})

describe('buildFrontendRevalidationArgsForPublish', () => {
  it('revalidates campaign publishes with the published slug', () => {
    expect(
      buildFrontendRevalidationArgsForPublish({
        collectionSlug: 'camp-templates',
        doc: { _status: 'published', slug: 'member-day1' },
        frontendRevalidation: CAMPAIGN_REVALIDATION_CONFIG,
      }),
    ).toEqual({
      collectionSlug: 'camp-templates',
      frontendRevalidation: CAMPAIGN_REVALIDATION_CONFIG,
      slug: 'member-day1',
    })
  })

  it('skips campaign revalidation when the published doc has no slug', () => {
    expect(
      buildFrontendRevalidationArgsForPublish({
        collectionSlug: 'camp-templates',
        doc: { _status: 'published' },
        frontendRevalidation: CAMPAIGN_REVALIDATION_CONFIG,
      }),
    ).toBeNull()
  })

  it('revalidates legal publishes with the published slug', () => {
    expect(
      buildFrontendRevalidationArgsForPublish({
        collectionSlug: 'legal-pages',
        doc: { _status: 'published', slug: 'privacy-policy' },
        frontendRevalidation: LEGAL_REVALIDATION_CONFIG,
      }),
    ).toEqual({
      collectionSlug: 'legal-pages',
      frontendRevalidation: LEGAL_REVALIDATION_CONFIG,
      slug: 'privacy-policy',
    })
  })

  it('skips collections without frontend revalidation config', () => {
    expect(
      buildFrontendRevalidationArgsForPublish({
        collectionSlug: 'camp-templates',
        doc: { _status: 'published', slug: 'member-day1' },
      }),
    ).toBeNull()
  })

  it('uses custom config to opt collections into frontend revalidation', () => {
    expect(
      buildFrontendRevalidationArgsForPublish({
        collectionSlug: 'marketing-pages',
        doc: { _status: 'published', slug: 'marketing' },
        frontendRevalidation: CAMPAIGN_REVALIDATION_CONFIG,
      }),
    ).toEqual({
      collectionSlug: 'marketing-pages',
      frontendRevalidation: CAMPAIGN_REVALIDATION_CONFIG,
      slug: 'marketing',
    })

    expect(
      buildFrontendRevalidationArgsForPublish({
        collectionSlug: 'legal-pages',
        doc: { _status: 'draft', slug: 'privacy-policy' },
        frontendRevalidation: LEGAL_REVALIDATION_CONFIG,
      }),
    ).toBeNull()
  })
})

describe('publishWorkflowAfterChange', () => {
  it('triggers frontend revalidation after a campaign publish', async () => {
    const logger = { error: vi.fn(), info: vi.fn() }

    await publishWorkflowAfterChange({
      collection: {
        custom: { frontendRevalidation: CAMPAIGN_REVALIDATION_CONFIG },
        slug: 'camp-templates',
      },
      doc: { id: 123, _status: 'published', slug: 'member-day1' },
      previousDoc: { _status: 'draft' },
      req: {
        payload: {
          find: vi.fn().mockResolvedValue({ docs: [] }),
          logger,
          update: vi.fn(),
        },
      },
    } as never)

    expect(revalidateFrontendAfterPublish).toHaveBeenCalledWith(
      expect.objectContaining({
        collectionSlug: 'camp-templates',
        docId: 123,
        frontendRevalidation: CAMPAIGN_REVALIDATION_CONFIG,
        logger,
        slug: 'member-day1',
      }),
    )
  })

  it('runs frontend revalidation when publishing an already-published campaign doc', async () => {
    const logger = { error: vi.fn(), info: vi.fn() }

    await publishWorkflowAfterChange({
      collection: {
        custom: { frontendRevalidation: CAMPAIGN_REVALIDATION_CONFIG },
        slug: 'camp-templates',
      },
      doc: { id: 123, _status: 'published', slug: 'member-day1' },
      previousDoc: { _status: 'published' },
      req: {
        payload: {
          find: vi.fn().mockResolvedValue({ docs: [] }),
          logger,
          update: vi.fn(),
        },
      },
    } as never)

    expect(revalidateFrontendAfterPublish).toHaveBeenCalledWith(
      expect.objectContaining({
        collectionSlug: 'camp-templates',
        docId: 123,
        frontendRevalidation: CAMPAIGN_REVALIDATION_CONFIG,
        logger,
        slug: 'member-day1',
      }),
    )
  })

  it('still completes approved reviews for collections without frontend revalidation', async () => {
    const update = vi.fn()

    await publishWorkflowAfterChange({
      collection: { slug: 'marketing-pages' },
      doc: { id: 123, _status: 'published' },
      previousDoc: { _status: 'draft' },
      req: {
        payload: {
          find: vi.fn().mockResolvedValue({ docs: [{ id: 456 }] }),
          logger: { error: vi.fn() },
          update,
        },
      },
    } as never)

    expect(update).toHaveBeenCalledWith(
      expect.objectContaining({
        collection: 'reviews',
        data: { reviewStatus: 'completed' },
        id: 456,
      }),
    )
    expect(revalidateFrontendAfterPublish).not.toHaveBeenCalled()
  })
})
