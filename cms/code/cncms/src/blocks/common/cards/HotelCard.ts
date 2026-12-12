import type { Block } from 'payload'
import { TrackingField } from '@/fields/TrackingField'
import { buildConsoleAssetURL } from '@/utilities/buildConsoleAssetURL'

export const HotelCardBlock: Block = {
  slug: 'hotel-card',
  interfaceName: 'HotelCardBlock',
  labels: {
    singular: { en: 'Hotel Card', zh: '酒店卡片' },
    plural: { en: 'Hotel Cards', zh: '酒店卡片列表' },
  },
  admin: {
    images: { thumbnail: buildConsoleAssetURL('/static/img/blocks/thumbnails/hotel-card.jpeg') },
  },
  fields: [
    {
      type: 'tabs',
      tabs: [
        {
          label: { en: 'Contents', zh: '内容配置' },
          fields: [
            {
              name: 'hotelCodes',
              type: 'array',
              label: { en: 'Hotel Codes', zh: '酒店代码' },
              labels: {
                singular: { en: 'Hotel Code', zh: '酒店代码' },
                plural: { en: 'Hotel Codes', zh: '酒店代码列表' },
              },
              fields: [
                {
                  name: 'code',
                  type: 'text',
                  label: { en: 'Code', zh: '酒店代码' },
                  required: true,
                  admin: { description: { en: 'Hotel property code.', zh: '酒店物业代码' } },
                },
                TrackingField(),
              ],
              admin: {
                description: {
                  en: 'Hotel property codes shown in this card. App fetches hotel data for display. To show different hotels to different audiences (e.g. by points balance), add multiple HotelCard blocks to the list and use segment targeting on each card.',
                  zh: '此卡片展示的酒店代码列表。App 将根据这些代码拉取酒店数据并展示。如需向不同用户群体（如按积分余额区分）展示不同酒店，可在列表中添加多个酒店卡片，并为每个卡片配置人群包。',
                },
              },
            },
          ],
        },
      ],
    },
  ],
}
