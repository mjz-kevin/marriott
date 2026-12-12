import { afterEach, describe, expect, it, vi } from 'vitest'

import { getInAppPageLinks } from '@/utilities/inAppPageLinks'

afterEach(() => {
  vi.unstubAllEnvs()
})

describe('getInAppPageLinks', () => {
  it('builds campaign links with the page slug', () => {
    vi.stubEnv(
      'CAMPAIGN_PAGE_IN_APP_BASE_URL',
      'https://travelpartner-dev.marriott.com.cn/member-day',
    )
    vi.stubEnv('CAMPAIGN_PAGE_DRAFT_MODE_SECRET', 'campaign-secret')

    const links = getInAppPageLinks({
      pageType: 'campaign',
      previewSlug: 'member-day1',
      publishedSlug: 'member-day1',
    }).map((link) => link.href)

    expect(links).toEqual([
      'https://travelpartner-dev.marriott.com.cn/member-day/api/draft/member-day?secret=campaign-secret&slug=member-day1',
      'https://travelpartner-dev.marriott.com.cn/member-day/member-day1',
    ])
  })

  it('falls back to the preview slug for campaign published links', () => {
    vi.stubEnv(
      'CAMPAIGN_PAGE_IN_APP_BASE_URL',
      'https://travelpartner-dev.marriott.com.cn/member-day',
    )
    vi.stubEnv('CAMPAIGN_PAGE_DRAFT_MODE_SECRET', 'campaign-secret')

    const links = getInAppPageLinks({
      pageType: 'campaign',
      previewSlug: 'member-day1',
    }).map((link) => link.href)

    expect(links).toEqual([
      'https://travelpartner-dev.marriott.com.cn/member-day/api/draft/member-day?secret=campaign-secret&slug=member-day1',
      'https://travelpartner-dev.marriott.com.cn/member-day/member-day1',
    ])
  })

  it('skips campaign links when the page slug is missing', () => {
    vi.stubEnv(
      'CAMPAIGN_PAGE_IN_APP_BASE_URL',
      'https://travelpartner-dev.marriott.com.cn/member-day',
    )
    vi.stubEnv('CAMPAIGN_PAGE_DRAFT_MODE_SECRET', 'campaign-secret')

    expect(getInAppPageLinks({ pageType: 'campaign' })).toEqual([])
  })

  it('builds legal links with the page slug', () => {
    vi.stubEnv(
      'LEGAL_PAGE_IN_APP_BASE_URL',
      'https://travelpartner-dev.marriott.com.cn/legal-pages',
    )
    vi.stubEnv('LEGAL_PAGE_DRAFT_MODE_SECRET', 'legal-secret')

    const links = getInAppPageLinks({
      pageType: 'legal',
      previewSlug: 'privacy-policy',
      publishedSlug: 'privacy-policy',
    }).map((link) => link.href)

    expect(links).toEqual([
      'https://travelpartner-dev.marriott.com.cn/legal-pages/api/draft/legal-page?secret=legal-secret&slug=privacy-policy',
      'https://travelpartner-dev.marriott.com.cn/legal-pages/privacy-policy',
    ])
  })
})
