import type { Block } from 'payload'

export const DidiCallToActionButtonBlock: Block = {
  slug: 'didiCallToActionButton',
  interfaceName: 'DidiCallToActionButtonBlock',
  imageURL: '/static/img/blocks/thumbnails/didi-cta-button.png',
  imageAltText: 'Didi Call To Action Button',
  admin: {
    group: 'Campaigns',
  },
  labels: {
    singular: { en: 'Didi Call To Action Button', zh: '按钮' },
    plural: { en: 'Didi Call To Action Buttons', zh: '按钮列表' },
  },
  fields: [
    {
      name: 'label',
      type: 'text',
      required: true,
      label: { en: 'Button Text', zh: '按钮文字' },
      admin: {
        description: {
          en: 'e.g. "绑定账号，参与活动"',
          zh: '按钮上显示的文案，例如："绑定账号，参与活动"',
        },
      },
    },
    {
      name: 'url',
      type: 'text',
      required: true,
      label: { en: 'Button URL', zh: '按钮链接' },
    },
  ],
}
