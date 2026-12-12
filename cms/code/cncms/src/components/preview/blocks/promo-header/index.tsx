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
  const titleBlocks = Array.isArray(block.titleBlocks)
    ? (block.titleBlocks as PreviewBlockLike[])
    : []
  const titleBlock = titleBlocks.find((item) => item.blockType === 'prm-hdr-ttl')
  const subtitleBlock = titleBlocks.find((item) => item.blockType === 'prm-hdr-sub')
  const titleGroup =
    titleBlock?.titleGroup && typeof titleBlock.titleGroup === 'object'
      ? (titleBlock.titleGroup as PreviewBlockLike)
      : null
  const subtitleGroup =
    subtitleBlock?.subtitleGroup && typeof subtitleBlock.subtitleGroup === 'object'
      ? (subtitleBlock.subtitleGroup as PreviewBlockLike)
      : null
  const title =
    typeof titleGroup?.title === 'string' && titleGroup.title.trim()
      ? titleGroup.title
      : typeof block.title === 'string' && block.title.trim()
        ? block.title
        : 'Promo header'
  const description =
    typeof subtitleGroup?.subtitle === 'string' && subtitleGroup.subtitle.trim()
      ? subtitleGroup.subtitle
      : extractPlainText(block.description)
  const imageUrl = resolveMediaURL(block.backgroundImage)
  const iconUrl = resolveMediaURL(titleGroup?.icon) ?? resolveMediaURL(subtitleGroup?.icon)

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Promo Header"
      path={context.path}
      slug="promo-header"
    >
      <div aria-label="Promo header layout" className={styles.promoHeaderPreview}>
        <div className={styles.promoHeaderMedia}>
          {imageUrl ? (
            <PreviewImage src={imageUrl} alt={title} />
          ) : (
            <span>No background image configured.</span>
          )}
        </div>
        {imageUrl ? <div className={styles.promoHeaderOverlay} /> : null}
        <div className={styles.promoHeaderContent}>
          {iconUrl ? (
            <span className={styles.promoHeaderIcon}>
              <PreviewImage src={iconUrl} alt={`${title} icon`} />
            </span>
          ) : null}
          <h3 className={styles.promoHeaderTitle}>{renderPreviewText(title)}</h3>
          {description ? (
            <p className={styles.promoHeaderDescription}>{renderPreviewText(description)}</p>
          ) : null}
        </div>
      </div>
    </PreviewBlockFrame>
  )
}

export const promoHeaderPreviewModule: PreviewBlockModule = {
  slug: 'promo-header',
  label: 'Promo Header',
  category: 'Campaign',
  status: 'specific',
  Component,
}
