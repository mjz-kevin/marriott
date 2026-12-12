/**
 * Creates request-scoped loaders for generated native/entity resolvers.
 *
 * DataLoader is only the request-level N+1 / dedupe layer here. The long-lived
 * cache remains CacheManager/Redis. When DataLoader is disabled for a
 * collection, reads can still use the shared cache; they just skip request-time
 * batching and memoization.
 */
import DataLoader from 'dataloader'
import type { Payload } from 'payload'
import { getResolvedCacheManagerConfig } from './config'
import type { CacheManager } from './manager'

type ScalarKey = number | string

interface LoaderDescriptor {
  collection: string
  scope: string
}

export interface ResolverLoadByIDRequest {
  collection: string
  depth?: number
  id: ScalarKey
  scope?: string
}

export interface ResolverLoaders {
  loadByID: <TDoc = Record<string, unknown>>(
    request: ResolverLoadByIDRequest,
  ) => Promise<null | TDoc>
}

interface CreateResolverLoadersArgs {
  cacheManager: CacheManager
  payload: Payload
}

function normalizeLookupKey(value: ScalarKey): string {
  return typeof value === 'number' ? `n:${value}` : `s:${value}`
}

function uniqueScalars(values: readonly ScalarKey[]): ScalarKey[] {
  const byLookupKey = new Map<string, ScalarKey>()
  for (const value of values) {
    byLookupKey.set(normalizeLookupKey(value), value)
  }
  return [...byLookupKey.values()]
}

function descriptorToKey(descriptor: LoaderDescriptor): string {
  return JSON.stringify(descriptor)
}

function toDocOrNull(value: unknown): null | Record<string, unknown> {
  if (!value || typeof value !== 'object') return null
  return value as Record<string, unknown>
}

/**
 * Whether a collection has drafts enabled. Draft-enabled collections must be filtered to
 * `_status: published` on the public subgraph — these loaders run with `overrideAccess: true`,
 * which bypasses the access control that would otherwise hide drafts, so the filter is required
 * to keep unpublished content from leaking through by-id / nested relationship reads.
 */
function isDraftEnabledCollection(payload: Payload, collection: string): boolean {
  const collections = payload.collections as Record<
    string,
    { config?: { versions?: { drafts?: unknown } } } | undefined
  >
  return Boolean(collections?.[collection]?.config?.versions?.drafts)
}

async function findManyByID(
  payload: Payload,
  descriptor: LoaderDescriptor,
  ids: readonly ScalarKey[],
): Promise<Map<string, Record<string, unknown>>> {
  if (ids.length === 0) return new Map()

  const publishedOnly = isDraftEnabledCollection(payload, descriptor.collection)
  const result = await payload.find({
    collection: descriptor.collection as never,
    depth: 0,
    limit: ids.length,
    overrideAccess: true,
    where: {
      id: {
        in: ids,
      },
      ...(publishedOnly ? { _status: { equals: 'published' } } : {}),
    } as never,
  })

  const mapped = new Map<string, Record<string, unknown>>()
  for (const doc of result.docs as unknown[]) {
    const record = toDocOrNull(doc)
    if (!record) continue
    const id = record.id
    if (typeof id !== 'string' && (typeof id !== 'number' || !Number.isFinite(id))) continue
    mapped.set(normalizeLookupKey(id), record)
  }

  return mapped
}

async function findOneByID(
  payload: Payload,
  request: Required<ResolverLoadByIDRequest>,
): Promise<null | Record<string, unknown>> {
  const result = await payload.findByID({
    collection: request.collection as never,
    id: request.id,
    depth: request.depth,
    overrideAccess: true,
  })

  const doc = toDocOrNull(result)
  // findByID cannot express a status filter; post-filter drafts so unpublished docs never
  // surface (or get cached) through the public subgraph's by-id / nested reads.
  if (doc && isDraftEnabledCollection(payload, request.collection) && doc._status !== 'published') {
    return null
  }

  return doc
}

function buildReadKey(
  cacheManager: CacheManager,
  descriptor: LoaderDescriptor,
  id: ScalarKey,
): string {
  return cacheManager.buildCollectionFieldCacheKey({
    scope: descriptor.scope,
    collection: descriptor.collection,
    field: 'id',
    value: id,
  })
}

export function createResolverLoaders(args: CreateResolverLoadersArgs): ResolverLoaders {
  const { cacheManager, payload } = args
  const resolvedConfig = getResolvedCacheManagerConfig()
  const positiveTtlMs = resolvedConfig.cache.ttlSeconds * 1000
  const negativeTtlMs = resolvedConfig.cache.negativeTtlSeconds * 1000
  cacheManager.setLogger(payload.logger)
  // Request-time data-loader flow:
  // - route.ts calls createResolverLoaders(...) once per GraphQL request
  // - generated reference resolvers receive these helpers through context
  // - `loadByID(...)` optionally uses DataLoader for request-level batching
  // - shared cache reads/writes still go through CacheManager either way
  const loaderByDescriptor = new Map<
    string,
    DataLoader<ScalarKey, null | Record<string, unknown>>
  >()

  async function readByIDWithoutDataLoader(
    request: Required<ResolverLoadByIDRequest>,
  ): Promise<null | Record<string, unknown>> {
    if (request.depth !== 0) {
      return findOneByID(payload, request)
    }

    const descriptor: LoaderDescriptor = {
      collection: request.collection,
      scope: request.scope,
    }
    const key = buildReadKey(cacheManager, descriptor, request.id)

    return cacheManager.readThrough({
      key,
      fetcher: async () => findOneByID(payload, request),
    })
  }

  function getLoader(
    descriptor: LoaderDescriptor,
  ): DataLoader<ScalarKey, null | Record<string, unknown>> {
    const descriptorKey = descriptorToKey(descriptor)
    const existingLoader = loaderByDescriptor.get(descriptorKey)
    if (existingLoader) return existingLoader

    async function loadByIDBatch(
      requestedIDs: readonly ScalarKey[],
    ): Promise<Array<null | Record<string, unknown>>> {
      // Batch flow for generated nested/entity resolvers:
      // 1. collapse duplicate ids in this request
      // 2. try shared cache for those ids
      // 3. fetch the remaining ids from Payload in one query
      // 4. write fresh values/misses back to shared cache
      const ids = uniqueScalars(requestedIDs)
      const requestedLookupKeys = requestedIDs.map((id) => normalizeLookupKey(id))
      const resolvedByLookupKey = new Map<string, null | Record<string, unknown>>()
      const cacheKeys = ids.map((id) => buildReadKey(cacheManager, descriptor, id))
      const cacheKeyByLookupKey = new Map(
        ids.map((id, index) => [normalizeLookupKey(id), cacheKeys[index]] as const),
      )
      let cachedValues: Array<null | Record<string, unknown> | undefined>

      if (!cacheManager.isEnabled()) {
        cachedValues = cacheKeys.map(() => undefined)
      } else {
        try {
          cachedValues = await cacheManager.keyv.getMany<null | Record<string, unknown>>(cacheKeys)
        } catch (error) {
          payload.logger.warn(
            {
              collection: descriptor.collection,
              scope: descriptor.scope,
              requestedKeyCount: cacheKeys.length,
              error,
            },
            'cache-manager failed shared cache batch read, falling back to source',
          )
          cachedValues = cacheKeys.map(() => undefined)
        }
      }

      for (const [index, id] of ids.entries()) {
        const lookupKey = normalizeLookupKey(id)
        const cached = cachedValues[index]
        const cachedDoc = toDocOrNull(cached)

        if (cached === undefined) continue

        if (cached === null) {
          resolvedByLookupKey.set(lookupKey, null)
          continue
        }

        if (cachedDoc) {
          resolvedByLookupKey.set(lookupKey, cachedDoc)
        }
      }

      const missedIDs = ids.filter((id) => !resolvedByLookupKey.has(normalizeLookupKey(id)))
      const fetchedByLookupKey = await findManyByID(payload, descriptor, missedIDs)

      const valueEntries: Array<{ key: string; ttl: number; value: Record<string, unknown> }> = []
      const missWriteTasks: Promise<boolean>[] = []

      for (const missedID of missedIDs) {
        const lookupKey = normalizeLookupKey(missedID)
        const doc = fetchedByLookupKey.get(lookupKey) ?? null
        resolvedByLookupKey.set(lookupKey, doc)

        if (!cacheManager.isEnabled()) continue

        const cacheKey = cacheKeyByLookupKey.get(lookupKey)
        if (!cacheKey) continue

        if (doc === null) {
          missWriteTasks.push(cacheManager.keyv.set(cacheKey, null, negativeTtlMs))
          continue
        }

        valueEntries.push({
          key: cacheKey,
          ttl: positiveTtlMs,
          value: doc,
        })
      }

      await Promise.all([
        valueEntries.length > 0 ? cacheManager.keyv.setMany(valueEntries) : Promise.resolve([]),
        ...missWriteTasks,
      ])

      payload.logger.debug(
        {
          collection: descriptor.collection,
          scope: descriptor.scope,
          depth: 0,
          requestedCount: requestedIDs.length,
          uniqueRequestedCount: ids.length,
          cacheResolvedCount: resolvedByLookupKey.size - missedIDs.length,
          payloadFetchCount: missedIDs.length,
        },
        'cache-manager completed loadByID batch',
      )

      return requestedLookupKeys.map((lookupKey) => resolvedByLookupKey.get(lookupKey) ?? null)
    }

    const loader = new DataLoader<ScalarKey, null | Record<string, unknown>>(loadByIDBatch, {
      cacheKeyFn: (value) => normalizeLookupKey(value),
    })

    loaderByDescriptor.set(descriptorKey, loader)
    return loader
  }

  return {
    loadByID: async <TDoc = Record<string, unknown>>(
      request: ResolverLoadByIDRequest,
    ): Promise<null | TDoc> => {
      const normalizedRequest: Required<ResolverLoadByIDRequest> = {
        collection: request.collection,
        depth: request.depth ?? 0,
        id: request.id,
        scope: request.scope ?? 'public',
      }
      const collectionPolicy =
        resolvedConfig.collections[normalizedRequest.collection] ?? resolvedConfig.defaults

      if (!collectionPolicy.dataLoader.enabled) {
        const loaded = await readByIDWithoutDataLoader(normalizedRequest)
        return loaded as null | TDoc
      }

      if (normalizedRequest.depth !== 0) {
        const loaded = await findOneByID(payload, normalizedRequest)
        return loaded as null | TDoc
      }

      const loader = getLoader({
        collection: normalizedRequest.collection,
        scope: normalizedRequest.scope,
      })
      const loaded = await loader.load(normalizedRequest.id)
      return loaded as null | TDoc
    },
  }
}
