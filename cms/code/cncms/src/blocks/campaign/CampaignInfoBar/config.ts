import type { Block } from 'payload'

import { CtaField } from '@/fields/CtaField'
import { withAudienceTargeting } from '@/fields/audiences/withAudienceTargeting'
import { blockDbName } from '@/utilities/dbName'

/**
 * CampaignInfoBar is a block that displays a logo and re-orderable text or CTA sections.
 */
export const CampaignInfoBar: Block = {
  slug: 'campaign-info-bar',
  labels: {
    singular: { en: 'Campaign Info Bar', zh: '活动信息栏' },
    plural: { en: 'Campaign Info Bars', zh: '活动信息栏列表' },
  },
  dbName: blockDbName('info_bar'),
  fields: [
    {
      name: 'logo',
      type: 'upload',
      label: { en: 'Logo', zh: '图标' },
      relationTo: 'media',
    },
    {
      name: 'content',
      type: 'blocks',
      label: { en: 'Content', zh: '正文内容' },
      labels: {
        singular: { en: 'Content', zh: '正文内容' },
        plural: { en: 'Contents', zh: '正文内容列表' },
      },
      blocks: [
        withAudienceTargeting({
          slug: 'camp-info-bar-text',
          labels: {
            singular: { en: 'Text', zh: '文本' },
            plural: { en: 'Texts', zh: '文本列表' },
          },
          fields: [
            {
              name: 'text',
              type: 'richText',
              label: { en: 'Text', zh: '文本' },
            },
          ],
        }),
        withAudienceTargeting({
          slug: 'camp-info-bar-cta',
          labels: {
            singular: { en: 'CTA', zh: '按钮' },
            plural: { en: 'CTAs', zh: '按钮列表' },
          },
          fields: CtaField().fields,
        }),
      ],
    },
  ],
}
