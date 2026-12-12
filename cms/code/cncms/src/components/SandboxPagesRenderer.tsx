import React from 'react'

import { PreviewBlockList } from '@/components/preview/core/PreviewBlockList'
import { PreviewInteractionProvider } from '@/components/preview/core/PreviewInteractionProvider'
import styles from '@/components/preview/core/preview-core.module.css'
import { allPreviewBlockRegistry } from '@/components/preview/registries/allBlocks'
import type { SandboxPage } from '@/generated/payload-types'

export const RenderSandboxPagesBlocks: React.FC<{
  blocks?: SandboxPage['blocks']
  locale?: string | null
}> = ({ blocks, locale }) => {
  return (
    <main className={styles.previewRoot}>
      <div className={styles.pageShell}>
        <PreviewInteractionProvider>
          <PreviewBlockList
            blocks={blocks ?? []}
            context={{
              pageType: 'sandbox-pages',
              mode: 'sandbox',
              path: ['blocks'],
              depth: 0,
              chrome: 'full',
              maxDepth: 8,
              locale,
            }}
            emptyMessage="No blocks configured. Add blocks in the Sandbox Page editor to preview them here."
            registry={allPreviewBlockRegistry}
          />
        </PreviewInteractionProvider>
      </div>
    </main>
  )
}
