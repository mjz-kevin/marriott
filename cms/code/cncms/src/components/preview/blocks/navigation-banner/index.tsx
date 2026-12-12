/* cspell:ignore ttls */
import React from 'react'

import { extractPlainText, resolveMediaURL } from '@/components/preview/core/helpers'
import { PreviewBlockList } from '@/components/preview/core/PreviewBlockList'
import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import { PreviewImage } from '@/components/preview/core/PreviewImage'
import { renderPreviewText } from '@/components/preview/core/PreviewText'
import styles from '@/components/preview/core/preview-core.module.css'
import type {
  PreviewBlockLike,
  PreviewBlockComponentProps,
  PreviewBlockModule,
} from '@/components/preview/core/types'

const getNavigationItemLabel = (item: PreviewBlockLike): string => {
  if (typeof item.label === 'string' && item.label.trim()) return item.label.trim()

  const elements = Array.isArray(item.navItemElements) ? item.navItemElements : []
  const titleElement = elements.find(
    (element): element is PreviewBlockLike =>
      Boolean(element) &&
      typeof element === 'object' &&
      (element as PreviewBlockLike).blockType === 'nav-itm-ttls',
  )
  const titles = Array.isArray(titleElement?.titles) ? titleElement.titles : []
  const title = titles
    .map((titleBlock) => {
      if (!titleBlock || typeof titleBlock !== 'object') return null
      const block = titleBlock as PreviewBlockLike
      return extractPlainText(block.mainTitle) ?? extractPlainText(block.subTitle)
    })
    .find(Boolean)
  if (title) return title

  const layout = Array.isArray(item.layout) ? item.layout : []
  const ctaButton = layout.find(
    (layoutItem): layoutItem is PreviewBlockLike =>
      Boolean(layoutItem) &&
      typeof layoutItem === 'object' &&
      (layoutItem as PreviewBlockLike).blockType === 'cta-button',
  )

  if (typeof ctaButton?.label === 'string' && ctaButton.label.trim()) {
    return ctaButton.label.trim()
  }

  return 'Navigation item'
}

const getNavigationItemAnchorId = (item: PreviewBlockLike): string | null => {
  if (typeof item.anchorId === 'string' && item.anchorId.trim()) return item.anchorId.trim()
  return null
}

const getNavigationItemUrl = (item: PreviewBlockLike): string | null => {
  if (typeof item.url === 'string' && item.url.trim()) return item.url.trim()

  const elements = Array.isArray(item.navItemElements) ? item.navItemElements : []
  const urlBlock = elements.find(
    (element): element is PreviewBlockLike =>
      Boolean(element) &&
      typeof element === 'object' &&
      (element as PreviewBlockLike).blockType === 'nav-itm-url',
  )
  if (typeof urlBlock?.url === 'string' && urlBlock.url.trim()) return urlBlock.url.trim()

  const layout = Array.isArray(item.layout) ? item.layout : []
  const ctaButton = layout.find(
    (layoutItem): layoutItem is PreviewBlockLike =>
      Boolean(layoutItem) &&
      typeof layoutItem === 'object' &&
      (layoutItem as PreviewBlockLike).blockType === 'cta-button',
  )

  return typeof ctaButton?.url === 'string' && ctaButton.url.trim() ? ctaButton.url.trim() : null
}

const getNavigationItemIconURL = (item: PreviewBlockLike): string | null => {
  const directIconUrl = resolveMediaURL(item.icon)
  if (directIconUrl) return directIconUrl

  const elements = Array.isArray(item.navItemElements) ? item.navItemElements : []
  const iconBlock = elements.find(
    (element): element is PreviewBlockLike =>
      Boolean(element) &&
      typeof element === 'object' &&
      (element as PreviewBlockLike).blockType === 'nav-itm-icn',
  )
  const nestedIconUrl = resolveMediaURL(iconBlock?.icon)
  if (nestedIconUrl) return nestedIconUrl

  const layout = Array.isArray(item.layout) ? item.layout : []
  const ctaButton = layout.find(
    (layoutItem): layoutItem is PreviewBlockLike =>
      Boolean(layoutItem) &&
      typeof layoutItem === 'object' &&
      (layoutItem as PreviewBlockLike).blockType === 'cta-button',
  )

  return resolveMediaURL(ctaButton?.icon)
}

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const title = extractPlainText(block.title) ?? 'Navigation'
  const links = Array.isArray(block.navItems)
    ? block.navItems.filter(
        (link): link is PreviewBlockLike => Boolean(link) && typeof link === 'object',
      )
    : Array.isArray(block.navigationLinks)
      ? block.navigationLinks.filter(
          (link): link is PreviewBlockLike => Boolean(link) && typeof link === 'object',
        )
      : []
  const footer = Array.isArray(block.footer) ? block.footer : []

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Navigation Banner"
      path={context.path}
      slug="navigation-banner"
    >
      <div className={styles.wireframeStack}>
        <h3 className={styles.heading}>{renderPreviewText(title)}</h3>
        {links.length ? (
          <div className={styles.navigationBannerStage}>
            <ul aria-label="Navigation banner links" className={styles.navigationBannerList}>
              {links.map((link, index) => {
                const label = getNavigationItemLabel(link)
                const url = getNavigationItemUrl(link)
                const anchorId = getNavigationItemAnchorId(link)
                const linkHint = url ?? (anchorId ? `#${anchorId}` : null)
                const iconUrl = getNavigationItemIconURL(link)
                const key =
                  typeof link.id === 'string' && link.id.trim()
                    ? link.id
                    : [...context.path, 'navItems', index].join('.')
                const buttonClassName = [
                  styles.navigationBannerButton,
                  index === 0 ? styles.navigationBannerButtonActive : null,
                ]
                  .filter(Boolean)
                  .join(' ')

                return (
                  <li className={styles.navigationBannerItem} key={key}>
                    <span className={styles.navigationBannerTooltipWrap}>
                      <button
                        aria-label={label}
                        className={buttonClassName}
                        title={linkHint ?? undefined}
                        type="button"
                      >
                        <span className={styles.navigationBannerIcon}>
                          {iconUrl ? (
                            <PreviewImage alt={`${label} icon`} src={iconUrl} />
                          ) : (
                            <span
                              aria-label="No icon configured"
                              className={styles.navigationBannerIconPlaceholder}
                              role="img"
                            />
                          )}
                        </span>
                        <span className={styles.navigationBannerLabel}>
                          {renderPreviewText(label)}
                        </span>
                      </button>
                      {linkHint ? (
                        <span className={styles.navigationBannerTooltip}>
                          {renderPreviewText(linkHint)}
                        </span>
                      ) : null}
                    </span>
                  </li>
                )
              })}
            </ul>
          </div>
        ) : (
          <div className={styles.emptyState}>No navigation links configured.</div>
        )}
        {footer.length ? (
          <PreviewBlockList
            blocks={footer}
            context={{ ...context, path: [...context.path, 'footer'], chrome: 'embedded' }}
            emptyMessage="No navigation footer configured."
            registry={context.registry}
          />
        ) : null}
      </div>
    </PreviewBlockFrame>
  )
}

export const navigationBannerPreviewModule: PreviewBlockModule = {
  slug: 'navigation-banner',
  label: 'Navigation Banner',
  category: 'Campaign',
  status: 'specific',
  Component,
}
