import type { Block } from 'payload'

import { audienceVariantsField } from '@/fields/audiences/audienceVariantsField'
import { CtaField } from '@/fields/CtaField'
import { arrayDbName, blockDbName } from '@/utilities/dbName'

/**
 * Benefit card with a rich-text header, optional audience-personalized tag, and collapsible body.
 */
export const BenefitCard: Block = {
  slug: 'benefit-card',
  labels: {
    singular: { en: 'Benefit Card', zh: '权益卡' },
    plural: { en: 'Benefit Cards', zh: '权益卡列表' },
  },
  dbName: blockDbName('bnft_card'),
  fields: [
    {
      name: 'tagPlacement',
      type: 'select',
      label: { en: 'Tag Placement', zh: '标签位置' },
      defaultValue: 'topRight',
      options: [
        { label: 'Top left', value: 'topLeft' },
        { label: 'Top right', value: 'topRight' },
        { label: 'Bottom left', value: 'bottomLeft' },
        { label: 'Bottom right', value: 'bottomRight' },
      ],
      admin: {
        description: {
          en: 'Where the tag is positioned on the card (independent of header/body layout).',
          zh: '标签在卡片上的位置（独立于头部 / 主体布局）',
        },
      },
    },
    ...audienceVariantsField({
      name: 'tag',
      variantsDbName: arrayDbName('tag_av'),
      variantsDescription: {
        en: 'Override the tag copy for specific audiences. Most-specific match wins at request time.',
        zh: '可为特定人群包设置标签文案；页面请求时，匹配粒度最精细的规则优先生效。',
      },
      baseField: {
        name: 'tag',
        type: 'richText',
        label: { en: 'Tag', zh: '标签' },
        admin: {
          description: {
            en: 'Optional tag label shown on the card (e.g. offer badge).',
            zh: '卡片上显示的可选标签文本（如优惠徽章）',
          },
        },
      },
    }),
    {
      name: 'header',
      type: 'group',
      label: { en: 'Header', zh: '卡片头部配置' },
      fields: [
        {
          name: 'eyebrow',
          type: 'richText',
          label: { en: 'Eyebrow', zh: '眉标' },
          admin: {
            description: {
              en: 'Short line above the title.',
              zh: '标题上方的短文本提示',
            },
          },
        },
        {
          name: 'title',
          type: 'richText',
          label: { en: 'Title', zh: '标题' },
          admin: {
            description: {
              en: 'Primary card headline.',
              zh: '卡片的核心标题',
            },
          },
        },
        {
          name: 'subtitle',
          type: 'richText',
          label: { en: 'Subtitle', zh: '副标题' },
          admin: {
            description: {
              en: 'Supporting line below the title.',
              zh: '主标题下方的补充说明文本',
            },
          },
        },
      ],
    },
    {
      name: 'body',
      type: 'group',
      label: { en: 'Body', zh: '主体配置' },
      fields: [
        {
          name: 'collapsible',
          type: 'checkbox',
          label: { en: 'Collapsible', zh: '是否可折叠' },
          defaultValue: false,
          admin: {
            description: {
              en: 'When enabled, the body is shown in a collapsible panel.',
              zh: '启用后，主体内容将以可折叠面板形式展示',
            },
          },
        },
        {
          name: 'defaultExpanded',
          type: 'checkbox',
          label: { en: 'Default Expanded', zh: '默认展开状态' },
          defaultValue: false,
          admin: {
            condition: (_, siblingData) => Boolean(siblingData?.collapsible),
            description: {
              en: 'When collapsible, start with the body expanded.',
              zh: '当设置为可折叠时，主体内容的初始展开状态',
            },
          },
        },
        {
          name: 'content',
          type: 'richText',
          label: { en: 'Content', zh: '正文内容' },
          admin: {
            description: {
              en: 'Main body copy below the header.',
              zh: '头部下方的主体文本内容',
            },
          },
        },
        {
          name: 'bodySections',
          type: 'blocks',
          label: { en: 'Body Sections', zh: '主体区块' },
          labels: {
            singular: { en: 'Body Section', zh: '主体区块' },
            plural: { en: 'Body Sections', zh: '主体区块列表' },
          },
          admin: {
            description: {
              en: 'Optional media or other elements in the body (not used for the tag).',
              zh: '主体内可选的媒体或其他元素（非标签用途）',
            },
          },
          blocks: [
            {
              slug: 'bnft-crd-icon',
              labels: {
                singular: { en: 'Icon', zh: '图标' },
                plural: { en: 'Icons', zh: '图标列表' },
              },
              fields: [
                {
                  name: 'icon',
                  type: 'upload',
                  label: { en: 'Icon', zh: '图标' },
                  relationTo: 'media',
                  admin: {
                    description: {
                      en: 'Icon or image in the card body.',
                      zh: '卡片主体中的图标或图片',
                    },
                  },
                },
              ],
            },
          ],
        },
        CtaField(),
      ],
    },
  ],
}
