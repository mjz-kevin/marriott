import type { GraphQLExtension } from 'payload'
import { serverMetaQuery } from './server.queries'

/**
 * Custom admin GraphQL queries for Payload's /api/graphql endpoint.
 *
 * See docs/payload_docs/55.adding-your-own-queries-and-mutations.md
 */
export const customQueries: GraphQLExtension = (GraphQL, _context) => {
  return {
    serverMeta: serverMetaQuery(GraphQL),
  }
}

/**
 * Custom admin GraphQL mutations for Payload's /api/graphql endpoint.
 * Currently empty — add mutations here as needed.
 */
export const customMutations: GraphQLExtension = (_GraphQL, _context) => {
  return {}
}
