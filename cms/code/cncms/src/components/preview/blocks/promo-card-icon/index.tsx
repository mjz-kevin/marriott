import React from 'react'

import { resolveMediaURL } from '@/components/preview/core/helpers'
import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import { PreviewImage } from '@/components/preview/core/PreviewImage'
import { renderPreviewText } from '@/components/preview/core/PreviewText'
import styles from '@/components/preview/core/preview-core.module.css'
import type {
  PreviewBlockComponentProps,
  PreviewBlockModule,
} from '@/components/preview/core/types'

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const iconUrl = resolveMediaURL(block.icon)

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Promo Card Icon"
      path={context.path}
      slug="promo-card-icon"
    >
      <span className={styles.promoIconPreview}>
        {iconUrl ? (
          <PreviewImage alt="Promo card icon" src={iconUrl} />
        ) : (
          <span>{renderPreviewText('Icon')}</span>
        )}
      </span>
    </PreviewBlockFrame>
  )
}

export const promoCardIconPreviewModule: PreviewBlockModule = {
  slug: 'promo-card-icon',
  label: 'Promo Card Icon',
  category: 'Campaign',
  status: 'specific',
  Component,
}
