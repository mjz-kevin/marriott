import React from 'react'

import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import { renderPreviewText } from '@/components/preview/core/PreviewText'
import styles from '@/components/preview/core/preview-core.module.css'
import { PreviewTooltip } from '@/components/preview/share-component/PreviewTooltip'
import type {
  PreviewBlockComponentProps,
  PreviewBlockLike,
  PreviewBlockModule,
} from '@/components/preview/core/types'

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const subtitle =
    typeof block.title === 'string' && block.title.trim()
      ? block.title.trim()
      : typeof block.subtitle === 'string' && block.subtitle.trim()
        ? block.subtitle.trim()
        : null
  const cta = block.cta && typeof block.cta === 'object' ? (block.cta as PreviewBlockLike) : null
  const ctaText = typeof cta?.text === 'string' && cta.text.trim() ? cta.text.trim() : null
  const ctaTarget = typeof cta?.target === 'string' && cta.target.trim() ? cta.target.trim() : null

  if (!subtitle) return null

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Sub-section Header"
      path={context.path}
      slug="sub-section-header"
    >
      <div aria-label="Sub-section header preview" className={styles.subSectionHeader} role="group">
        <h3 className={styles.subSectionHeaderTitle}>{renderPreviewText(subtitle)}</h3>
        {ctaText ? (
          <PreviewTooltip className={styles.subSectionHeaderTooltipWrap} target={ctaTarget}>
            <button
              className={styles.subSectionHeaderCta}
              title={ctaTarget ?? undefined}
              type="button"
            >
              <span>{renderPreviewText(ctaText)}</span>
              <span aria-hidden="true" className={styles.subSectionHeaderCtaIcon}>
                →
              </span>
            </button>
          </PreviewTooltip>
        ) : null}
      </div>
    </PreviewBlockFrame>
  )
}

export const subSectionHeaderPreviewModule: PreviewBlockModule = {
  slug: 'sub-section-header',
  label: 'Sub-section Header',
  category: 'Common Sections',
  status: 'specific',
  Component,
}
