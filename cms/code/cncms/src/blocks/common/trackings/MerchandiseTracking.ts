import type { Block } from 'payload'

export const MerchandiseTrackingBlock: Block = {
  slug: 'merchandise-tracking',
  labels: {
    singular: { en: 'Merchandise Tracking', zh: '商品埋点' },
    plural: { en: 'Merchandise Trackings', zh: '商品埋点列表' },
  },
  interfaceName: 'MerchandiseTrackingBlock',
  fields: [
    {
      name: 'lane',
      type: 'text',
      admin: {
        description: {
          en: 'Tracking placement name.',
          zh: '点位名称',
        },
      },
    },
    {
      name: 'type',
      type: 'text',
      admin: {
        description: {
          en: 'Campaign/activity type.',
          zh: '活动类型',
        },
      },
    },
    {
      name: 'msg',
      type: 'text',
      admin: {
        description: {
          en: 'Campaign name [CampaignName + Month + Year, e.g. SummerDemandGen0626].',
          zh: '活动名称 [CampaignName + Month + Year, ex.SummerDemandGen0626]',
        },
      },
    },
  ],
}
