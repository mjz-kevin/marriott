import React from 'react'

import { summarizeBlockFields } from './helpers'
import { PreviewBlockFrame } from './PreviewBlockFrame'
import { renderPreviewText } from './PreviewText'
import styles from './preview-core.module.css'
import type { PreviewBlockComponentProps, PreviewBlockLike } from './types'

/**
 * Fallback renderer for registered blocks that do not yet have a custom wireframe.
 *
 * This keeps every known block visible in preview from day one. Instead of failing or hiding
 * content, it summarizes configured scalar fields, relationships, media references, rich text,
 * and nested block counts so editors can still verify what data is present.
 */
export const GenericBlockPreview: React.FC<PreviewBlockComponentProps<PreviewBlockLike>> = ({
  block,
  context,
}) => {
  const meta = context.registry[block.blockType ?? '']
  const rows = summarizeBlockFields(block)

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label={meta?.label ?? 'Generic block'}
      path={context.path}
      slug={block.blockType ?? 'unknown'}
    >
      {rows.length ? (
        <div className={styles.fieldList}>
          {rows.map((row) => (
            <div key={row.label} className={styles.fieldRow}>
              <span className={styles.fieldLabel}>{renderPreviewText(row.label)}</span>
              <span className={styles.fieldValue}>{renderPreviewText(row.value)}</span>
            </div>
          ))}
        </div>
      ) : (
        <div className={styles.emptyState}>No configured fields to summarize.</div>
      )}
    </PreviewBlockFrame>
  )
}
