/* cspell:ignore ttls */
import React from 'react'

import { extractPlainText, resolveMediaURL } from '@/components/preview/core/helpers'
import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import { PreviewImage } from '@/components/preview/core/PreviewImage'
import { renderPreviewText } from '@/components/preview/core/PreviewText'
import styles from '@/components/preview/core/preview-core.module.css'
import type {
  PreviewBlockComponentProps,
  PreviewBlockLike,
  PreviewBlockModule,
} from '@/components/preview/core/types'

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const elements = Array.isArray(block.navItemElements)
    ? (block.navItemElements as PreviewBlockLike[])
    : []
  const iconBlock = elements.find((item) => item.blockType === 'nav-itm-icn')
  const titleBlock = elements.find((item) => item.blockType === 'nav-itm-ttls')
  const urlBlock = elements.find((item) => item.blockType === 'nav-itm-url')
  const titles = Array.isArray(titleBlock?.titles) ? (titleBlock.titles as PreviewBlockLike[]) : []
  const mainTitle =
    titles.map((item) => extractPlainText(item.mainTitle)).find(Boolean) ??
    (typeof block.label === 'string' && block.label.trim() ? block.label : null)
  const subTitle = titles.map((item) => extractPlainText(item.subTitle)).find(Boolean)
  const label =
    typeof mainTitle === 'string' && mainTitle.trim() ? mainTitle.trim() : 'Navigation item'
  const url =
    typeof urlBlock?.url === 'string' && urlBlock.url.trim()
      ? urlBlock.url.trim()
      : typeof block.url === 'string' && block.url.trim()
        ? block.url
        : null
  const anchorId =
    typeof block.anchorId === 'string' && block.anchorId.trim() ? block.anchorId.trim() : null
  const linkHint = url ?? (anchorId ? `#${anchorId}` : null)
  const iconUrl = resolveMediaURL(iconBlock?.icon) ?? resolveMediaURL(block.icon)

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Navigation Item"
      path={context.path}
      slug="navigation-item"
    >
      <div className={styles.pageNavigationStage}>
        <ul aria-label="Page navigation items" className={styles.pageNavigationList}>
          <li className={styles.pageNavigationItem}>
            <span className={styles.pageNavigationTooltipWrap}>
              <button
                aria-label={label}
                className={`${styles.pageNavigationButton} ${styles.pageNavigationButtonActive}`}
                title={linkHint ?? undefined}
                type="button"
              >
                <span className={styles.pageNavigationIcon}>
                  {iconUrl ? (
                    <PreviewImage alt={`${label} icon`} src={iconUrl} />
                  ) : (
                    <span
                      aria-label="No icon configured"
                      className={styles.pageNavigationIconPlaceholder}
                      role="img"
                    />
                  )}
                </span>
                <span className={styles.pageNavigationLabel}>{renderPreviewText(label)}</span>
                {subTitle ? (
                  <span className={styles.pageNavigationLabel}>{renderPreviewText(subTitle)}</span>
                ) : null}
              </button>
              {linkHint ? (
                <span className={styles.pageNavigationTooltip}>{renderPreviewText(linkHint)}</span>
              ) : null}
            </span>
          </li>
        </ul>
      </div>
    </PreviewBlockFrame>
  )
}

export const navigationItemPreviewModule: PreviewBlockModule = {
  slug: 'navigation-item',
  label: 'Navigation Item',
  category: 'Campaign',
  status: 'specific',
  Component,
}
