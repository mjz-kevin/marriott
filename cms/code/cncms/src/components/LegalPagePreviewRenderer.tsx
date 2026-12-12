import React from 'react'

import { renderLegalContentHTML } from '@/components/legalRichTextHTML'
import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import { PreviewImage } from '@/components/preview/core/PreviewImage'
import { PreviewPageShell } from '@/components/preview/core/PreviewPageShell'
import { resolveMediaURL } from '@/components/preview/core/helpers'
import styles from '@/components/preview/core/preview-core.module.css'
import type { LegalPage } from '@/generated/payload-types'

type Props = {
  title: string
  slug?: string | null
  status?: LegalPage['_status']
  description?: LegalPage['description']
  content?: LegalPage['content']
  backgroundImage?: LegalPage['backgroundImage']
  locale?: string | null
}

const isVideoMedia = (value: unknown): boolean => {
  if (!value || typeof value !== 'object') return false

  const mimeType = (value as { mimeType?: unknown }).mimeType
  return typeof mimeType === 'string' && mimeType.startsWith('video/')
}

/**
 * Thin adapter from a Legal Page document to the shared preview kit.
 *
 * Legal Pages have a single localized rich-text body rather than a block tree. This renderer
 * converts the Lexical payload to an HTML snippet and injects it directly into the preview body.
 */
export const LegalPagePreviewRenderer: React.FC<Props> = ({
  title,
  slug,
  status,
  description,
  content,
  backgroundImage,
  locale,
}) => {
  const backgroundImageUrl = resolveMediaURL(backgroundImage)
  const contentHTML = renderLegalContentHTML(content)

  return (
    <PreviewPageShell
      description={description}
      metadata={[
        ['Slug', slug || '-'],
        ['Status', status || 'draft'],
      ]}
      title={title}
    >
      <PreviewBlockFrame
        chrome="full"
        label={{ en: 'Legal Content', zh: '法律内容' }}
        locale={locale}
        path={['content']}
        slug="content"
      >
        <div className={styles.legalPagePreviewBody}>
          {backgroundImageUrl ? (
            <div className={styles.imageSlot}>
              {isVideoMedia(backgroundImage) ? (
                <video
                  aria-label={`${title} background`}
                  controls
                  playsInline
                  preload="metadata"
                  src={backgroundImageUrl}
                />
              ) : (
                <PreviewImage alt={`${title} background`} src={backgroundImageUrl} />
              )}
            </div>
          ) : null}
          {contentHTML ? (
            <div
              className={`${styles.previewRichText} ${styles.previewRichTextArticle}`}
              dangerouslySetInnerHTML={{ __html: contentHTML }}
            />
          ) : (
            <div className={styles.emptyState}>No rich text configured.</div>
          )}
        </div>
      </PreviewBlockFrame>
    </PreviewPageShell>
  )
}
