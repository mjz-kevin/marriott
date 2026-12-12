import type { Block } from 'payload'
import { TrackingField } from '@/fields/TrackingField'
import { buildConsoleAssetURL } from '@/utilities/buildConsoleAssetURL'

export const AuctionQualifierTagBlock: Block = {
  slug: 'auction-qualifier-tag',
  interfaceName: 'AuctionQualifierTagBlock',
  labels: {
    singular: { en: 'Auction Qualifier Tag', zh: '竞拍资格标签' },
    plural: { en: 'Auction Qualifier Tags', zh: '竞拍资格标签列表' },
  },
  admin: {
    images: {
      thumbnail: buildConsoleAssetURL('/static/img/blocks/thumbnails/auction-qualifier-tag.jpeg'),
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
                  en: 'Tag indicator icon.',
                  zh: '标签旁显示的图标',
                },
              },
            },
            {
              name: 'entryPoints',
              type: 'number',
              label: { en: 'Entry Points', zh: '准入积分' },
              admin: {
                description: {
                  en: 'Entry-point threshold for auction qualification.',
                  zh: '参与竞拍所需的最低积分门槛',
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
