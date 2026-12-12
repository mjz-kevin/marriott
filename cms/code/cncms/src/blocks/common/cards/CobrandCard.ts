import type { Block } from 'payload'
import { CtaField } from '@/fields/CtaField'
import { TrackingField } from '@/fields/TrackingField'
import { buildConsoleAssetURL } from '@/utilities/buildConsoleAssetURL'

export const CobrandCardBlock: Block = {
  slug: 'cobrand-card',
  interfaceName: 'CobrandCardBlock',
  labels: {
    singular: { en: 'Cobrand Card', zh: '联名品牌卡片' },
    plural: { en: 'Cobrand Cards', zh: '联名品牌卡片列表' },
  },
  admin: {
    images: { thumbnail: buildConsoleAssetURL('/static/img/blocks/thumbnails/cobrand-card.jpeg') },
  },
  fields: [
    {
      type: 'tabs',
      tabs: [
        {
          label: { en: 'Contents', zh: '内容配置' },
          fields: [
            {
              name: 'title',
              type: 'textarea',
              label: { en: 'Title', zh: '标题' },
              localized: true,
              admin: {
                description: {
                  en: 'Co-brand card headline text.',
                  zh: '联名品牌卡片的核心标题文本',
                },
              },
            },
            {
              name: 'body',
              type: 'textarea',
              label: { en: 'Body', zh: '正文' },
              localized: true,
              admin: {
                description: {
                  en: 'Supporting text below the title.',
                  zh: '主标题下方的补充说明文案',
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
                  en: 'Co-brand partner or product image.',
                  zh: '联名品牌的合作方或产品图片',
                },
              },
            },
          ],
        },
        {
          label: { en: 'Destinations', zh: '跳转配置' },
          fields: [CtaField()],
        },
        {
          label: { en: 'Trackings', zh: '埋点配置' },
          fields: [TrackingField()],
        },
      ],
    },
  ],
}
