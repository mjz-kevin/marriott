import React from 'react'

import { PreviewBlockList } from '@/components/preview/core/PreviewBlockList'
import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import styles from '@/components/preview/core/preview-core.module.css'
import type {
  PreviewBlockComponentProps,
  PreviewBlockModule,
} from '@/components/preview/core/types'

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const footerSections = Array.isArray(block.footerSections)
    ? block.footerSections
    : Array.isArray(block.layout)
      ? block.layout
      : []

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Footer"
      path={context.path}
      slug="footer"
    >
      {footerSections.length ? (
        <div aria-label="Footer layout" className={styles.footerPreview}>
          <PreviewBlockList
            blocks={footerSections}
            context={{ ...context, path: [...context.path, 'footerSections'], chrome: 'embedded' }}
            registry={context.registry}
          />
        </div>
      ) : (
        <div className={styles.emptyState}>No footer layout configured.</div>
      )}
    </PreviewBlockFrame>
  )
}

export const footerPreviewModule: PreviewBlockModule = {
  slug: 'footer',
  label: 'Footer',
  category: 'Common Layout',
  status: 'specific',
  Component,
}
