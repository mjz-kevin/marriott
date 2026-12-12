import React from 'react'

import { extractPlainText, resolveMediaURL } from '@/components/preview/core/helpers'
import { PreviewBlockList } from '@/components/preview/core/PreviewBlockList'
import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import { PreviewImage } from '@/components/preview/core/PreviewImage'
import { renderPreviewText } from '@/components/preview/core/PreviewText'
import styles from '@/components/preview/core/preview-core.module.css'
import { CtaButtonPreview } from '@/components/preview/share-component/CtaButtonPreview'
import type {
  PreviewBlockComponentProps,
  PreviewBlockLike,
  PreviewBlockModule,
} from '@/components/preview/core/types'

const readRichText = (value: unknown): string | null => {
  const text = extractPlainText(value)
  return text?.trim() ? text : null
}

type BenefitTagPlacement = 'topLeft' | 'topRight' | 'bottomLeft' | 'bottomRight'

const readText = (value: unknown): string | null =>
  typeof value === 'string' && value.trim() ? value.trim() : null

const readTagPlacement = (value: unknown): BenefitTagPlacement => {
  if (
    value === 'topLeft' ||
    value === 'topRight' ||
    value === 'bottomLeft' ||
    value === 'bottomRight'
  ) {
    return value
  }

  return 'topRight'
}

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const header =
    block.header && typeof block.header === 'object' ? (block.header as PreviewBlockLike) : null
  const body =
    block.body && typeof block.body === 'object' ? (block.body as PreviewBlockLike) : null

  const eyebrow = readRichText(header?.eyebrow)
  const title = readRichText(header?.title) ?? 'Benefit card'
  const subtitle = readRichText(header?.subtitle)
  const tag = readRichText(block.tag)
  const tagPlacement = readTagPlacement(block.tagPlacement)
  const bodyContent = readRichText(body?.content)
  const bodySections = Array.isArray(body?.bodySections) ? body.bodySections : []
  const cta = body?.cta && typeof body.cta === 'object' ? (body.cta as PreviewBlockLike) : null
  const ctaLabel = readText(cta?.text) ?? readText(cta?.label) ?? readText(cta?.ctaText)
  const ctaTarget = readText(cta?.target) ?? readText(cta?.url)
  const collapsible = Boolean(body?.collapsible)
  const iconBlock = bodySections.find((section) => section.blockType === 'bnft-crd-icon') ?? null
  const iconUrl = resolveMediaURL(iconBlock?.icon)
  const bodyContentSections = iconBlock
    ? bodySections.filter((section) => section !== iconBlock)
    : bodySections
  const cardClassName = [
    styles.benefitCardPreview,
    tag && (tagPlacement === 'topLeft' || tagPlacement === 'topRight')
      ? styles.benefitCardPreviewTopTag
      : null,
    tag && (tagPlacement === 'bottomLeft' || tagPlacement === 'bottomRight')
      ? styles.benefitCardPreviewBottomTag
      : null,
  ]
    .filter(Boolean)
    .join(' ')
  const tagClassName = [
    styles.benefitCardTag,
    tagPlacement === 'topLeft' ? styles.benefitCardTagTopLeft : null,
    tagPlacement === 'bottomLeft' ? styles.benefitCardTagBottomLeft : null,
    tagPlacement === 'bottomRight' ? styles.benefitCardTagBottomRight : null,
    tagPlacement === 'topRight' ? styles.benefitCardTagTopRight : null,
  ]
    .filter(Boolean)
    .join(' ')
  const bodyPreview = (
    <>
      {iconUrl ? (
        <span className={styles.benefitCardIcon}>
          <PreviewImage alt="Benefit card icon" src={iconUrl} />
        </span>
      ) : null}
      {bodyContent ? (
        <p className={styles.benefitCardBody}>{renderPreviewText(bodyContent)}</p>
      ) : null}
      {bodyContentSections.length ? (
        <PreviewBlockList
          blocks={bodyContentSections}
          context={{
            ...context,
            path: [...context.path, 'body', 'bodySections'],
            chrome: 'embedded',
          }}
          registry={context.registry}
        />
      ) : null}
      {ctaLabel || ctaTarget ? (
        <div className={styles.benefitCardActions}>
          <CtaButtonPreview label={ctaLabel} target={ctaTarget} />
        </div>
      ) : null}
    </>
  )

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Benefit Card"
      path={context.path}
      slug="benefit-card"
    >
      <div aria-label="Benefit card layout" className={cardClassName}>
        {tag ? <span className={tagClassName}>{renderPreviewText(tag)}</span> : null}
        {eyebrow ? (
          <span className={styles.benefitCardEyebrow}>{renderPreviewText(eyebrow)}</span>
        ) : null}
        <h3 className={styles.benefitCardTitle}>{renderPreviewText(title)}</h3>
        {subtitle ? (
          <p className={styles.benefitCardSubtitle}>{renderPreviewText(subtitle)}</p>
        ) : null}
        {collapsible ? (
          <details className={styles.benefitCardDetails} open={Boolean(body?.defaultExpanded)}>
            <summary>{renderPreviewText('Details')}</summary>
            {bodyPreview}
          </details>
        ) : (
          bodyPreview
        )}
      </div>
    </PreviewBlockFrame>
  )
}

export const benefitCardPreviewModule: PreviewBlockModule = {
  slug: 'benefit-card',
  label: 'Benefit Card',
  category: 'Campaign',
  status: 'specific',
  Component,
}
