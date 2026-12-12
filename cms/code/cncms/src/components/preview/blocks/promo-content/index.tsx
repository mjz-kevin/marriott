import React from 'react'

import { PreviewBlockList } from '@/components/preview/core/PreviewBlockList'
import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import { resolveMediaURL } from '@/components/preview/core/helpers'
import { PreviewImage } from '@/components/preview/core/PreviewImage'
import styles from '@/components/preview/core/preview-core.module.css'
import { CarouselPreviewClient } from '@/components/preview/share-component/CarouselPreviewClient'
import type {
  PreviewBlockComponentProps,
  PreviewBlockLike,
  PreviewBlockModule,
  PreviewRenderContext,
} from '@/components/preview/core/types'

type PromoContentLayoutType = 'carousel' | 'grid'

const getLayoutType = (value: unknown): PromoContentLayoutType =>
  value === 'grid' || value === 'carousel' ? value : 'carousel'

const renderLayoutBlock = (
  item: PreviewBlockLike,
  index: number,
  context: PreviewRenderContext,
): React.ReactNode => (
  <PreviewBlockList
    key={item.id ?? index}
    blocks={[item]}
    context={{
      ...context,
      path: [...context.path, 'promoContentSections', index],
      chrome: 'embedded',
    }}
    emptyMessage="No promo content blocks configured."
    registry={context.registry}
  />
)

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const sections = Array.isArray(block.promoContentSections)
    ? (block.promoContentSections as PreviewBlockLike[])
    : Array.isArray(block.layout)
      ? (block.layout as PreviewBlockLike[])
      : []
  const ctaGroup = Array.isArray(block.ctaGroup) ? (block.ctaGroup as PreviewBlockLike[]) : []
  const layoutType = getLayoutType(block.layoutType)
  const stateKey = `promo-content:${context.path.join('.')}`
  const layoutBlocks = sections.map((item, index) => renderLayoutBlock(item, index, context))
  const backgroundImageUrl = resolveMediaURL(block.backgroundImage)
  const layoutLabel =
    layoutType === 'grid' ? 'Grid promo content layout' : 'Carousel promo content layout'

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Promo Content"
      path={context.path}
      slug="promo-content"
    >
      <div aria-label={layoutLabel} className={styles.promoContentStage}>
        {backgroundImageUrl ? (
          <div className={styles.promoContentBackground}>
            <PreviewImage alt="Promo content background" src={backgroundImageUrl} />
          </div>
        ) : null}
        <div className={styles.promoContentInner}>
          <div className={styles.promoContentHeader}>
            <span className={styles.promoContentKicker}>
              {layoutType === 'grid' ? 'Grid' : 'Carousel'}
            </span>
            <span className={styles.promoContentSlots}>
              {sections.length} item{sections.length === 1 ? '' : 's'}
            </span>
          </div>
          {ctaGroup.length ? (
            <PreviewBlockList
              blocks={ctaGroup}
              context={{ ...context, path: [...context.path, 'ctaGroup'], chrome: 'embedded' }}
              emptyMessage="No CTA group configured."
              registry={context.registry}
            />
          ) : null}
          {layoutBlocks.length && layoutType === 'carousel' ? (
            <CarouselPreviewClient stateKey={stateKey}>{layoutBlocks}</CarouselPreviewClient>
          ) : null}
          {layoutBlocks.length && layoutType === 'grid' ? (
            <div className={styles.promoContentGrid}>{layoutBlocks}</div>
          ) : (
            !layoutBlocks.length && (
              <div className={styles.emptyState}>No promo content blocks configured.</div>
            )
          )}
        </div>
      </div>
    </PreviewBlockFrame>
  )
}

export const promoContentPreviewModule: PreviewBlockModule = {
  slug: 'promo-content',
  label: 'Promo Content',
  category: 'Campaign',
  status: 'specific',
  Component,
}
