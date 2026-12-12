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
  const subtitleGroup =
    block.subtitleGroup && typeof block.subtitleGroup === 'object'
      ? (block.subtitleGroup as PreviewBlockLike)
      : null
  const subtitle =
    typeof subtitleGroup?.subtitle === 'string' && subtitleGroup.subtitle.trim()
      ? subtitleGroup.subtitle.trim()
      : 'Promo header subtitle'
  const iconUrl = resolveMediaURL(subtitleGroup?.icon)

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Promo Header Subtitle"
      path={context.path}
      slug="prm-hdr-sub"
    >
      <div className={styles.promoHeaderSubtitleBlockPreview}>
        {iconUrl ? (
          <span className={styles.promoHeaderBlockIcon}>
            <PreviewImage alt={`${subtitle} icon`} src={iconUrl} />
          </span>
        ) : null}
        <span>{renderPreviewText(subtitle)}</span>
      </div>
    </PreviewBlockFrame>
  )
}

export const promoHeaderSubtitlePreviewModule: PreviewBlockModule = {
  slug: 'prm-hdr-sub',
  label: 'Promo Header Subtitle',
  category: 'Campaign',
  status: 'specific',
  Component,
}
