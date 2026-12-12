/**
 * Defines the shared cache-manager policy types and Payload collection custom
 * augmentation used by plugin boot, request loaders, and hook registration.
 */
import type { Config as GeneratedConfig } from '../../generated/payload-types'

export interface CacheConfigFields {
  /** Master switch for shared cache reads/writes. When false, `readThrough(...)` and loader cache lookups bypass Redis and always hit the source. */
  enabled: boolean
  /** Redis connection string used by the shared cache backend. e.g., redis://localhost:6379 */
  redisUrl: string
  /** Keyv namespace used to isolate this app's cache records inside Redis. e.g., cncms:cache */
  namespace: string
  /** Prefix added to every exact cache key. e.g., cncms:v1 */
  keyPrefix: string
  /** Fresh TTL for positive cache entries written by `readThrough(...)` and the generated loader path. e.g., 300 */
  ttlSeconds: number
  /** Fresh TTL for cached misses such as "document not found". e.g., 15 */
  negativeTtlSeconds: number
  /** Timeout budget for individual cache reads against Redis. e.g., 150 */
  readTimeoutMs: number
  /** Timeout budget for individual cache writes against Redis. e.g., 150 */
  writeTimeoutMs: number
}

/** Partial plugin-level cache override shape accepted by `cacheManagerPlugin({ cache })`. */
export type CacheConfig = Partial<CacheConfigFields>

/** Collection-level switch for request-scoped DataLoader usage. */
export interface DataLoaderConfig {
  /** Enables request-scoped batching and memoization for generated nested/entity resolvers. */
  enabled?: boolean
}

/** Normalized DataLoader policy used at runtime after plugin config has been resolved. */
export type ResolvedDataLoaderConfig = Required<DataLoaderConfig>

/** Collection-level invalidation policy for automatic exact-key deletes on change/delete. */
export interface CacheInvalidationConfig {
  /** Enables automatic invalidation hooks for this collection. */
  enabled?: boolean
  /** Fields whose scalar values should have exact cache keys deleted when documents change. `id` is always included automatically. e.g., ['slug'] resolves to ['id', 'slug'] */
  fields?: readonly string[]
}

/** Normalized invalidation policy used at runtime after plugin config has been resolved. */
export type ResolvedCacheInvalidationConfig = Omit<Required<CacheInvalidationConfig>, 'fields'> & {
  /** Fields whose scalar values should have exact cache keys deleted when documents change. Includes the default `id` field automatically. */
  fields: readonly string[]
}

export interface ResolvedCollectionCachePolicy {
  cacheInvalidation: ResolvedCacheInvalidationConfig
  dataLoader: ResolvedDataLoaderConfig
}

export interface ResolvedCacheManagerConfig {
  cache: CacheConfigFields
  collections: Record<string, ResolvedCollectionCachePolicy>
  defaults: ResolvedCollectionCachePolicy
}

/** Collection custom cache settings stored under `collection.custom.cache`. */
export interface CollectionCacheConfig {
  /** Collection-level override for request-scoped DataLoader behavior. */
  dataLoader?: DataLoaderConfig
  /** Collection-level override for automatic invalidation hook behavior. */
  cacheInvalidation?: CacheInvalidationConfig
}

/** Plugin-level per-collection defaults keyed by collection slug. */
export interface CacheManagerCollectionPolicyOverride {
  /** Default DataLoader behavior for this collection unless `collection.custom.cache` overrides it. */
  dataLoader?: DataLoaderConfig
  /** Default invalidation-hook enablement for this collection unless `collection.custom.cache` overrides it. */
  cacheInvalidation?: Pick<CacheInvalidationConfig, 'enabled'>
}

export type CacheManagerCollectionSlug = Extract<keyof GeneratedConfig['collections'], string>

/** Plugin options accepted by `cacheManagerPlugin(...)` at Payload boot. */
export interface CacheManagerPluginOptions {
  /**
   * Raw cache backend and TTL settings, read straight from env vars in
   * `payload.config.ts` (e.g. `Number(process.env.CACHE_TTL_SECONDS)`). The
   * plugin validates each value and falls back to DEFAULT_CACHE_POLICY for any
   * that are missing/invalid, warning about the fallback at startup.
   */
  cache?: CacheConfig
  /** Default DataLoader behavior applied to collections unless they override it. */
  dataLoader?: DataLoaderConfig
  /** Default invalidation-hook enablement applied to collections unless they override it. */
  cacheInvalidation?: Pick<CacheInvalidationConfig, 'enabled'>
  /** Per-collection policy defaults keyed by collection slug. */
  collections?: Partial<Record<CacheManagerCollectionSlug, CacheManagerCollectionPolicyOverride>>
}

declare module 'payload' {
  interface CollectionCustom {
    cache?: CollectionCacheConfig
  }
}
