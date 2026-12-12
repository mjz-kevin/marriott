import type { Block } from 'payload'
import { UrlField } from '@/fields/UrlField'
import { TrackingField } from '@/fields/TrackingField'
import { buildConsoleAssetURL } from '@/utilities/buildConsoleAssetURL'

export const OptionCardBlock: Block = {
  slug: 'option-card',
  interfaceName: 'OptionCardBlock',
  labels: {
    singular: { en: 'Option Card', zh: '选项卡片' },
    plural: { en: 'Option Cards', zh: '选项卡片列表' },
  },
  admin: {
    images: { thumbnail: buildConsoleAssetURL('/static/img/blocks/thumbnails/option-card.jpeg') },
  },
  fields: [
    {
      type: 'tabs',
      tabs: [
        {
          label: { en: 'Contents', zh: '内容配置' },
          fields: [
            {
              name: 'title',
              type: 'text',
              label: { en: 'Title', zh: '标题' },
              localized: true,
              admin: {
                description: {
                  en: 'Option label text.',
                  zh: '选项的标签文本',
                },
              },
            },
            {
              name: 'icon',
              type: 'upload',
              label: { en: 'Icon', zh: '图标' },
              relationTo: 'media',
              admin: {
                description: {
                  en: 'Icon displayed next to the option.',
                  zh: '选项旁显示的图标',
                },
              },
            },
          ],
        },
        {
          label: { en: 'Destinations', zh: '跳转配置' },
          fields: [UrlField({ name: 'target' })],
        },
        {
          label: { en: 'Trackings', zh: '埋点配置' },
          fields: [TrackingField()],
        },
      ],
    },
  ],
}
