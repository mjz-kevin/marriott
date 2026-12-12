import type { CollectionConfig } from 'payload'

import { audienceParametersAccess } from '@/access/rbac/collection-access'

import { validateOptions } from './hooks/validateOptions'

/**
 * Re-usable wire-key + value-type definition for audience rules.
 *
 * An audience-parameter declares one piece of viewer context (e.g.
 * `memberLevel: enum`, `memberPoints: number`, `geoCity: text`) that authors
 * can compose into rule trees on the `audiences` collection. The `key` is the
 * wire identifier — what `AudienceContext` JSON carries from the frontend —
 * and the `type` drives which operators the rule-builder offers.
 */
export const AudienceParameters: CollectionConfig = {
  slug: 'audience-parameters',
  graphQL: { singularName: 'AudienceParameter' },
  custom: {
    cache: {
      cacheInvalidation: {
        fields: ['id', 'key'],
      },
    },
  },
  labels: {
    singular: { en: 'Audience Parameter', zh: '人群参数' },
    plural: { en: 'Audience Parameters', zh: '人群参数列表' },
  },
  admin: {
    useAsTitle: 'label',
    defaultColumns: ['key', 'label', 'type', 'activeInd', 'updatedAt'],
    group: {
      zh: '细分人群管理',
      en: 'Audience Management',
    },
    description: {
      en: 'Re-usable parameters that audience rules compose over.',
      zh: '可供人群规则组合使用的可复用参数',
    },
  },
  hooks: {
    beforeChange: [validateOptions],
  },
  access: audienceParametersAccess,
  fields: [
    {
      name: 'key',
      type: 'text',
      label: { en: 'Key', zh: '标识符' },
      required: true,
      unique: true,
      index: true,
      admin: {
        description: {
          en: 'Wire identifier carried by AudienceContext (lowerCamelCase).',
          zh: '人群参数携带的唯一标识符，需使用小驼峰格式。',
        },
      },
    },
    {
      name: 'label',
      type: 'text',
      label: { en: 'Label', zh: '显示名称' },
      required: true,
      localized: true,
    },
    {
      name: 'description',
      type: 'textarea',
      label: { en: 'Description', zh: '说明描述' },
      localized: true,
    },
    {
      name: 'type',
      type: 'select',
      label: { en: 'Type', zh: '参数类型' },
      required: true,
      defaultValue: 'text',
      options: [
        { label: 'Text', value: 'text' },
        { label: 'Number', value: 'number' },
        { label: 'Boolean', value: 'boolean' },
        { label: 'Options', value: 'enum' },
        { label: 'Date / Time', value: 'dateTime' },
      ],
      admin: {
        description: {
          en: 'Drives which operators the rule-builder offers.',
          zh: '决定规则构建器中可使用的参数类型',
        },
      },
    },
    {
      name: 'source',
      type: 'select',
      label: { en: 'Source', zh: '数据来源' },
      required: true,
      defaultValue: 'wire',
      options: [
        { label: 'Wire (from frontend)', value: 'wire' },
        { label: 'Server (computed)', value: 'server' },
      ],
      admin: {
        description: {
          en: 'Where the value comes from at request time. Wire = supplied by the frontend in AudienceContext; Server = computed server-side via the chosen provider.',
          zh: '请求时该参数值的获取方式：前端传入 / 后端服务计算',
        },
      },
    },
    {
      name: 'serverProvider',
      type: 'select',
      label: { en: 'Server Provider', zh: '后端计算提供器' },
      required: false,
      options: [{ label: 'Current Date & Time (UTC)', value: 'currentDateTime' }],
      admin: {
        description: {
          en: 'Which server-side fact to compute. Required when source = Server.',
          zh: '指定后端计算该参数值的逻辑，数据来源为「后端」时必填',
        },
        condition: (_data, siblingData) => siblingData?.source === 'server',
      },
    },
    {
      name: 'options',
      type: 'array',
      label: { en: 'Options', zh: '可选项' },
      labels: {
        singular: { en: 'Option', zh: '可选项' },
        plural: { en: 'Options', zh: '可选项列表' },
      },
      admin: {
        description: {
          en: 'Allowed values for enum parameters. Rule values must match an option here, case-insensitive.',
          zh: '枚举类型参数的可选值集合，规则中的值需与列表中选项匹配（不区分大小写）',
        },
        condition: (_data, siblingData) => siblingData?.type === 'enum',
      },
      fields: [
        {
          type: 'row',
          fields: [
            {
              name: 'value',
              type: 'text',
              label: { en: 'Value', zh: '选项值' },
              required: true,
              admin: {
                width: '40%',
                description: {
                  en: 'Wire value (stable identifier), case-insensitive.',
                  zh: '用于前端传递的稳定标识符，不区分大小写',
                },
              },
            },
            {
              name: 'label',
              type: 'text',
              label: { en: 'Label', zh: '选项显示名称' },
              required: true,
              localized: true,
              admin: {
                width: '60%',
                description: {
                  en: 'Display label for editors.',
                  zh: '编辑者在界面中看到的选项名称',
                },
              },
            },
          ],
        },
      ],
    },
    {
      name: 'activeInd',
      type: 'checkbox',
      label: { en: 'Active Indicator', zh: '启用' },
      defaultValue: true,
      admin: {
        description: {
          en: 'Inactive parameters cannot be referenced by new rules.',
          zh: '标记参数是否可用，停用的参数无法被新的人群包引用',
        },
      },
    },
  ],
  disableBulkEdit: true,
}
