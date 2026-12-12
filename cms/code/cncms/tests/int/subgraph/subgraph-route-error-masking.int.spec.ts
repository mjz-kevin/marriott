/**
 * Proves the route's `formatError` masker is wired (the mask-to-internal branch).
 * The real schema has no resolver that throws an unexpected error on demand, so
 * this file swaps in a minimal schema whose resolver throws a plain Error, then
 * asserts the route returns the generic message and leaks none of the original.
 *
 * The mock is file-scoped, so the real-schema tests in `subgraph-route.int.spec.ts`
 * are unaffected.
 */
import { describe, expect, it, vi } from 'vitest'

import getCMS from '@/utilities/getCMS'

// A self-announcing stand-in for sensitive internal detail. Hoisted so the
// (hoisted) vi.mock factory below can throw it. If it ever appears in a client
// response, the masker regressed.
const INTERNAL_DETAIL = vi.hoisted(() => 'TEST internal error — should not leak out to clients')

vi.mock('@/federation/subgraph', async (importOriginal) => {
  const actual = await importOriginal<typeof import('@/federation/subgraph')>()
  const { GraphQLObjectType, GraphQLSchema, GraphQLString } = await import('graphql')
  const throwingSchema = new GraphQLSchema({
    query: new GraphQLObjectType({
      name: 'Query',
      fields: {
        boom: {
          type: GraphQLString,
          resolve: () => {
            throw new Error(INTERNAL_DETAIL)
          },
        },
      },
    }),
  })
  return { ...actual, getSubgraphSchema: () => throwingSchema }
})

const { POST } = await import('@/app/(payload)/api/subgraph/route')

interface GqlResponse {
  data?: unknown
  errors?: { message: string; extensions?: { code?: string } }[]
}

describe('subgraph route — internal error masking', () => {
  it('masks an unexpected resolver error and logs the real one server-side', async () => {
    const payload = await getCMS()
    // The masker logs the real error via payload.logger.error — that's the point
    // (it stays debuggable server-side). Silence it here so the deliberately
    // thrown error doesn't print as an alarming ERROR line, and assert it was
    // logged rather than leaked.
    const errorSpy = vi.spyOn(payload.logger, 'error').mockImplementation(() => undefined as never)

    const res = await POST(
      new Request('http://localhost:3000/api/subgraph', {
        method: 'POST',
        headers: { 'content-type': 'application/json' },
        body: JSON.stringify({ query: '{ boom }' }),
      }),
    )
    const body = (await res.json()) as GqlResponse

    // Client sees a generic message; the internal detail never reaches it.
    expect(body.errors?.[0]?.message).toBe('Internal server error.')
    expect(body.errors?.[0]?.extensions?.code).toBe('INTERNAL_SERVER_ERROR')
    expect(JSON.stringify(body)).not.toContain(INTERNAL_DETAIL)

    // The real error is captured server-side for debugging.
    const loggedErr = (errorSpy.mock.calls[0]?.[0] as { err?: { message?: string } } | undefined)
      ?.err
    expect(loggedErr?.message).toBe(INTERNAL_DETAIL)

    errorSpy.mockRestore()
  })
})
