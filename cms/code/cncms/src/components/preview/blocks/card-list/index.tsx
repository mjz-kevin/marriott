import React from 'react'

import { PreviewBlockList } from '@/components/preview/core/PreviewBlockList'
import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import styles from '@/components/preview/core/preview-core.module.css'
import { CarouselPreviewClient } from '@/components/preview/share-component/CarouselPreviewClient'
import type {
  PreviewBlockComponentProps,
  PreviewBlockModule,
} from '@/components/preview/core/types'

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const items = Array.isArray(block.items) ? block.items : []
  const stateKey = `card-list:${context.path.join('.')}`
  const slides = items.map((item, index) => (
    <PreviewBlockList
      key={index}
      blocks={[item]}
      context={{
        ...context,
        path: [...context.path, 'items', index],
        chrome: 'embedded',
      }}
      emptyMessage="No cards configured."
      registry={context.registry}
    />
  ))

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Card List"
      path={context.path}
      slug="card-list"
    >
      <div className={styles.cardListCarousel}>
        {slides.length ? (
          <CarouselPreviewClient stateKey={stateKey}>{slides}</CarouselPreviewClient>
        ) : (
          <p className={styles.text}>No cards configured.</p>
        )}
      </div>
    </PreviewBlockFrame>
  )
}

export const cardListPreviewModule: PreviewBlockModule = {
  slug: 'card-list',
  label: 'Card List',
  category: 'Common Containers',
  status: 'specific',
  Component,
}
