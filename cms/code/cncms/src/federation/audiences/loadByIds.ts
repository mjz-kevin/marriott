import type { Payload } from 'payload'

import { getResolvedCacheManagerConfig } from '@/plugins/cache-manager'
import type { CacheManager } from '@/plugins/cache-manager'

type Id = number | string
type RawDoc = Record<string, unknown>

/**
 * Batch-load documents by id, scoped to exactly the ids requested, through the
 * shared per-id cache (`public/<collection>/id/<id>`) — the same keys the
 * generated loaders write and the cache-invalidation hook clears, so entries
 * coalesce and an edit to one row invalidates only that row.
 *
 * One Redis multi-get for the whole set, a single `find({ id: { in: misses }})`
 * for the misses, and a multi-set to backfill. Cost is O(ids requested),
 * independent of collection size — this is what keeps the audience resolve path
 * flat as the `audiences` collection grows into the tens of thousands.
 *
 * Returns a map of id → doc for the ids that exist; absent ids are simply
 * missing from the map (and negatively cached so the next miss is cheap).
 */
export const loadRawDocsByIds = async (
  cache: CacheManager,
  payload: Payload,
  collection: string,
  ids: readonly Id[],
): Promise<Map<Id, RawDoc>> => {
  const out = new Map<Id, RawDoc>()
  if (ids.length === 0) return out

  const uniqueIds = [...new Set(ids)]
  const keyFor = (id: Id): string =>
    cache.buildCollectionFieldCacheKey({ scope: 'public', collection, field: 'id', value: id })
  const keys = uniqueIds.map(keyFor)

  let cached: Array<RawDoc | null | undefined>
  if (cache.isEnabled()) {
    try {
      cached = await cache.keyv.getMany<RawDoc | null>(keys)
    } catch {
      cached = keys.map(() => undefined)
    }
  } else {
    cached = keys.map(() => undefined)
  }

  const misses: Id[] = []
  uniqueIds.forEach((id, index) => {
    const hit = cached[index]
    if (hit === undefined) misses.push(id)
    else if (hit !== null) out.set(id, hit)
    // hit === null → negatively cached (known-absent), skip
  })

  if (misses.length === 0) return out

  const found = await payload.find({
    collection: collection as never,
    where: { id: { in: misses } } as never,
    depth: 0,
    limit: misses.length,
    pagination: false,
    overrideAccess: true,
  })

  const foundById = new Map<Id, RawDoc>()
  for (const doc of found.docs as RawDoc[]) {
    const id = doc.id
    if (typeof id === 'number' || typeof id === 'string') foundById.set(id, doc)
  }
  for (const [id, doc] of foundById) out.set(id, doc)

  if (cache.isEnabled()) {
    const cfg = getResolvedCacheManagerConfig()
    const positiveTtlMs = cfg.cache.ttlSeconds * 1000
    const negativeTtlMs = cfg.cache.negativeTtlSeconds * 1000
    const valueEntries: Array<{ key: string; ttl: number; value: RawDoc }> = []
    const nullWrites: Array<Promise<unknown>> = []
    for (const id of misses) {
      const doc = foundById.get(id)
      if (doc) valueEntries.push({ key: keyFor(id), ttl: positiveTtlMs, value: doc })
      else nullWrites.push(cache.keyv.set(keyFor(id), null, negativeTtlMs))
    }
    await Promise.all([
      valueEntries.length > 0 ? cache.keyv.setMany(valueEntries) : Promise.resolve(),
      ...nullWrites,
    ])
  }

  return out
}
