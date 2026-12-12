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

const getCtaText = (cta: PreviewBlockLike): string | null =>
  typeof cta.text === 'string' && cta.text.trim() ? cta.text.trim() : null

const getCtaTarget = (cta: PreviewBlockLike): string | null =>
  typeof cta.target === 'string' && cta.target.trim() ? cta.target.trim() : null

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const title = typeof block.title === 'string' && block.title.trim() ? block.title : 'Cobrand card'
  const body = typeof block.body === 'string' && block.body.trim() ? block.body : null
  const imageUrl = resolveMediaURL(block.image)
  const cta = block.cta && typeof block.cta === 'object' ? (block.cta as PreviewBlockLike) : null
  const ctaText = cta ? getCtaText(cta) : null
  const ctaTarget = cta ? getCtaTarget(cta) : null

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Cobrand Card"
      path={context.path}
      slug="cobrand-card"
    >
      <div className={styles.cobrandCardStage}>
        <div className={styles.cobrandCard} role="group" aria-label="Cobrand card preview">
          <div className={styles.cobrandCardImage}>
            {imageUrl ? (
              <PreviewImage src={imageUrl} alt={`${title} card art`} />
            ) : (
              <span className={styles.cobrandCardImageFallback}>No image configured</span>
            )}
          </div>
          <div className={styles.cobrandCardContent}>
            <h3 className={styles.cobrandCardTitle}>{renderPreviewText(title)}</h3>
            {body ? <p className={styles.cobrandCardBody}>{renderPreviewText(body)}</p> : null}
            {ctaText ? (
              <PreviewTooltip target={ctaTarget}>
                <button
                  className={styles.cobrandCardCta}
                  title={ctaTarget ?? undefined}
                  type="button"
                >
                  {renderPreviewText(ctaText)}
                </button>
              </PreviewTooltip>
            ) : null}
          </div>
        </div>
      </div>
    </PreviewBlockFrame>
  )
}

export const cobrandCardPreviewModule: PreviewBlockModule = {
  slug: 'cobrand-card',
  label: 'Cobrand Card',
  category: 'Common Cards',
  status: 'specific',
  Component,
}
