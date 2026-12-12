import React from 'react'

import { resolveMediaURL } from '@/components/preview/core/helpers'
import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import { PreviewImage } from '@/components/preview/core/PreviewImage'
import { renderPreviewText } from '@/components/preview/core/PreviewText'
import styles from '@/components/preview/core/preview-core.module.css'
import type {
  PreviewBlockComponentProps,
  PreviewBlockModule,
} from '@/components/preview/core/types'

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const iconUrl = resolveMediaURL(block.icon)
  const label =
    typeof block.entryPoints === 'number'
      ? `${block.entryPoints} entry points`
      : 'Auction qualifier'

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Auction Qualifier Tag"
      path={context.path}
      slug="auction-qualifier-tag"
    >
      <span className={`${styles.heroBannerTag} ${styles.previewTagLightBackground}`}>
        {iconUrl ? (
          <span className={styles.heroBannerTagIcon}>
            <PreviewImage alt="" src={iconUrl} />
          </span>
        ) : (
          <span
            aria-label="No icon configured"
            className={`${styles.heroBannerTagIcon} ${styles.heroBannerTagIconPlaceholder}`}
            role="img"
          />
        )}
        <span>{renderPreviewText(label)}</span>
      </span>
    </PreviewBlockFrame>
  )
}

export const auctionQualifierTagPreviewModule: PreviewBlockModule = {
  slug: 'auction-qualifier-tag',
  label: 'Auction Qualifier Tag',
  category: 'Common Tags',
  status: 'specific',
  Component,
}
