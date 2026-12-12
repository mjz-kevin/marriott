import React from 'react'

import { extractPlainText } from '@/components/preview/core/helpers'
import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import { PreviewBlockList } from '@/components/preview/core/PreviewBlockList'
import { renderPreviewText } from '@/components/preview/core/PreviewText'
import styles from '@/components/preview/core/preview-core.module.css'
import { CtaButtonPreview } from '@/components/preview/share-component/CtaButtonPreview'
import type {
  PreviewBlockComponentProps,
  PreviewBlockLike,
  PreviewBlockModule,
} from '@/components/preview/core/types'

const readString = (value: unknown): string | null =>
  typeof value === 'string' && value.trim() ? value.trim() : null

const findBlock = (blocks: PreviewBlockLike[], blockType: string): PreviewBlockLike | null =>
  blocks.find((block) => block.blockType === blockType) ?? null

const getCtaLabel = (cta: PreviewBlockLike, fallback: string): string =>
  readString(cta.text) ?? readString(cta.label) ?? readString(cta.ctaText) ?? fallback

const getCtaTarget = (cta: PreviewBlockLike): string | null =>
  readString(cta.target) ?? readString(cta.url)

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const content = Array.isArray(block.couponCardContent)
    ? (block.couponCardContent as PreviewBlockLike[])
    : []
  const amountBlock = findBlock(content, 'cpn-crd-amt')
  const labelBlock = findBlock(content, 'cpn-crd-lbl')
  const descriptionBlock = findBlock(content, 'cpn-crd-desc')
  const amount = readString(amountBlock?.amount)
  const currency = readString(amountBlock?.currency)
  const label = extractPlainText(labelBlock?.label) ?? readString(labelBlock?.label)
  const description =
    extractPlainText(descriptionBlock?.description) ??
    readString(descriptionBlock?.description) ??
    extractPlainText(amountBlock?.description) ??
    readString(amountBlock?.description)
  const code = readString(block.code)
  const cta = Array.isArray(block.cta) ? (block.cta as PreviewBlockLike[]) : []
  const ctaGroup = cta.find((item) => item.blockType === 'cta-group')
  const ctaButtons = Array.isArray(ctaGroup?.ctas) ? (ctaGroup.ctas as PreviewBlockLike[]) : []

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Coupon Card"
      path={context.path}
      slug="coupon-card"
    >
      <div aria-label="Coupon card layout" className={styles.couponCardPreview}>
        <div className={styles.couponCardBody}>
          {label ? (
            <span className={styles.couponCardLabel}>{renderPreviewText(label)}</span>
          ) : null}
          <div className={styles.couponCardAmount}>
            {renderPreviewText([currency, amount].filter(Boolean).join(' ') || 'No amount')}
          </div>
          {description ? (
            <p className={styles.couponCardDescription}>{renderPreviewText(description)}</p>
          ) : null}
          {code ? <code className={styles.couponCardCode}>{renderPreviewText(code)}</code> : null}
          {ctaButtons.length ? (
            <div className={styles.couponCardActions}>
              {ctaButtons.map((ctaButton, index) => {
                const buttonLabel = getCtaLabel(ctaButton, `CTA ${index + 1}`)
                const target = getCtaTarget(ctaButton)
                const key =
                  typeof ctaButton.id === 'string' && ctaButton.id.trim() ? ctaButton.id : index

                return <CtaButtonPreview key={key} label={buttonLabel} target={target} />
              })}
            </div>
          ) : cta.length ? (
            <PreviewBlockList
              blocks={cta}
              context={{ ...context, path: [...context.path, 'cta'], chrome: 'embedded' }}
              emptyMessage="No coupon CTA configured."
              registry={context.registry}
            />
          ) : null}
        </div>
      </div>
    </PreviewBlockFrame>
  )
}

export const couponCardPreviewModule: PreviewBlockModule = {
  slug: 'coupon-card',
  label: 'Coupon Card',
  category: 'Campaign',
  status: 'specific',
  Component,
}
