import React from 'react'

import { resolveMediaURL } from '@/components/preview/core/helpers'
import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import { PreviewImage } from '@/components/preview/core/PreviewImage'
import { renderPreviewText } from '@/components/preview/core/PreviewText'
import styles from '@/components/preview/core/preview-core.module.css'
import { PreviewTooltip } from '@/components/preview/share-component/PreviewTooltip'
import type {
  PreviewBlockLike,
  PreviewBlockComponentProps,
  PreviewBlockModule,
} from '@/components/preview/core/types'

const getCtaLabel = (cta: PreviewBlockLike): string | null =>
  typeof cta.text === 'string' && cta.text.trim() ? cta.text.trim() : null

const getCtaTarget = (cta: PreviewBlockLike): string | null =>
  typeof cta.target === 'string' && cta.target.trim() ? cta.target.trim() : null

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
    typeof block.title === 'string' && block.title.trim() ? block.title.trim() : 'Promotion card'
  const overline =
    typeof block.overline === 'string' && block.overline.trim() ? block.overline.trim() : null
  const body = typeof block.body === 'string' && block.body.trim() ? block.body.trim() : null
  const loyaltyStripText =
    block.loyaltyStripInd === true && typeof block.loyaltyStripText === 'string'
      ? block.loyaltyStripText.trim()
      : null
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
  const ctas = Array.isArray(block.ctas)
    ? block.ctas.filter((cta): cta is PreviewBlockLike => Boolean(cta) && typeof cta === 'object')
    : []
  const cardClassName = [
    styles.promotionCard,
    loyaltyStripText ? styles.promotionCardWithLoyaltyStrip : null,
  ]
    .filter(Boolean)
    .join(' ')

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Promotion Card"
      path={context.path}
      slug="promotion-card"
    >
      <div aria-label="Promotion card preview" className={cardClassName} role="group">
        <div className={styles.promotionCardImage}>
          {imageUrl ? (
            <PreviewImage src={imageUrl} alt={title} />
          ) : (
            <span>No promotion image configured.</span>
          )}
        </div>
        <div className={styles.promotionCardOverlay} />
        <div className={styles.promotionCardContent}>
          {visibleTags.length ? (
            <div className={styles.promotionCardTags}>
              {visibleTags.map((tag, index) => (
                <span key={`${tag.label ?? 'tag'}-${index}`} className={styles.promotionCardTag}>
                  {tag.iconUrl ? (
                    <span className={styles.promotionCardTagIcon}>
                      <PreviewImage alt="" src={tag.iconUrl} />
                    </span>
                  ) : null}
                  {tag.label ? <span>{renderPreviewText(tag.label)}</span> : null}
                </span>
              ))}
            </div>
          ) : null}
          <div className={styles.promotionCardBottomContent}>
            {overline ? (
              <p className={styles.promotionCardSubtitle}>{renderPreviewText(overline)}</p>
            ) : null}
            <h3 className={styles.promotionCardTitle}>{renderPreviewText(title)}</h3>
            {body ? <p className={styles.promotionCardBody}>{renderPreviewText(body)}</p> : null}
            {ctas.length ? (
              <div className={styles.promotionCardActions}>
                {ctas.map((cta, index) => {
                  const label = getCtaLabel(cta)
                  const target = getCtaTarget(cta)
                  const key =
                    typeof cta.id === 'string' && cta.id.trim()
                      ? cta.id
                      : [...context.path, 'ctas', index].join('.')
                  const buttonClassName = [
                    styles.promotionCardCta,
                    styles.promotionCardCtaOutline,
                  ].join(' ')

                  return label ? (
                    <PreviewTooltip className={styles.previewTooltipWrap} key={key} target={target}>
                      <button
                        aria-label={label}
                        className={buttonClassName}
                        title={target ?? undefined}
                        type="button"
                      >
                        {renderPreviewText(label)}
                      </button>
                    </PreviewTooltip>
                  ) : null
                })}
              </div>
            ) : null}
          </div>
        </div>
        {loyaltyStripText ? (
          <div className={styles.promotionCardLoyaltyStrip}>
            {renderPreviewText(loyaltyStripText)}
          </div>
        ) : null}
      </div>
    </PreviewBlockFrame>
  )
}

export const promotionCardPreviewModule: PreviewBlockModule = {
  slug: 'promotion-card',
  label: 'Promotion Card',
  category: 'Common Cards',
  status: 'specific',
  Component,
}
