import React from 'react'

import { PreviewBlockList } from '@/components/preview/core/PreviewBlockList'
import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import styles from '@/components/preview/core/preview-core.module.css'
import type {
  PreviewBlockComponentProps,
  PreviewBlockModule,
} from '@/components/preview/core/types'

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const sections = Array.isArray(block.promoFooterSections)
    ? block.promoFooterSections
    : Array.isArray(block.sections)
      ? block.sections
      : []

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Promo Footer"
      path={context.path}
      slug="promo-footer"
    >
      {sections.length ? (
        <div aria-label="Promo footer layout" className={styles.promoFooterPreview}>
          <PreviewBlockList
            blocks={sections}
            context={{
              ...context,
              path: [...context.path, 'promoFooterSections'],
              chrome: 'embedded',
            }}
            emptyMessage="No promo footer sections configured."
            registry={context.registry}
          />
        </div>
      ) : (
        <div className={styles.emptyState}>No promo footer sections configured.</div>
      )}
    </PreviewBlockFrame>
  )
}

export const promoFooterPreviewModule: PreviewBlockModule = {
  slug: 'promo-footer',
  label: 'Promo Footer',
  category: 'Campaign',
  status: 'specific',
  Component,
}
