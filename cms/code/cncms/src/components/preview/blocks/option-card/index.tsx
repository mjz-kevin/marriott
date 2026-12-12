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

const getTargetValue = (target: unknown): string | null => {
  if (typeof target === 'string' && target.trim()) return target.trim()
  if (target && typeof target === 'object') {
    const { value } = target as PreviewBlockLike
    return typeof value === 'string' && value.trim() ? value.trim() : null
  }

  return null
}

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const title =
    typeof block.title === 'string' && block.title.trim()
      ? block.title
      : typeof block.label === 'string' && block.label.trim()
        ? block.label
        : 'Option'
  const iconUrl = resolveMediaURL(block.icon)
  const target = getTargetValue(block.target)

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Option Card"
      path={context.path}
      slug="option-card"
    >
      <div className={styles.optionCardStage}>
        <PreviewTooltip target={target}>
          <div
            className={styles.optionCard}
            role="group"
            aria-label="Option card preview"
            title={target ?? undefined}
          >
            <span className={styles.optionCardIcon} aria-hidden={!iconUrl}>
              {iconUrl ? (
                <PreviewImage src={iconUrl} alt={`${title} icon`} />
              ) : (
                <span className={styles.optionCardIconFallback} aria-hidden="true" />
              )}
            </span>
            <span className={styles.optionCardTitle}>{renderPreviewText(title)}</span>
            <span className={styles.optionCardChevron} aria-hidden="true">
              &rsaquo;
            </span>
          </div>
        </PreviewTooltip>
      </div>
    </PreviewBlockFrame>
  )
}

export const optionCardPreviewModule: PreviewBlockModule = {
  slug: 'option-card',
  label: 'Option Card',
  category: 'Common Cards',
  status: 'specific',
  Component,
}
