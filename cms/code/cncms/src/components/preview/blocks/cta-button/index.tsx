import React from 'react'

import { resolveMediaURL } from '@/components/preview/core/helpers'
import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import styles from '@/components/preview/core/preview-core.module.css'
import type {
  PreviewBlockComponentProps,
  PreviewBlockModule,
} from '@/components/preview/core/types'
import { CtaButtonPreview } from '@/components/preview/share-component/CtaButtonPreview'

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const label =
    typeof block.ctaText === 'string' && block.ctaText.trim()
      ? block.ctaText.trim()
      : typeof block.label === 'string' && block.label.trim()
        ? block.label.trim()
        : null
  const url = typeof block.url === 'string' && block.url.trim() ? block.url : null
  const iconUrl = resolveMediaURL(block.icon)

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="CTA Button"
      path={context.path}
      slug="cta-button"
    >
      <div className={styles.ctaButtonPreviewStage}>
        <CtaButtonPreview iconUrl={iconUrl} label={label} target={url} />
      </div>
    </PreviewBlockFrame>
  )
}

export const ctaButtonPreviewModule: PreviewBlockModule = {
  slug: 'cta-button',
  label: 'CTA Button',
  category: 'Common Layout',
  status: 'specific',
  Component,
}
