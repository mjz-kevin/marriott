import React from 'react'

import { PreviewBlockList } from '@/components/preview/core/PreviewBlockList'
import { PreviewImage } from '@/components/preview/core/PreviewImage'
import { PreviewInteractionProvider } from '@/components/preview/core/PreviewInteractionProvider'
import { PreviewPageShell } from '@/components/preview/core/PreviewPageShell'
import { resolveMediaURL } from '@/components/preview/core/helpers'
import styles from '@/components/preview/core/preview-core.module.css'
import { buildCampaignPreviewBlocks } from '@/components/preview/core/previewBlockAdapters'
import { campaignPagesPreviewRegistry } from '@/components/preview/registries/campaignPages'
import type { CampTemplate } from '@/generated/payload-types'

type Props = {
  title: string
  slug?: string | null
  status?: CampTemplate['_status']
  description?: CampTemplate['description']
  backgroundColor?: CampTemplate['backgroundColor']
  backgroundImage?: CampTemplate['backgroundImage']
  pageSections?: CampTemplate['pageSections']
  locale?: string | null
}

/**
 * Thin adapter from a Campaign Template document to the shared preview kit.
 *
 * The route owns data fetching, draft access, and audience resolution. This component maps
 * campaign metadata and `pageSections` into the same registry-backed block previews used by
 * Component Catalog and Sandbox preview surfaces.
 */
export const CampaignPagePreviewRenderer: React.FC<Props> = ({
  title,
  slug,
  status,
  description,
  backgroundColor,
  backgroundImage,
  pageSections,
  locale,
}) => {
  const blocks = buildCampaignPreviewBlocks({ pageSections })
  const backgroundImageUrl = resolveMediaURL(backgroundImage)

  return (
    <PreviewPageShell
      description={description}
      metadata={[
        ['Slug', slug || '-'],
        ['Status', status || 'draft'],
        ['Background Color', backgroundColor || '-'],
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
            pageType: 'camp-templates',
            mode: 'page-preview',
            path: ['pageSections'],
            depth: 0,
            chrome: 'full',
            maxDepth: 8,
            locale,
          }}
          emptyMessage="No campaign page sections configured."
          registry={campaignPagesPreviewRegistry}
        />
      </PreviewInteractionProvider>
    </PreviewPageShell>
  )
}
