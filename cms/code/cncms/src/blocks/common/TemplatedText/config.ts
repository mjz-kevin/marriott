import type { Block } from 'payload'

import { blockDbName } from '@/utilities/dbName'

export const TemplatedText: Block = {
  slug: 'templated-text',
  labels: {
    singular: { en: 'Templated Text', zh: '模板文本' },
    plural: { en: 'Templated Texts', zh: '模板文本列表' },
  },
  dbName: blockDbName('template_text'),
  fields: [
    {
      name: 'textTemplate',
      type: 'text',
      label: { en: 'Text Template', zh: '文本模板' },
      required: true,
      admin: {
        description: {
          en: 'Use placeholder tokens like {{percent}}, {{current}}, {{total}}',
          zh: '支持占位符变量的文本内容，例如 {{percent}}、{{current}}、{{total}}',
        },
      },
    },
    {
      name: 'allowedTokens',
      type: 'select',
      label: { en: 'Allowed Tokens', zh: '允许的占位符' },
      hasMany: true,
      admin: {
        description: {
          en: 'Allowed placeholder tokens (variable values)',
          zh: '模板中支持使用的占位符变量（动态值）',
        },
      },
      options: [
        {
          label: '"tier"',
          value: 'tier',
        },
        {
          label: '"points"',
          value: 'points',
        },
        {
          label: '"years"',
          value: 'years',
        },
        {
          label: '"days"',
          value: 'days',
        },
        {
          label: '"room_nights"',
          value: 'room_nights',
        },
        {
          label: '"times"',
          value: 'times',
        },
      ],
    },
    {
      name: 'fallbacks',
      type: 'array',
      label: { en: 'Fallbacks', zh: '回退' },
      labels: {
        singular: { en: 'Fallback', zh: '回退项' },
        plural: { en: 'Fallbacks', zh: '回退项列表' },
      },
      fields: [
        {
          name: 'token',
          type: 'text',
          label: { en: 'Token', zh: '占位符' },
          required: true,
        },
        {
          name: 'value',
          type: 'text',
          label: { en: 'Value', zh: '备用值' },
        },
      ],
    },
  ],
}
