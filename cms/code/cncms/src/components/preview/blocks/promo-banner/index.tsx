import React from 'react'

import { PreviewBlockList } from '@/components/preview/core/PreviewBlockList'
import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import { renderPreviewText } from '@/components/preview/core/PreviewText'
import styles from '@/components/preview/core/preview-core.module.css'
import type {
  PreviewBlockComponentProps,
  PreviewBlockModule,
} from '@/components/preview/core/types'

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const sections = Array.isArray(block.promoBannerSections)
    ? block.promoBannerSections
    : Array.isArray(block.layout)
      ? block.layout
      : []

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Promo Banner"
      path={context.path}
      slug="promo-banner"
    >
      <div aria-label="Promo banner layout" className={styles.promoBannerStage}>
        <div className={styles.promoBannerContent}>
          <div className={styles.promoBannerHeader}>
            <span className={styles.promoBannerKicker}>{renderPreviewText('Campaign offer')}</span>
            <span className={styles.promoBannerCount}>
              {renderPreviewText(
                sections.length
                  ? `${sections.length} section${sections.length === 1 ? '' : 's'}`
                  : 'Empty',
              )}
            </span>
          </div>
          {sections.length ? (
            <PreviewBlockList
              blocks={sections}
              context={{
                ...context,
                path: [...context.path, 'promoBannerSections'],
                chrome: 'embedded',
              }}
              emptyMessage="No promo banner layout configured."
              registry={context.registry}
            />
          ) : (
            <div className={styles.emptyState}>No promo banner sections configured.</div>
          )}
        </div>
      </div>
    </PreviewBlockFrame>
  )
}

export const promoBannerPreviewModule: PreviewBlockModule = {
  slug: 'promo-banner',
  label: 'Promo Banner',
  category: 'Campaign',
  status: 'specific',
  Component,
}
