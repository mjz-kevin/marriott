/**
 * Resolves cache-manager plugin config once at boot and exposes one typed snapshot.
 */
import type { CollectionConfig } from 'payload'
import type {
  CacheConfig,
  CacheConfigFields,
  CacheManagerCollectionPolicyOverride,
  CacheManagerPluginOptions,
  CollectionCacheConfig,
  DataLoaderConfig,
  ResolvedCacheInvalidationConfig,
  ResolvedCacheManagerConfig,
  ResolvedCollectionCachePolicy,
  ResolvedDataLoaderConfig,
} from './types'

/**
 * Default cache-backend settings, applied per-field when the value passed in
 * from `payload.config.ts` is missing or invalid. `payload.config.ts` reads raw
 * env vars (e.g. `Number(process.env.CACHE_TTL_SECONDS)`) and hands them here;
 * `normalizeCacheConfig` validates each one and falls back to this default,
 * recording the fallback so the manager can warn about it at startup.
 */
const DEFAULT_CACHE_POLICY: CacheConfigFields = {
  enabled: true,
  redisUrl: '',
  namespace: 'cncms:cache',
  keyPrefix: 'cncms:v1',
  readTimeoutMs: 150,
  writeTimeoutMs: 150,
  ttlSeconds: 300,
  negativeTtlSeconds: 15,
}

const DEFAULT_DATA_LOADER_POLICY: ResolvedDataLoaderConfig = {
  enabled: true,
}

// TODO: change default to false and require opt-in for each collection, automatically include all dependent collections
const DEFAULT_CACHE_INVALIDATION_POLICY: ResolvedCacheInvalidationConfig = {
  enabled: true,
  fields: ['id'],
}

// Populated by configureResolvedCacheManagerConfig() during plugin boot, which
// runs well before any request or onInit. Reading it before then is a bug.
let resolvedConfig: ResolvedCacheManagerConfig | null = null

/**
 * Validates the raw cache settings passed in from `payload.config.ts` and fills
 * each invalid/missing one from DEFAULT_CACHE_POLICY. The final values are
 * surfaced at startup by the manager's "configuration resolved" log.
 *
 * An empty `redisUrl` is a valid (in-memory) mode, so it is not treated as
 * missing.
 */
function normalizeCacheConfig(input: CacheConfig = {}): CacheConfigFields {
  const positiveInt = (key: keyof CacheConfigFields, value: number | undefined): number =>
    typeof value === 'number' && Number.isFinite(value) && value > 0
      ? Math.floor(value)
      : (DEFAULT_CACHE_POLICY[key] as number)
  const nonEmptyStr = (key: keyof CacheConfigFields, value: string | undefined): string =>
    value?.trim() || (DEFAULT_CACHE_POLICY[key] as string)

  return {
    enabled: input.enabled ?? DEFAULT_CACHE_POLICY.enabled,
    redisUrl: input.redisUrl?.trim() || DEFAULT_CACHE_POLICY.redisUrl,
    namespace: nonEmptyStr('namespace', input.namespace),
    keyPrefix: nonEmptyStr('keyPrefix', input.keyPrefix),
    ttlSeconds: positiveInt('ttlSeconds', input.ttlSeconds),
    negativeTtlSeconds: positiveInt('negativeTtlSeconds', input.negativeTtlSeconds),
    readTimeoutMs: positiveInt('readTimeoutMs', input.readTimeoutMs),
    writeTimeoutMs: positiveInt('writeTimeoutMs', input.writeTimeoutMs),
  }
}

function normalizeDataLoaderConfig(input?: DataLoaderConfig): ResolvedDataLoaderConfig {
  if (!input) return DEFAULT_DATA_LOADER_POLICY

  return {
    enabled: input.enabled ?? DEFAULT_DATA_LOADER_POLICY.enabled,
  }
}

/**
 * Normalizes invalidation policy into the runtime shape used by hooks/loaders.
 *
 * `DEFAULT_CACHE_INVALIDATION_POLICY.fields` is a default merge base, not only
 * a fallback. That means collection-level `fields` extend the default `id`
 * field instead of replacing it, so `fields: ['slug']` resolves to
 * `['id', 'slug']`.
 */
function normalizeCacheInvalidationConfig(input?: {
  enabled?: boolean
  fields?: readonly string[]
}): ResolvedCacheInvalidationConfig {
  const configuredFields =
    input?.fields && input.fields.length > 0
      ? input.fields.map((field) => field.trim()).filter(Boolean)
      : []
  const normalizedFields = [
    ...new Set([...DEFAULT_CACHE_INVALIDATION_POLICY.fields, ...configuredFields]),
  ]

  return {
    enabled: input?.enabled ?? DEFAULT_CACHE_INVALIDATION_POLICY.enabled,
    fields: normalizedFields,
  }
}

function resolveCollectionPolicy(args: {
  collection: Pick<CollectionConfig, 'custom' | 'slug'>
  defaults: ResolvedCacheManagerConfig['defaults']
  pluginOverride?: CacheManagerCollectionPolicyOverride
}): ResolvedCollectionCachePolicy {
  const { collection, defaults, pluginOverride } = args
  const collectionCache: CollectionCacheConfig = collection.custom?.cache ?? {}

  return {
    dataLoader: normalizeDataLoaderConfig({
      enabled:
        collectionCache.dataLoader?.enabled ??
        pluginOverride?.dataLoader?.enabled ??
        defaults.dataLoader.enabled,
    }),
    cacheInvalidation: normalizeCacheInvalidationConfig({
      enabled:
        collectionCache.cacheInvalidation?.enabled ??
        pluginOverride?.cacheInvalidation?.enabled ??
        defaults.cacheInvalidation.enabled,
      fields: collectionCache.cacheInvalidation?.fields,
    }),
  }
}

/**
 * Resolves the full cache-manager config snapshot once during Payload boot.
 *
 * This is the single source of truth for:
 * - global cache runtime settings,
 * - default collection policies,
 * - per-collection loader and invalidation policies.
 */
export function configureResolvedCacheManagerConfig(args: {
  collections: readonly Pick<CollectionConfig, 'custom' | 'slug'>[]
  options?: CacheManagerPluginOptions
}): ResolvedCacheManagerConfig {
  const options = args.options ?? {}
  const defaults: ResolvedCacheManagerConfig['defaults'] = {
    dataLoader: normalizeDataLoaderConfig(options.dataLoader),
    cacheInvalidation: normalizeCacheInvalidationConfig({
      enabled: options.cacheInvalidation?.enabled,
    }),
  }

  const pluginOverrides = new Map<string, CacheManagerCollectionPolicyOverride>()
  for (const [slug, config] of Object.entries(options.collections ?? {})) {
    const normalizedSlug = slug.trim()
    if (!normalizedSlug) continue

    pluginOverrides.set(normalizedSlug, {
      dataLoader: config?.dataLoader,
      cacheInvalidation: config?.cacheInvalidation,
    })
  }

  const collections: ResolvedCacheManagerConfig['collections'] = {}
  for (const collection of args.collections) {
    collections[collection.slug] = resolveCollectionPolicy({
      collection,
      defaults,
      pluginOverride: pluginOverrides.get(collection.slug),
    })
  }

  resolvedConfig = {
    cache: normalizeCacheConfig(options.cache),
    collections,
    defaults,
  }

  return resolvedConfig
}

/**
 * Returns the most recently resolved cache-manager config snapshot.
 *
 * This is read by runtime code such as loaders and invalidation hooks after
 * plugin boot has already normalized the final configuration.
 */
export function getResolvedCacheManagerConfig(): Readonly<ResolvedCacheManagerConfig> {
  if (!resolvedConfig) {
    throw new Error(
      'cache-manager config accessed before plugin boot. cacheManagerPlugin() resolves it during config build.',
    )
  }
  return resolvedConfig
}
