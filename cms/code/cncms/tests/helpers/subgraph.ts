/**
 * Test helper for executing subgraph GraphQL queries against a real
 * Payload instance without spinning up an HTTP server.
 *
 * Mirrors the context setup in `src/app/(payload)/api/subgraph/route.ts`.
 */
import {
  execute,
  parse,
  type DocumentNode,
  type ExecutionResult,
  type GraphQLSchema,
} from 'graphql'
import getCMS from '@/utilities/getCMS'
import { createResolverLoaders, getCacheManager } from '@/plugins/cache-manager'
import type { SubgraphContext } from '@/federation/types'

/**
 * Execute a GraphQL query against the given schema.
 *
 * Boots Payload on first call (via getCMS) and reuses the singleton after that.
 * Each call creates fresh request-scoped loaders, matching production behavior
 * where every HTTP request gets its own loader set.
 *
 * Cache manager uses in-memory Keyv in tests (REDIS_URL is cleared in vitest.setup.ts).
 */
export async function executeSubgraph<TData = Record<string, unknown>>(
  schema: GraphQLSchema,
  query: DocumentNode | string,
  variables?: Record<string, unknown>,
): Promise<ExecutionResult<TData>> {
  const payload = await getCMS()
  const cache = getCacheManager()

  const context: SubgraphContext = {
    payload,
    cache,
    loaders: createResolverLoaders({ payload, cacheManager: cache }),
  }

  const document = typeof query === 'string' ? parse(query) : query

  return execute({
    schema,
    document,
    contextValue: context,
    variableValues: variables,
  }) as Promise<ExecutionResult<TData>>
}
