import type { BlocksField } from 'payload'
import {
  CampaignCardBlock,
  PromotionCardBlock,
  HotelCardBlock,
  MiniCardBlock,
  VerticalCardBlock,
  CircularCardBlock,
  CobrandCardBlock,
  OptionCardBlock,
} from '@/blocks/common/cards'
import { withAudienceTargeting } from '@/fields/audiences/withAudienceTargeting'

/**
 * Reusable card list blocks field containing all card block types with segment targeting.
 * Used by MarketingSectionBlock sub-sections and any future contexts needing a card list.
 */
export const CardListField = (overrides?: Partial<BlocksField>): BlocksField => ({
  name: 'cardList',
  type: 'blocks',
  label: { en: 'Card List', zh: '卡片列表' },
  labels: {
    singular: { en: 'Card', zh: '卡片' },
    plural: { en: 'Cards', zh: '卡片列表' },
  },
  blocks: [
    withAudienceTargeting(CampaignCardBlock),
    withAudienceTargeting(PromotionCardBlock),
    withAudienceTargeting(HotelCardBlock),
    withAudienceTargeting(MiniCardBlock),
    withAudienceTargeting(VerticalCardBlock),
    withAudienceTargeting(CircularCardBlock),
    withAudienceTargeting(CobrandCardBlock),
    withAudienceTargeting(OptionCardBlock),
  ],
  admin: {
    description: {
      en: 'Cards displayed in this section. Each card can be targeted to one or more audiences.',
      zh: '此区域展示的卡片集合，每张卡片可定向至一个或多个人群包',
    },
  },
  ...overrides,
})
