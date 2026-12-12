import type { Block } from 'payload'

export const PageTrackingBlock: Block = {
  slug: 'page-tracking',
  labels: {
    singular: { en: 'Page Tracking', zh: '页面埋点' },
    plural: { en: 'Page Trackings', zh: '页面埋点列表' },
  },
  interfaceName: 'PageTrackingBlock',
  fields: [
    {
      name: 'pageName',
      type: 'text',
      label: { en: 'Page Name', zh: '页面名称' },
      admin: {
        description: {
          en: 'Name of the target page.',
          zh: '目标页面的名称',
        },
      },
    },
  ],
}
