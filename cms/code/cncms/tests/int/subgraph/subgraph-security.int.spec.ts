import { GraphQLError, GraphQLObjectType, parse, validate } from 'graphql'
import { afterAll, beforeAll, describe, expect, it, vi } from 'vitest'

import getCMS from '@/utilities/getCMS'
import { getSubgraphSchema } from '@/federation/subgraph'
import { executeSubgraph } from '@test-helpers/subgraph'
import {
  createDepthLimitRule,
  createFieldCountLimitRule,
} from '@/federation/subgraph-tools/query-limits'
import { clientError, createSubgraphErrorMasker } from '@/federation/subgraph-tools/error-masking'

const SLUG_NS = 'security-int'

beforeAll(async () => {
  const payload = await getCMS()
  await payload.delete({
    collection: 'loyalty-pages',
    where: { slug: { like: SLUG_NS } },
    overrideAccess: true,
  })
  // A never-published draft page — must NOT be visible on the public subgraph.
  await payload.create({
    collection: 'loyalty-pages',
    data: { title: 'Draft Only', slug: SLUG_NS } as never,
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

describe('subgraph schema is minimized (no sensitive types/fields)', () => {
  const schema = getSubgraphSchema()

  it('does not expose the users or api-keys collections', () => {
    expect(schema.getType('CNCmsUser')).toBeUndefined()
    expect(schema.getType('CNCmsApiKey')).toBeUndefined()
  })

  it('does not expose RBAC, audience, or review types', () => {
    for (const typeName of ['CNCmsRbacRole', 'CNCmsAudience', 'CNCmsReview']) {
      expect(schema.getType(typeName)).toBeUndefined()
    }
  })

  it('strips author relationships and _status from content types', () => {
    const loyaltyPage = schema.getType('CNCmsLoyaltyPage') as GraphQLObjectType
    expect(loyaltyPage).toBeInstanceOf(GraphQLObjectType)
    const fields = loyaltyPage.getFields()
    expect(fields.createdBy).toBeUndefined()
    expect(fields.submittedBy).toBeUndefined()
    expect(fields._status).toBeUndefined()
    expect(fields.createdAt).toBeUndefined()
    expect(fields.updatedAt).toBeUndefined()
  })

  it('keeps media reachable as a nested relationship target', () => {
    expect(schema.getType('CNCmsMedia')).toBeInstanceOf(GraphQLObjectType)
  })

  it('removed the paginated list queries and their types', () => {
    expect(schema.getType('CNCmsPaginatedPageLayouts')).toBeUndefined()
    expect(schema.getType('CNCmsPaginatedMoreChoicesPages')).toBeUndefined()
    const cncmsQuery = schema.getType('CNCmsQuery') as GraphQLObjectType
    const fields = cncmsQuery.getFields()
    expect(fields.pageLayouts).toBeUndefined()
    expect(fields.moreChoicesPages).toBeUndefined()
    // page-layouts is not exposed on the public subgraph at all (internal use only).
    expect(fields.pageLayout).toBeUndefined()
    expect(schema.getType('CNCmsPageLayout')).toBeUndefined()
    // Other single-item queries remain.
    expect(fields.moreChoicesPage).toBeDefined()
  })
})

describe('public subgraph hides unpublished content', () => {
  it('returns null for a never-published draft page (no previewSecret)', async () => {
    const schema = getSubgraphSchema()
    const result = await executeSubgraph<{ cncms: { loyaltyPage: { slug: string } | null } }>(
      schema,
      `query Q($slug: String!) { cncms { loyaltyPage(slug: $slug) { slug } } }`,
      { slug: SLUG_NS },
    )
    expect(result.errors).toBeUndefined()
    expect(result.data?.cncms.loyaltyPage).toBeNull()
  })
})

describe('query-limit validation rules', () => {
  const schema = getSubgraphSchema()
  const buildNested = (depth: number): string => {
    let inner = 'x'
    for (let i = 0; i < depth; i += 1) inner = `a { ${inner} }`
    return `{ ${inner} }`
  }

  it('rejects queries deeper than the limit', () => {
    const errors = validate(schema, parse(buildNested(20)), [createDepthLimitRule(15)])
    expect(errors.some((e) => e.extensions?.code === 'QUERY_TOO_DEEP')).toBe(true)
  })

  it('allows queries within the depth limit', () => {
    const errors = validate(schema, parse(buildNested(5)), [createDepthLimitRule(15)])
    expect(errors).toHaveLength(0)
  })

  it('rejects queries with too many fields', () => {
    const wide = `{ ${Array.from({ length: 10 }, (_, i) => `f${i}`).join(' ')} }`
    const errors = validate(schema, parse(wide), [createFieldCountLimitRule(5)])
    expect(errors.some((e) => e.extensions?.code === 'QUERY_TOO_LARGE')).toBe(true)
  })
})

describe('error masking', () => {
  it('masks unexpected internal errors and passes through client errors', async () => {
    const payload = await getCMS()
    const mask = createSubgraphErrorMasker(payload)

    // Masking an internal error logs the real one server-side; silence that here
    // so the deliberately-thrown error doesn't print as an alarming ERROR line.
    const errorSpy = vi.spyOn(payload.logger, 'error').mockImplementation(() => undefined as never)

    const masked = mask(new Error('TEST internal error — should not leak out to clients'))
    expect(masked).toBeInstanceOf(GraphQLError)
    expect(masked.message).toBe('Internal server error.')
    expect((masked as GraphQLError).extensions?.code).toBe('INTERNAL_SERVER_ERROR')
    expect(errorSpy).toHaveBeenCalled()

    const intentional = clientError('Page not found', 'NOT_FOUND')
    expect(mask(intentional)).toBe(intentional)

    // Document-level errors (no wrapped originalError) pass through verbatim.
    const validationLike = new GraphQLError('Cannot query field "nope".')
    expect(mask(validationLike)).toBe(validationLike)

    errorSpy.mockRestore()
  })
})
