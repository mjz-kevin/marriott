import type { Block } from 'payload'

import { CtaGroup } from '@/blocks/common/CtaGroup/config'
import { blockDbName } from '@/utilities/dbName'
import { Disclaimer } from '@/blocks/common/Disclaimer/config'
import { buildConsoleAssetURL } from '@/utilities/buildConsoleAssetURL'

export const PromoFooter: Block = {
  slug: 'promo-footer',
  dbName: blockDbName('promo_footer'),
  labels: {
    singular: { en: 'Promo Footer', zh: '促销页脚' },
    plural: { en: 'Promo Footers', zh: '促销页脚列表' },
  },
  admin: {
    images: {
      thumbnail: buildConsoleAssetURL('/static/img/blocks/thumbnails/promo-footer.jpeg'),
    },
  },
  fields: [
    {
      name: 'promoFooterSections',
      type: 'blocks',
      label: { en: 'Promo Footer Sections', zh: '页脚内容区块' },
      labels: {
        singular: { en: 'Promo Footer Section', zh: '页脚内容区块' },
        plural: { en: 'Promo Footer Sections', zh: '页脚内容区块列表' },
      },
      admin: {
        description: {
          en: 'Reorderable CTA group and disclaimer for the promo footer.',
          zh: '促销页脚的可排序行动召唤按钮组和免责声明内容',
        },
      },
      blocks: [CtaGroup, Disclaimer],
    },
  ],
}
