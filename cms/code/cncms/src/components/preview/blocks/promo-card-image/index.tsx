import React from 'react'

import { resolveMediaURL } from '@/components/preview/core/helpers'
import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import { PreviewImage } from '@/components/preview/core/PreviewImage'
import styles from '@/components/preview/core/preview-core.module.css'
import type {
  PreviewBlockComponentProps,
  PreviewBlockModule,
} from '@/components/preview/core/types'

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const imageUrl = resolveMediaURL(block.image)

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Promo Card Image"
      path={context.path}
      slug="promo-card-image"
    >
      <div className={styles.imageSlot}>
        {imageUrl ? (
          <PreviewImage src={imageUrl} alt="Promo card" />
        ) : (
          <span>No promo card image configured.</span>
        )}
      </div>
    </PreviewBlockFrame>
  )
}

export const promoCardImagePreviewModule: PreviewBlockModule = {
  slug: 'promo-card-image',
  label: 'Promo Card Image',
  category: 'Campaign',
  status: 'specific',
  Component,
}
