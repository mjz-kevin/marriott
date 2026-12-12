import React from 'react'

import { renderPreviewText } from './PreviewText'
import styles from './preview-core.module.css'

type Props = {
  title: string
  description?: string | null
  metadata: Array<[label: string, value: React.ReactNode]>
  children: React.ReactNode
}

/**
 * Page-level wrapper for editor previews.
 *
 * Collection preview renderers use this as the outer layout around their block tree. It keeps
 * document metadata such as slug, channel, and status visually separate from the block content,
 * while inheriting the shared shadcn-style theme tokens from the frontend preview route.
 */
export const PreviewPageShell: React.FC<Props> = ({ title, description, metadata, children }) => {
  return (
    <main className={styles.previewRoot}>
      <div className={styles.pageShell}>
        <section className={styles.pageMeta}>
          <h1 className={styles.pageTitle}>{renderPreviewText(title)}</h1>
          <div className={styles.metaGrid}>
            {metadata.map(([label, value]) => (
              <div key={label} className={styles.metaItem}>
                <span className={styles.metaLabel}>{renderPreviewText(label)}</span>
                <span className={styles.metaValue}>{renderPreviewText(value || '-')}</span>
              </div>
            ))}
          </div>
          {description ? (
            <p className={styles.pageDescription}>{renderPreviewText(description)}</p>
          ) : null}
        </section>
        {children}
      </div>
    </main>
  )
}
