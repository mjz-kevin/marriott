import React from 'react'

import { resolveMediaURL } from '@/components/preview/core/helpers'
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
  const titleGroup =
    block.titleGroup && typeof block.titleGroup === 'object'
      ? (block.titleGroup as PreviewBlockLike)
      : null
  const title =
    typeof titleGroup?.title === 'string' && titleGroup.title.trim()
      ? titleGroup.title.trim()
      : 'Promo header title'
  const iconUrl = resolveMediaURL(titleGroup?.icon)

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Promo Header Title"
      path={context.path}
      slug="prm-hdr-ttl"
    >
      <div className={styles.promoHeaderTitleBlockPreview}>
        {iconUrl ? (
          <span className={styles.promoHeaderBlockIcon}>
            <PreviewImage alt={`${title} icon`} src={iconUrl} />
          </span>
        ) : null}
        <strong>{renderPreviewText(title)}</strong>
      </div>
    </PreviewBlockFrame>
  )
}

export const promoHeaderTitlePreviewModule: PreviewBlockModule = {
  slug: 'prm-hdr-ttl',
  label: 'Promo Header Title',
  category: 'Campaign',
  status: 'specific',
  Component,
}
