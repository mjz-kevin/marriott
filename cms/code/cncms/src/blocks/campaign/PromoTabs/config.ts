import type { Block } from 'payload'

import { BenefitCard } from '@/blocks/campaign/BenefitCard/config'
import { PromoCard } from '@/blocks/campaign/PromoCard/config'
import { trackingFields } from '@/fields/TrackingFields'
import { UrlField } from '@/fields/UrlField'
import { arrayDbName, blockDbName } from '@/utilities/dbName'
import { buildConsoleAssetURL } from '@/utilities/buildConsoleAssetURL'

export const PromoTabs: Block = {
  slug: 'promo-tabs',
  dbName: blockDbName('promo_tabs'),
  labels: {
    singular: { en: 'Promo Tab', zh: '促销标签页' },
    plural: { en: 'Promo Tabs', zh: '促销标签页列表' },
  },
  admin: {
    images: {
      thumbnail: buildConsoleAssetURL('/static/img/blocks/thumbnails/promo-tabs.jpeg'),
    },
  },
  fields: [
    {
      name: 'tabs',
      dbName: arrayDbName('tabs'),
      type: 'array',
      label: { en: 'Tabs', zh: '标签页配置' },
      labels: {
        singular: { en: 'Tab', zh: '标签页' },
        plural: { en: 'Tabs', zh: '标签页列表' },
      },
      admin: {
        description: {
          en: 'Each tab has a label and its own set of content sections.',
          zh: '每个标签页包含独立的标签文本和内容区块集合',
        },
      },
      fields: [
        {
          name: 'label',
          type: 'text',
          label: { en: 'Tab Label', zh: '标签文本' },
          required: true,
          admin: {
            description: {
              en: 'Text shown on the tab control (e.g. "Overview", "Benefits").',
              zh: '标签控件上显示的文本，例如 "概览""权益详情"',
            },
          },
        },
        UrlField({ name: 'target' }),
        trackingFields({ scope: 'block', idPrefix: 'promo-tab', defaultEventName: '' }),
        {
          name: 'tabContainerSections',
          type: 'blocks',
          label: { en: 'Tab Container Sections', zh: '标签内容区块' },
          labels: {
            singular: { en: 'Tab Container Section', zh: '标签内容区块' },
            plural: { en: 'Tab Container Sections', zh: '标签内容区块列表' },
          },
          admin: {
            description: {
              en: 'Content shown when this tab is active: titles, cards, rich text, or images.',
              zh: '标签激活时展示的内容，可包含标题、卡片、富文本或图片',
            },
          },
          blocks: [
            {
              slug: 'tab-cnt-ttls',
              labels: {
                singular: { en: 'Tab Titles', zh: '标签标题' },
                plural: { en: 'Tab Titles', zh: '标签标题' },
              },
              fields: [
                {
                  name: 'title',
                  type: 'text',
                  label: { en: 'Title', zh: '标题' },
                  admin: {
                    description: {
                      en: 'Primary heading for this tab panel.',
                      zh: '标签面板的核心标题',
                    },
                  },
                },
                {
                  name: 'subtitle',
                  type: 'text',
                  label: { en: 'Subtitle', zh: '副标题' },
                  admin: {
                    description: {
                      en: 'Supporting line below the tab panel title.',
                      zh: '主标题下方的补充说明文本',
                    },
                  },
                },
              ],
            },
            BenefitCard,
            PromoCard,
            {
              slug: 'prm-tabs-rtxt',
              labels: {
                singular: { en: 'Rich Text', zh: '富文本' },
                plural: { en: 'Rich Text', zh: '富文本' },
              },
              fields: [
                {
                  name: 'description',
                  type: 'richText',
                  label: { en: 'Description', zh: '描述' },
                  admin: {
                    description: {
                      en: 'Rich text body content for this tab.',
                      zh: '标签面板的富文本主体内容',
                    },
                  },
                },
              ],
            },
            {
              slug: 'prm-tabs-img',
              labels: {
                singular: { en: 'Image', zh: '图片' },
                plural: { en: 'Images', zh: '图片' },
              },
              fields: [
                {
                  name: 'image',
                  type: 'upload',
                  relationTo: 'media',
                  label: { en: 'Image', zh: '图片' },
                  admin: {
                    description: {
                      en: 'Image displayed in this tab panel.',
                      zh: '标签面板中展示的图片',
                    },
                  },
                },
              ],
            },
          ],
        },
      ],
    },
  ],
}
