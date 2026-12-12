/**
 * Lightweight cache-manager wrapper around Keyv/Redis.
 *
 * Adds only the project-specific pieces that Keyv does not provide itself:
 * deterministic key builders and one-key read-through caching.
 */
import { createKeyv } from '@keyv/redis'
import Keyv from 'keyv'
import type { Payload } from 'payload'
import {
  buildCacheKey,
  normalizeCollectionName,
  type CacheKeyHashParts,
  type CacheKeyPart,
} from './cache-utils'
import type { CacheConfigFields } from './types'

type KeyvStore = Keyv<unknown>
type CacheLogger = Payload['logger']

const noopLogger = {
  debug: () => undefined,
  info: () => undefined,
  warn: () => undefined,
} as unknown as CacheLogger

export interface CacheReadThroughOptions<T> {
  key: CacheKeyInput | string
  ttlSeconds?: number
  negativeTtlSeconds?: number
  // Resolver/service keeps the actual source read here.
  // Example:
  //   fetcher: async () => {
  //     const result = await payload.find({ collection: 'page-layouts', ... })
  //     return result.docs[0] ?? null
  //   }
  fetcher: () => Promise<null | T>
}

export interface CollectionFieldCacheKeyInput {
  /** Logical cache scope, usually `public` for service-level reads. */
  scope: string
  /** Payload collection slug for the item being cached. */
  collection: string
  /** Field name used to look the item up, such as `id` or `slug`. */
  field: string
  /** Field value used to look the item up. */
  value: number | string
}

export interface CacheKeyInput {
  /**
   * Ordered key segments appended after the configured key prefix.
   *
   * Example:
   * `['public', 'page-layouts', 'find']` becomes `cncms:v1:public:page-layouts:find`.
   */
  keyParts: readonly CacheKeyPart[]
  /**
   * Optional structured arguments that should affect the cache key without
   * making the visible key string excessively long.
   *
   * Example:
   * `{ limit: 10, page: 2, sort: 'slug' }`
   * becomes `...:hash:<stable-digest>`.
   */
  hashParts?: CacheKeyHashParts
}

interface ResolvedReadThroughTiming {
  negativeTtlSeconds: number
  ttlSeconds: number
}

type ManagerOptions = Pick<
  CacheConfigFields,
  | 'enabled'
  | 'keyPrefix'
  | 'namespace'
  | 'negativeTtlSeconds'
  | 'readTimeoutMs'
  | 'redisUrl'
  | 'ttlSeconds'
  | 'writeTimeoutMs'
>

/**
 * CacheManager setup flow:
 * - cacheManagerPlugin() configures the singleton once at Payload boot
 * - route.ts and hooks then reuse that configured singleton
 */
export class CacheManager {
  private readonly isRedisConfigured: boolean
  private readonly options: ManagerOptions
  private logger: CacheLogger = noopLogger
  readonly keyv: KeyvStore

  constructor(options: ManagerOptions) {
    this.options = options
    this.isRedisConfigured = options.redisUrl.trim().length > 0

    this.keyv = this.isRedisConfigured
      ? createKeyv(options.redisUrl, {
          namespace: options.namespace,
          throwOnErrors: false,
          throwOnConnectError: false,
          noNamespaceAffectsAll: false,
        })
      : new Keyv({
          namespace: options.namespace,
        })
  }

  setLogger(logger: CacheLogger): void {
    this.logger = logger
  }

  /**
   * Logs the resolved cache configuration once at Payload boot (from onInit,
   * where the real logger is available). Surfaces the final values in effect
   * and warns when the cache is degraded (no Redis / disabled).
   *
   * `redisUrl` is reported as a boolean only — it can carry credentials.
   */
  logStartup(logger: CacheLogger): void {
    this.logger = logger

    logger.info(
      {
        module: 'cache-manager',
        enabled: this.options.enabled,
        redisConfigured: this.isRedisConfigured,
        namespace: this.options.namespace,
        keyPrefix: this.options.keyPrefix,
        ttlSeconds: this.options.ttlSeconds,
        negativeTtlSeconds: this.options.negativeTtlSeconds,
        readTimeoutMs: this.options.readTimeoutMs,
        writeTimeoutMs: this.options.writeTimeoutMs,
      },
      'cache-manager configuration resolved',
    )

    if (!this.isRedisConfigured) {
      logger.warn(
        { module: 'cache-manager' },
        'REDIS_URL is not configured; cache-manager is using process-local in-memory storage.',
      )
    }

    if (!this.options.enabled) {
      logger.warn(
        { module: 'cache-manager' },
        'cache-manager is disabled via CACHE_ENABLED=false; reads/writes bypass the shared cache.',
      )
    }
  }

  isEnabled(): boolean {
    return this.options.enabled
  }

  private resolveReadThroughTiming(options?: {
    negativeTtlSeconds?: number
    ttlSeconds?: number
  }): ResolvedReadThroughTiming {
    return {
      ttlSeconds: options?.ttlSeconds ?? this.options.ttlSeconds,
      negativeTtlSeconds: options?.negativeTtlSeconds ?? this.options.negativeTtlSeconds,
    }
  }

  private async withTimeout<T>(promise: Promise<T>, timeoutMs: number): Promise<T> {
    let timeoutId: ReturnType<typeof setTimeout> | null = null

    // Guard resolver latency by bounding cache backend operations.
    const timeoutPromise = new Promise<never>((_resolve, reject) => {
      timeoutId = setTimeout(() => reject(new Error('Cache operation timed out')), timeoutMs)
    })

    try {
      return await Promise.race([promise, timeoutPromise])
    } finally {
      if (timeoutId) clearTimeout(timeoutId)
    }
  }

  private resolveKey(key: CacheKeyInput | string): string {
    return typeof key === 'string' ? key : this.buildKey(key)
  }

  /**
   * Builds a deterministic cache key from visible key parts and optional hashed args.
   *
   * Use this for manual service or resolver caching when the caller wants one
   * stable place to assemble keys. `keyParts` stay readable in Redis, while
   * `hashParts` lets structured arguments affect the key without expanding the
   * key string with raw JSON.
   */
  buildKey(input: CacheKeyInput): string {
    const key = buildCacheKey({
      keyPrefix: this.options.keyPrefix,
      keyParts: input.keyParts,
      hashParts: input.hashParts,
    })

    if (key.length > 64) {
      this.logger.info(
        { module: 'cache-manager', key, keyLength: key.length },
        'cache key length exceeded 64 characters',
      )
    }

    return key
  }

  /**
   * Builds the exact cache key for a collection field lookup.
   *
   * Use this when the caller is caching one document by a known collection field
   * such as `(scope='public', collection='page-layouts', field='slug', value='home')`.
   * This keeps collection-based item keys consistent across resolvers, loaders,
   * and invalidation hooks.
   */
  buildCollectionFieldCacheKey(input: CollectionFieldCacheKeyInput): string {
    return this.buildKey({
      keyParts: [input.scope, normalizeCollectionName(input.collection), input.field, input.value],
    })
  }

  /**
   * Executes a one-key read-through cache flow on top of Keyv.
   *
   * This is the main value-add beyond raw Keyv access. It follows the native
   * Keyv convention:
   * - `undefined` means no cache entry
   * - `null` means a cached miss
   * - any other value is a cached hit
   */
  async readThrough<T>(options: CacheReadThroughOptions<T>): Promise<null | T> {
    if (!this.options.enabled) {
      return options.fetcher()
    }

    const key = this.resolveKey(options.key)
    const { negativeTtlSeconds, ttlSeconds } = this.resolveReadThroughTiming(options)
    let cached: T | null | undefined

    try {
      cached = await this.withTimeout(this.keyv.get<T>(key), this.options.readTimeoutMs)
    } catch (error) {
      this.logger.warn(
        { module: 'cache-manager', key, error },
        'cache read failed, falling back to source',
      )
      return options.fetcher()
    }

    if (cached !== undefined) {
      // hit or cached null, but not real miss
      this.logger.debug({ module: 'cache-manager', key }, 'served cached entry')
      return cached
    }

    const fresh = await options.fetcher()
    this.logger.debug({ module: 'cache-manager', key }, 'cache miss required source fetch')
    if (fresh === null) {
      // Log the resolved key + the structured input (keyParts/hashParts) so
      // that an operator inspecting cache entries can correlate a hashed
      // Redis key back to the parts that produced it. `hashParts` collapses
      // to a 24-char digest in the key, but the original input lives here
      // for forensic / debugging purposes.
      this.logger.info(
        { module: 'cache-manager', key, keyInput: options.key, cached: 'null' },
        'saving cache entry',
      )
      try {
        await this.withTimeout(
          this.keyv.set(key, null, negativeTtlSeconds * 1000),
          this.options.writeTimeoutMs,
        )
      } catch (error) {
        this.logger.warn(
          { module: 'cache-manager', key, error },
          'cache write failed for cached miss',
        )
      }
      return null
    }

    this.logger.info({ module: 'cache-manager', key, keyInput: options.key }, 'saving cache entry')
    try {
      await this.withTimeout(
        this.keyv.set(key, fresh, ttlSeconds * 1000),
        this.options.writeTimeoutMs,
      )
    } catch (error) {
      this.logger.warn(
        { module: 'cache-manager', key, error },
        'cache write failed for fresh value',
      )
    }

    return fresh
  }
}

let singletonManager: CacheManager | null = null

/**
 * Creates or replaces the process-local cache-manager singleton.
 *
 * Payload boot calls this once with the resolved cache config snapshot. Runtime
 * code should not instantiate `CacheManager` directly; it should retrieve the
 * configured singleton through `getCacheManager()`.
 */
export function configureCacheManager(options: ManagerOptions): CacheManager {
  singletonManager = new CacheManager(options)
  return singletonManager
}

/**
 * Returns the configured process-local cache-manager singleton.
 *
 * Use this from request handlers, loaders, and hooks after plugin boot has
 * already called `configureCacheManager(...)`. This solves the "shared runtime
 * instance" problem so cache state and configuration stay consistent across the
 * current Node process.
 */
export function getCacheManager(): CacheManager {
  if (!singletonManager) {
    throw new Error(
      'CacheManager has not been configured. Add cacheManagerPlugin({ cache: <resolved cache config> }) to payload.config.ts.',
    )
  }

  return singletonManager
}
