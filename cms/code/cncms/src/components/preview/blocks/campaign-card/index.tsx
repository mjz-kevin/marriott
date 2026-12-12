import React from 'react'

import { resolveMediaURL } from '@/components/preview/core/helpers'
import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import { PreviewImage } from '@/components/preview/core/PreviewImage'
import { renderPreviewText } from '@/components/preview/core/PreviewText'
import styles from '@/components/preview/core/preview-core.module.css'
import type {
  PreviewBlockLike,
  PreviewBlockComponentProps,
  PreviewBlockModule,
} from '@/components/preview/core/types'

const getCtaLabel = (cta: PreviewBlockLike): string | null =>
  typeof cta.text === 'string' && cta.text.trim() ? cta.text.trim() : null

const getCtaTarget = (cta: PreviewBlockLike): string | null =>
  typeof cta.target === 'string' && cta.target.trim() ? cta.target.trim() : null

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const title =
    typeof block.title === 'string' && block.title.trim() ? block.title : 'Campaign card'
  const tagLabel =
    typeof block.blockName === 'string' && block.blockName.trim() ? block.blockName.trim() : null
  const subtitle =
    typeof block.subtitle === 'string' && block.subtitle.trim() ? block.subtitle : null
  const description =
    typeof block.description === 'string' && block.description.trim() ? block.description : null
  const iconUrl = resolveMediaURL(block.icon)
  const imageUrl = resolveMediaURL(block.image)
  const imageLayout = block.imageLayout === 'background' ? 'background' : 'center'
  const descriptionLayout = block.descriptionLayout === 'outer' ? 'outer' : 'inner'
  const cardClassName = [
    styles.campaignCard,
    imageLayout === 'background' ? styles.campaignCardImageCover : styles.campaignCardImageCenter,
  ].join(' ')
  const ctas = Array.isArray(block.ctas)
    ? block.ctas.filter((cta): cta is PreviewBlockLike => Boolean(cta) && typeof cta === 'object')
    : []

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Campaign Card"
      path={context.path}
      slug="campaign-card"
    >
      <>
        <div aria-label="Campaign card preview" className={cardClassName} role="group">
          <div className={styles.campaignCardContent}>
            <div className={styles.campaignCardHeader}>
              {tagLabel || iconUrl ? (
                <span className={styles.campaignCardTagIcon}>
                  {iconUrl ? <PreviewImage alt={`${title} icon`} src={iconUrl} /> : null}
                </span>
              ) : null}
              <h3 className={styles.campaignCardTitle}>{renderPreviewText(title)}</h3>
            </div>
            {subtitle ? (
              <span className={styles.campaignCardSubtitle}>{renderPreviewText(subtitle)}</span>
            ) : null}
            <div className={styles.campaignCardImage}>
              {imageUrl ? (
                <PreviewImage src={imageUrl} alt={title} />
              ) : (
                <span>No card image configured.</span>
              )}
            </div>
            {ctas.length ? (
              <div className={styles.campaignCardActions}>
                {ctas.map((cta, index) => {
                  const label = getCtaLabel(cta)
                  const target = getCtaTarget(cta)
                  const key =
                    typeof cta.id === 'string' && cta.id.trim()
                      ? cta.id
                      : [...context.path, 'ctas', index].join('.')
                  const buttonClassName = [
                    styles.campaignCardCta,
                    styles.campaignCardCtaOutline,
                  ].join(' ')

                  return label ? (
                    <span className={styles.campaignCardTooltipWrap} key={key}>
                      <button className={buttonClassName} title={target ?? undefined} type="button">
                        {renderPreviewText(label)}
                      </button>
                      {target ? (
                        <span className={styles.campaignCardTooltip}>
                          {renderPreviewText(target)}
                        </span>
                      ) : null}
                    </span>
                  ) : null
                })}
              </div>
            ) : null}
            {description && descriptionLayout === 'inner' ? (
              <p className={styles.campaignCardDescription}>{renderPreviewText(description)}</p>
            ) : null}
          </div>
        </div>
        {description && descriptionLayout === 'outer' ? (
          <p className={`${styles.campaignCardDescription} ${styles.campaignCardDescriptionOuter}`}>
            {renderPreviewText(description)}
          </p>
        ) : null}
      </>
    </PreviewBlockFrame>
  )
}

export const campaignCardPreviewModule: PreviewBlockModule = {
  slug: 'campaign-card',
  label: 'Campaign Card',
  category: 'Common Cards',
  status: 'specific',
  Component,
}
