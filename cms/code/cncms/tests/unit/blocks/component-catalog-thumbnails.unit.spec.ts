import { existsSync } from 'node:fs'
import path from 'node:path'
import { describe, expect, it } from 'vitest'

import { blockCategories } from '@/blocks'

type CatalogBlock = {
  admin?: {
    images?: {
      thumbnail?: string | { url?: string }
    }
  }
  slug: string
}

const getThumbnailURL = (block: CatalogBlock): string | undefined => {
  const thumbnail = block.admin?.images?.thumbnail
  return typeof thumbnail === 'string' ? thumbnail : thumbnail?.url
}

describe('Component Catalog thumbnails', () => {
  it('exposes thumbnails for catalog blocks when bundled assets exist', () => {
    const missingThumbnails = blockCategories.flatMap((category) =>
      category.blocks.flatMap((block) => {
        const staticPath = `/static/img/blocks/thumbnails/${block.slug}.jpeg`
        const assetPath = path.join(
          process.cwd(),
          'public',
          ...staticPath.split('/').filter(Boolean),
        )

        if (!existsSync(assetPath)) return []

        const thumbnailURL = getThumbnailURL(block as CatalogBlock)
        return thumbnailURL?.endsWith(staticPath)
          ? []
          : [`${block.slug}: ${thumbnailURL ?? 'missing thumbnail'}`]
      }),
    )

    expect(missingThumbnails).toEqual([])
  })
})
