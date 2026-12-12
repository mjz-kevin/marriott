import type { Block } from 'payload'

import { CtaField } from '@/fields/CtaField'
import { buildConsoleAssetURL } from '@/utilities/buildConsoleAssetURL'

/**
 * Reusable block: one or more CTAs sharing the standard CtaField shape (label, target URL, disabled).
 * Intended for nesting inside collection `sections` or another block's `blocks` field.
 */
export const CtaGroup: Block = {
  slug: 'cta-group',
  labels: {
    singular: { en: 'CTA Group', zh: '按钮组' },
    plural: { en: 'CTA Groups', zh: '按钮组列表' },
  },
  admin: {
    images: {
      thumbnail: buildConsoleAssetURL('/static/img/blocks/thumbnails/cta-group.jpeg'),
    },
  },
  fields: [
    {
      name: 'ctas',
      type: 'array',
      label: { en: 'Ctas', zh: '按钮组' },
      labels: {
        singular: { en: 'CTA', zh: '按钮' },
        plural: { en: 'CTAs', zh: '按钮列表' },
      },
      fields: CtaField().fields,
      admin: {
        description: {
          en: 'Call-to-action buttons in display order.',
          zh: '按显示顺序排列的行动召唤按钮集合',
        },
      },
    },
  ],
}
