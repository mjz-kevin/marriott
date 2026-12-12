import React from 'react'

import { PreviewImage } from '@/components/preview/core/PreviewImage'
import { renderPreviewText } from '@/components/preview/core/PreviewText'
import styles from '@/components/preview/core/preview-core.module.css'
import { PreviewTooltip } from '@/components/preview/share-component/PreviewTooltip'

type CtaButtonPreviewProps = {
  iconUrl?: string | null
  label?: string | null
  target?: string | null
}

export const CtaButtonPreview: React.FC<CtaButtonPreviewProps> = ({ iconUrl, label, target }) => {
  const trimmedLabel = typeof label === 'string' && label.trim() ? label.trim() : null
  const trimmedTarget = typeof target === 'string' && target.trim() ? target.trim() : null
  const buttonLabel = trimmedLabel ?? 'CTA button'
  const buttonClassName = [
    styles.ctaButtonPreview,
    iconUrl && trimmedLabel ? styles.ctaButtonPreviewIconText : null,
    iconUrl && !trimmedLabel ? styles.ctaButtonPreviewIconOnly : null,
    !iconUrl ? styles.ctaButtonPreviewTextOnly : null,
  ]
    .filter(Boolean)
    .join(' ')

  return (
    <PreviewTooltip className={styles.ctaButtonTooltipWrap} target={trimmedTarget}>
      <button className={buttonClassName} title={trimmedTarget ?? undefined} type="button">
        {iconUrl ? (
          <span className={styles.ctaButtonPreviewIcon}>
            <PreviewImage alt={trimmedLabel ? `${trimmedLabel} icon` : 'CTA icon'} src={iconUrl} />
          </span>
        ) : null}
        {trimmedLabel ? (
          <span className={styles.ctaButtonPreviewLabel}>{renderPreviewText(trimmedLabel)}</span>
        ) : null}
        {!trimmedLabel && !iconUrl ? (
          <span className={styles.ctaButtonPreviewLabel}>{renderPreviewText(buttonLabel)}</span>
        ) : null}
      </button>
    </PreviewTooltip>
  )
}
