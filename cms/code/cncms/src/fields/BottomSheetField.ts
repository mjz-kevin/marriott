import type { GroupField } from 'payload'
import { CtaField } from './CtaField'
import { UrlField } from './UrlField'
import { TrackingField } from './TrackingField'

/**
 * Bottom sheet overlay with redeemable items and terms & conditions.
 * Used as a top-level field on MarketingPages.
 */
export const BottomSheetField = (overrides?: Partial<GroupField>): GroupField => ({
  name: 'bottomSheet',
  type: 'group',
  label: { en: 'Bottom Sheet', zh: '底部弹窗' },
  fields: [
    {
      name: 'title',
      type: 'text',
      label: { en: 'Title', zh: '标题' },
      localized: true,
      admin: {
        description: {
          en: 'Heading displayed at the top of the bottom sheet.',
          zh: '显示在底部弹窗顶部的标题',
        },
      },
    },
    {
      name: 'items',
      type: 'array',
      label: { en: 'Items', zh: '条目列表' },
      labels: {
        singular: { en: 'Item', zh: '条目' },
        plural: { en: 'Items', zh: '条目列表' },
      },
      fields: [
        {
          name: 'icon',
          type: 'upload',
          label: { en: 'Icon', zh: '图标' },
          relationTo: 'media',
          admin: {
            description: {
              en: 'Icon shown alongside the bottom sheet item.',
              zh: '条目旁显示的图标',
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
              en: 'Title displayed at the top of the bottom sheet item.',
              zh: '底部弹窗内条目的标题',
            },
          },
        },
        {
          name: 'redeemIdentifier',
          type: 'text',
          label: { en: 'Redeem Identifier', zh: '锚点标识' },
          localized: true,
          admin: {
            description: {
              en: 'Redemption identifier used by the app to process this offer.',
              zh: '对应该条目与兑换积分页内容',
            },
          },
        },
        {
          name: 'body',
          type: 'json',
          label: { en: 'Body', zh: 'JSON 内容' },
          localized: true,
          admin: {
            description: {
              en: 'Structured JSON content displayed in the bottom sheet item.',
              zh: '底部弹窗内权益项的结构化 JSON 内容',
            },
          },
        },
        CtaField(),
      ],
      admin: {
        description: {
          en: 'Redeemable items shown inside the bottom sheet overlay.',
          zh: '底部弹窗中展示的可兑换条目列表',
        },
      },
    },
    {
      name: 'termsAndCondition',
      type: 'group',
      label: { en: 'Terms And Condition', zh: '条款说明' },
      fields: [
        {
          name: 'title',
          type: 'text',
          label: { en: 'Title', zh: '标题' },
          localized: true,
          admin: {
            description: {
              en: 'Terms and conditions heading text.',
              zh: '条款与条件部分的标题文字',
            },
          },
        },
        UrlField({ name: 'target' }),
      ],
      admin: {
        description: {
          en: 'Terms and conditions link at the bottom of the sheet.',
          zh: '底部弹窗底部的条款与条件链接',
        },
      },
    },
    TrackingField(),
  ],
  admin: {
    description: {
      en: 'Bottom sheet overlay with redeemable items and terms & conditions.',
      zh: '兑换积分页中条款说明的底部浮层',
    },
  },
  ...overrides,
})
