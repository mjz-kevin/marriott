import type { GroupField } from 'payload'
import { HeroBannerBlock } from '@/blocks/common/banners/HeroBanner'
import { TrackingField } from '@/fields/TrackingField'
import { withAudienceTargeting } from '@/fields/audiences/withAudienceTargeting'

/**
 * Carousel group field — a list of hero-banner slides with audience targeting
 * and tracking. Used as a top-level field on LoyaltyPages.
 */
export const CarouselField = (overrides?: Partial<GroupField>): GroupField => ({
  name: 'carousel',
  type: 'group',
  label: { en: 'Carousel', zh: '轮播组件' },
  fields: [
    {
      type: 'tabs',
      tabs: [
        {
          label: { en: 'Items', zh: '条目' },
          fields: [
            {
              name: 'items',
              type: 'blocks',
              label: { en: 'Items', zh: '条目' },
              labels: {
                singular: { en: 'Item', zh: '条目' },
                plural: { en: 'Items', zh: '条目列表' },
              },
              blocks: [withAudienceTargeting(HeroBannerBlock)],
              admin: {
                description: {
                  en: 'Slides displayed in the carousel rotation. Each banner can be targeted to one or more audiences; only matching banners are returned at request time.',
                  zh: '轮播中展示的横幅内容，每个横幅可定向至一个或多个人群包；请求时仅返回匹配当前用户的横幅',
                },
              },
            },
          ],
        },
        {
          label: { en: 'Trackings', zh: '埋点配置' },
          description: '轮播组件的用户行为追踪配置',
          fields: [TrackingField()],
        },
      ],
    },
  ],
  admin: {
    description: {
      en: 'The carousel showed on the header',
      zh: '页面头部展示的轮播图',
    },
  },
  ...overrides,
})
