import React from 'react'

import { extractPlainText } from '@/components/preview/core/helpers'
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
  const amount = readText(block.amount) ?? 'Amount'
  const currency = readText(block.currency)
  const description = extractPlainText(block.description)

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Coupon Card Amount"
      path={context.path}
      slug="cpn-crd-amt"
    >
      <div className={styles.couponAmountPreview}>
        <strong>{renderPreviewText([currency, amount].filter(Boolean).join(' '))}</strong>
        {description ? <span>{renderPreviewText(description)}</span> : null}
      </div>
    </PreviewBlockFrame>
  )
}

export const couponCardAmountPreviewModule: PreviewBlockModule = {
  slug: 'cpn-crd-amt',
  label: 'Coupon Card Amount',
  category: 'Campaign',
  status: 'specific',
  Component,
}
