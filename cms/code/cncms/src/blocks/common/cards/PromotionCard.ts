import type { Block } from 'payload'
import { TagsField } from '@/fields/TagsField'
import { CtaField } from '@/fields/CtaField'
import { UrlField } from '@/fields/UrlField'
import { TrackingField } from '@/fields/TrackingField'
import { buildConsoleAssetURL } from '@/utilities/buildConsoleAssetURL'

export const PromotionCardBlock: Block = {
  slug: 'promotion-card',
  interfaceName: 'PromotionCardBlock',
  labels: {
    singular: { en: 'Promotion Card', zh: '促销卡片' },
    plural: { en: 'Promotion Cards', zh: '促销卡片列表' },
  },
  admin: {
    images: {
      thumbnail: buildConsoleAssetURL('/static/img/blocks/thumbnails/promotion-card.jpeg'),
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
                  en: 'Card headline text.',
                  zh: '卡片的核心标题文本',
                },
              },
            },
            {
              name: 'body',
              type: 'text',
              label: { en: 'Body', zh: '正文' },
              localized: true,
              admin: {
                description: {
                  en: 'Supporting text below the title.',
                  zh: '标题下方的补充说明文案',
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
                  en: 'Main promotional image.',
                  zh: '卡片的核心活动图片',
                },
              },
            },
          ],
        },
        {
          label: { en: 'Destinations', zh: '跳转配置' },
          fields: [
            UrlField({ name: 'target' }),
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
          label: { en: 'LoyaltyStrip', zh: '会员权益条配置' },
          fields: [
            {
              name: 'loyaltyStripInd',
              type: 'checkbox',
              label: { en: 'Loyalty Strip Ind', zh: '权益条开关' },
              admin: {
                description: {
                  en: 'Whether to display the loyalty strip on this card.',
                  zh: '是否在卡片上显示会员权益条',
                },
              },
            },
            {
              name: 'loyaltyStripText',
              type: 'text',
              label: { en: 'Loyalty Strip Text', zh: '权益条文本' },
              admin: {
                description: {
                  en: 'The text to display in the loyalty strip on this card.',
                  zh: '会员权益条中显示的内容文本',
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
