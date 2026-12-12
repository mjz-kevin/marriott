import type { GroupField } from 'payload'
import { UrlField } from './UrlField'
import { trackingFields } from './TrackingFields'

/**
 * Call-to-action button with a label and a destination URL.
 * Used across multiple blocks (HeroBanner, CampaignCard, PromoteCard, etc.).
 */
export const CtaField = (overrides?: Partial<GroupField>): GroupField => ({
  name: 'cta',
  type: 'group',
  label: { en: 'Cta', zh: '按钮' },
  fields: [
    {
      name: 'text',
      type: 'text',
      label: { en: 'Text', zh: '按钮文字' },
      localized: true,
      admin: {
        description: {
          en: 'Button label text.',
          zh: '按钮上显示的文案',
        },
      },
    },
    {
      name: 'ctaType',
      type: 'select',
      label: { en: 'Cta Type', zh: '按钮类型' },
      options: [
        { label: 'Button', value: 'button' },
        { label: 'Link', value: 'link' },
      ],
    },
    UrlField({ name: 'target' }),
    {
      name: 'disabled',
      type: 'checkbox',
      label: { en: 'Disabled', zh: '是否禁用' },
      defaultValue: false,
    },
    trackingFields({ scope: 'block', idPrefix: 'cta', defaultEventName: '' }),
  ],
  ...overrides,
})
