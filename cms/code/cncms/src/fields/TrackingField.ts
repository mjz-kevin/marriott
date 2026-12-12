import { BlocksField } from 'payload'
import { MerchandiseTrackingBlock } from '@/blocks/common/trackings/MerchandiseTracking'
import { PageTrackingBlock } from '@/blocks/common/trackings/PageTracking'

export const TrackingField = (overrides?: Partial<BlocksField>): BlocksField => ({
  name: 'trackings',
  label: { en: 'Trackings', zh: '埋点配置' },
  labels: {
    singular: { en: 'Tracking', zh: '埋点' },
    plural: { en: 'Trackings', zh: '埋点列表' },
  },
  type: 'blocks',
  blocks: [MerchandiseTrackingBlock, PageTrackingBlock],
  admin: {
    description: {
      en: 'Trackings for the current block.',
      zh: '当前模块的用户行为追踪配置',
    },
  },
  ...overrides,
})
