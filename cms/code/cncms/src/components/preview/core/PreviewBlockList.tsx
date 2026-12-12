import React from 'react'

import { createChildContext, getBlockType, getPreviewBlockKey } from './helpers'
import { GenericBlockPreview } from './GenericBlockPreview'
import { renderPreviewText } from './PreviewText'
import styles from './preview-core.module.css'
import { UnsupportedBlockPreview } from './UnsupportedBlockPreview'
import type { PreviewBlockLike, PreviewRegistry, PreviewRenderContext } from './types'

type Props = {
  blocks?: unknown[] | null
  registry: PreviewRegistry
  context: Omit<PreviewRenderContext, 'registry'> | PreviewRenderContext
  emptyMessage?: string
}

/**
 * Recursive composition engine for CMS block arrays.
 *
 * Page renderers pass their top-level blocks here with a page-specific registry. Container
 * blocks can call the same component for nested block arrays, preserving path, depth, chrome,
 * and registry context. The renderer chooses the best available output for each block:
 * a specific component, a generic registered fallback, or an unsupported-block warning.
 */
export const PreviewBlockList: React.FC<Props> = ({
  blocks,
  registry,
  context,
  emptyMessage = 'No blocks configured.',
}) => {
  const renderContext: PreviewRenderContext = {
    ...context,
    registry,
  }

  if (renderContext.depth > renderContext.maxDepth) {
    return <div className={styles.errorState}>Preview nesting is too deep to render safely.</div>
  }

  if (!blocks?.length) {
    return <div className={styles.emptyState}>{renderPreviewText(emptyMessage)}</div>
  }

  return (
    <div className={renderContext.depth > 0 ? styles.nestedList : styles.blockList}>
      {blocks.map((rawBlock, index) => {
        if (!rawBlock || typeof rawBlock !== 'object') return null

        const block = rawBlock as PreviewBlockLike
        const blockType = getBlockType(block)
        const path = [...renderContext.path, index]
        const key = getPreviewBlockKey(block, path)
        const rendererModule = registry[blockType]
        const childContext = createChildContext(renderContext, {
          parentSlug: renderContext.parentSlug,
          path,
          blockName: block.blockName,
          chrome:
            renderContext.chrome === 'embedded'
              ? 'embedded'
              : renderContext.depth === 0
                ? 'full'
                : 'compact',
        })

        if (!rendererModule) {
          return <UnsupportedBlockPreview key={key} blockType={blockType} context={childContext} />
        }

        if (!rendererModule.Component) {
          return (
            <GenericBlockPreview key={key} block={block} context={childContext} viewModel={block} />
          )
        }

        try {
          const viewModel = rendererModule.toViewModel
            ? rendererModule.toViewModel(block, childContext)
            : block
          return (
            <React.Fragment key={key}>
              <rendererModule.Component
                block={block}
                context={childContext}
                viewModel={viewModel}
              />
            </React.Fragment>
          )
        } catch (error) {
          const message = error instanceof Error ? error.message : 'Unknown preview error'
          return (
            <div key={key} className={styles.errorState}>
              {renderPreviewText(`Failed to render ${blockType}: ${message}`)}
            </div>
          )
        }
      })}
    </div>
  )
}
