import { describe, expect, it, vi } from 'vitest'

import {
  revalidateFrontend,
  revalidateFrontendAfterPublish,
} from '@/utilities/frontendRevalidation'

const CAMPAIGN_ENV = {
  CAMPAIGN_PAGE_REVALIDATE_SECRET: 'secret',
  CAMPAIGN_PAGE_REVALIDATE_URL: 'https://example.com/member-day/api/revalidate/member-day',
}

const CAMPAIGN_REVALIDATION_CONFIG = {
  secretEnv: 'CAMPAIGN_PAGE_REVALIDATE_SECRET',
  urlEnv: 'CAMPAIGN_PAGE_REVALIDATE_URL',
}

const LEGAL_REVALIDATION_CONFIG = {
  requiresSlug: true,
  secretEnv: 'LEGAL_PAGE_REVALIDATE_SECRET',
  urlEnv: 'LEGAL_PAGE_REVALIDATE_URL',
}

describe('revalidateFrontend', () => {
  it('posts legal page revalidation with the configured secret and slug', async () => {
    const fetchImpl = vi.fn().mockResolvedValue({ ok: true, status: 200 })

    const result = await revalidateFrontend({
      collectionSlug: 'legal-pages',
      env: {
        LEGAL_PAGE_REVALIDATE_SECRET: 'secret',
        LEGAL_PAGE_REVALIDATE_URL: 'https://example.com/legal-pages/api/revalidate/legal-page',
      },
      fetchImpl,
      frontendRevalidation: LEGAL_REVALIDATION_CONFIG,
      slug: 'privacy-policy',
    })

    expect(fetchImpl).toHaveBeenCalledWith(
      'https://example.com/legal-pages/api/revalidate/legal-page',
      expect.objectContaining({
        body: JSON.stringify({ slug: 'privacy-policy' }),
        headers: {
          'content-type': 'application/json',
          'x-revalidate-secret': 'secret',
        },
        method: 'POST',
      }),
    )
    expect(result).toEqual({
      ok: true,
      status: 200,
      url: 'https://example.com/legal-pages/api/revalidate/legal-page',
    })
  })

  it('throws when campaign revalidation URL is missing', async () => {
    const fetchImpl = vi.fn()

    await expect(
      revalidateFrontend({
        collectionSlug: 'camp-templates',
        env: { CAMPAIGN_PAGE_REVALIDATE_SECRET: 'secret' },
        fetchImpl,
        frontendRevalidation: CAMPAIGN_REVALIDATION_CONFIG,
      }),
    ).rejects.toThrow('camp-templates revalidate URL is required')
    expect(fetchImpl).not.toHaveBeenCalled()
  })

  it('returns ok false for non-2xx responses', async () => {
    const fetchImpl = vi.fn().mockResolvedValue({ ok: false, status: 500 })

    await expect(
      revalidateFrontend({
        collectionSlug: 'camp-templates',
        env: CAMPAIGN_ENV,
        fetchImpl,
        frontendRevalidation: CAMPAIGN_REVALIDATION_CONFIG,
      }),
    ).resolves.toEqual({
      ok: false,
      status: 500,
      url: CAMPAIGN_ENV.CAMPAIGN_PAGE_REVALIDATE_URL,
    })
  })

  it('throws when fetch fails', async () => {
    const fetchImpl = vi.fn().mockRejectedValue(new Error('network down'))

    await expect(
      revalidateFrontend({
        collectionSlug: 'camp-templates',
        env: CAMPAIGN_ENV,
        fetchImpl,
        frontendRevalidation: CAMPAIGN_REVALIDATION_CONFIG,
      }),
    ).rejects.toThrow('network down')
  })

  it('logs publish revalidation failures without throwing', async () => {
    const logger = { error: vi.fn(), info: vi.fn() }

    expect(() =>
      revalidateFrontendAfterPublish({
        collectionSlug: 'camp-templates',
        docId: 123,
        env: CAMPAIGN_ENV,
        fetchImpl: vi.fn().mockRejectedValue(new Error('network down')),
        frontendRevalidation: CAMPAIGN_REVALIDATION_CONFIG,
        logger,
      }),
    ).not.toThrow()

    await new Promise((resolve) => setTimeout(resolve, 0))

    expect(logger.error).toHaveBeenCalledWith(
      expect.objectContaining({
        collection: 'camp-templates',
        docId: 123,
        err: expect.any(Error),
      }),
      'Frontend revalidation failed after publish',
    )
  })
})
