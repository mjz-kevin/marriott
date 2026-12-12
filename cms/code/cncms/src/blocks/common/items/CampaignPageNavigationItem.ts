import type { Block } from 'payload'
import { UrlField } from '@/fields/UrlField'
import { TrackingField } from '@/fields/TrackingField'
import { blockDbName } from '@/utilities/dbName'
import { buildConsoleAssetURL } from '@/utilities/buildConsoleAssetURL'

export const CampaignPageNavigationItemBlock: Block = {
  slug: 'campaign-pageNavigation-item',
  labels: {
    singular: { en: 'Campaign Page Navigation Item', zh: '活动页导航项' },
    plural: { en: 'Campaign Page Navigation Items', zh: '活动页导航项列表' },
  },
  dbName: blockDbName('campaign_pgnav_item'),
  interfaceName: 'CampaignPageNavigationItemBlock',
  admin: {
    images: {
      thumbnail: buildConsoleAssetURL(
        '/static/img/blocks/thumbnails/campaign-pageNavigation-item.jpeg',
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
                  zh: '用于页面内导航的锚点或区块标识，配置前需与App技术人员获取相关信息。',
                },
              },
            },
            UrlField(),
            {
              name: 'page',
              type: 'relationship',
              label: { en: 'Page', zh: '目标页面' },
              relationTo: 'camp-templates',
              admin: {
                description: {
                  en: 'Campaign page this item links to.',
                  zh: '导航项链接到的页面',
                },
              },
              hidden: true,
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
