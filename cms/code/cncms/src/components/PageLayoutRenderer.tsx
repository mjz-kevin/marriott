import React from 'react'
import type { PageLayout } from '@/generated/payload-types'
import { blockRendererMap } from '@/components/preview/PageLayouts'

export const RenderPageLayoutSections: React.FC<{
  sections?: PageLayout['sections']
}> = ({ sections }) => {
  if (!sections || sections.length === 0) {
    return <p>No sections configured.</p>
  }

  return (
    <div>
      {sections.map((block, index) => {
        if (!block) return null
        const key = `${block.blockType}-${index}`
        const Renderer = blockRendererMap[block.blockType]
        if (Renderer) {
          return (
            <section key={key} style={{ padding: '1rem' }}>
              <Renderer block={block as never} />
            </section>
          )
        }
        return <p key={key}>Unsupported section type: {block.blockType}</p>
      })}
    </div>
  )
}
