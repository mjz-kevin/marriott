import type { Block } from 'payload'
import { CtaField } from '@/fields/CtaField'
import { TrackingField } from '@/fields/TrackingField'
import { buildConsoleAssetURL } from '@/utilities/buildConsoleAssetURL'

export const CampaignCardBlock: Block = {
  slug: 'campaign-card',
  interfaceName: 'CampaignCardBlock',
  labels: {
    singular: { en: 'Campaign Card', zh: '活动卡片' },
    plural: { en: 'Campaign Cards', zh: '活动卡片列表' },
  },
  admin: {
    images: {
      thumbnail: buildConsoleAssetURL('/static/img/blocks/thumbnails/campaign-card.jpeg'),
    },
  },
  fields: [
    {
      type: 'tabs',
      tabs: [
        {
          label: { en: 'Content', zh: '内容配置' },
          fields: [
            {
              name: 'title',
              type: 'text',
              label: { en: 'Title', zh: '标题' },
              localized: true,
              admin: {
                description: {
                  en: 'Card headline text.',
                  zh: '卡片的核心标题文本',
                },
              },
            },
            {
              name: 'subtitle',
              type: 'text',
              label: { en: 'Subtitle', zh: '副标题' },
              localized: true,
              admin: {
                description: {
                  en: 'Secondary text displayed below the title.',
                  zh: '标题下方的补充文本',
                },
              },
            },
            {
              name: 'description',
              type: 'text',
              label: { en: 'Description', zh: '描述' },
              localized: true,
              admin: {
                description: {
                  en: 'Additional detail text for the card.',
                  zh: '卡片的附加说明内容',
                },
              },
            },
            {
              name: 'ctas',
              type: 'array',
              label: { en: 'Ctas', zh: '按钮组' },
              labels: {
                singular: { en: 'CTA', zh: '按钮' },
                plural: { en: 'CTAs', zh: '按钮列表' },
              },
              fields: CtaField().fields,
              admin: {
                description: {
                  en: 'Call-to-action buttons displayed on the card.',
                  zh: '卡片上显示的行动召唤按钮集合',
                },
              },
            },
          ],
        },
        {
          label: { en: 'Media', zh: '媒体配置' },
          fields: [
            {
              name: 'icon',
              type: 'upload',
              label: { en: 'Icon', zh: '图标' },
              relationTo: 'media',
              admin: {
                description: {
                  en: 'Small icon shown alongside the card content.',
                  zh: '卡片内容旁显示的图标',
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
                  en: 'Main image for the card.',
                  zh: '卡片的头图',
                },
              },
            },
          ],
        },
        {
          label: { en: 'Layout', zh: '布局配置' },
          fields: [
            {
              name: 'imageLayout',
              type: 'select',
              label: { en: 'Image Layout', zh: '图片布局' },
              options: [
                { label: 'Center', value: 'center' },
                { label: 'Background', value: 'background' },
              ],
              admin: {
                description: {
                  en: 'Controls how the image is positioned within the card.',
                  zh: '控制图片在卡片内的位置',
                },
              },
            },
            {
              name: 'descriptionLayout',
              type: 'select',
              label: { en: 'Description Layout', zh: '描述文本布局' },
              options: [
                { label: 'Inner', value: 'inner' },
                { label: 'Outer', value: 'outer' },
              ],
              admin: {
                description: {
                  en: 'Controls where the description text appears relative to the card.',
                  zh: '控制描述文本相对于卡片的显示位置',
                },
              },
            },
          ],
        },
        {
          label: { en: 'Trackings', zh: '埋点配置' },
          fields: [TrackingField()],
        },
      ],
    },
  ],
}
