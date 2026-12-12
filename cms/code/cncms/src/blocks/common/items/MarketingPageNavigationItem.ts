import type { Block } from 'payload'
import { TrackingField } from '@/fields/TrackingField'
import { blockDbName } from '@/utilities/dbName'
import { buildConsoleAssetURL } from '@/utilities/buildConsoleAssetURL'

export const MarketingPageNavigationItemBlock: Block = {
  slug: 'marketing-pageNavigation-item',
  labels: {
    singular: { en: 'Marketing Page Navigation Item', zh: '营销页导航项' },
    plural: { en: 'Marketing Page Navigation Items', zh: '营销页导航项列表' },
  },
  dbName: blockDbName('marketing_pgnav_item'),
  interfaceName: 'MarketingPageNavigationItemBlock',
  admin: {
    images: {
      thumbnail: buildConsoleAssetURL(
        '/static/img/blocks/thumbnails/marketing-pageNavigation-item.jpeg',
      ),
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
              name: 'name',
              type: 'text',
              label: { en: 'Name', zh: '导航名称' },
              localized: true,
              admin: {
                description: {
                  en: 'Display label for this navigation entry.',
                  zh: '此导航项的显示标签',
                },
              },
            },
            {
              name: 'targetId',
              type: 'text',
              label: { en: 'Target Id', zh: '目标锚点 ID' },
              admin: {
                description: {
                  en: 'Anchor or section identifier for in-page navigation.',
                  zh: '用于页面内导航的锚点或区块标识，配置前需与APP技术人员获取相关信息。',
                },
              },
            },
            {
              name: 'page',
              type: 'relationship',
              label: { en: 'Page', zh: '目标页面' },
              relationTo: 'marketing-pages',
              admin: {
                description: {
                  en: 'Marketing page this item links to.',
                  zh: '该导航项链接到的页面',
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
