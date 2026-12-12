import type { Block } from 'payload'
import { withAudienceTargeting } from '@/fields/audiences/withAudienceTargeting'

import { Cta } from '../../common/Cta/config'
import { NavigationItem } from '../NavigationItem/config'
import { audienceVariantsField } from '@/fields/audiences/audienceVariantsField'
import { arrayDbName, blockDbName } from '@/utilities/dbName'
import { buildConsoleAssetURL } from '@/utilities/buildConsoleAssetURL'

export const NavigationBanner: Block = {
  slug: 'navigation-banner',
  dbName: blockDbName('nav_banner'),
  labels: {
    singular: { en: 'Navigation Banner', zh: '导航横幅' },
    plural: { en: 'Navigation Banners', zh: '导航横幅列表' },
  },
  admin: {
    images: {
      thumbnail: buildConsoleAssetURL('/static/img/blocks/thumbnails/navigation-banner.jpeg'),
    },
  },
  fields: [
    ...audienceVariantsField({
      name: 'title',
      variantsDbName: arrayDbName('ttl_av'),
      variantsDescription: {
        en: 'Override the banner title for specific audiences. Most-specific match wins at request time.',
        zh: '可为特定人群包设置横幅标题；页面请求时，匹配粒度最精细的规则优先生效。',
      },
      baseField: {
        name: 'title',
        type: 'richText',
        label: { en: 'Banner Title', zh: '横幅标题' },
        admin: {
          description: {
            en: 'Default navigation banner heading shown to all viewers.',
            zh: '向所有用户展示的默认导航横幅标题',
          },
        },
      },
    }),
    {
      name: 'navItems',
      type: 'blocks',
      label: { en: 'Navigation Items', zh: '导航项' },
      labels: {
        singular: { en: 'Navigation Item', zh: '导航项' },
        plural: { en: 'Navigation Items', zh: '导航项列表' },
      },
      admin: {
        description: {
          en: 'In-page navigation buttons or links, each with optional audience targeting.',
          zh: '页面内的导航按钮或链接，每个项可配置定向人群',
        },
      },
      blocks: [withAudienceTargeting(NavigationItem)],
    },
    {
      name: 'footer',
      type: 'blocks',
      label: { en: 'Footer', zh: '页脚' },
      labels: {
        singular: { en: 'Footer', zh: '页脚' },
        plural: { en: 'Footers', zh: '页脚列表' },
      },
      admin: {
        description: {
          en: 'Optional footer row: CTA blocks or rich-text notes below the nav items.',
          zh: '导航项下方的可选底部区域，可放置行动召唤按钮或富文本说明',
        },
      },
      blocks: [
        Cta,
        {
          slug: 'navbar-ftr-notes',
          labels: {
            singular: { en: 'Footer Notes', zh: '页脚备注' },
            plural: { en: 'Footer Notes', zh: '页脚备注' },
          },
          fields: [
            {
              name: 'notes',
              type: 'richText',
              label: { en: 'Notes', zh: '备注' },
              admin: {
                description: {
                  en: 'Rich text for disclaimers, legal copy, or supplementary links in the banner footer.',
                  zh: '横幅底部栏的免责声明、法律条款或补充链接的富文本内容',
                },
              },
            },
          ],
        },
      ],
    },
  ],
}
