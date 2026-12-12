import { createHandler } from 'graphql-http/lib/use/fetch'
import getCMS from '@/utilities/getCMS'
import { getSubgraphSchema } from '@/federation/subgraph'
import { withCors } from '@/utilities/custom-route-cors'
import type { SubgraphContext } from '@/federation/types'
import { createResolverLoaders, getCacheManager } from '@/plugins/cache-manager'
import { resolveRequestIdentity } from '@/utilities/observability/headers'
import { runWithRequestContext } from '@/utilities/observability/request-context'
import { createSubgraphAccessLog } from '@/utilities/observability/access-log'
import { createSubgraphErrorMasker } from '@/federation/subgraph-tools/error-masking'
import { subgraphValidationRules } from '@/federation/subgraph-tools/query-limits'

const cors = withCors()

const handler = (request: Request): Promise<Response> =>
  runWithRequestContext(resolveRequestIdentity(request.headers), async () => {
    const payload = await getCMS()
    const cacheManager = getCacheManager()
    cacheManager.setLogger(payload.logger)
    const access = createSubgraphAccessLog(request, payload)

    const graphqlHandler = createHandler<SubgraphContext>({
      schema: getSubgraphSchema(),
      context: (_req, params) => {
        // Capture the operation name early so any log line emitted during the
        // request carries it via the logger mixin.
        access.recordEarlyOperation(params.operationName)
        // Request-time flow:
        // 1. Every GraphQL request gets the shared CacheManager singleton.
        // 2. Every GraphQL request also gets a fresh request-scoped loader set.
        // 3. Custom root resolvers can call `cache.readThrough(...)`.
        // 4. Generated native/entity resolvers call `loaders.loadByID(...)`.
        return {
          payload,
          cache: cacheManager,
          loaders: createResolverLoaders({ payload, cacheManager }),
        }
      },
      // Depth/field-count guards (introspection stays enabled for the Apollo Router).
      validationRules: subgraphValidationRules,
      // Mask internal errors to a generic message + log the real one server-side.
      formatError: createSubgraphErrorMasker(payload),
      onOperation: (_req, args, result) => {
        access.recordExecuted(args.document, args.operationName, result.errors?.length ?? 0)
      },
    })

    const response = cors.wrap(request, await graphqlHandler(request))
    await access.finalize(response)
    return response
  })

export const POST = handler
export const GET = handler
export const OPTIONS = cors.preflight
