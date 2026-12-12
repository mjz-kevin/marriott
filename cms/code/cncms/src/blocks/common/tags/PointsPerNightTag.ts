import type { Block } from 'payload'
import { TrackingField } from '@/fields/TrackingField'
import { buildConsoleAssetURL } from '@/utilities/buildConsoleAssetURL'

export const PointsPerNightTagBlock: Block = {
  slug: 'points-per-night-tag',
  interfaceName: 'PointsPerNightTagBlock',
  labels: {
    singular: { en: 'Points Per Night Tag', zh: '房晚积分标签' },
    plural: { en: 'Points Per Night Tags', zh: '房晚积分标签列表' },
  },
  admin: {
    images: {
      thumbnail: buildConsoleAssetURL('/static/img/blocks/thumbnails/points-per-night-tag.jpeg'),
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
              name: 'pointsPerNight',
              type: 'number',
              label: { en: 'Points Per Night', zh: '房晚积分' },
              admin: {
                description: {
                  en: 'Points-per-night value displayed on the tag.',
                  zh: '参与积分兑换所需的最低积分门槛',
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
