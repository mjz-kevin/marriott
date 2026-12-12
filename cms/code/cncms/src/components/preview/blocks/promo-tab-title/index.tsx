import React from 'react'

import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import { renderPreviewText } from '@/components/preview/core/PreviewText'
import styles from '@/components/preview/core/preview-core.module.css'
import type {
  PreviewBlockComponentProps,
  PreviewBlockModule,
} from '@/components/preview/core/types'

const readText = (value: unknown): string | null =>
  typeof value === 'string' && value.trim() ? value.trim() : null

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const title = readText(block.title) ?? 'Tab title'
  const subtitle = readText(block.subtitle)

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Promo Tab Titles"
      path={context.path}
      slug="tab-cnt-ttls"
    >
      <div className={styles.promoTabTitlePreview}>
        <h3>{renderPreviewText(title)}</h3>
        {subtitle ? <p>{renderPreviewText(subtitle)}</p> : null}
      </div>
    </PreviewBlockFrame>
  )
}

export const promoTabTitlePreviewModule: PreviewBlockModule = {
  slug: 'tab-cnt-ttls',
  label: 'Promo Tab Titles',
  category: 'Campaign',
  status: 'specific',
  Component,
}
