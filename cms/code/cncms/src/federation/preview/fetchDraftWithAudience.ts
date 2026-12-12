import type { CollectionSlug, DataFromCollectionSlug, Payload } from 'payload'
import type { AudienceContext } from '@/federation/audiences/types'
import type { CacheManager } from '@/plugins/cache-manager'
import { resolveDocForAudience } from '@/federation/audiences/resolveForAudience'
import { validateApiKey } from './validateApiKey'

interface FetchDraftOptions<T extends CollectionSlug> {
  collection: T
  slug: string
  audience: AudienceContext
  previewSecret: string
  payload: Payload
  cache: CacheManager
  depth?: number
}

/**
 * Fetch the latest draft of a document with audience resolution.
 * Validates the API key before fetching.
 * Bypasses cache entirely — drafts are never cached.
 *
 * @returns The resolved draft document, or null if not found.
 */
export async function fetchDraftWithAudience<T extends CollectionSlug>({
  collection,
  slug,
  audience,
  previewSecret,
  payload,
  cache,
  depth = 1,
}: FetchDraftOptions<T>): Promise<DataFromCollectionSlug<T> | null> {
  await validateApiKey(previewSecret, payload, { collection, slug })

  const items = await payload.find({
    collection,
    where: { slug: { equals: slug } },
    limit: 1,
    depth,
    draft: true,
    overrideAccess: true,
  })

  const doc = items.docs[0]
  if (!doc) return null

  return (await resolveDocForAudience(cache, payload, doc, audience)) as DataFromCollectionSlug<T>
}
