import type { Block } from 'payload'

import { TemplatedText } from '@/blocks/common/TemplatedText/config'

export const ProgressBarBlock: Block = {
  slug: 'progress-bar',
  interfaceName: 'ProgressBarBlock',
  labels: {
    singular: { en: 'Progress Bar', zh: '进度条' },
    plural: { en: 'Progress Bars', zh: '进度条列表' },
  },
  fields: [
    {
      name: 'titleTemplate',
      type: 'blocks',
      label: { en: 'Title Template', zh: '标题模板' },
      labels: {
        singular: { en: 'Title Template', zh: '标题模板' },
        plural: { en: 'Title Templates', zh: '标题模板列表' },
      },
      maxRows: 1,
      blocks: [TemplatedText],
      admin: {
        description: {
          en: 'Title text for the progress bar. Include placeholder tokens (for example `{{percent}}`, `{{current}}`, `{{total}}`); the frontend replaces them when rendering.',
          zh: '进度条的标题文本，支持 {{percent}}、{{current}}、{{total}} 等占位符，前端渲染时会自动替换',
        },
      },
    },
    {
      name: 'footerTextTemplate',
      type: 'blocks',
      label: { en: 'Footer Text Template', zh: '页脚文本模板' },
      labels: {
        singular: { en: 'Footer Text Template', zh: '页脚文本模板' },
        plural: { en: 'Footer Text Templates', zh: '页脚文本模板列表' },
      },
      maxRows: 1,
      blocks: [TemplatedText],
      admin: {
        description: {
          en: 'Supporting text below the bar. Uses the same placeholder tokens as the title; values are substituted on the frontend at render time.',
          zh: '进度条下方的补充文本',
        },
      },
    },
  ],
}
