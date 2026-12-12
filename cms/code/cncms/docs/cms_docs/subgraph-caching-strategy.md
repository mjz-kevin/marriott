# Subgraph Caching Strategy

Date: 2026-03-10
Scope: `src/app/(payload)/api/subgraph/route.ts`, `src/federation/**`, and `src/plugins/cache-manager/**`

## Current design

The subgraph caching design is intentionally small. `cache-manager` does three
things:

1. provides a shared Redis-backed `CacheManager` singleton,
2. provides request-scoped `DataLoader` helpers for generated nested/entity resolvers,
3. attaches exact-key invalidation hooks for collections that opt in.

There is no directive-driven cache layer and no generalized automatic query
cache invalidation.

## Main rule

Use the path that matches the lookup shape:

1. Custom root reads call `cache.readThrough(...)` directly.
2. Generated nested/entity reads by `id` call `loaders.loadByID(...)`.

## Boot flow

`src/payload.config.ts` is the single source of truth for cache settings. Every
setting is read raw from an env var and passed straight to the plugin, which
validates each value and falls back to its default (`DEFAULT_CACHE_POLICY`,
internal to the plugin) when one is missing or invalid:

```ts
import { cacheManagerPlugin } from './plugins/cache-manager'

const cacheConfig = {
  enabled: process.env.CACHE_ENABLED !== 'false',
  redisUrl: process.env.REDIS_URL,
  namespace: process.env.REDIS_DB_NAMESPACE,
  keyPrefix: process.env.REDIS_KEY_PREFIX,
  ttlSeconds: Number(process.env.CACHE_TTL_SECONDS),
  negativeTtlSeconds: Number(process.env.CACHE_NEGATIVE_TTL_SECONDS),
  readTimeoutMs: Number(process.env.CACHE_READ_TIMEOUT_MS),
  writeTimeoutMs: Number(process.env.CACHE_WRITE_TIMEOUT_MS),
}

cacheManagerPlugin({ cache: cacheConfig })
```

All env vars are documented in `.env.example`. Defaults live only in the plugin
(`DEFAULT_CACHE_POLICY`); `payload.config.ts` never references them.

At Payload boot:

1. `cacheManagerPlugin(...)` validates each cache setting and fills any missing/invalid one from `DEFAULT_CACHE_POLICY`.
2. It resolves collection policy from plugin defaults, plugin per-collection overrides, and `collection.custom.cache`.
3. It configures the shared `CacheManager` singleton once.
4. It appends `afterChange` and `afterDelete` hooks only for collections with enabled cache invalidation.

At `onInit` (when the real logger exists), the cache manager logs, once:

- the resolved configuration with the final values in effect (`redisUrl` shown as a boolean only),
- a warning if the cache is degraded (no Redis / disabled),
- the collections that registered invalidation hooks (and their fields) vs. those skipped.

## Request flow

`src/app/(payload)/api/subgraph/route.ts` creates GraphQL context with:

1. `cache`: the shared `CacheManager` singleton,
2. `loaders`: fresh request-scoped loaders from `createResolverLoaders(...)`.

Each GraphQL request therefore gets one shared cross-request cache interface and
one request-local loader set.

## Supported cache shapes

The current runtime supports two cache shapes.

### 1. Exact single-item cache keys

Use `buildCollectionFieldCacheKey(...)` for reads that are logically
`(scope, collection, field, value)`.

Example:

```ts
const key = cache.buildCollectionFieldCacheKey({
  scope: 'public',
  collection: 'page-layouts',
  field: 'slug',
  value: slug,
})

return cache.readThrough({
  key,
  fetcher: async () => {
    const items = await payload.find({
      collection: 'page-layouts',
      where: { slug: { equals: slug } },
      limit: 1,
      depth: 0,
      overrideAccess: true,
    })

    return items.docs[0] ?? null
  },
})
```

This key shape is the only shape the plugin can invalidate automatically,
because invalidation hooks delete the same exact `(collection, field, value)`
keys.

### 2. General query-result cache keys

Use a general cache key when the lookup is not a single document lookup.

You can either build the key explicitly first:

```ts
const key = cache.buildKey({
  keyParts: ['public', 'page-layouts', 'find'],
  hashParts: { limit, page, sort, where },
})

const result = await cache.readThrough({
  key,
  fetcher: async () =>
    payload.find({
      collection: 'page-layouts',
      depth: 0,
      overrideAccess: true,
      limit,
      page,
      sort,
      where: where as never,
    }),
})
```

Or pass the structured key input inline:

```ts
const result = await cache.readThrough({
  key: {
    keyParts: ['public', 'page-layouts', 'find'],
    hashParts: { limit, page, sort, where },
  },
  fetcher: async () =>
    payload.find({
      collection: 'page-layouts',
      depth: 0,
      overrideAccess: true,
      limit,
      page,
      sort,
      where: where as never,
    }),
})
```

This is useful for paginated or filtered root queries, but these keys are
currently TTL-based only. Cache invalidation hooks do not know how to discover
or delete hashed query-result keys automatically.

If you choose this shape, freshness comes from TTL or explicit custom deletion
of the same key.

## Shared cache behavior

`CacheManager` owns:

1. Redis access through Keyv,
2. deterministic key construction,
3. `readThrough(...)`,
4. positive-value TTL,
5. cached misses using `null` plus `negativeTtlSeconds`,
6. timeout guardrails around cache reads and writes.

`readThrough(...)` follows this contract:

1. `undefined` from Keyv means cache miss,
2. `null` means cached not-found result,
3. any other value means cache hit.

Cached misses are stored as `null`.

## Request loader behavior

`createResolverLoaders(...)` is only the request-scoped dedupe/batching layer.
It does not replace Redis.

For `loaders.loadByID(...)`:

1. when `depth === 0` and DataLoader is enabled, repeated ids are deduped inside the request,
2. the loader checks shared Redis with exact `id` keys first,
3. remaining misses are fetched from Payload in one `find(...)` query,
4. fetched docs and cached misses are written back to Redis,
5. repeated reads in the same request reuse the same resolved object.

Fallback behavior:

1. if `custom.cache.dataLoader.enabled` is `false`, `loadByID(...)` still uses shared cache for `depth: 0` reads, but skips request batching/memoization,
2. if `depth !== 0`, the loader path falls back to direct `findByID(...)` and does not use shared cache.

## Generated resolver usage

The source of truth for generated native resolver wiring is:

1. `src/federation/scripts/generate-payload-native-resolvers.ts`
2. `src/federation/generated/payload-reference-resolvers.ts`
3. `src/federation/generated/payload-native-types.ts`

Those generated resolvers are the intended consumers of `loaders.loadByID(...)`
for entity references and `depth: 0` relationship values.

That is why root resolvers can keep returning `depth: 0` Payload documents while
nested relations still resolve correctly.

## Automatic invalidation

Automatic invalidation is exact-key and hook-driven.

Collections opt in through `custom.cache.cacheInvalidation`.

Current collection-level field coverage in this repo:

1. `media` invalidates `id` keys,
2. `page-layouts` invalidates `id` and `slug` keys.

When a document changes or is deleted:

1. the plugin hook resolves the collection invalidation policy,
2. for `afterChange`, draft-only transitions are skipped for public cache,
3. the hook deletes exact keys for the configured fields from both the new and previous document values when available,
4. later reads miss Redis and re-fetch from Payload.

The alignment rule is strict:

1. automatic invalidation only deletes exact keys built as `(scope, collection, field, value)`,
2. a read path only benefits from that invalidation if it builds the same key shape.

## What is automatically fresh vs TTL-only

The important distinction in the current strategy is:

1. exact single-item keys can be automatically invalidated,
2. hashed query-result keys are not automatically invalidated.

In the current subgraph:

1. `CNCmsQuery.pageLayout(slug)` uses an exact `page-layouts:slug:<value>` key and benefits from hook invalidation,
2. `CNCmsQuery.pageLayouts(...)` uses a hashed `find` key and is refreshed by TTL, not by automatic invalidation.

That tradeoff is acceptable only for query-result caches that can tolerate brief
staleness within TTL.

## Policy precedence

Collection cache policy resolves in this order:

1. plugin defaults from `cacheManagerPlugin({ dataLoader, cacheInvalidation })`,
2. plugin per-collection enable/disable overrides from `cacheManagerPlugin({ collections })`,
3. final collection overrides from `collection.custom.cache`.

Important limitation:

1. plugin-level per-collection overrides only control `enabled` flags,
2. invalidation `fields` are defined only at the collection level through `custom.cache.cacheInvalidation.fields`.

## Practical guidance

Use manual `readThrough(...)` when:

1. you are writing a root/custom resolver,
2. the resolver owns the source fetch,
3. you can clearly choose whether the key should be exact-key invalidated (collection index fields are auto invalidated) or TTL-only (other keys).

Use generated `loaders.loadByID(...)` when:

1. you are resolving nested entities by `id`,
2. the type is already covered by the generated native resolver layer,
3. `depth: 0` is acceptable.

If a nested Payload relation fails at `depth: 0`, fix the generated native
resolver layer, not the query module.
