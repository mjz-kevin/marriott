import {
  fetchMemberDayPage,
  getMemberDaySubgraphUrl,
} from '../fetchMemberDayPage';

describe('fetchMemberDayPage', () => {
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

    expect(getMemberDaySubgraphUrl()).toBe(
      'https://cms.example.test/api/subgraph'
    );
  });

  it('throws a readable config error when the cncms subgraph URL is missing', () => {
    delete process.env.CN_CMS_SUBGRAPH_URL;

    expect(() => getMemberDaySubgraphUrl()).toThrow(
      'CN_CMS_SUBGRAPH_URL is required'
    );
  });

  it('fetches a published member-day page without a preview secret', async () => {
    const fetchMock = jest.fn().mockResolvedValue({
      ok: true,
      json: async () => ({
        data: {
          cncms: {
            campaignTemplate: {
              slug: 'member-day',
              title: 'Member Day',
            },
          },
        },
      }),
    });
    global.fetch = fetchMock as unknown as typeof fetch;

    const result = await fetchMemberDayPage({
      slug: 'member-day',
      subgraphUrl: 'https://cms.example.test/api/subgraph',
    });

    expect(result).toEqual({
      slug: 'member-day',
      title: 'Member Day',
    });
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
      variables: {
        slug: 'member-day',
      },
    });
    const query = JSON.parse(fetchMock.mock.calls[0][1].body).query as string;
    expect(query).toContain('tracking {');
    expect(query).toContain('enabled');
    expect(query).toContain('scope');
    expect(query).toContain('eventName');
    expect(query).toContain('trackImpression');
    expect(query).toContain('trackClick');
    expect(query).toContain('trackingId');
    expect(query).toContain('additionalMetadata');
    expect(query).toMatch(/tabs\s*{\s*id\s*label\s*target\s*tracking/);
    expect(
      JSON.parse(fetchMock.mock.calls[0][1].body).variables
    ).not.toHaveProperty('previewSecret');
  });

  it('allows callers to opt out of cached build-time fetches', async () => {
    const fetchMock = jest.fn().mockResolvedValue({
      ok: true,
      json: async () => ({
        data: {
          cncms: {
            campaignTemplate: {
              slug: 'member-day',
            },
          },
        },
      }),
    });
    global.fetch = fetchMock as unknown as typeof fetch;

    await fetchMemberDayPage({
      cache: 'no-store',
      slug: 'member-day',
      subgraphUrl: 'https://cms.example.test/api/subgraph',
    });

    expect(fetchMock).toHaveBeenCalledWith(
      'https://cms.example.test/api/subgraph',
      expect.objectContaining({
        cache: 'no-store',
      })
    );
  });

  it('sends previewSecret when fetching a draft member-day page', async () => {
    const fetchMock = jest.fn().mockResolvedValue({
      ok: true,
      json: async () => ({
        data: {
          cncms: {
            campaignTemplate: {
              slug: 'member-day-draft',
              title: 'Member Day Draft',
            },
          },
        },
      }),
    });
    global.fetch = fetchMock as unknown as typeof fetch;

    await fetchMemberDayPage({
      slug: 'member-day-draft',
      previewSecret: 'cncms_pk_test',
      subgraphUrl: 'https://cms.example.test/api/subgraph',
    });

    expect(JSON.parse(fetchMock.mock.calls[0][1].body)).toMatchObject({
      variables: {
        slug: 'member-day-draft',
        previewSecret: 'cncms_pk_test',
      },
    });
  });

  it('throws a readable error when cncms returns GraphQL errors', async () => {
    global.fetch = jest.fn().mockResolvedValue({
      ok: true,
      json: async () => ({
        errors: [{ message: 'Invalid or inactive API key' }],
      }),
    }) as unknown as typeof fetch;

    await expect(
      fetchMemberDayPage({
        slug: 'member-day',
        previewSecret: 'cncms_pk_invalid',
        subgraphUrl: 'https://cms.example.test/api/subgraph',
      })
    ).rejects.toThrow('Invalid or inactive API key');
  });
});
