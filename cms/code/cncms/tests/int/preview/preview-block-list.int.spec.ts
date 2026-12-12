import React from 'react'
import { renderToStaticMarkup } from 'react-dom/server'
import { describe, expect, it } from 'vitest'

import { PreviewBlockList } from '@/components/preview/core/PreviewBlockList'
import { campaignPagesPreviewRegistry } from '@/components/preview/registries/campaignPages'

const renderCampaignSectionsPreview = () =>
  renderToStaticMarkup(
    React.createElement(PreviewBlockList, {
      blocks: [
        {
          id: 'hero-1',
          blockType: 'hero',
          blockName: '111111',
          variant: 'centered',
          headline: '标题',
          subHeadline: '副标题',
          images: [],
        },
      ],
      context: {
        pageType: 'camp-templates',
        mode: 'page-preview',
        path: ['pageSections'],
        depth: 0,
        chrome: 'full',
        maxDepth: 8,
        locale: 'zh',
      },
      registry: campaignPagesPreviewRegistry,
    }),
  )

describe('PreviewBlockList', () => {
  it('uses a blockName in preview frame chrome when editors name a block row', () => {
    const html = renderCampaignSectionsPreview()

    expect(html).toContain('111111')
    expect(html).not.toContain(' / hero')
  })
})
