import type { Block } from 'payload'

// TODO this file will be deleted soon
export const Cta: Block = {
  slug: 'cta',
  labels: {
    singular: { en: 'CTA', zh: '行动按钮' },
    plural: { en: 'CTAs', zh: '行动按钮列表' },
  },
  fields: [
    {
      name: 'ctaBlocks',
      type: 'blocks',
      label: { en: 'Cta Blocks', zh: '按钮区块' },
      labels: {
        singular: { en: 'CTA Block', zh: '按钮区块' },
        plural: { en: 'CTA Blocks', zh: '按钮区块列表' },
      },
      blocks: [
        {
          slug: 'cta-text',
          labels: {
            singular: { en: 'CTA Text', zh: '按钮文本' },
            plural: { en: 'CTA Texts', zh: '按钮文本列表' },
          },
          fields: [
            {
              name: 'text',
              type: 'richText',
              label: { en: 'Text', zh: '文本' },
            },
          ],
        },
        {
          slug: 'cta-button',
          labels: {
            singular: { en: 'CTA Button', zh: '按钮' },
            plural: { en: 'CTA Buttons', zh: '按钮列表' },
          },
          fields: [
            {
              name: 'ctaText',
              type: 'text',
              label: { en: 'Cta Text', zh: '按钮文字' },
            },
            {
              name: 'url',
              type: 'text',
              label: { en: 'Url', zh: '跳转链接' },
            },
            {
              name: 'icon',
              type: 'upload',
              label: { en: 'Icon', zh: '图标' },
              relationTo: 'media',
            },
          ],
        },
      ],
    },
  ],
}
