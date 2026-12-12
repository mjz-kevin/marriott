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

const styleClassByPreset: Record<string, string | undefined> = {
  coral: styles.miniCardStyleCoral,
  green: styles.miniCardStyleGreen,
  blue: styles.miniCardStyleBlue,
  yellow: styles.miniCardStyleYellow,
}

const getTargetValue = (target: unknown): string | null => {
  if (typeof target === 'string' && target.trim()) return target.trim()
  if (target && typeof target === 'object') {
    const { value } = target as PreviewBlockLike
    return typeof value === 'string' && value.trim() ? value.trim() : null
  }

  return null
}

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const title = typeof block.title === 'string' && block.title.trim() ? block.title : 'Mini card'
  const body = typeof block.body === 'string' && block.body.trim() ? block.body : null
  const iconUrl = resolveMediaURL(block.icon)
  const style = typeof block.style === 'string' ? block.style : 'default'
  const styleClass = styleClassByPreset[style]
  const target = getTargetValue(block.target)

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Mini Card"
      path={context.path}
      slug="mini-card"
    >
      <div className={styles.miniCardStage}>
        <PreviewTooltip target={target}>
          <div
            className={[styles.miniCard, styleClass].filter(Boolean).join(' ')}
            role="group"
            aria-label="Mini card preview"
            title={target ?? undefined}
          >
            <div className={styles.miniCardContent}>
              <h3 className={styles.miniCardTitle}>{renderPreviewText(title)}</h3>
              {body ? <p className={styles.miniCardBody}>{renderPreviewText(body)}</p> : null}
            </div>
            <span className={styles.miniCardIcon} aria-hidden={!iconUrl}>
              {iconUrl ? (
                <PreviewImage src={iconUrl} alt={`${title} icon`} />
              ) : (
                <span className={styles.miniCardIconFallback} />
              )}
            </span>
          </div>
        </PreviewTooltip>
      </div>
    </PreviewBlockFrame>
  )
}

export const miniCardPreviewModule: PreviewBlockModule = {
  slug: 'mini-card',
  label: 'Mini Card',
  category: 'Common Cards',
  status: 'specific',
  Component,
}
