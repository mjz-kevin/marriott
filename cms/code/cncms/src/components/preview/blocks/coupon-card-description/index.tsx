import React from 'react'

import { extractPlainText } from '@/components/preview/core/helpers'
import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import { renderPreviewText } from '@/components/preview/core/PreviewText'
import styles from '@/components/preview/core/preview-core.module.css'
import type {
  PreviewBlockComponentProps,
  PreviewBlockModule,
} from '@/components/preview/core/types'

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const description = extractPlainText(block.description) ?? 'No coupon description configured.'

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Coupon Card Description"
      path={context.path}
      slug="cpn-crd-desc"
    >
      <p className={styles.couponDescriptionPreview}>{renderPreviewText(description)}</p>
    </PreviewBlockFrame>
  )
}

export const couponCardDescriptionPreviewModule: PreviewBlockModule = {
  slug: 'cpn-crd-desc',
  label: 'Coupon Card Description',
  category: 'Campaign',
  status: 'specific',
  Component,
}
