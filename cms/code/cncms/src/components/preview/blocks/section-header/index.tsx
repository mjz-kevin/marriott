import React from 'react'

import { resolveMediaURL } from '@/components/preview/core/helpers'
import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import { PreviewImage } from '@/components/preview/core/PreviewImage'
import { renderPreviewText } from '@/components/preview/core/PreviewText'
import styles from '@/components/preview/core/preview-core.module.css'
import type {
  PreviewBlockComponentProps,
  PreviewBlockModule,
} from '@/components/preview/core/types'

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const iconUrl = resolveMediaURL(block.icon)
  const title =
    typeof block.title === 'string' && block.title.trim() ? block.title : 'Untitled section'
  const body = typeof block.body === 'string' && block.body.trim() ? block.body : null

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Section Header"
      path={context.path}
      slug="section-header"
    >
      <div className={styles.sectionHeaderStage}>
        <div
          className={styles.sectionHeaderPreview}
          role="group"
          aria-label="Section header preview"
        >
          <div className={styles.sectionHeaderTitleRow}>
            <span className={styles.sectionHeaderIcon} aria-hidden={!iconUrl}>
              {iconUrl ? (
                <PreviewImage src={iconUrl} alt={`${title} icon`} />
              ) : (
                <span className={styles.sectionHeaderIconFallback}>
                  <span />
                  <span />
                  <span />
                </span>
              )}
            </span>
            <h3 className={styles.sectionHeaderTitle}>{renderPreviewText(title)}</h3>
          </div>
          {body ? <p className={styles.sectionHeaderBody}>{renderPreviewText(body)}</p> : null}
        </div>
      </div>
    </PreviewBlockFrame>
  )
}

export const sectionHeaderPreviewModule: PreviewBlockModule = {
  slug: 'section-header',
  label: 'Section Header',
  category: 'Common Sections',
  status: 'specific',
  Component,
}
