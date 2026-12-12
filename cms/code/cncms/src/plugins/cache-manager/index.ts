/**
 * Cache manager plugin entrypoint and public exports.
 *
 * Wires collection policies into Payload config, attaches invalidation hooks,
 * and exposes a single import surface for cache helpers consumed by
 * subgraph/runtime modules.
 */
import type { CollectionConfig, Payload, Plugin } from 'payload'
import { configureResolvedCacheManagerConfig, getResolvedCacheManagerConfig } from './config'
import { configureCacheManager, getCacheManager } from './manager'
import type { CacheManagerPluginOptions, ResolvedCacheManagerConfig } from './types'

type CollectionHooks = NonNullable<CollectionConfig['hooks']>
type CollectionAfterChangeHook = NonNullable<CollectionHooks['afterChange']>[number]
type CollectionAfterDeleteHook = NonNullable<CollectionHooks['afterDelete']>[number]

/**
 * Payload collections can have drafts, so "document changed" is not always the
 * same thing as "publicly cached response changed". These helpers keep the
 * invalidation rules local to the plugin instead of spreading status checks
 * across hooks and resolvers.
 */
function getStatus(value: unknown): string | undefined {
  if (!value || typeof value !== 'object') return undefined
  const status = (value as Record<string, unknown>)._status
  return typeof status === 'string' ? status : undefined
}

function getDocId(value: unknown): null | number | string {
  if (!value || typeof value !== 'object') return null
  const id = (value as Record<string, unknown>).id
  if (typeof id === 'string' || (typeof id === 'number' && Number.isFinite(id))) return id
  return null
}

function getFieldScalar(value: unknown, field: string): null | number | string {
  if (!value || typeof value !== 'object') return null
  const fieldValue = (value as Record<string, unknown>)[field]
  if (typeof fieldValue === 'string') return fieldValue
  if (typeof fieldValue === 'number' && Number.isFinite(fieldValue)) return fieldValue
  return null
}

function collectInvalidationFieldValues(
  collectionSlug: string,
  doc: unknown,
  previousDoc?: unknown,
): Array<{ field: string; value: number | string }> {
  const resolvedConfig = getResolvedCacheManagerConfig()
  const policy =
    resolvedConfig.collections[collectionSlug]?.cacheInvalidation ??
    resolvedConfig.defaults.cacheInvalidation
  const pairs = new Map<string, { field: string; value: number | string }>()

  for (const field of policy.fields) {
    for (const source of [doc, previousDoc]) {
      const value = getFieldScalar(source, field)
      if (value === null) continue
      pairs.set(`${field}:${String(value)}`, { field, value })
    }
  }

  return [...pairs.values()]
}

function shouldSkipPublicInvalidation(doc: unknown, previousDoc: unknown): boolean {
  const nextStatus = getStatus(doc)
  const previousStatus = getStatus(previousDoc)

  if (nextStatus === undefined && previousStatus === undefined) {
    return false
  }

  const wasPublished = previousStatus === 'published'
  const isPublished = nextStatus === 'published'
  // Draft-only transitions do not affect public cache keys.
  return !wasPublished && !isPublished
}

function createAfterChangeInvalidationHook(collectionSlug: string): CollectionAfterChangeHook {
  return async ({ doc, previousDoc, req }) => {
    // Invalidation flow for updates:
    // 1. Payload runs this hook because cacheManagerPlugin() appended it to the collection config.
    // 2. Draft-only edits are ignored for public cache.
    // 3. Published changes delete the configured exact field keys for this doc.
    // 4. Future reads by those fields miss shared cache and re-fetch from Payload.
    // Public cache keys should not churn on draft-only edits.
    if (shouldSkipPublicInvalidation(doc, previousDoc)) {
      req.payload.logger.debug(
        { collectionSlug, docId: getDocId(doc) },
        'cache-manager skipped public invalidation for draft-only change',
      )
      return doc
    }

    const cacheManager = getCacheManager()
    cacheManager.setLogger(req.payload.logger)

    const invalidationInputs = collectInvalidationFieldValues(collectionSlug, doc, previousDoc)
    try {
      await Promise.all(
        invalidationInputs.map((input) =>
          cacheManager.keyv.delete(
            cacheManager.buildCollectionFieldCacheKey({
              scope: 'public',
              collection: collectionSlug,
              field: input.field,
              value: input.value,
            }),
          ),
        ),
      )
    } catch (error) {
      req.payload.logger.error(
        { collectionSlug, docId: getDocId(doc), error },
        'cache-manager failed to invalidate exact field keys after document change',
      )
    }

    return doc
  }
}

function createAfterDeleteInvalidationHook(collectionSlug: string): CollectionAfterDeleteHook {
  return async ({ doc, id, req }) => {
    // Delete flow is the same idea as update flow:
    // the hook was registered at boot, Payload triggers it here, and we delete the
    // configured exact field keys so later field-based reads miss and re-fetch.
    const cacheManager = getCacheManager()
    cacheManager.setLogger(req.payload.logger)

    try {
      const invalidationInputs = collectInvalidationFieldValues(collectionSlug, doc)
      if (invalidationInputs.length === 0 && id !== null && id !== undefined) {
        await cacheManager.keyv.delete(
          cacheManager.buildCollectionFieldCacheKey({
            scope: 'public',
            collection: collectionSlug,
            field: 'id',
            value: id,
          }),
        )
      }

      await Promise.all(
        invalidationInputs.map((input) =>
          cacheManager.keyv.delete(
            cacheManager.buildCollectionFieldCacheKey({
              scope: 'public',
              collection: collectionSlug,
              field: input.field,
              value: input.value,
            }),
          ),
        ),
      )
    } catch (error) {
      req.payload.logger.error(
        { collectionSlug, docId: getDocId(doc), error },
        'cache-manager failed to invalidate exact field keys after document delete',
      )
    }

    return doc
  }
}

function attachInvalidationHooks(collection: CollectionConfig): CollectionConfig {
  const existingHooks = collection.hooks ?? {}
  const afterChange = existingHooks.afterChange ?? []
  const afterDelete = existingHooks.afterDelete ?? []

  return {
    ...collection,
    hooks: {
      ...existingHooks,
      afterChange: [...afterChange, createAfterChangeInvalidationHook(collection.slug)],
      afterDelete: [...afterDelete, createAfterDeleteInvalidationHook(collection.slug)],
    },
  }
}

/**
 * Logs, once at boot, which collections have automatic invalidation hooks
 * registered (with the fields each invalidates) and which are intentionally
 * skipped. This makes the invalidation surface visible in startup logs instead
 * of having to infer it from the plugin options.
 */
function logInvalidationPaths(logger: Payload['logger'], config: ResolvedCacheManagerConfig): void {
  const registered: Array<{ collection: string; fields: readonly string[] }> = []
  const skipped: string[] = []

  for (const [collection, policy] of Object.entries(config.collections)) {
    if (policy.cacheInvalidation.enabled) {
      registered.push({ collection, fields: policy.cacheInvalidation.fields })
    } else {
      skipped.push(collection)
    }
  }

  const registeredSummary = registered
    .map(({ collection, fields }) => `${collection}(${fields.join(',')})`)
    .join(', ')

  logger.info(
    { module: 'cache-manager', count: registered.length, collections: registered },
    `cache-manager registered invalidation hooks for ${registered.length} collection(s): ${registeredSummary}`,
  )

  if (skipped.length > 0) {
    logger.info(
      { module: 'cache-manager', count: skipped.length, collections: skipped },
      `cache-manager skipped invalidation (disabled) for ${skipped.length} collection(s): ${skipped.join(', ')}`,
    )
  }
}

export function cacheManagerPlugin(options: CacheManagerPluginOptions = {}): Plugin {
  return (incomingConfig) => {
    const collections = incomingConfig.collections ?? []
    const resolvedConfig = configureResolvedCacheManagerConfig({ collections, options })
    const cacheManager = configureCacheManager(resolvedConfig.cache)

    const collectionsWithCacheHooks = collections.map((collection) => {
      const invalidationPolicy =
        resolvedConfig.collections[collection.slug]?.cacheInvalidation ??
        resolvedConfig.defaults.cacheInvalidation
      // Hook registration is driven by the resolved collection invalidation policy, not by
      // request DataLoader settings. Reads remain aligned as long as they build exact keys
      // from the same `(collection, field, value)` tuples that hooks delete here.
      if (!invalidationPolicy.enabled) return collection
      // attachInvalidationHooks() appends afterChange/afterDelete so Payload will
      // call our invalidation code automatically whenever documents change.
      return attachInvalidationHooks(collection)
    })

    // Resolver-time code never mutates Payload config. The plugin's job is only
    // to register policies + hooks up front, then let request-time code consult
    // the normalized snapshot. Startup logging waits for onInit, where the real
    // payload logger exists (the config-build phase has none).
    const baseOnInit = incomingConfig.onInit
    return {
      ...incomingConfig,
      collections: collectionsWithCacheHooks,
      onInit: async (payload) => {
        if (baseOnInit) await baseOnInit(payload)
        cacheManager.logStartup(payload.logger)
        logInvalidationPaths(payload.logger, resolvedConfig)
      },
    }
  }
}

export { getResolvedCacheManagerConfig } from './config'
export { createResolverLoaders } from './loaders'
export { CacheManager, configureCacheManager, getCacheManager } from './manager'
export type { ResolverLoadByIDRequest, ResolverLoaders } from './loaders'
export type {
  CacheConfig,
  CacheInvalidationConfig,
  CacheManagerPluginOptions,
  CacheManagerCollectionPolicyOverride,
  CacheManagerCollectionSlug,
  CacheConfigFields,
  CollectionCacheConfig,
  DataLoaderConfig,
  ResolvedCacheInvalidationConfig,
  ResolvedDataLoaderConfig,
} from './types'
