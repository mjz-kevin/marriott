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
  const label = extractPlainText(block.label) ?? 'Coupon label'

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Coupon Card Label"
      path={context.path}
      slug="cpn-crd-lbl"
    >
      <span className={styles.couponLabelPreview}>{renderPreviewText(label)}</span>
    </PreviewBlockFrame>
  )
}

export const couponCardLabelPreviewModule: PreviewBlockModule = {
  slug: 'cpn-crd-lbl',
  label: 'Coupon Card Label',
  category: 'Campaign',
  status: 'specific',
  Component,
}
