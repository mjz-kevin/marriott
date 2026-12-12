import type { Block } from 'payload'
import { CtaGroup } from '@/blocks/common/CtaGroup/config'
import { blockDbName } from '@/utilities/dbName'
import { buildConsoleAssetURL } from '@/utilities/buildConsoleAssetURL'

export const CouponCard: Block = {
  slug: 'coupon-card',
  dbName: blockDbName('cpn_card'),
  labels: {
    singular: { en: 'Coupon Card', zh: '优惠券卡片' },
    plural: { en: 'Coupon Cards', zh: '优惠券卡片列表' },
  },
  admin: {
    images: {
      thumbnail: buildConsoleAssetURL('/static/img/blocks/thumbnails/coupon-card.jpeg'),
    },
  },
  fields: [
    {
      name: 'code',
      type: 'text',
      label: { en: 'Coupon Code', zh: '优惠码' },
      admin: {
        description: {
          en: 'Promotional or discount code displayed on the card.',
          zh: '卡片上展示的促销或折扣码',
        },
      },
    },
    {
      name: 'cta',
      type: 'blocks',
      label: { en: 'Call to Action', zh: '按钮' },
      labels: {
        singular: { en: 'Call to Action', zh: '按钮' },
        plural: { en: 'Calls to Action', zh: '按钮' },
      },
      admin: {
        description: {
          en: 'Optional CTA group shown on the coupon card.',
          zh: '优惠券卡片上的可选行动按钮组',
        },
      },
      blocks: [CtaGroup],
    },
    {
      name: 'couponCardContent',
      type: 'blocks',
      label: { en: 'Coupon Card Content', zh: '卡片内容配置' },
      labels: {
        singular: { en: 'Coupon Card Content', zh: '卡片内容' },
        plural: { en: 'Coupon Card Contents', zh: '卡片内容列表' },
      },
      admin: {
        description: {
          en: 'Re-orderable content sections: description, amount, and label.',
          zh: '可调整顺序的内容区块，包含描述、金额和标签',
        },
      },
      blocks: [
        {
          slug: 'cpn-crd-desc',
          labels: {
            singular: { en: 'Description', zh: '描述' },
            plural: { en: 'Descriptions', zh: '描述' },
          },
          fields: [
            {
              name: 'description',
              type: 'richText',
              label: { en: 'Description', zh: '描述' },
              admin: {
                description: {
                  en: 'Primary descriptive copy for the coupon card.',
                  zh: '优惠券卡片的主要说明文案',
                },
              },
            },
          ],
        },
        {
          slug: 'cpn-crd-amt',
          labels: { singular: { en: 'Amount', zh: '金额' }, plural: { en: 'Amounts', zh: '金额' } },
          fields: [
            {
              name: 'currency',
              type: 'select',
              label: { en: 'Currency', zh: '币种' },
              options: [
                { label: 'CNY', value: 'CNY' },
                { label: 'USD', value: 'USD' },
                { label: 'EUR', value: 'EUR' },
                { label: 'GBP', value: 'GBP' },
                { label: 'AUD', value: 'AUD' },
                { label: 'CAD', value: 'CAD' },
                { label: 'CHF', value: 'CHF' },
                { label: 'JPY', value: 'JPY' },
              ],
              admin: {
                description: {
                  en: 'Currency for the coupon amount.',
                  zh: '优惠金额对应的货币单位',
                },
              },
            },
            {
              name: 'amount',
              type: 'text',
              label: { en: 'Amount', zh: '优惠金额' },
              required: true,
              admin: {
                description: {
                  en: 'Numeric or formatted amount value (e.g. "100" or "10% off").',
                  zh: '数值或格式化的优惠金额（如 "100" 或 "10% off"）',
                },
              },
            },
            {
              name: 'description',
              type: 'richText',
              label: { en: 'Amount Description', zh: '金额说明' },
              admin: {
                description: {
                  en: 'Supporting text shown with the amount (e.g. terms or qualifiers).',
                  zh: '与优惠金额一同展示的补充文本（如使用条款、参与条件）',
                },
              },
            },
          ],
        },
        {
          slug: 'cpn-crd-lbl',
          labels: { singular: { en: 'Label', zh: '标签' }, plural: { en: 'Labels', zh: '标签' } },
          fields: [
            {
              name: 'label',
              type: 'richText',
              label: { en: 'Coupon Label', zh: '优惠券标签' },
              admin: {
                description: {
                  en: 'Short label or badge text for the coupon (e.g. "Member exclusive").',
                  zh: '优惠券的短标签或徽章文本（如 "会员专享"）',
                },
              },
            },
          ],
        },
      ],
    },
  ],
}
