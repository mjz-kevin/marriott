import type { Block } from 'payload'
import { TagsField } from '@/fields/TagsField'
import { UrlField } from '@/fields/UrlField'
import { TrackingField } from '@/fields/TrackingField'
import { buildConsoleAssetURL } from '@/utilities/buildConsoleAssetURL'

export const VerticalCardBlock: Block = {
  slug: 'vertical-card',
  interfaceName: 'VerticalCardBlock',
  labels: {
    singular: { en: 'Vertical Card', zh: '竖向卡片' },
    plural: { en: 'Vertical Cards', zh: '竖向卡片列表' },
  },
  admin: {
    images: {
      thumbnail: buildConsoleAssetURL('/static/img/blocks/thumbnails/vertical-card.jpeg'),
    },
  },
  fields: [
    {
      type: 'tabs',
      tabs: [
        {
          label: { en: 'Tags', zh: '标签配置' },
          fields: [TagsField()],
        },
        {
          label: { en: 'Contents', zh: '内容配置' },
          fields: [
            {
              name: 'image',
              type: 'upload',
              label: { en: 'Image', zh: '图片' },
              relationTo: 'media',
              admin: {
                description: {
                  en: 'Card image displayed in vertical layout.',
                  zh: '竖向布局下显示的卡片图',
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
                  en: 'Small text displayed above the title (e.g., category or label).',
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
