import React from 'react'

import { PreviewBlockList } from '@/components/preview/core/PreviewBlockList'
import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import { buildMarketingSubSectionPreviewBlocks } from '@/components/preview/core/previewBlockAdapters'
import { resolveMediaURL } from '@/components/preview/core/helpers'
import { PreviewImage } from '@/components/preview/core/PreviewImage'
import { renderPreviewText } from '@/components/preview/core/PreviewText'
import styles from '@/components/preview/core/preview-core.module.css'
import type {
  PreviewBlockComponentProps,
  PreviewBlockModule,
} from '@/components/preview/core/types'

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const title =
    typeof block.title === 'string' && block.title.trim() ? block.title : 'Untitled section'
  const description =
    typeof block.description === 'string' && block.description.trim() ? block.description : null
  const iconUrl = resolveMediaURL(block.icon)
  const subSections = Array.isArray(block.subSections) ? block.subSections : []
  const nestedBlocks = buildMarketingSubSectionPreviewBlocks(subSections)

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Marketing Section"
      path={context.path}
      slug="marketing-section"
    >
      <div className={styles.marketingSectionStage}>
        <div
          className={styles.marketingSectionContents}
          role="group"
          aria-label="Marketing section contents preview"
        >
          <div className={styles.marketingSectionTitleRow}>
            <span className={styles.marketingSectionIcon} aria-hidden={!iconUrl}>
              {iconUrl ? (
                <PreviewImage src={iconUrl} alt={`${title} icon`} />
              ) : (
                <span className={styles.marketingSectionIconFallback}>
                  <span />
                  <span />
                  <span />
                  <span />
                </span>
              )}
            </span>
            <h3 className={styles.marketingSectionTitle}>{renderPreviewText(title)}</h3>
          </div>
          {description ? (
            <p className={styles.marketingSectionDescription}>{renderPreviewText(description)}</p>
          ) : null}
        </div>
        {nestedBlocks.length ? (
          <div className={styles.marketingSectionNestedBlocks}>
            <PreviewBlockList
              blocks={nestedBlocks}
              context={{ ...context, path: [...context.path, 'subSections'], chrome: 'embedded' }}
              emptyMessage="No marketing section content configured."
              registry={context.registry}
            />
          </div>
        ) : null}
      </div>
    </PreviewBlockFrame>
  )
}

export const marketingSectionPreviewModule: PreviewBlockModule = {
  slug: 'marketing-section',
  label: 'Marketing Section',
  category: 'Common Sections',
  status: 'specific',
  Component,
}
