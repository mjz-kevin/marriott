import React from 'react'

import { renderPreviewText } from '@/components/preview/core/PreviewText'
import styles from '@/components/preview/core/preview-core.module.css'

type PreviewTooltipProps = {
  children: React.ReactNode
  className?: string
  target?: string | null
}

export const PreviewTooltip: React.FC<PreviewTooltipProps> = ({ children, className, target }) => {
  const trimmedTarget = typeof target === 'string' && target.trim() ? target.trim() : null
  const wrapperClassName = [styles.previewTooltipWrap, className].filter(Boolean).join(' ')

  return (
    <span className={wrapperClassName}>
      {children}
      {trimmedTarget ? (
        <span className={styles.previewTooltip}>{renderPreviewText(trimmedTarget)}</span>
      ) : null}
    </span>
  )
}
