import type { Block } from 'payload'
import { TagsField } from '@/fields/TagsField'
import { CtaField } from '@/fields/CtaField'
import { UrlField } from '@/fields/UrlField'
import { TrackingField } from '@/fields/TrackingField'
import { buildConsoleAssetURL } from '@/utilities/buildConsoleAssetURL'
import { audienceVariantsField } from '@/fields/audiences/audienceVariantsField'

export const HeroBannerBlock: Block = {
  slug: 'hero-banner',
  interfaceName: 'HeroBannerBlock',
  labels: {
    singular: { en: 'Hero Banner', zh: '首屏横幅' },
    plural: { en: 'Hero Banners', zh: '首屏横幅列表' },
  },
  admin: {
    images: { thumbnail: buildConsoleAssetURL('/static/img/blocks/thumbnails/hero-banner.jpeg') },
  },
  fields: [
    {
      type: 'tabs',
      tabs: [
        {
          label: { en: 'Tags', zh: '标签' },
          fields: [TagsField()],
        },
        {
          label: { en: 'Contents', zh: '内容' },
          fields: [
            ...audienceVariantsField({
              name: 'title',
              baseField: {
                name: 'title',
                type: 'textarea',
                label: { en: 'Title', zh: '标题' },
                localized: true,
                admin: {
                  description: {
                    en: 'Banner headline text.',
                    zh: '横幅的标题文本',
                  },
                },
              },
            }),
            {
              name: 'body',
              type: 'textarea',
              label: { en: 'Body', zh: '正文' },
              localized: true,
              admin: {
                description: {
                  en: 'Supporting text displayed below the banner title.',
                  zh: '标题下方的补充说明文本',
                },
              },
            },

            {
              name: 'image',
              type: 'upload',
              label: { en: 'Image', zh: '图片' },
              relationTo: 'media',
              admin: {
                description: {
                  en: 'Banner hero image.',
                  zh: '横幅的首屏主图',
                },
              },
            },
          ],
        },
        {
          label: { en: 'Destinations', zh: '跳转配置' },
          fields: [CtaField(), UrlField({ name: 'target' })],
        },
        {
          label: { en: 'Countdown', zh: '倒计时' },
          fields: [
            {
              name: 'endDateTime',
              type: 'date',
              label: { en: 'End Date Time', zh: '结束时间' },
              admin: {
                description: {
                  en: 'Countdown timer end date and time.',
                  zh: '倒计时的截止日期与时间',
                },
                date: { pickerAppearance: 'dayAndTime' },
              },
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
