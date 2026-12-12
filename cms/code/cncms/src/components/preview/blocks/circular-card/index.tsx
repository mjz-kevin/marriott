import React from 'react'

import { resolveMediaURL } from '@/components/preview/core/helpers'
import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import { PreviewImage } from '@/components/preview/core/PreviewImage'
import { renderPreviewText } from '@/components/preview/core/PreviewText'
import styles from '@/components/preview/core/preview-core.module.css'
import { PreviewTooltip } from '@/components/preview/share-component/PreviewTooltip'
import type {
  PreviewBlockComponentProps,
  PreviewBlockModule,
} from '@/components/preview/core/types'

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const title =
    typeof block.title === 'string' && block.title.trim() ? block.title : 'Circular card'
  const overline =
    typeof block.overline === 'string' && block.overline.trim() ? block.overline : null
  const imageUrl = resolveMediaURL(block.image)
  const iconUrl = resolveMediaURL(block.icon)
  const target =
    typeof block.target === 'string' && block.target.trim() ? block.target.trim() : null

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Circular Card"
      path={context.path}
      slug="circular-card"
    >
      <PreviewTooltip target={target}>
        <div
          className={styles.circularCard}
          role="group"
          aria-label="Circular card preview"
          title={target ?? undefined}
        >
          <div className={styles.circularCardMedia}>
            {imageUrl ? (
              <PreviewImage src={imageUrl} alt={title} />
            ) : iconUrl ? (
              <PreviewImage src={iconUrl} alt={`${title} icon`} />
            ) : (
              <span
                className={styles.circularCardIconFallback}
                role="img"
                aria-label={`${title} icon placeholder`}
              />
            )}
          </div>
          <div className={styles.circularCardContent}>
            <h3 className={styles.circularCardTitle}>{renderPreviewText(title)}</h3>
            {overline ? (
              <p className={styles.circularCardOverline}>{renderPreviewText(overline)}</p>
            ) : null}
          </div>
        </div>
      </PreviewTooltip>
    </PreviewBlockFrame>
  )
}

export const circularCardPreviewModule: PreviewBlockModule = {
  slug: 'circular-card',
  label: 'Circular Card',
  category: 'Common Cards',
  status: 'specific',
  Component,
}
