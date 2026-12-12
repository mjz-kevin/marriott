import type { Block } from 'payload'
import { BenefitCard } from '../BenefitCard/config'
import { PromoCard } from '../PromoCard/config'
import { withAudienceTargeting } from '@/fields/audiences/withAudienceTargeting'
import { PromoTabs } from '../PromoTabs/config'
import { CouponCard } from '../CouponCard/config'
import { CtaGroup } from '@/blocks/common/CtaGroup/config'
import { Disclaimer } from '@/blocks/common/Disclaimer/config'
import { AudioPlayerList } from '@/blocks/campaign/AudioPlayerList/config'
import { blockDbName } from '@/utilities/dbName'
import { buildConsoleAssetURL } from '@/utilities/buildConsoleAssetURL'

export const PromoContent: Block = {
  slug: 'promo-content',
  labels: {
    singular: { en: 'Promo Content', zh: '促销内容' },
    plural: { en: 'Promo Contents', zh: '促销内容列表' },
  },
  dbName: blockDbName('promo_cnt'),
  admin: {
    images: {
      thumbnail: buildConsoleAssetURL('/static/img/blocks/thumbnails/promo-content.jpeg'),
    },
  },
  fields: [
    {
      name: 'layoutType',
      type: 'select',
      label: { en: 'Layout Type', zh: '布局类型' },
      options: [
        { label: 'Carousel', value: 'carousel' },
        { label: 'Grid', value: 'grid' },
      ],
    },
    {
      name: 'backgroundImage',
      type: 'upload',
      label: { en: 'Background Image', zh: '背景图片' },
      relationTo: 'media',
      admin: {
        description: {
          en: 'Background image displayed behind the promo content',
          zh: '促销内容后方显示的背景图',
        },
      },
    },
    {
      name: 'ctaGroup',
      type: 'blocks',
      label: { en: 'Cta Group', zh: '按钮组' },
      labels: {
        singular: { en: 'CTA Group', zh: '按钮组' },
        plural: { en: 'CTA Groups', zh: '按钮组' },
      },
      blocks: [CtaGroup],
    },
    {
      name: 'promoContentSections',
      type: 'blocks',
      label: { en: 'Promo Content Sections', zh: '促销内容区块' },
      labels: {
        singular: { en: 'Promo Content Section', zh: '促销内容区块' },
        plural: { en: 'Promo Content Sections', zh: '促销内容区块' },
      },
      blocks: [
        withAudienceTargeting(PromoCard),
        withAudienceTargeting(BenefitCard),
        withAudienceTargeting({
          slug: 'promo-image',
          labels: {
            singular: { en: 'Promo Image', zh: '促销图片' },
            plural: { en: 'Promo Images', zh: '促销图片列表' },
          },
          fields: [
            {
              name: 'image',
              type: 'upload',
              relationTo: 'media',
              label: { en: 'Image', zh: '图片' },
              required: true,
            },
          ],
        }),
        withAudienceTargeting(PromoTabs),
        withAudienceTargeting(CouponCard),
        withAudienceTargeting(Disclaimer),
        withAudienceTargeting(AudioPlayerList),
      ],
    },
  ],
}
