import type { Block } from 'payload'
import { buildConsoleAssetURL } from '@/utilities/buildConsoleAssetURL'

/**
 * Reusable legal or promotional disclaimer block with rich text body and display options.
 * Intended for nesting inside collection `sections` or another block's `blocks` field.
 */
export const Disclaimer: Block = {
  slug: 'disclaimer',
  labels: {
    singular: { en: 'Disclaimer', zh: '免责声明' },
    plural: { en: 'Disclaimers', zh: '免责声明列表' },
  },
  admin: {
    images: {
      thumbnail: buildConsoleAssetURL('/static/img/blocks/thumbnails/disclaimer.jpeg'),
    },
  },
  fields: [
    {
      name: 'heading',
      type: 'text',
      label: { en: 'Heading', zh: '标题' },
      admin: {
        description: {
          en: 'Optional title shown above the disclaimer, or as the collapsible panel label.',
          zh: '免责声明上方的可选标题，也可作为折叠面板的标签',
        },
      },
    },
    {
      name: 'body',
      type: 'richText',
      label: { en: 'Body', zh: '正文' },
      required: true,
      admin: {
        description: {
          en: 'Disclaimer copy (terms, eligibility, expiration, etc.).',
          zh: '免责声明内容（条款、参与资格、有效期等）',
        },
      },
    },
    {
      name: 'display',
      type: 'select',
      label: { en: 'Display', zh: '展示方式' },
      defaultValue: 'finePrint',
      options: [
        { label: 'Fine print', value: 'finePrint' },
        { label: 'Notice', value: 'notice' },
        { label: 'Callout', value: 'callout' },
      ],
      admin: {
        description: {
          en: 'Visual treatment hint for the consuming frontend.',
          zh: '前端使用的视觉呈现方式提示',
        },
      },
    },
    {
      name: 'semanticRole',
      type: 'select',
      label: { en: 'Semantic Role', zh: '无障碍访问' },
      defaultValue: 'disclaimer',
      options: [
        { label: 'Disclaimer', value: 'disclaimer' },
        { label: 'Note', value: 'note' },
        { label: 'Footnote', value: 'footnote' },
      ],
      admin: {
        description: {
          en: 'Accessibility role hint (maps to region/note semantics on the frontend).',
          zh: '无障碍访问角色提示（映射到前端的区域 / 注释语义）',
        },
      },
    },
    {
      name: 'collapsible',
      type: 'checkbox',
      label: { en: 'Collapsible', zh: '是否可折叠' },
      defaultValue: false,
      admin: {
        description: {
          en: 'When enabled, the disclaimer is shown in a collapsible panel.',
          zh: '启用后，免责声明将以可折叠面板形式展示',
        },
      },
    },
    {
      name: 'defaultExpanded',
      type: 'checkbox',
      label: { en: 'Default Expanded', zh: '默认展开' },
      defaultValue: false,
      admin: {
        condition: (_, siblingData) => Boolean(siblingData?.collapsible),
        description: {
          en: 'When collapsible, start with the panel open.',
          zh: '可折叠时，面板的初始展开状态',
        },
      },
    },
    {
      name: 'anchorId',
      type: 'text',
      label: {
        en: 'Anchor ID (Not used by the current MVP version)',
        zh: '锚点 ID（当前MVP版本未启用）',
      },
      admin: {
        description: {
          en: 'Optional HTML ID for in-page links (e.g. "offer-terms" or "活动细则"). Use lowercase letters, Chinese characters, numbers, and hyphens only.',
          zh: '用于页面内链接的可选 HTML ID（例如 "offer-terms" 或 "活动细则"），仅允许小写字母、中文、数字和连字符',
        },
      },
      validate: (value: string | null | undefined) => {
        if (!value) return true
        if (typeof value !== 'string') return 'Anchor ID must be a string'
        if (!/^(?:[a-z]|\p{Script=Han})(?:[a-z0-9-]|\p{Script=Han})*$/u.test(value)) {
          return 'Use lowercase letters, Chinese characters, numbers, and hyphens; must start with a lowercase letter or Chinese character.'
        }
        return true
      },
    },
    {
      name: 'lastUpdated',
      type: 'date',
      label: { en: 'Last Updated', zh: '最后更新时间' },
      admin: {
        description: {
          en: 'Optional date the disclaimer text was last revised (for compliance display).',
          zh: '免责声明文本的最后修订日期（用于合规展示）',
        },
        date: { pickerAppearance: 'dayOnly' },
      },
    },
  ],
}
