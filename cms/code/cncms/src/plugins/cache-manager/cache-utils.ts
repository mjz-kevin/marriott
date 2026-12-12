import { createHash } from 'node:crypto'

export type CacheKeyPart = boolean | number | string
export type CacheKeyHashParts = object | readonly unknown[]

function normalizeKeyPrefix(prefix: string): string {
  return prefix.replace(/:+$/g, '')
}

export function normalizeCollectionName(collectionSlug: string): string {
  return collectionSlug.trim().toLowerCase()
}

export function encodeKeySegment(value: CacheKeyPart): string {
  return encodeURIComponent(String(value))
}

function normalizeHashValue(value: unknown): unknown {
  if (value === null || value === undefined) return value
  if (value instanceof Date) return value.toISOString()
  if (Array.isArray(value)) return value.map((item) => normalizeHashValue(item))
  if (typeof value !== 'object') return value

  const record = value as Record<string, unknown>
  return Object.fromEntries(
    Object.keys(record)
      .sort()
      .map((key) => [key, normalizeHashValue(record[key])]),
  )
}

function hashKeyParts(value: CacheKeyHashParts): string {
  const normalized = JSON.stringify(normalizeHashValue(value))
  return createHash('sha1').update(normalized).digest('hex').slice(0, 24)
}

export function buildCacheKey(params: {
  hashParts?: CacheKeyHashParts
  keyParts: readonly CacheKeyPart[]
  keyPrefix: string
}): string {
  const segments = [
    normalizeKeyPrefix(params.keyPrefix),
    ...params.keyParts.map((part) => encodeKeySegment(part)),
  ]

  if (params.hashParts !== undefined) {
    segments.push('hash', hashKeyParts(params.hashParts))
  }

  return segments.join(':')
}
