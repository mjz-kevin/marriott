import { parse } from 'graphql'
import { describe, expect, it } from 'vitest'

import {
  CORRELATION_ID_DELIMITER,
  generateCorrelationId,
  resolveRequestIdentity,
} from '@/utilities/observability/headers'
import { getOperationInfo } from '@/utilities/observability/access-log'

describe('generateCorrelationId', () => {
  it('produces a `<prefix>~X~<uuid>` id with the capability folded into the prefix', () => {
    const id = generateCorrelationId('subgraph')
    const [prefix, suffix] = id.split(CORRELATION_ID_DELIMITER)
    expect(id).toContain(CORRELATION_ID_DELIMITER)
    expect(prefix).toBe('/cms/subgraph')
    expect(suffix).toMatch(/^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/)
  })

  it('truncates the prefix to 25 characters and sanitizes the capability', () => {
    const id = generateCorrelationId('a really long capability name with spaces!!')
    const prefix = id.split(CORRELATION_ID_DELIMITER)[0]!
    expect(prefix.length).toBeLessThanOrEqual(25)
    expect(prefix).not.toMatch(/[^a-zA-Z0-9/_-]/)
  })

  it('falls back to the bare prefix when no capability is given', () => {
    expect(generateCorrelationId().startsWith(`/cms${CORRELATION_ID_DELIMITER}`)).toBe(true)
  })
})

describe('resolveRequestIdentity', () => {
  it('captures every id header when traffic arrives through the UXL gateway', () => {
    const headers = new Headers({
      'x-request-id': 'req-123',
      'correlation-id': '/loyalty/page~X~abc',
      'x-session-id': 'sess-9',
      'apollographql-client-name': 'bonvoy-web',
      'apollographql-client-version': '4.2.0',
      'graphql-operation-signature': 'sig-1',
      'x-root-operation-name': 'loyaltyPage',
      'x-agent-id': 'agent-7',
      'x-b3-traceid': 'trace-abc',
      'x-b3-spanid': 'span-def',
      'user-agent': 'jest',
    })

    expect(resolveRequestIdentity(headers)).toEqual({
      requestId: 'req-123',
      correlationId: '/loyalty/page~X~abc',
      sessionId: 'sess-9',
      clientId: 'bonvoy-web',
      clientVersion: '4.2.0',
      operationSignature: 'sig-1',
      rootOperation: 'loyaltyPage',
      agentId: 'agent-7',
      traceId: 'trace-abc',
      spanId: 'span-def',
      clientAddress: undefined,
      userAgent: 'jest',
    })
  })

  it('falls back to correlation-id for requestId when x-request-id is absent', () => {
    const headers = new Headers({ 'correlation-id': '/cms/subgraph~X~xyz' })
    expect(resolveRequestIdentity(headers).requestId).toBe('/cms/subgraph~X~xyz')
  })

  it('uses the first x-forwarded-for IP as clientAddress on the direct-CDN path', () => {
    const headers = new Headers({ 'x-forwarded-for': '203.0.113.7, 70.41.3.18' })
    const identity = resolveRequestIdentity(headers)
    expect(identity.clientAddress).toBe('203.0.113.7')
    expect(identity.correlationId).toBeUndefined()
    // No inbound id headers → a uuid is minted as the safety net.
    expect(identity.requestId).toMatch(/^[0-9a-f]{8}-/)
  })

  it('falls back to x-real-ip when x-forwarded-for is absent', () => {
    const headers = new Headers({ 'x-real-ip': '198.51.100.5' })
    expect(resolveRequestIdentity(headers).clientAddress).toBe('198.51.100.5')
  })
})

describe('getOperationInfo', () => {
  it('resolves the name and type for a named query', () => {
    const doc = parse('query LoyaltyPage { loyaltyPage(slug: "x") { id } }')
    expect(getOperationInfo(doc, 'LoyaltyPage')).toEqual({ name: 'LoyaltyPage', type: 'query' })
  })

  it('falls back to the document name when operationName is not supplied', () => {
    const doc = parse('query CncmsInfo { cncms { version } }')
    expect(getOperationInfo(doc, null)).toEqual({ name: 'CncmsInfo', type: 'query' })
  })

  it('resolves the type for a mutation', () => {
    const doc = parse('mutation DoThing { doThing { id } }')
    expect(getOperationInfo(doc, 'DoThing')).toEqual({ name: 'DoThing', type: 'mutation' })
  })

  it('returns an empty info object when there is no document', () => {
    expect(getOperationInfo(undefined, 'x')).toEqual({ name: 'x', type: undefined })
  })
})
