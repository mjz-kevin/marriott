import { posix } from 'node:path'
import type { CollectionSlug } from 'payload'
import { getPreviewSecret } from './getPreviewSecret'

type Props = {
  collection: CollectionSlug
  slug?: string | null
  collectionPath: string
  locale?: string | null
}

function hasText(value: string | null | undefined): value is string {
  return typeof value === 'string' && value.trim().length > 0
}

export const generatePreviewPath = ({ collection, slug, collectionPath, locale }: Props) => {
  if (!hasText(slug)) return null

  const trimmedSlug = slug.trim()
  const encodedSlug = encodeURIComponent(trimmedSlug)

  const encodedParams = new URLSearchParams({
    slug: encodedSlug,
    collection,
    path: posix.join(collectionPath, encodedSlug),
    previewSecret: getPreviewSecret(),
  })

  if (hasText(locale)) {
    encodedParams.set('locale', locale.trim())
  }

  return `/next/preview?${encodedParams.toString()}`
}
