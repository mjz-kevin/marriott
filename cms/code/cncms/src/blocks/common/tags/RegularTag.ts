import type { Block } from 'payload'
import { TrackingField } from '@/fields/TrackingField'
import { buildConsoleAssetURL } from '@/utilities/buildConsoleAssetURL'

export const RegularTagBlock: Block = {
  slug: 'regular-tag',
  interfaceName: 'RegularTagBlock',
  labels: {
    singular: { en: 'Regular Tag', zh: '常规标签' },
    plural: { en: 'Regular Tags', zh: '常规标签列表' },
  },
  admin: {
    images: { thumbnail: buildConsoleAssetURL('/static/img/blocks/thumbnails/regular-tag.jpeg') },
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
              name: 'text',
              type: 'text',
              label: { en: 'Text', zh: '标签文本' },
              localized: true,
              admin: {
                description: {
                  en: 'Tag label text.',
                  zh: '标签上显示的文字内容',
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
