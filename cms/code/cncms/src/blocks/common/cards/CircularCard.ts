import type { Block } from 'payload'
import { UrlField } from '@/fields/UrlField'
import { TrackingField } from '@/fields/TrackingField'
import { buildConsoleAssetURL } from '@/utilities/buildConsoleAssetURL'

export const CircularCardBlock: Block = {
  slug: 'circular-card',
  interfaceName: 'CircularCardBlock',
  labels: {
    singular: { en: 'Circular Card', zh: '圆形卡片' },
    plural: { en: 'Circular Cards', zh: '圆形卡片列表' },
  },
  admin: {
    images: {
      thumbnail: buildConsoleAssetURL('/static/img/blocks/thumbnails/circular-card.jpeg'),
    },
  },
  fields: [
    {
      type: 'tabs',
      tabs: [
        {
          label: { en: 'Contents', zh: '内容配置' },
          fields: [
            {
              name: 'icon',
              type: 'upload',
              label: { en: 'Icon', zh: '图标' },
              relationTo: 'media',
              admin: {
                description: {
                  en: 'Small icon overlay on the circular card.',
                  zh: '圆形卡片上显示的小图标',
                },
              },
            },
            {
              name: 'image',
              type: 'upload',
              label: { en: 'Image', zh: '图片' },
              relationTo: 'media',
              admin: {
                description: {
                  en: 'Circular image for the card.',
                  zh: '卡片的圆形主图',
                },
              },
            },
            {
              name: 'overline',
              type: 'text',
              label: { en: 'Overline', zh: '眉题' },
              localized: true,
              admin: {
                description: {
                  en: 'Small text displayed above the title.',
                  zh: '标题上方显示的辅助文本',
                },
              },
            },
            {
              name: 'title',
              type: 'text',
              label: { en: 'Title', zh: '标题' },
              localized: true,
              admin: {
                description: {
                  en: 'Card heading text.',
                  zh: '卡片的核心标题文本',
                },
              },
            },
          ],
        },
        {
          label: { en: 'Destinations', zh: '跳转配置' },
          fields: [UrlField({ name: 'target' })],
        },
        {
          label: { en: 'Trackings', zh: '埋点配置' },
          fields: [TrackingField()],
        },
      ],
    },
  ],
}
