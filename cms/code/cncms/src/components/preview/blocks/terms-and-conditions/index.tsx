import React from 'react'

import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import { renderPreviewText } from '@/components/preview/core/PreviewText'
import styles from '@/components/preview/core/preview-core.module.css'
import { PreviewTooltip } from '@/components/preview/share-component/PreviewTooltip'
import type {
  PreviewBlockComponentProps,
  PreviewBlockModule,
} from '@/components/preview/core/types'

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const title =
    typeof block.title === 'string' && block.title.trim() ? block.title : 'Terms and conditions'
  const target = typeof block.target === 'string' && block.target.trim() ? block.target : null

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Terms And Conditions"
      path={context.path}
      slug="terms-and-conditions"
    >
      <div className={`${styles.optionCardStage} ${styles.termsAndConditionsOptionCardStage}`}>
        <PreviewTooltip target={target}>
          <div className={styles.optionCard} role="group" aria-label="Terms and conditions preview">
            <span className={styles.optionCardIcon} aria-hidden="true">
              <span className={styles.optionCardIconFallback} aria-hidden="true" />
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

export const termsAndConditionsPreviewModule: PreviewBlockModule = {
  slug: 'terms-and-conditions',
  label: 'Terms And Conditions',
  category: 'Common Sections',
  status: 'specific',
  Component,
}
