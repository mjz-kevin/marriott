import React from 'react'

import { resolveMediaURL } from '@/components/preview/core/helpers'
import { PreviewBlockList } from '@/components/preview/core/PreviewBlockList'
import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import { PreviewImage } from '@/components/preview/core/PreviewImage'
import styles from '@/components/preview/core/preview-core.module.css'
import type {
  PreviewBlockComponentProps,
  PreviewBlockLike,
  PreviewBlockModule,
} from '@/components/preview/core/types'

type PromoCardVariant = 'horizontal' | 'vertical'

const getVariant = (value: unknown): PromoCardVariant =>
  value === 'vertical' ? value : 'horizontal'

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const cardSections = Array.isArray(block.cardSections)
    ? (block.cardSections as PreviewBlockLike[])
    : Array.isArray(block.layout)
      ? (block.layout as PreviewBlockLike[])
      : []
  const variant = getVariant(block.variant)
  const variantLabel = variant === 'vertical' ? 'Vertical' : 'Horizontal'
  const imageBlock =
    cardSections.find(
      (section) => section.blockType === 'prm-crd-img' || section.blockType === 'promo-card-image',
    ) ?? null
  const backgroundImageUrl =
    resolveMediaURL(imageBlock?.image) ?? resolveMediaURL(block.backgroundImage)
  const contentSections = imageBlock
    ? cardSections.filter((section) => section !== imageBlock)
    : cardSections
  const cardClassName = [
    styles.promoCardPreview,
    variant === 'vertical' ? styles.promoCardPreviewVertical : styles.promoCardPreviewHorizontal,
  ].join(' ')

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Promo Card"
      path={context.path}
      slug="promo-card"
    >
      <div aria-label={`${variantLabel} promo card layout`} className={cardClassName}>
        <div className={styles.promoCardMedia}>
          {backgroundImageUrl ? (
            <PreviewImage alt={`${variantLabel} promo card background`} src={backgroundImageUrl} />
          ) : (
            <span>{variantLabel} media</span>
          )}
        </div>
        {contentSections.length ? (
          <div className={styles.promoCardSections}>
            <PreviewBlockList
              blocks={contentSections}
              context={{ ...context, path: [...context.path, 'cardSections'], chrome: 'embedded' }}
              emptyMessage="No promo card layout configured."
              registry={context.registry}
            />
          </div>
        ) : (
          <div className={styles.emptyState}>No promo card layout configured.</div>
        )}
      </div>
    </PreviewBlockFrame>
  )
}

export const promoCardPreviewModule: PreviewBlockModule = {
  slug: 'promo-card',
  label: 'Promo Card',
  category: 'Campaign',
  status: 'specific',
  Component,
}
