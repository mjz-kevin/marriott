import React from 'react'

import { resolveMediaURL } from '@/components/preview/core/helpers'
import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import { PreviewImage } from '@/components/preview/core/PreviewImage'
import { renderPreviewText } from '@/components/preview/core/PreviewText'
import styles from '@/components/preview/core/preview-core.module.css'
import { CarouselPreviewClient } from '@/components/preview/share-component/CarouselPreviewClient'
import type {
  PreviewBlockComponentProps,
  PreviewBlockLike,
  PreviewBlockModule,
} from '@/components/preview/core/types'

const variantLabels: Record<string, string> = {
  default: 'Default',
  centered: 'Centered',
  withCountdown: 'With Countdown',
}

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const headline =
    typeof block.headline === 'string' && block.headline.trim() ? block.headline : 'Untitled hero'
  const subHeadline =
    typeof block.subHeadline === 'string' && block.subHeadline.trim() ? block.subHeadline : null
  const variant = typeof block.variant === 'string' && block.variant ? block.variant : 'default'
  const images = Array.isArray(block.images) ? block.images : []
  const imageUrls = images
    .map((item) =>
      item && typeof item === 'object' ? resolveMediaURL((item as PreviewBlockLike).image) : null,
    )
    .filter((url): url is string => Boolean(url))
  const variantLabel = variantLabels[variant] ?? variant
  const isCentered = variant === 'centered'
  const stateKey = `hero:${context.path.join('.')}`
  const slides = imageUrls.length ? imageUrls : [null]
  const renderedSlides = slides.map((imageUrl, index) => (
    <div key={`${imageUrl ?? 'empty'}-${index}`} className={styles.heroPreview}>
      <div className={styles.heroBannerImage}>
        {imageUrl ? (
          <PreviewImage src={imageUrl} alt={`${headline} slide ${index + 1}`} />
        ) : (
          <span>No hero image configured.</span>
        )}
      </div>
      <div className={styles.heroBannerOverlay} />
      <div
        className={[
          styles.heroPreviewContent,
          isCentered ? styles.heroPreviewContentCentered : null,
        ]
          .filter(Boolean)
          .join(' ')}
      >
        <div className={styles.heroPreviewBadgeRow}>
          <span className={styles.heroPreviewBadge}>{renderPreviewText(variantLabel)}</span>
          {imageUrls.length ? (
            <span className={styles.heroPreviewBadge}>
              {imageUrls.length} image{imageUrls.length === 1 ? '' : 's'}
            </span>
          ) : null}
        </div>
        <h3 className={styles.heroBannerTitle}>{renderPreviewText(headline)}</h3>
        {subHeadline ? (
          <p className={styles.heroBannerBody}>{renderPreviewText(subHeadline)}</p>
        ) : null}
      </div>
    </div>
  ))

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Hero"
      path={context.path}
      slug="hero"
    >
      {renderedSlides.length > 1 ? (
        <CarouselPreviewClient stateKey={stateKey}>{renderedSlides}</CarouselPreviewClient>
      ) : (
        renderedSlides[0]
      )}
    </PreviewBlockFrame>
  )
}

export const heroPreviewModule: PreviewBlockModule = {
  slug: 'hero',
  label: 'Hero',
  category: 'Common Layout',
  status: 'specific',
  Component,
}
