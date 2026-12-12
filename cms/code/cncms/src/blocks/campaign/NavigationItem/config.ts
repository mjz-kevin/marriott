import type { Block } from 'payload'

import { UrlField } from '@/fields/UrlField'
import { blockDbName } from '@/utilities/dbName'
import { BlockTabsField } from '@/fields/BlockTabsField'
import { buildConsoleAssetURL } from '@/utilities/buildConsoleAssetURL'

export const NavigationItem: Block = {
  slug: 'navigation-item',
  dbName: blockDbName('nav_item'),
  labels: {
    singular: { en: 'Navigation Item', zh: '导航项' },
    plural: { en: 'Navigation Items', zh: '导航列表' },
  },
  admin: {
    images: {
      thumbnail: buildConsoleAssetURL('/static/img/blocks/thumbnails/navigation-item.jpeg'),
    },
  },
  fields: [
    {
      name: 'anchorId',
      type: 'text',
      label: {
        en: 'Anchor ID (Not used by the current MVP version)',
        zh: '锚点 ID（当前MVP版本未启用）',
      },
      admin: {
        description: {
          en: 'In-page section ID this nav button scrolls to (e.g. "promo-details" or "会员权益"). Must match the anchor ID on a section block on the same page. Use for hash navigation (#anchorId); leave empty when using only an external URL.',
          zh: '导航按钮点击后滚动到的页面区块 ID（例如 "promo-details" 或 "会员权益"）。需与同一页面中区块的锚点 ID 匹配，用于实现页面内锚点导航（格式为#锚点ID）；若仅使用外部 URL 则留空。',
        },
      },
      validate: (value: string | null | undefined) => {
        if (!value) return true
        if (typeof value !== 'string') return 'Anchor ID must be a string'
        if (!/^(?:[a-z]|\p{Script=Han})(?:[a-z0-9-]|\p{Script=Han})*$/u.test(value)) {
          return 'Use lowercase letters, Chinese characters, numbers, and hyphens; must start with a lowercase letter or Chinese character.'
        }
        return true
      },
    },
    BlockTabsField({
      idPrefix: 'navigation-item',
      contentFields: [
        {
          name: 'navItemElements',
          type: 'blocks',
          label: { en: 'Navigation Item Elements', zh: '导航项元素' },
          labels: {
            singular: { en: 'Navigation Item Element', zh: '导航项元素' },
            plural: { en: 'Navigation Item Elements', zh: '导航项元素列表' },
          },
          admin: {
            description: {
              en: 'Reorderable icon, titles, and link for this navigation button.',
              zh: '导航按钮中可调整顺序的图标、标题和链接配置',
            },
          },
          blocks: [
            {
              slug: 'nav-itm-icn',
              labels: { singular: { en: 'Icon', zh: '图标' }, plural: { en: 'Icons', zh: '图标' } },
              fields: [
                {
                  name: 'icon',
                  type: 'upload',
                  relationTo: 'media',
                  label: { en: 'Icon', zh: '图标' },
                  admin: {
                    description: {
                      en: 'Optional icon image shown on the navigation button.',
                      zh: '导航按钮上显示的可选图标',
                    },
                  },
                },
              ],
            },
            {
              slug: 'nav-itm-ttls',
              labels: {
                singular: { en: 'Titles', zh: '标题组' },
                plural: { en: 'Titles', zh: '标题组' },
              },
              fields: [
                {
                  name: 'titles',
                  type: 'blocks',
                  label: { en: 'Title Blocks', zh: '标题区块' },
                  labels: {
                    singular: { en: 'Title Block', zh: '标题区块' },
                    plural: { en: 'Title Blocks', zh: '标题区块列表' },
                  },
                  admin: {
                    description: {
                      en: 'Main and sub title lines for the navigation button.',
                      zh: '导航按钮的主标题和副标题配置',
                    },
                  },
                  blocks: [
                    {
                      slug: 'nav-itm-main-ttl',
                      labels: {
                        singular: { en: 'Main Title', zh: '主标题' },
                        plural: { en: 'Main Titles', zh: '主标题' },
                      },
                      fields: [
                        {
                          name: 'mainTitle',
                          type: 'richText',
                          label: { en: 'Main Title', zh: '主标题' },
                          admin: {
                            description: {
                              en: 'Primary label text for the navigation button.',
                              zh: '导航按钮的主要文本标签',
                            },
                          },
                        },
                      ],
                    },
                    {
                      slug: 'nav-itm-sub-ttl',
                      labels: {
                        singular: { en: 'Sub Title', zh: '副标题' },
                        plural: { en: 'Sub Titles', zh: '副标题' },
                      },
                      fields: [
                        {
                          name: 'subTitle',
                          type: 'richText',
                          label: { en: 'Sub Title', zh: '副标题' },
                          admin: {
                            description: {
                              en: 'Secondary line shown below the main title.',
                              zh: '主标题下方的补充文本',
                            },
                          },
                        },
                      ],
                    },
                  ],
                },
              ],
            },
            {
              slug: 'nav-itm-url',
              labels: { singular: { en: 'Link', zh: '链接' }, plural: { en: 'Links', zh: '链接' } },
              fields: [
                {
                  ...UrlField({ name: 'url' }),
                  label: { en: 'URL', zh: '链接地址' },
                  admin: {
                    description: {
                      en: 'External destination URL. For same-page scroll links, leave empty and set Anchor ID on the navigation item instead.',
                      zh: '外部目标链接。如为页面内滚动链接，请留空并在导航项上设置锚点 ID。',
                    },
                  },
                },
              ],
            },
          ],
        },
      ],
    }),
  ],
}
