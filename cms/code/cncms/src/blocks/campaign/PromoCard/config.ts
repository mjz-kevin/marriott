import type { Block } from 'payload'

import { blockDbName } from '@/utilities/dbName'
import { CtaGroup } from '@/blocks/common/CtaGroup/config'

export const PromoCard: Block = {
  slug: 'promo-card',
  dbName: blockDbName('prm_card'),
  labels: {
    singular: { en: 'Promo Card', zh: '促销卡片' },
    plural: { en: 'Promo Cards', zh: '促销卡片列表' },
  },
  fields: [
    {
      name: 'variant',
      type: 'select',
      label: { en: 'Layout Variant', zh: '布局样式' },
      defaultValue: 'horizontal',
      options: [
        { label: 'Vertical', value: 'vertical' },
        { label: 'Horizontal', value: 'horizontal' },
      ],
      admin: {
        description: {
          en: 'Card layout orientation for the consuming frontend.',
          zh: '前端展示的卡片布局方向 / 变体',
        },
      },
    },
    {
      name: 'backgroundImage',
      type: 'upload',
      relationTo: 'media',
      label: { en: 'Background Image', zh: '背景图片' },
      admin: {
        description: {
          en: 'Optional background image behind the promo card content.',
          zh: '促销卡片内容后方显示的可选背景图',
        },
      },
    },
    {
      name: 'cardSections',
      type: 'blocks',
      label: { en: 'Card Sections', zh: '卡片内容区块' },
      labels: {
        singular: { en: 'Card Section', zh: '卡片内容区块' },
        plural: { en: 'Card Sections', zh: '卡片内容区块列表' },
      },
      admin: {
        description: {
          en: 'Re-orderable content, image, and CTA sections for this promo card.',
          zh: '该促销卡片的可排序内容、图片和行动召唤按钮区域',
        },
      },
      blocks: [
        {
          slug: 'prm-crd-cnt',
          labels: {
            singular: { en: 'Content', zh: '内容' },
            plural: { en: 'Content', zh: '内容' },
          },
          fields: [
            {
              name: 'title',
              type: 'text',
              label: { en: 'Title', zh: '标题' },
              required: true,
              admin: {
                description: {
                  en: 'Primary headline for the promo card.',
                  zh: '促销卡片的核心标题',
                },
              },
            },
            {
              name: 'description',
              type: 'richText',
              label: { en: 'Description', zh: '描述' },
              admin: {
                description: {
                  en: 'Supporting body copy below the title.',
                  zh: '标题下方的补充说明文案',
                },
              },
            },
          ],
        },
        {
          slug: 'prm-crd-img',
          labels: { singular: { en: 'Image', zh: '图片' }, plural: { en: 'Images', zh: '图片' } },
          fields: [
            {
              name: 'image',
              type: 'upload',
              relationTo: 'media',
              label: { en: 'Image', zh: '图片' },
              admin: {
                description: {
                  en: 'Hero or product image for the promo card.',
                  zh: '促销卡片的头图或产品图',
                },
              },
            },
          ],
        },
        CtaGroup,
      ],
    },
  ],
}
