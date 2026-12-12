import type { Block } from 'payload'
import { TrackingField } from '@/fields/TrackingField'
import { buildConsoleAssetURL } from '@/utilities/buildConsoleAssetURL'

export const MiniCardBlock: Block = {
  slug: 'mini-card',
  interfaceName: 'MiniCardBlock',
  labels: {
    singular: { en: 'Mini Card', zh: '迷你卡' },
    plural: { en: 'Mini Cards', zh: '迷你卡列表' },
  },
  admin: {
    images: { thumbnail: buildConsoleAssetURL('/static/img/blocks/thumbnails/mini-card.jpeg') },
  },
  fields: [
    {
      type: 'tabs',
      tabs: [
        {
          label: { en: 'Contents', zh: '内容配置' },
          fields: [
            {
              name: 'style',
              type: 'select',
              label: { en: 'Style', zh: '样式' },
              options: [
                { label: 'White', value: 'white' },
                { label: 'Coral', value: 'coral' },
                { label: 'Green', value: 'green' },
                { label: 'Blue', value: 'blue' },
                { label: 'Yellow', value: 'yellow' },
              ],
              admin: {
                description: {
                  en: 'Visual style preset for the card.',
                  zh: '卡片的视觉风格预设',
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
                  en: 'Small icon displayed on the card.',
                  zh: '卡片上显示的图标',
                },
              },
            },
            {
              name: 'title',
              type: 'text',
              label: { en: 'Title', zh: '标题' },
              localized: true,
              admin: {
                description: {
                  en: 'Card heading text.',
                  zh: '卡片的核心标题文本',
                },
              },
            },
            {
              name: 'body',
              type: 'text',
              label: { en: 'Body', zh: '正文' },
              localized: true,
              admin: {
                description: {
                  en: 'Supporting text below the title.',
                  zh: '标题下方的补充说明文案',
                },
              },
            },
          ],
        },
        {
          label: { en: 'Destinations', zh: '跳转配置' },
          fields: [
            {
              name: 'target',
              type: 'group',
              label: { en: 'Target', zh: '跳转目标' },
              admin: {
                description: {
                  en: 'Navigation target when the card is tapped.',
                  zh: '点击卡片时的导航目标',
                },
              },
              fields: [
                {
                  name: 'type',
                  type: 'select',
                  label: { en: 'Type', zh: '打开方式' },
                  options: [
                    { label: 'Open Deeplink', value: 'openDeeplink' },
                    { label: 'Open Bottom Sheet', value: 'openBottomSheet' },
                  ],
                  admin: {
                    description: {
                      en: 'How the target is opened.',
                      zh: '目标链接的打开方式',
                    },
                  },
                },
                {
                  name: 'value',
                  type: 'text',
                  label: { en: 'Value', zh: '目标值' },
                  admin: {
                    description: {
                      en: 'Deeplink URL or bottom sheet identifier.',
                      zh: 'APP原生链接 或底部弹窗标识',
                    },
                  },
                },
              ],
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
