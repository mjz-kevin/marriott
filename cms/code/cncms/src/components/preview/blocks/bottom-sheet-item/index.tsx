import React from 'react'

import { resolveMediaURL } from '@/components/preview/core/helpers'
import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import { PreviewImage } from '@/components/preview/core/PreviewImage'
import { renderPreviewText } from '@/components/preview/core/PreviewText'
import styles from '@/components/preview/core/preview-core.module.css'
import { PreviewTooltip } from '@/components/preview/share-component/PreviewTooltip'
import type {
  PreviewBlockComponentProps,
  PreviewBlockLike,
  PreviewBlockModule,
} from '@/components/preview/core/types'

const getCtaTarget = (cta: PreviewBlockLike | null): string | null =>
  typeof cta?.target === 'string' && cta.target.trim() ? cta.target.trim() : null

const getPreviewText = (value: unknown): string | null => {
  if (typeof value === 'string') return value.trim() || null
  if (typeof value === 'number' || typeof value === 'boolean') return String(value)
  return null
}

const renderBodyValue = (value: unknown, keyPrefix: string): React.ReactNode => {
  const text = getPreviewText(value)

  if (text) return <p className={styles.bottomSheetItemBodyText}>{renderPreviewText(text)}</p>

  if (Array.isArray(value)) {
    const items = value.map(getPreviewText).filter((item): item is string => item !== null)

    return items.length ? (
      <ul className={styles.bottomSheetItemBodyList}>
        {items.map((item, index) => (
          <li key={`${keyPrefix}-${index}`}>{renderPreviewText(item)}</li>
        ))}
      </ul>
    ) : null
  }

  return null
}

const renderBody = (body: unknown): React.ReactNode => {
  const directContent = renderBodyValue(body, 'body')
  if (directContent) return directContent

  if (!body || typeof body !== 'object' || Array.isArray(body)) return null

  const bodyRecord = body as PreviewBlockLike
  const description = renderBodyValue(bodyRecord.description, 'description')
  const content = renderBodyValue(bodyRecord.content, 'content')
  const steps = renderBodyValue(bodyRecord.steps, 'steps')
  const items = renderBodyValue(bodyRecord.items, 'items')

  return description || content || steps || items ? (
    <>
      {description}
      {content}
      {steps}
      {items}
    </>
  ) : null
}

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const title =
    typeof block.title === 'string' && block.title.trim() ? block.title : 'Untitled item'
  const iconUrl = resolveMediaURL(block.icon)
  const cta = block.cta && typeof block.cta === 'object' ? (block.cta as PreviewBlockLike) : null
  const ctaTarget = getCtaTarget(cta)
  const body = renderBody(block.body)
  const pathIndex = context.path.at(-1)
  const defaultOpen = pathIndex === 0

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Bottom Sheet Item"
      path={context.path}
      slug="bottom-sheet-item"
    >
      <div className={`${styles.optionCardStage} ${styles.bottomSheetItemOptionCardStage}`}>
        <PreviewTooltip target={ctaTarget}>
          <details
            className={styles.bottomSheetItemDetails}
            open={defaultOpen}
            role="group"
            aria-label="Bottom sheet item preview"
          >
            <summary className={styles.bottomSheetItemSummary}>
              <span className={styles.bottomSheetItemSummaryIcon} aria-hidden={!iconUrl}>
                {iconUrl ? (
                  <PreviewImage src={iconUrl} alt={`${title} icon`} />
                ) : (
                  <span className={styles.bottomSheetItemIconFallback} aria-hidden="true" />
                )}
              </span>
              <span className={styles.bottomSheetItemSummaryTitle}>{renderPreviewText(title)}</span>
              <span className={styles.bottomSheetItemToggle} aria-hidden="true">
                <span className={styles.bottomSheetItemToggleClosed}>+</span>
                <span className={styles.bottomSheetItemToggleOpen}>−</span>
              </span>
            </summary>
            {body ? <div className={styles.bottomSheetItemBody}>{body}</div> : null}
          </details>
        </PreviewTooltip>
      </div>
    </PreviewBlockFrame>
  )
}

export const bottomSheetItemPreviewModule: PreviewBlockModule = {
  slug: 'bottom-sheet-item',
  label: 'Bottom Sheet Item',
  category: 'Common Items',
  status: 'specific',
  Component,
}
