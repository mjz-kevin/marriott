import React from 'react'

import { extractPlainText } from '@/components/preview/core/helpers'
import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import { renderPreviewText } from '@/components/preview/core/PreviewText'
import styles from '@/components/preview/core/preview-core.module.css'
import type {
  PreviewBlockComponentProps,
  PreviewBlockModule,
} from '@/components/preview/core/types'

const readText = (value: unknown): string | null => {
  if (typeof value === 'string' && value.trim()) return value.trim()
  return extractPlainText(value)
}

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const heading = readText(block.heading) ?? 'Disclaimer'
  const body = readText(block.body) ?? 'No disclaimer body configured.'
  const display = typeof block.display === 'string' && block.display ? block.display : 'finePrint'
  const collapsible = Boolean(block.collapsible)
  const defaultExpanded = Boolean(block.defaultExpanded)
  const className = [
    styles.disclaimerPreview,
    display === 'callout' ? styles.disclaimerPreviewCallout : null,
    display === 'notice' ? styles.disclaimerPreviewNotice : null,
  ]
    .filter(Boolean)
    .join(' ')

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Disclaimer"
      path={context.path}
      slug="disclaimer"
    >
      <section aria-label={`${heading} disclaimer`} className={className}>
        {collapsible ? (
          <details open={defaultExpanded}>
            <summary>{renderPreviewText(heading)}</summary>
            <p>{renderPreviewText(body)}</p>
          </details>
        ) : (
          <>
            <h3>{renderPreviewText(heading)}</h3>
            <p>{renderPreviewText(body)}</p>
          </>
        )}
      </section>
    </PreviewBlockFrame>
  )
}

export const disclaimerPreviewModule: PreviewBlockModule = {
  slug: 'disclaimer',
  label: 'Disclaimer',
  category: 'Common Layout',
  status: 'specific',
  Component,
}
