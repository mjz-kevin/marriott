/**
 * Endpoint-level tests for the public subgraph route handler
 * (`src/app/(payload)/api/subgraph/route.ts`). Unlike `executeSubgraph`, which
 * runs graphql `execute()` in-process and bypasses the handler, these drive the
 * exported `POST`/`GET`/`OPTIONS` directly with real `Request`s — so they cover
 * the wiring that only lives in the route: the DoS `validationRules`, the
 * `formatError` masker, draft filtering, and CORS. No HTTP server needed; the
 * handler boots Payload via `getCMS()`.
 */
import { afterAll, beforeAll, describe, expect, it } from 'vitest'

import getCMS from '@/utilities/getCMS'
import { GET, OPTIONS, POST } from '@/app/(payload)/api/subgraph/route'
import { MAX_QUERY_DEPTH, MAX_ROOT_RESOLVER_FIELDS } from '@/federation/subgraph-tools/query-limits'

const SLUG_NS = 'route-int'
// Placeholder URL: we invoke the route handlers directly (no web server), so the
// host/port are never bound — only the request path is read (for the access log).
const FAKE_ENDPOINT = 'http://localhost:3000/api/subgraph'

interface GqlError {
  message: string
  extensions?: { code?: string }
}
interface GqlResponse<TData = unknown> {
  data?: TData
  errors?: GqlError[]
}

const postGraphql = (
  body: Record<string, unknown>,
  headers: Record<string, string> = {},
): Promise<Response> =>
  POST(
    new Request(FAKE_ENDPOINT, {
      method: 'POST',
      headers: { 'content-type': 'application/json', ...headers },
      body: JSON.stringify(body),
    }),
  )

beforeAll(async () => {
  const payload = await getCMS()
  await payload.delete({
    collection: 'loyalty-pages',
    where: { slug: { like: SLUG_NS } },
    overrideAccess: true,
  })
  // A never-published draft — must stay invisible on the public subgraph.
  await payload.create({
    collection: 'loyalty-pages',
    data: { title: 'Route Draft Only', slug: SLUG_NS } as never,
    overrideAccess: true,
  })
})

afterAll(async () => {
  const payload = await getCMS()
  await payload.delete({
    collection: 'loyalty-pages',
    where: { slug: { like: SLUG_NS } },
    overrideAccess: true,
  })
})

describe('subgraph route — reachability', () => {
  it('answers a valid query over POST with data', async () => {
    const res = await postGraphql({ query: '{ cncms { __typename } }' })
    expect(res.status).toBe(200)
    const body = (await res.json()) as GqlResponse<{ cncms: { __typename: string } }>
    expect(body.errors).toBeUndefined()
    expect(body.data?.cncms.__typename).toBe('CNCmsQuery')
  })

  it('answers a valid query over GET', async () => {
    const url = `${FAKE_ENDPOINT}?query=${encodeURIComponent('{ cncms { __typename } }')}`
    const res = await GET(new Request(url, { method: 'GET' }))
    expect(res.status).toBe(200)
    const body = (await res.json()) as GqlResponse<{ cncms: { __typename: string } }>
    expect(body.data?.cncms.__typename).toBe('CNCmsQuery')
  })
})

describe('subgraph route — draft filtering', () => {
  it('returns null for a never-published draft page (no previewSecret)', async () => {
    const res = await postGraphql({
      query: 'query Q($slug: String!) { cncms { loyaltyPage(slug: $slug) { slug } } }',
      variables: { slug: SLUG_NS },
    })
    const body = (await res.json()) as GqlResponse<{
      cncms: { loyaltyPage: { slug: string } | null }
    }>
    expect(body.errors).toBeUndefined()
    expect(body.data?.cncms.loyaltyPage).toBeNull()
  })
})

describe('subgraph route — DoS query limits (validationRules wired)', () => {
  it(`rejects a query deeper than ${MAX_QUERY_DEPTH} with QUERY_TOO_DEEP`, async () => {
    // Nest only real introspection fields (`fields { type { ... } }`) so the
    // depth rule is the sole thing that rejects — not unknown-field validation.
    let inner = 'name'
    for (let i = 0; i < MAX_QUERY_DEPTH; i += 1) inner = `fields { type { ${inner} } }`
    const res = await postGraphql({ query: `{ __schema { types { ${inner} } } }` })
    const body = (await res.json()) as GqlResponse
    expect(body.errors?.some((e) => e.extensions?.code === 'QUERY_TOO_DEEP')).toBe(true)
  })

  it(`rejects more than ${MAX_ROOT_RESOLVER_FIELDS} root resolver fields with QUERY_TOO_COMPLEX`, async () => {
    const roots = Array.from(
      { length: MAX_ROOT_RESOLVER_FIELDS + 1 },
      (_, i) => `a${i}: cncms { __typename }`,
    ).join(' ')
    const res = await postGraphql({ query: `{ ${roots} }` })
    const body = (await res.json()) as GqlResponse
    expect(body.errors?.some((e) => e.extensions?.code === 'QUERY_TOO_COMPLEX')).toBe(true)
  })
})

describe('subgraph route — CORS', () => {
  // The allowlist is config-driven (CORS_ALLOWED_HOSTS + PORT), so pin it for
  // these cases instead of depending on the ambient .env, then restore it.
  const ALLOWED_ORIGIN = 'http://localhost:3000'
  const DISALLOWED_ORIGIN = 'http://evil.example.com'
  let priorCorsHosts: string | undefined

  beforeAll(() => {
    priorCorsHosts = process.env.CORS_ALLOWED_HOSTS
    process.env.CORS_ALLOWED_HOSTS = ALLOWED_ORIGIN
  })
  afterAll(() => {
    if (priorCorsHosts === undefined) delete process.env.CORS_ALLOWED_HOSTS
    else process.env.CORS_ALLOWED_HOSTS = priorCorsHosts
  })

  it('echoes an allowed Origin on the response', async () => {
    const res = await postGraphql({ query: '{ cncms { __typename } }' }, { Origin: ALLOWED_ORIGIN })
    expect(res.headers.get('access-control-allow-origin')).toBe(ALLOWED_ORIGIN)
  })

  it('answers OPTIONS preflight from an allowed Origin with 204 + CORS headers', async () => {
    const res = await OPTIONS(
      new Request(FAKE_ENDPOINT, {
        method: 'OPTIONS',
        headers: { Origin: ALLOWED_ORIGIN, 'Access-Control-Request-Method': 'POST' },
      }),
    )
    expect(res.status).toBe(204)
    expect(res.headers.get('access-control-allow-origin')).toBe(ALLOWED_ORIGIN)
    expect(res.headers.get('access-control-allow-methods')).toContain('POST')
  })

  it('rejects OPTIONS preflight from a disallowed Origin with 403', async () => {
    const res = await OPTIONS(
      new Request(FAKE_ENDPOINT, {
        method: 'OPTIONS',
        headers: { Origin: DISALLOWED_ORIGIN },
      }),
    )
    expect(res.status).toBe(403)
  })
})
