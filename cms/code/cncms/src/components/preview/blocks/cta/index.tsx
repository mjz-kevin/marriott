import React from 'react'

import { PreviewBlockList } from '@/components/preview/core/PreviewBlockList'
import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import styles from '@/components/preview/core/preview-core.module.css'
import type {
  PreviewBlockComponentProps,
  PreviewBlockModule,
} from '@/components/preview/core/types'

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const ctaBlocks = Array.isArray(block.ctaBlocks)
    ? block.ctaBlocks
    : Array.isArray(block.layout)
      ? block.layout
      : []

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="CTA"
      path={context.path}
      slug="cta"
    >
      {ctaBlocks.length ? (
        <PreviewBlockList
          blocks={ctaBlocks}
          context={{ ...context, path: [...context.path, 'ctaBlocks'], chrome: 'embedded' }}
          registry={context.registry}
        />
      ) : (
        <div className={styles.emptyState}>No CTA content configured.</div>
      )}
    </PreviewBlockFrame>
  )
}

export const ctaPreviewModule: PreviewBlockModule = {
  slug: 'cta',
  label: 'CTA',
  category: 'Common Layout',
  status: 'specific',
  Component,
}
