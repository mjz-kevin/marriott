import React from 'react'

import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import { renderPreviewText } from '@/components/preview/core/PreviewText'
import styles from '@/components/preview/core/preview-core.module.css'
import type {
  PreviewBlockComponentProps,
  PreviewBlockModule,
} from '@/components/preview/core/types'

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const name = typeof block.name === 'string' && block.name.trim() ? block.name : 'Navigation item'
  const target = typeof block.targetId === 'string' && block.targetId.trim() ? block.targetId : null
  const url = typeof block.url === 'string' && block.url.trim() ? block.url : null
  const destination = url ?? (target ? `#${target}` : null)

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Campaign Page Navigation Item"
      path={context.path}
      slug="campaign-pageNavigation-item"
    >
      <div className={styles.pageNavigationStage}>
        <ul aria-label="Page navigation items" className={styles.pageNavigationList}>
          <li className={styles.pageNavigationItem}>
            <span className={styles.pageNavigationTooltipWrap}>
              <button
                aria-label={name}
                className={`${styles.pageNavigationButton} ${styles.pageNavigationButtonActive}`}
                title={destination ?? undefined}
                type="button"
              >
                <span className={styles.pageNavigationLabel}>{renderPreviewText(name)}</span>
              </button>
              {destination ? (
                <span className={styles.pageNavigationTooltip}>
                  {renderPreviewText(destination)}
                </span>
              ) : null}
            </span>
          </li>
        </ul>
      </div>
    </PreviewBlockFrame>
  )
}

export const campaignPageNavigationItemPreviewModule: PreviewBlockModule = {
  slug: 'campaign-pageNavigation-item',
  label: 'Campaign Page Navigation Item',
  category: 'Common Items',
  status: 'specific',
  Component,
}
