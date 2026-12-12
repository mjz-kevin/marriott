import type { Block } from 'payload'
import { lexicalEditor, BlocksFeature } from '@payloadcms/richtext-lexical'

import { DidiCallToActionButtonBlock } from '../campaigns/DidiCallToActionButton'

export const RichTextBlock: Block = {
  slug: 'richText',
  interfaceName: 'RichTextBlock',
  labels: {
    singular: { en: 'Rich Text', zh: '富文本' },
    plural: { en: 'Rich Texts', zh: '富文本组件列表' },
  },
  admin: {
    group: 'Common',
  },
  fields: [
    {
      name: 'content',
      type: 'richText',
      required: true,
      label: { en: 'Content', zh: '正文内容' },
      editor: lexicalEditor({
        features: ({ defaultFeatures }) => [
          ...defaultFeatures,
          BlocksFeature({
            blocks: [DidiCallToActionButtonBlock],
          }),
        ],
      }),
    },
  ],
}
