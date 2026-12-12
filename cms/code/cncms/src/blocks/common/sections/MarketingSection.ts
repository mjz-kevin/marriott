import type { Block } from 'payload'
import { CtaField } from '@/fields/CtaField'
import { CardListField } from '@/fields/CardListField'
import { TrackingField } from '@/fields/TrackingField'
import { buildConsoleAssetURL } from '@/utilities/buildConsoleAssetURL'
import { arrayDbName, blockDbName } from '@/utilities/dbName'

export const MarketingSectionBlock: Block = {
  slug: 'marketing-section',
  dbName: blockDbName('mkt_section'),
  interfaceName: 'MarketingSectionBlock',
  labels: {
    singular: { en: 'Marketing Section', zh: '营销区块' },
    plural: { en: 'Marketing Sections', zh: '营销区块列表' },
  },
  admin: {
    images: {
      thumbnail: buildConsoleAssetURL('/static/img/blocks/thumbnails/marketing-section.jpeg'),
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
                  en: 'Icon displayed next to the section title.',
                  zh: '区块标题旁显示的图标',
                },
              },
            },
            {
              name: 'title',
              type: 'textarea',
              label: { en: 'Title', zh: '标题' },
              localized: true,
              admin: {
                description: {
                  en: 'Section heading text.',
                  zh: '营销区块的核心标题文本',
                },
              },
            },
            {
              name: 'description',
              type: 'textarea',
              label: { en: 'Description', zh: '描述' },
              localized: true,
              admin: {
                description: {
                  en: 'Supporting text below the section title.',
                  zh: '标题下方的补充说明文案',
                },
              },
            },
          ],
        },
        {
          label: { en: 'Sub Sections', zh: '子区块' },
          fields: [
            {
              name: 'subSections',
              dbName: arrayDbName('sub_sec'),
              type: 'array',
              label: { en: 'Sub Sections', zh: '子区块列表' },
              labels: {
                singular: { en: 'Sub Section', zh: '子区块' },
                plural: { en: 'Sub Sections', zh: '子区块列表' },
              },
              fields: [
                {
                  type: 'tabs',
                  tabs: [
                    {
                      label: { en: 'Title', zh: '标题' },
                      fields: [
                        {
                          name: 'title',
                          type: 'text',
                          label: { en: 'Title', zh: '标题' },
                          localized: true,
                          admin: {
                            description: {
                              en: 'Sub-section heading text.',
                              zh: '子区块的标题文本',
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
                      label: { en: 'Card List', zh: '卡片列表' },
                      fields: [CardListField()],
                    },
                    {
                      label: { en: 'Trackings', zh: '埋点配置' },
                      fields: [TrackingField()],
                    },
                  ],
                },
              ],
              admin: {
                description: {
                  en: 'Sub-sections within this marketing section, each with its own card list.',
                  zh: '营销区块内的子区块，每个子区块可包含独立的卡片列表',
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
