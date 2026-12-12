import type { Block } from 'payload'
import { CampaignPageNavigationItemBlock } from '@/blocks/common/items/CampaignPageNavigationItem'
import { MarketingPageNavigationItemBlock } from '@/blocks/common/items/MarketingPageNavigationItem'
import { TrackingField } from '@/fields/TrackingField'
import { buildConsoleAssetURL } from '@/utilities/buildConsoleAssetURL'

export const PageNavigationBarBlock: Block = {
  slug: 'page-navigation-bar',
  interfaceName: 'PageNavigationBarBlock',
  labels: {
    singular: { en: 'Page Navigation Bar', zh: '横幅导航' },
    plural: { en: 'Page Navigation Bars', zh: '横幅导航列表' },
  },
  admin: {
    images: {
      thumbnail: buildConsoleAssetURL('/static/img/blocks/thumbnails/page-navigation-bar.jpeg'),
    },
  },
  fields: [
    {
      type: 'tabs',
      tabs: [
        {
          label: { en: 'Items', zh: '导航项配置' },
          fields: [
            {
              name: 'items',
              type: 'blocks',
              label: { en: 'Items', zh: '导航项列表' },
              labels: {
                singular: { en: 'Item', zh: '导航项' },
                plural: { en: 'Items', zh: '导航项列表' },
              },
              blocks: [CampaignPageNavigationItemBlock, MarketingPageNavigationItemBlock],
              admin: {
                description: {
                  en: 'Pages listed in the navigation menu.',
                  zh: '导航菜单中显示的页面 / 链接列表',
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
