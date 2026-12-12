import { GraphQLError } from 'graphql'
import type { Payload } from 'payload'

/** Intentional client-facing error codes whose message is safe to return to the public caller. */
const PASS_THROUGH_ERROR_CODES = new Set<string>([
  'BAD_USER_INPUT',
  'NOT_FOUND',
  'UNAUTHORIZED',
  'FORBIDDEN',
  'QUERY_TOO_DEEP',
  'QUERY_TOO_LARGE',
])

export const INTERNAL_ERROR_CODE = 'INTERNAL_SERVER_ERROR'

/** Builds an intentional, client-safe GraphQL error — its `message` is returned to the caller. */
export function clientError(message: string, code: string = 'BAD_USER_INPUT'): GraphQLError {
  return new GraphQLError(message, { extensions: { code } })
}

/**
 * Builds a graphql-http `formatError` for the public subgraph that:
 *  - passes through intentional client errors (our typed codes above), and document-level
 *    parse/validation errors (which describe the query, not server internals); and
 *  - masks every other error — logging the real error + stack via `payload.logger.error` (which,
 *    once the request-logging mixin lands, carries requestId/correlationId for Grail correlation)
 *    and returning a generic message, so DB/stack/internal details never reach the public client.
 *
 * Covers the execution path AND the validation path (graphql-http formats both through here).
 */
export function createSubgraphErrorMasker(
  payload: Payload,
): (error: Readonly<GraphQLError | Error>) => GraphQLError | Error {
  return (error) => {
    if (error instanceof GraphQLError) {
      const code = error.extensions?.code
      if (typeof code === 'string' && PASS_THROUGH_ERROR_CODES.has(code)) {
        return error
      }
      // Parse/validation/custom-rule errors carry no wrapped originalError and describe the
      // submitted query rather than server internals, so they are safe to surface verbatim.
      if (!error.originalError) {
        return error
      }
    }

    const original = error instanceof GraphQLError ? (error.originalError ?? error) : error
    payload.logger.error(
      { err: original, path: error instanceof GraphQLError ? error.path : undefined },
      'subgraph request error (masked to client)',
    )

    return new GraphQLError('Internal server error.', {
      extensions: { code: INTERNAL_ERROR_CODE },
    })
  }
}
