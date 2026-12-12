import { appDownloadQuery } from '../src/cms/appDownloadQuery';
import {
  decodeCampaignSlug,
  fetchAppDownloadPage,
  getAppDownloadSubgraphUrl,
  mapAppDownloadPage,
} from '../src/cms/fetchAppDownloadPage';

const validRaw = {
  pageTitle: ' Spring Download ',
  locale: ' zh-CN ',
  campaignImage: {
    url: ' https://cdn.example.test/campaign.png ',
    alt: ' Campaign art ',
  },
  panelBackgroundImage: {
    url: 'https://cdn.example.test/panel.png',
    alt: 'Panel',
  },
  benefitCopy: ' Download to book ',
  primaryCtaLabel: ' Download App ',
  supportingCopy: ' Free to install ',
  ctaDestination: ' https://store.example.test/app ',
};

describe('appDownloadQuery', () => {
  it('asks cncms for the dedicated download-page fields by slug', () => {
    expect(appDownloadQuery).toContain('query AppDownloadPage($slug: String!)');
    expect(appDownloadQuery).toContain('appDownloadPage(slug: $slug)');
    expect(appDownloadQuery).toContain('pageTitle');
    expect(appDownloadQuery).toContain('campaignImage');
    expect(appDownloadQuery).toContain('panelBackgroundImage');
    expect(appDownloadQuery).toContain('benefitCopy');
    expect(appDownloadQuery).toContain('primaryCtaLabel');
    expect(appDownloadQuery).toContain('supportingCopy');
    expect(appDownloadQuery).toContain('ctaDestination');
    expect(appDownloadQuery).not.toContain('Marriott Bonvoy');
  });
});

describe('decodeCampaignSlug', () => {
  it('trims and decodes a campaign slug', () => {
    expect(decodeCampaignSlug(' spring ')).toBe('spring');
    expect(decodeCampaignSlug('%E6%B5%8B')).toBe('测');
  });

  it('returns empty on blank or malformed input', () => {
    expect(decodeCampaignSlug('   ')).toBe('');
    expect(decodeCampaignSlug('%')).toBe('');
  });
});

describe('mapAppDownloadPage', () => {
  it('maps CMS fields and keeps optional copy when present', () => {
    expect(mapAppDownloadPage('spring', validRaw)).toEqual({
      slug: 'spring',
      pageTitle: 'Spring Download',
      locale: 'zh-CN',
      campaignImage: {
        url: 'https://cdn.example.test/campaign.png',
        alt: 'Campaign art',
      },
      panelBackgroundImage: {
        url: 'https://cdn.example.test/panel.png',
        alt: 'Panel',
      },
      benefitCopy: 'Download to book',
      primaryCtaLabel: 'Download App',
      supportingCopy: 'Free to install',
      ctaDestination: 'https://store.example.test/app',
    });
  });

  it('defaults locale to zh-CN and omits empty optional fields', () => {
    const mapped = mapAppDownloadPage('spring', {
      ...validRaw,
      locale: '  ',
      campaignImage: { url: 'https://cdn.example.test/campaign.png' },
      supportingCopy: '',
      ctaDestination: null,
    });

    expect(mapped?.locale).toBe('zh-CN');
    expect(mapped?.campaignImage).toEqual({
      url: 'https://cdn.example.test/campaign.png',
    });
    expect(mapped).not.toHaveProperty('supportingCopy');
    expect(mapped).not.toHaveProperty('ctaDestination');
  });

  it('returns null when the document or a required field is missing', () => {
    expect(mapAppDownloadPage('spring', null)).toBeNull();
    expect(mapAppDownloadPage('spring', undefined)).toBeNull();
    expect(
      mapAppDownloadPage('spring', { ...validRaw, pageTitle: ' ' })
    ).toBeNull();
    expect(
      mapAppDownloadPage('spring', {
        ...validRaw,
        campaignImage: { url: '' },
      })
    ).toBeNull();
    expect(
      mapAppDownloadPage('spring', {
        ...validRaw,
        panelBackgroundImage: null,
      })
    ).toBeNull();
    expect(
      mapAppDownloadPage('spring', { ...validRaw, benefitCopy: null })
    ).toBeNull();
    expect(
      mapAppDownloadPage('spring', { ...validRaw, primaryCtaLabel: '' })
    ).toBeNull();
  });
});

describe('fetchAppDownloadPage', () => {
  const originalFetch = global.fetch;
  const originalCNCmsSubgraphUrl = process.env.CN_CMS_SUBGRAPH_URL;

  afterEach(() => {
    global.fetch = originalFetch;
    if (originalCNCmsSubgraphUrl === undefined) {
      delete process.env.CN_CMS_SUBGRAPH_URL;
    } else {
      process.env.CN_CMS_SUBGRAPH_URL = originalCNCmsSubgraphUrl;
    }
    jest.restoreAllMocks();
  });

  it('reads the cncms subgraph URL from server env config', () => {
    process.env.CN_CMS_SUBGRAPH_URL = 'https://cms.example.test/api/subgraph';

    expect(getAppDownloadSubgraphUrl()).toBe(
      'https://cms.example.test/api/subgraph'
    );
  });

  it('throws a readable config error when the cncms subgraph URL is missing', () => {
    delete process.env.CN_CMS_SUBGRAPH_URL;

    expect(() => getAppDownloadSubgraphUrl()).toThrow(
      'CN_CMS_SUBGRAPH_URL is required'
    );
  });

  it('returns null for a blank slug without calling the subgraph', async () => {
    const fetchMock = jest.fn();
    global.fetch = fetchMock as unknown as typeof fetch;

    await expect(
      fetchAppDownloadPage({
        slug: '  ',
        subgraphUrl: 'https://cms.example.test/api/subgraph',
      })
    ).resolves.toBeNull();
    expect(fetchMock).not.toHaveBeenCalled();
  });

  it('fetches a published download page and maps the GraphQL payload', async () => {
    const fetchMock = jest.fn().mockResolvedValue({
      ok: true,
      json: async () => ({
        data: {
          cncms: {
            appDownloadPage: validRaw,
          },
        },
      }),
    });
    global.fetch = fetchMock as unknown as typeof fetch;

    const result = await fetchAppDownloadPage({
      slug: ' spring ',
      subgraphUrl: 'https://cms.example.test/api/subgraph',
    });

    expect(result?.slug).toBe('spring');
    expect(result?.pageTitle).toBe('Spring Download');
    expect(fetchMock).toHaveBeenCalledWith(
      'https://cms.example.test/api/subgraph',
      expect.objectContaining({
        method: 'POST',
        headers: {
          Accept: 'application/json',
          'Content-Type': 'application/json',
        },
        cache: 'force-cache',
      })
    );
    expect(JSON.parse(fetchMock.mock.calls[0][1].body)).toMatchObject({
      variables: { slug: 'spring' },
    });
    expect(JSON.parse(fetchMock.mock.calls[0][1].body).query).toContain(
      'appDownloadPage(slug: $slug)'
    );
  });

  it('uses CN_CMS_SUBGRAPH_URL when no override is passed', async () => {
    process.env.CN_CMS_SUBGRAPH_URL = 'https://cms.example.test/api/subgraph';
    const fetchMock = jest.fn().mockResolvedValue({
      ok: true,
      json: async () => ({
        data: { cncms: { appDownloadPage: validRaw } },
      }),
    });
    global.fetch = fetchMock as unknown as typeof fetch;

    await fetchAppDownloadPage({ slug: 'spring' });

    expect(fetchMock).toHaveBeenCalledWith(
      'https://cms.example.test/api/subgraph',
      expect.any(Object)
    );
  });

  it('allows callers to opt out of cached fetches', async () => {
    const fetchMock = jest.fn().mockResolvedValue({
      ok: true,
      json: async () => ({
        data: { cncms: { appDownloadPage: validRaw } },
      }),
    });
    global.fetch = fetchMock as unknown as typeof fetch;

    await fetchAppDownloadPage({
      cache: 'no-store',
      slug: 'spring',
      subgraphUrl: 'https://cms.example.test/api/subgraph',
    });

    expect(fetchMock).toHaveBeenCalledWith(
      'https://cms.example.test/api/subgraph',
      expect.objectContaining({ cache: 'no-store' })
    );
  });

  it('returns null when the GraphQL type is missing or the subgraph errors', async () => {
    global.fetch = jest.fn().mockResolvedValue({
      ok: true,
      json: async () => ({
        errors: [{ message: 'Cannot query field "appDownloadPage"' }],
      }),
    }) as unknown as typeof fetch;

    await expect(
      fetchAppDownloadPage({
        slug: 'spring',
        subgraphUrl: 'https://cms.example.test/api/subgraph',
      })
    ).resolves.toBeNull();
  });

  it('returns null for HTTP failures, unknown slugs, and thrown IO', async () => {
    global.fetch = jest.fn().mockResolvedValue({
      ok: false,
      status: 502,
    }) as unknown as typeof fetch;
    await expect(
      fetchAppDownloadPage({
        slug: 'spring',
        subgraphUrl: 'https://cms.example.test/api/subgraph',
      })
    ).resolves.toBeNull();

    global.fetch = jest.fn().mockResolvedValue({
      ok: true,
      json: async () => ({ data: { cncms: { appDownloadPage: null } } }),
    }) as unknown as typeof fetch;
    await expect(
      fetchAppDownloadPage({
        slug: 'missing',
        subgraphUrl: 'https://cms.example.test/api/subgraph',
      })
    ).resolves.toBeNull();

    global.fetch = jest.fn().mockResolvedValue({
      ok: true,
      json: async () => {
        throw new Error('invalid json');
      },
    }) as unknown as typeof fetch;
    await expect(
      fetchAppDownloadPage({
        slug: 'spring',
        subgraphUrl: 'https://cms.example.test/api/subgraph',
      })
    ).resolves.toBeNull();

    global.fetch = jest.fn().mockRejectedValue(new Error('network down'));
    await expect(
      fetchAppDownloadPage({
        slug: 'spring',
        subgraphUrl: 'https://cms.example.test/api/subgraph',
      })
    ).resolves.toBeNull();

    delete process.env.CN_CMS_SUBGRAPH_URL;
    await expect(fetchAppDownloadPage({ slug: 'spring' })).resolves.toBeNull();
  });
});
