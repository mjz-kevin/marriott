import React from 'react'

import { extractPlainText } from '@/components/preview/core/helpers'
import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import { renderPreviewText } from '@/components/preview/core/PreviewText'
import styles from '@/components/preview/core/preview-core.module.css'
import type {
  PreviewBlockComponentProps,
  PreviewBlockModule,
} from '@/components/preview/core/types'

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const text = extractPlainText(block.text) ?? 'No CTA text configured.'

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="CTA Text"
      path={context.path}
      slug="cta-text"
    >
      <p className={styles.text}>{renderPreviewText(text)}</p>
    </PreviewBlockFrame>
  )
}

export const ctaTextPreviewModule: PreviewBlockModule = {
  slug: 'cta-text',
  label: 'CTA Text',
  category: 'Common Layout',
  status: 'specific',
  Component,
}
