import React from 'react'

import { PreviewBlockFrame } from './PreviewBlockFrame'
import { renderPreviewText } from './PreviewText'
import styles from './preview-core.module.css'
import type { PreviewRenderContext } from './types'

type Props = {
  blockType: string
  context: PreviewRenderContext
}

/**
 * Safety renderer for block data whose `blockType` is not present in the active registry.
 *
 * This is different from `GenericBlockPreview`: generic means the slug is known but has no
 * custom component yet; unsupported means the page registry does not recognize the slug at all.
 * Showing this state makes schema or registry drift obvious during CMS editing.
 */
export const UnsupportedBlockPreview: React.FC<Props> = ({ blockType, context }) => {
  return (
    <PreviewBlockFrame
      chrome={context.chrome}
      locale={context.locale}
      blockName={context.blockName}
      label="Unsupported block"
      path={context.path}
      slug={blockType}
    >
      <div className={styles.unsupportedState}>
        No preview registry entry exists for <strong>{renderPreviewText(blockType)}</strong>.
      </div>
    </PreviewBlockFrame>
  )
}
