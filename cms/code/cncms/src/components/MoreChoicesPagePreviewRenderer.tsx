import React from 'react'

import { PreviewBlockList } from '@/components/preview/core/PreviewBlockList'
import { PreviewInteractionProvider } from '@/components/preview/core/PreviewInteractionProvider'
import { PreviewPageShell } from '@/components/preview/core/PreviewPageShell'
import { moreChoicesPagesPreviewRegistry } from '@/components/preview/registries/moreChoicesPages'
import type { MoreChoicesPage } from '@/generated/payload-types'

type Props = {
  title: string
  slug?: string | null
  status?: MoreChoicesPage['_status']
  description?: MoreChoicesPage['description']
  sections?: MoreChoicesPage['sections']
  locale?: string | null
}

/**
 * Thin adapter from a More Choices Page document to the shared preview kit.
 *
 * The route owns data fetching and draft access; this component only maps page metadata and
 * the `sections` option-card array into `PreviewPageShell` and `PreviewBlockList`.
 */
export const MoreChoicesPagePreviewRenderer: React.FC<Props> = ({
  title,
  slug,
  status,
  description,
  sections,
  locale,
}) => {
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
          blocks={sections ?? []}
          context={{
            pageType: 'more-choices-pages',
            mode: 'page-preview',
            path: ['sections'],
            depth: 0,
            chrome: 'full',
            maxDepth: 8,
            locale,
          }}
          emptyMessage="No more choices page options configured."
          registry={moreChoicesPagesPreviewRegistry}
        />
      </PreviewInteractionProvider>
    </PreviewPageShell>
  )
}
