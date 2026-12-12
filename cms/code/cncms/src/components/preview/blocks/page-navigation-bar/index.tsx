import React from 'react'

import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import { renderPreviewText } from '@/components/preview/core/PreviewText'
import styles from '@/components/preview/core/preview-core.module.css'
import type {
  PreviewBlockLike,
  PreviewBlockComponentProps,
  PreviewBlockModule,
} from '@/components/preview/core/types'

const getItemLabel = (item: PreviewBlockLike): string =>
  typeof item.name === 'string' && item.name.trim() ? item.name.trim() : 'Navigation item'

const getItemTarget = (item: PreviewBlockLike): string | null => {
  const url = typeof item.url === 'string' && item.url.trim() ? item.url.trim() : null
  if (url) return url

  const targetId =
    typeof item.targetId === 'string' && item.targetId.trim() ? item.targetId.trim() : null
  return targetId ? `#${targetId}` : null
}

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const items = Array.isArray(block.items)
    ? block.items.filter(
        (item): item is PreviewBlockLike => Boolean(item) && typeof item === 'object',
      )
    : []

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Page Navigation Bar"
      path={context.path}
      slug="page-navigation-bar"
    >
      <div className={styles.wireframeStack}>
        {!items.length ? <p className={styles.text}>No navigation items.</p> : null}
        {items.length ? (
          <div className={styles.pageNavigationStage}>
            <ul aria-label="Page navigation items" className={styles.pageNavigationList}>
              {items.map((item, index) => {
                const label = getItemLabel(item)
                const target = getItemTarget(item)
                const key =
                  typeof item.id === 'string' && item.id.trim()
                    ? item.id
                    : [...context.path, 'items', index].join('.')
                const buttonClassName = [
                  styles.pageNavigationButton,
                  index === 0 ? styles.pageNavigationButtonActive : null,
                ]
                  .filter(Boolean)
                  .join(' ')

                return (
                  <li className={styles.pageNavigationItem} key={key}>
                    <span className={styles.pageNavigationTooltipWrap}>
                      <button
                        aria-label={label}
                        className={buttonClassName}
                        title={target ?? undefined}
                        type="button"
                      >
                        <span className={styles.pageNavigationLabel}>
                          {renderPreviewText(label)}
                        </span>
                      </button>
                      {target ? (
                        <span className={styles.pageNavigationTooltip}>
                          {renderPreviewText(target)}
                        </span>
                      ) : null}
                    </span>
                  </li>
                )
              })}
            </ul>
          </div>
        ) : null}
      </div>
    </PreviewBlockFrame>
  )
}

export const pageNavigationBarPreviewModule: PreviewBlockModule = {
  slug: 'page-navigation-bar',
  label: 'Page Navigation Bar',
  category: 'Common Containers',
  status: 'specific',
  Component,
}
