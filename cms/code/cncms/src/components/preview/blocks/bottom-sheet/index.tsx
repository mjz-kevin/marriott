import React from 'react'

import { PreviewBlockList } from '@/components/preview/core/PreviewBlockList'
import { PreviewBlockFrame } from '@/components/preview/core/PreviewBlockFrame'
import {
  toPreviewFieldBlock,
  toPreviewFieldBlocks,
} from '@/components/preview/core/previewBlockAdapters'
import { renderPreviewText } from '@/components/preview/core/PreviewText'
import styles from '@/components/preview/core/preview-core.module.css'
import type {
  PreviewBlockComponentProps,
  PreviewBlockModule,
} from '@/components/preview/core/types'

const Component = ({ block, context }: PreviewBlockComponentProps) => {
  const title = typeof block.title === 'string' && block.title.trim() ? block.title : 'Bottom sheet'
  const items = Array.isArray(block.items) ? block.items : []
  const itemBlocks = toPreviewFieldBlocks('bottomSheetItem', items)
  const termsAndConditionBlock = toPreviewFieldBlock('termsAndCondition', block.termsAndCondition)

  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Bottom Sheet"
      path={context.path}
      slug="bottom-sheet"
    >
      <div className={styles.bottomSheetStage}>
        <div className={styles.bottomSheetPanel} role="group" aria-label="Bottom sheet preview">
          <h3 className={styles.bottomSheetTitle}>{renderPreviewText(title)}</h3>
          <div className={styles.bottomSheetContentList}>
            <PreviewBlockList
              blocks={itemBlocks}
              context={{ ...context, path: [...context.path, 'items'], chrome: 'embedded' }}
              emptyMessage="No bottom sheet content configured."
              registry={context.registry}
            />
          </div>
          {termsAndConditionBlock ? (
            <div className={styles.bottomSheetTermsFooter}>
              <PreviewBlockList
                blocks={[termsAndConditionBlock]}
                context={{
                  ...context,
                  path: [...context.path, 'termsAndCondition'],
                  chrome: 'embedded',
                }}
                registry={context.registry}
              />
            </div>
          ) : null}
        </div>
      </div>
    </PreviewBlockFrame>
  )
}

export const bottomSheetPreviewModule: PreviewBlockModule = {
  slug: 'bottom-sheet',
  label: 'Bottom Sheet',
  category: 'Common Containers',
  status: 'specific',
  Component,
}
