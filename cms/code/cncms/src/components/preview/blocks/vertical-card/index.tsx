import React from 'react'

import { resolveMediaURL } from '@/components/preview/core/helpers'
import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import { PreviewImage } from '@/components/preview/core/PreviewImage'
import { renderPreviewText } from '@/components/preview/core/PreviewText'
import styles from '@/components/preview/core/preview-core.module.css'
import { PreviewTooltip } from '@/components/preview/share-component/PreviewTooltip'
import type {
  PreviewBlockComponentProps,
  PreviewBlockLike,
  PreviewBlockModule,
} from '@/components/preview/core/types'

const getText = (value: unknown): string | null =>
  typeof value === 'string' && value.trim() ? value.trim() : null

const getTagLabel = (tag: PreviewBlockLike): string | null => {
  if (tag.blockType === 'regular-tag') return getText(tag.text)
  if (tag.blockType === 'points-per-night-tag' && typeof tag.pointsPerNight === 'number') {
    return `${tag.pointsPerNight} pts/night`
  }
  if (tag.blockType === 'auction-qualifier-tag' && typeof tag.entryPoints === 'number') {
    return `${tag.entryPoints} entry points`
  }

  return null
}

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const title =
    typeof block.title === 'string' && block.title.trim() ? block.title : 'Vertical card'
  const overline =
    typeof block.overline === 'string' && block.overline.trim() ? block.overline : null
  const imageUrl = resolveMediaURL(block.image)
  const tags = Array.isArray(block.tags) ? block.tags : Array.isArray(block.tag) ? block.tag : []
  const visibleTags = tags
    .filter((tag): tag is PreviewBlockLike => Boolean(tag) && typeof tag === 'object')
    .map((tag) => ({
      iconUrl: resolveMediaURL(tag.icon),
      label: getTagLabel(tag),
    }))
    .filter((tag) => tag.label || tag.iconUrl)
    .slice(0, 3)
  const target =
    typeof block.target === 'string' && block.target.trim() ? block.target.trim() : null

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Vertical Card"
      path={context.path}
      slug="vertical-card"
    >
      <div className={styles.verticalCardStage}>
        <PreviewTooltip target={target}>
          <div
            className={styles.verticalCard}
            role="group"
            aria-label="Vertical card preview"
            title={target ?? undefined}
          >
            <div className={styles.verticalCardMedia}>
              {imageUrl ? (
                <PreviewImage src={imageUrl} alt={title} />
              ) : (
                <span>No vertical card image configured.</span>
              )}
              {visibleTags.length ? (
                <div className={styles.verticalCardTags}>
                  {visibleTags.map((tag, index) => (
                    <span key={`${tag.label ?? 'tag'}-${index}`} className={styles.verticalCardTag}>
                      {tag.iconUrl ? (
                        <span className={styles.verticalCardTagIcon}>
                          <PreviewImage alt="" src={tag.iconUrl} />
                        </span>
                      ) : null}
                      {tag.label ? <span>{renderPreviewText(tag.label)}</span> : null}
                    </span>
                  ))}
                </div>
              ) : null}
            </div>
            <div className={styles.verticalCardContent}>
              {overline ? (
                <p className={styles.verticalCardOverline}>{renderPreviewText(overline)}</p>
              ) : null}
              <h3 className={styles.verticalCardTitle}>{renderPreviewText(title)}</h3>
            </div>
          </div>
        </PreviewTooltip>
      </div>
    </PreviewBlockFrame>
  )
}

export const verticalCardPreviewModule: PreviewBlockModule = {
  slug: 'vertical-card',
  label: 'Vertical Card',
  category: 'Common Cards',
  status: 'specific',
  Component,
}
