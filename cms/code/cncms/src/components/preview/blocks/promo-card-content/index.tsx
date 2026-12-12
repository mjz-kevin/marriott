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
  const title =
    typeof block.title === 'string' && block.title.trim() ? block.title : 'Promo card content'
  const description = extractPlainText(block.description)

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Promo Card Content"
      path={context.path}
      slug="promo-card-content"
    >
      <div className={styles.wireframeStack}>
        <h3 className={styles.heading}>{renderPreviewText(title)}</h3>
        {description ? <p className={styles.text}>{renderPreviewText(description)}</p> : null}
      </div>
    </PreviewBlockFrame>
  )
}

export const promoCardContentPreviewModule: PreviewBlockModule = {
  slug: 'promo-card-content',
  label: 'Promo Card Content',
  category: 'Campaign',
  status: 'specific',
  Component,
}
