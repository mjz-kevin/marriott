import React from 'react'

import { PreviewBlockList } from '@/components/preview/core/PreviewBlockList'
import { PreviewImage } from '@/components/preview/core/PreviewImage'
import { PreviewInteractionProvider } from '@/components/preview/core/PreviewInteractionProvider'
import { PreviewPageShell } from '@/components/preview/core/PreviewPageShell'
import { resolveMediaURL } from '@/components/preview/core/helpers'
import styles from '@/components/preview/core/preview-core.module.css'
import { buildMarketingPreviewBlocks } from '@/components/preview/core/previewBlockAdapters'
import { marketingPagesPreviewRegistry } from '@/components/preview/registries/marketingPages'
import type { MarketingPage } from '@/generated/payload-types'

type Props = {
  title: string
  slug?: string | null
  status?: MarketingPage['_status']
  description?: MarketingPage['description']
  backgroundImage?: MarketingPage['backgroundImage']
  sections?: MarketingPage['sections']
  bottomSheet?: MarketingPage['bottomSheet']
  locale?: string | null
}

/**
 * Thin adapter from a Marketing Page document to the shared preview kit.
 *
 * The route owns data fetching and draft access; this component only maps page metadata and
 * the `sections` block array into `PreviewPageShell` and `PreviewBlockList` with the marketing
 * registry. New page-type preview renderers should follow this same shape.
 */
export const MarketingPagePreviewRenderer: React.FC<Props> = ({
  title,
  slug,
  status,
  description,
  backgroundImage,
  sections,
  bottomSheet,
  locale,
}) => {
  const blocks = buildMarketingPreviewBlocks({ sections, bottomSheet })
  const backgroundImageUrl = resolveMediaURL(backgroundImage)

  return (
    <PreviewPageShell
      description={description}
      metadata={[
        ['Slug', slug || '-'],
        ['Status', status || 'draft'],
      ]}
      title={title}
    >
      {backgroundImageUrl ? (
        <div className={styles.imageSlot}>
          <PreviewImage alt={`${title} background`} src={backgroundImageUrl} />
        </div>
      ) : null}
      <PreviewInteractionProvider>
        <PreviewBlockList
          blocks={blocks}
          context={{
            pageType: 'marketing-pages',
            mode: 'page-preview',
            path: ['sections'],
            depth: 0,
            chrome: 'full',
            maxDepth: 8,
            locale,
          }}
          emptyMessage="No marketing page sections configured."
          registry={marketingPagesPreviewRegistry}
        />
      </PreviewInteractionProvider>
    </PreviewPageShell>
  )
}
