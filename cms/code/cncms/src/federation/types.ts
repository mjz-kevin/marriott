import type { DocumentNode } from 'graphql'
import type { Payload } from 'payload'
import type { Resolvers } from './generated/resolvers-types'
import type { CacheManager, ResolverLoaders } from '@/plugins/cache-manager'

/**
 * GraphQL context passed to all federation resolvers.
 * Contains the Payload instance for database operations.
 */
export interface SubgraphContext extends Record<PropertyKey, unknown> {
  cache: CacheManager
  loaders: ResolverLoaders
  payload: Payload
}

export interface FedEntityImportDefinition {
  typeDefs: readonly DocumentNode[]
  resolvers: Partial<Resolvers>
}

/**
 * Interface that all *.queries.ts files must implement.
 * Ensures type safety and consistency across federation query modules.
 */
export interface QueryModule {
  imports?: FedEntityImportDefinition[]
  typeDefs: DocumentNode
  resolvers: Resolvers
}

/**
 * Factory/helper function to define a typed query module.
 * Enforces the QueryModule interface at compile time.
 *
 * @example
 * export default defineFedQuery({
 *   typeDefs: gql`...`,
 *   resolvers: { ... }
 * })
 */
export function defineFedQuery(module: QueryModule): QueryModule {
  return module
}
