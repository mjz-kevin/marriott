import React from 'react'

import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import { renderPreviewText } from '@/components/preview/core/PreviewText'
import styles from '@/components/preview/core/preview-core.module.css'
import { CtaButtonPreview } from '@/components/preview/share-component/CtaButtonPreview'
import type {
  PreviewBlockComponentProps,
  PreviewBlockLike,
  PreviewBlockModule,
} from '@/components/preview/core/types'

const readText = (value: unknown): string | null =>
  typeof value === 'string' && value.trim() ? value.trim() : null

const getCtaLabel = (cta: PreviewBlockLike, fallback: string): string =>
  readText(cta.text) ?? readText(cta.label) ?? readText(cta.ctaText) ?? fallback

const getCtaTarget = (cta: PreviewBlockLike): string | null =>
  readText(cta.target) ?? readText(cta.url)

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const ctas = Array.isArray(block.ctas) ? (block.ctas as PreviewBlockLike[]) : []

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="CTA Group"
      path={context.path}
      slug="cta-group"
    >
      {ctas.length ? (
        <div aria-label="CTA group layout" className={styles.ctaGroupPreview}>
          {ctas.map((cta, index) => {
            const label = getCtaLabel(cta, `CTA ${index + 1}`)
            const target = getCtaTarget(cta)
            const key = typeof cta.id === 'string' && cta.id.trim() ? cta.id : index

            return (
              <div key={key} className={styles.ctaGroupItem}>
                <CtaButtonPreview label={label} target={target} />
                {cta.disabled ? (
                  <span className={styles.ctaGroupDisabled}>{renderPreviewText('Disabled')}</span>
                ) : null}
              </div>
            )
          })}
        </div>
      ) : (
        <div className={styles.emptyState}>No CTA entries configured.</div>
      )}
    </PreviewBlockFrame>
  )
}

export const ctaGroupPreviewModule: PreviewBlockModule = {
  slug: 'cta-group',
  label: 'CTA Group',
  category: 'Common Layout',
  status: 'specific',
  Component,
}
