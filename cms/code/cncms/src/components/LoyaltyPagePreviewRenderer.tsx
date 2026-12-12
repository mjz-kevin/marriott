import React from 'react'

import { PreviewBlockList } from '@/components/preview/core/PreviewBlockList'
import { PreviewInteractionProvider } from '@/components/preview/core/PreviewInteractionProvider'
import { PreviewPageShell } from '@/components/preview/core/PreviewPageShell'
import { buildLoyaltyPreviewBlocks } from '@/components/preview/core/previewBlockAdapters'
import { loyaltyPagesPreviewRegistry } from '@/components/preview/registries/loyaltyPages'
import type { LoyaltyPage } from '@/generated/payload-types'

type Props = {
  title: string
  slug?: string | null
  status?: LoyaltyPage['_status']
  description?: LoyaltyPage['description']
  carousel?: LoyaltyPage['carousel']
  sections?: LoyaltyPage['sections']
  locale?: string | null
}

/**
 * Thin adapter from a Loyalty Page document to the shared preview kit.
 *
 * The route owns data fetching and draft access; this component only maps page metadata and
 * the `sections` block array into `PreviewPageShell` and `PreviewBlockList` with the loyalty
 * registry. New page-type preview renderers should follow this same shape.
 */
export const LoyaltyPagePreviewRenderer: React.FC<Props> = ({
  title,
  slug,
  status,
  description,
  carousel,
  sections,
  locale,
}) => {
  const blocks = buildLoyaltyPreviewBlocks({ carousel, sections })

  return (
    <PreviewPageShell
      description={description}
      metadata={[
        ['Slug', slug || '-'],
        ['Status', status || 'draft'],
      ]}
      title={title}
    >
      <PreviewInteractionProvider>
        <PreviewBlockList
          blocks={blocks}
          context={{
            pageType: 'loyalty-pages',
            mode: 'page-preview',
            path: ['sections'],
            depth: 0,
            chrome: 'full',
            maxDepth: 8,
            locale,
          }}
          emptyMessage="No loyalty page sections configured."
          registry={loyaltyPagesPreviewRegistry}
        />
      </PreviewInteractionProvider>
    </PreviewPageShell>
  )
}
