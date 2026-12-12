import type { Block } from 'payload'

import { PromoHeader } from '../PromoHeader/config'
import { PromoContent } from '../PromoContent/config'
import { PromoFooter } from '../PromoFooter/config'
import { blockDbName } from '@/utilities/dbName'
import { BlockTabsField } from '@/fields/BlockTabsField'
import { buildConsoleAssetURL } from '@/utilities/buildConsoleAssetURL'

export const PromoBanner: Block = {
  slug: 'promo-banner',
  labels: {
    singular: { en: 'Promo Banner', zh: '促销横幅' },
    plural: { en: 'Promo Banners', zh: '促销横幅列表' },
  },
  dbName: blockDbName('prm_banner'),
  admin: {
    images: {
      thumbnail: buildConsoleAssetURL('/static/img/blocks/thumbnails/promo-banner.jpeg'),
    },
  },
  fields: [
    BlockTabsField({
      idPrefix: 'promo-banner',
      contentFields: [
        {
          name: 'promoBannerSections',
          type: 'blocks',
          label: { en: 'Promo Banner Sections', zh: '促销横幅区块' },
          labels: {
            singular: { en: 'Promo Banner Section', zh: '促销横幅区块' },
            plural: { en: 'Promo Banner Sections', zh: '促销横幅区块列表' },
          },
          blocks: [PromoHeader, PromoContent, PromoFooter],
        },
      ],
    }),
  ],
}
