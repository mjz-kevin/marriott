/**
 * Request-identity header handling for observability.
 *
 * Header names mirror the UXL "voyage" gateway's PASSTHRU allow-list
 * (libs/platform/core/src/constants/header-constants.ts) so CMS logs join
 * UXL's in Dynatrace Grail when traffic arrives through the gateway. When
 * traffic arrives directly (Tencent CDN + load balancer) none of the UXL
 * headers exist, so the edge (our proxy) mints a conforming correlation-id.
 */

/** Inbound headers CMS reads to identify and correlate a request. */
export const HEADER = {
  requestId: 'x-request-id',
  correlationId: 'correlation-id',
  sessionId: 'x-session-id',
  clientName: 'apollographql-client-name',
  clientVersion: 'apollographql-client-version',
  operationSignature: 'graphql-operation-signature',
  operationName: 'graphql-operation-name',
  rootOperation: 'x-root-operation-name',
  agentId: 'x-agent-id',
  b3TraceId: 'x-b3-traceid',
  b3SpanId: 'x-b3-spanid',
  forwardedFor: 'x-forwarded-for',
  realIp: 'x-real-ip',
  userAgent: 'user-agent',
} as const

/**
 * Marriott correlation-id convention: `<prefix>~X~<suffix>`, where the prefix
 * is a URI-pattern capability (<=25 chars) and the suffix is a UUID v4.
 * See https://marriottcloud.atlassian.net/wiki/spaces/TIP/pages/883786664
 */
export const CORRELATION_ID_DELIMITER = '~X~'
const CORRELATION_PREFIX_MAX = 25
const DEFAULT_CORRELATION_PREFIX = '/cms'

const correlationPrefix = (): string =>
  process.env.CORRELATION_ID_PREFIX || DEFAULT_CORRELATION_PREFIX

const sanitizeCapability = (value: string): string =>
  value
    .replace(/[^a-zA-Z0-9/_-]/g, '')
    .replace(/^\/+/, '')
    .replace(/\/+/g, '/') || 'request'

/**
 * Mint a conforming correlation-id when none arrives on the request.
 * `capability` denotes the business action (e.g. a path segment) and is
 * folded into the prefix, truncated to the 25-char limit.
 */
export const generateCorrelationId = (capability?: string): string => {
  const base = capability
    ? `${correlationPrefix()}/${sanitizeCapability(capability)}`
    : correlationPrefix()
  const prefix = base.slice(0, CORRELATION_PREFIX_MAX)
  return `${prefix}${CORRELATION_ID_DELIMITER}${globalThis.crypto.randomUUID()}`
}

/** Identifying fields resolved from a request's headers. Absent ones are omitted. */
export interface RequestIdentity {
  requestId: string
  correlationId?: string
  sessionId?: string
  clientId?: string
  clientVersion?: string
  operationSignature?: string
  rootOperation?: string
  agentId?: string
  traceId?: string
  spanId?: string
  clientAddress?: string
  userAgent?: string
}

/**
 * Read the request identity from inbound headers. `requestId` follows the UXL
 * gateway's precedence (`x-request-id` then `correlation-id`); the final
 * `crypto.randomUUID()` is only a safety net for callers that bypass the proxy.
 */
export const resolveRequestIdentity = (headers: Headers): RequestIdentity => {
  const get = (name: string): string | undefined => headers.get(name)?.trim() || undefined
  const correlationId = get(HEADER.correlationId)
  const forwardedFor = get(HEADER.forwardedFor)
  return {
    requestId: get(HEADER.requestId) ?? correlationId ?? globalThis.crypto.randomUUID(),
    correlationId,
    sessionId: get(HEADER.sessionId),
    clientId: get(HEADER.clientName),
    clientVersion: get(HEADER.clientVersion),
    operationSignature: get(HEADER.operationSignature),
    rootOperation: get(HEADER.rootOperation),
    agentId: get(HEADER.agentId),
    traceId: get(HEADER.b3TraceId),
    spanId: get(HEADER.b3SpanId),
    clientAddress: forwardedFor ? forwardedFor.split(',')[0]!.trim() : get(HEADER.realIp),
    userAgent: get(HEADER.userAgent),
  }
}
