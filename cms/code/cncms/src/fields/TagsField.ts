import type { BlocksField } from 'payload'
import { RegularTagBlock } from '@/blocks/common/tags/RegularTag'
import { PointsPerNightTagBlock } from '@/blocks/common/tags/PointsPerNightTag'
import { AuctionQualifierTagBlock } from '@/blocks/common/tags/AuctionQualifierTag'

/**
 * Polymorphic tag indicator — a list of tag blocks, each with an icon and a
 * type-specific value (text label, points-per-night, or auction entry points).
 * Used in BannerBlock, PromoteCardBlock, VerticalCardBlock, etc.
 */
export const TagsField = (overrides?: Partial<BlocksField>): BlocksField => ({
  name: 'tags',
  type: 'blocks',
  label: { en: 'Tags', zh: '标签' },
  labels: {
    singular: { en: 'Tag', zh: '标签' },
    plural: { en: 'Tags', zh: '标签列表' },
  },
  blocks: [RegularTagBlock, PointsPerNightTagBlock, AuctionQualifierTagBlock],
  admin: {
    description: {
      en: 'Tag indicators displayed on this item.',
      zh: '显示在当前内容项上的标签',
    },
  },
  ...overrides,
})
