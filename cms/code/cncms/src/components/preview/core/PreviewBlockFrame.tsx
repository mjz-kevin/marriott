import React from 'react'

import { renderPreviewText } from './PreviewText'
import styles from './preview-core.module.css'
import { resolvePreviewBlockLabel } from './previewLabels'
import type { PreviewChrome, PreviewLabel } from './types'

type Props = {
  label: PreviewLabel
  slug: string
  blockName?: string | null
  chrome: PreviewChrome
  path: Array<string | number>
  locale?: string | null
  children: React.ReactNode
}

/**
 * Shared chrome for a single CMS block preview.
 *
 * Block modules should render their content inside this frame so editors always see the
 * same label, runtime slug, and data path. The `chrome` prop lets nested renderers switch
 * from full top-level cards to compact or embedded frames without each block reimplementing
 * that layout decision.
 */
export const PreviewBlockFrame: React.FC<Props> = ({
  label,
  slug,
  blockName,
  chrome,
  path,
  locale,
  children,
}) => {
  const resolvedLabel = resolvePreviewBlockLabel({ fallback: label, locale, slug })
  const displayName = typeof blockName === 'string' && blockName.trim() ? blockName.trim() : null
  const frameClassName =
    chrome === 'embedded'
      ? `${styles.blockFrame} ${styles.blockFrameEmbedded}`
      : chrome === 'compact'
        ? `${styles.blockFrame} ${styles.blockFrameCompact}`
        : styles.blockFrame

  return (
    <section className={frameClassName}>
      {chrome === 'embedded' ? null : (
        <header className={styles.blockHeader}>
          <div>
            <span className={styles.blockTitle}>{renderPreviewText(resolvedLabel)}</span>
            {displayName ? (
              <span className={styles.blockName}>{renderPreviewText(displayName)}</span>
            ) : (
              <span className={styles.blockSlug}> / {renderPreviewText(slug)}</span>
            )}
          </div>
          <span className={styles.blockPath}>{renderPreviewText(path.map(String).join('.'))}</span>
        </header>
      )}
      <div className={chrome === 'embedded' ? styles.blockBodyEmbedded : styles.blockBody}>
        {children}
      </div>
    </section>
  )
}
