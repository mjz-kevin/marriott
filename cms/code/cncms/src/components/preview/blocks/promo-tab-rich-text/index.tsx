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
  const description = extractPlainText(block.description) ?? 'No tab rich text configured.'

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Promo Tabs Rich Text"
      path={context.path}
      slug="prm-tabs-rtxt"
    >
      <p className={styles.promoTabRichTextPreview}>{renderPreviewText(description)}</p>
    </PreviewBlockFrame>
  )
}

export const promoTabRichTextPreviewModule: PreviewBlockModule = {
  slug: 'prm-tabs-rtxt',
  label: 'Promo Tabs Rich Text',
  category: 'Campaign',
  status: 'specific',
  Component,
}
