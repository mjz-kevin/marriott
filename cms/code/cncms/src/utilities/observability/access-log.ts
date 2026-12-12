/**
 * Per-request access log for the subgraph endpoint. Field names mirror the UXL
 * gateway's response metadata (`httpStatus`, `duration`, `bytes`, `operation`)
 * so a request can be followed across both services in Grail. Identity fields
 * (requestId/correlationId/trace_id/...) are injected by the logger mixin, so
 * this only adds the HTTP/operation fields.
 *
 * Note: graphql-http answers parse/validation errors with HTTP 200 and an
 * `errors` array in the body (and skips its `onOperation` hook), so neither the
 * status nor that hook flags them. The route recovers the count from the body
 * and the operation name from the request via the helpers here.
 */
import { getOperationAST, type DocumentNode } from 'graphql'
import type { Logger } from 'pino'
import type { Payload } from 'payload'
import { getRequestContext } from './request-context'

export interface OperationInfo {
  name?: string
  type?: string
}

/**
 * Resolve a GraphQL operation's name and type from its parsed document.
 * Falls back to the document's sole operation when the client omits
 * `operationName` (most queries carry a name even without that field).
 */
export const getOperationInfo = (
  document: DocumentNode | undefined,
  operationName: string | null | undefined,
): OperationInfo => {
  const op = document ? getOperationAST(document, operationName ?? undefined) : null
  return { name: operationName ?? op?.name?.value ?? undefined, type: op?.operation }
}

/** Count GraphQL errors in a response body without disturbing the original. */
export const countResponseErrors = async (response: Response): Promise<number> => {
  try {
    const text = await response.clone().text()
    if (!text) return 0
    const body = JSON.parse(text) as { errors?: unknown[] }
    return Array.isArray(body.errors) ? body.errors.length : 0
  } catch {
    return 0
  }
}

/** Best-effort read of the client-supplied operation name from a request. */
export const readOperationName = async (request: Request): Promise<string | undefined> => {
  if (request.method === 'GET') {
    return new URL(request.url).searchParams.get('operationName') || undefined
  }
  try {
    const body = (await request.json()) as { operationName?: unknown }
    return typeof body.operationName === 'string' ? body.operationName : undefined
  } catch {
    return undefined
  }
}

export interface SubgraphAccessLogInput {
  logger: Logger
  request: Request
  status: number
  durationMs: number
  bytes?: number
  errorCount?: number
}

export const logSubgraphAccess = ({
  logger,
  request,
  status,
  durationMs,
  bytes,
  errorCount = 0,
}: SubgraphAccessLogInput): void => {
  const ctx = getRequestContext()
  const { pathname } = new URL(request.url)
  // Only the path is logged — never the query string, which can carry the full
  // GraphQL document (and potentially sensitive variables) on GET requests.
  const fields = {
    method: request.method,
    path: pathname,
    httpStatus: status,
    duration: Math.round(durationMs),
    bytes,
    operation: ctx?.operation,
    operationType: ctx?.operationType,
    graphqlErrorCount: errorCount,
    clientAddress: ctx?.clientAddress,
    userAgent: ctx?.userAgent,
  }
  // Surface errored requests at warn so they stand out in Grail.
  const level = errorCount > 0 ? 'warn' : 'info'
  logger[level](fields, 'subgraph request')
}

export interface SubgraphAccessLog {
  /** Record the client-declared operation name before execution, so log lines emitted during resolution carry it. */
  recordEarlyOperation: (operationName: string | null | undefined) => void
  /** Record an executed operation: its resolved name/type plus the GraphQL error count. */
  recordExecuted: (
    document: DocumentNode | undefined,
    operationName: string | null | undefined,
    errorCount: number,
  ) => void
  /** Emit the access-log line; recovers operation name + error count on the validation path that skips execution. */
  finalize: (response: Response) => Promise<void>
}

/**
 * Per-request instrumentation for the subgraph route. Tracks the operation name,
 * GraphQL error count, and timing across both the execution path and the
 * validation-failure path (which graphql-http answers without invoking
 * `onOperation`), then emits a single `logSubgraphAccess` line. Create it before
 * the request body is read — it clones the request to recover the operation name
 * on the error path.
 */
export const createSubgraphAccessLog = (request: Request, payload: Payload): SubgraphAccessLog => {
  const requestClone = request.clone()
  const start = performance.now()
  let executed = false
  let errorCount = 0

  return {
    recordEarlyOperation: (operationName) => {
      const ctx = getRequestContext()
      if (ctx) ctx.operation = operationName ?? ctx.operation
    },
    recordExecuted: (document, operationName, count) => {
      executed = true
      const ctx = getRequestContext()
      const { name, type } = getOperationInfo(document, operationName)
      if (ctx) {
        ctx.operation = name ?? ctx.operation
        ctx.operationType = type
      }
      errorCount = count
    },
    finalize: async (response) => {
      // graphql-http answers parse/validation errors with HTTP 200 + an `errors`
      // body and skips onOperation, so recover the count and name from there.
      if (!executed) {
        errorCount = await countResponseErrors(response)
        const ctx = getRequestContext()
        if (ctx && !ctx.operation) ctx.operation = await readOperationName(requestClone)
      }
      logSubgraphAccess({
        logger: payload.logger,
        request,
        status: response.status,
        durationMs: performance.now() - start,
        bytes: Number(response.headers.get('content-length')) || undefined,
        errorCount,
      })
    },
  }
}
