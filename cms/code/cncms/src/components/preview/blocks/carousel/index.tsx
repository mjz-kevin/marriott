import React from 'react'

import { PreviewBlockList } from '@/components/preview/core/PreviewBlockList'
import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import styles from '@/components/preview/core/preview-core.module.css'
import type {
  PreviewBlockComponentProps,
  PreviewBlockModule,
} from '@/components/preview/core/types'
import { CarouselPreviewClient } from '@/components/preview/share-component/CarouselPreviewClient'

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const items = Array.isArray(block.items) ? block.items : []
  const stateKey = `carousel:${context.path.join('.')}`
  const slides = items.map((item, index) => (
    <PreviewBlockList
      key={index}
      blocks={[item]}
      context={{
        ...context,
        path: [...context.path, 'items', index],
        chrome: 'embedded',
      }}
      emptyMessage="No slides configured."
      registry={context.registry}
    />
  ))

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Carousel"
      path={context.path}
      slug="carousel"
    >
      <div className={styles.wireframeStack}>
        {slides.length ? (
          <CarouselPreviewClient stateKey={stateKey}>{slides}</CarouselPreviewClient>
        ) : null}
        {!slides.length ? <p className={styles.text}>No slides configured.</p> : null}
      </div>
    </PreviewBlockFrame>
  )
}

export const carouselPreviewModule: PreviewBlockModule = {
  slug: 'carousel',
  label: 'Carousel',
  category: 'Common Containers',
  status: 'specific',
  Component,
}
