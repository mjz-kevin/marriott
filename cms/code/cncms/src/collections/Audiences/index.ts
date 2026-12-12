import type { CollectionConfig } from 'payload'

import { audiencesAccess } from '@/access/rbac/collection-access'
import { slugField } from '@/fields/slug'

import { preventDeleteWhenReferenced } from './hooks/preventDeleteWhenReferenced'
import { validateRuleTree } from './hooks/validateRuleTree'

/**
 * Top-level row that bundles a rule tree (over `audience-parameters`) under a
 * named, reusable handle. Content references audiences from `*AudVar`
 * variants and `audienceTargeting` blocks; the federation resolver evaluates
 * each referenced audience once per request.
 */
export const Audiences: CollectionConfig = {
  slug: 'audiences',
  graphQL: { singularName: 'Audience' },
  custom: {
    cache: {
      cacheInvalidation: {
        fields: ['id', 'slug'],
      },
    },
  },
  labels: {
    singular: { en: 'Audience', zh: '人群包' },
    plural: { en: 'Audiences', zh: '人群包列表' },
  },
  admin: {
    useAsTitle: 'name',
    defaultColumns: ['name', 'slug', 'activeInd', 'updatedAt'],
    group: {
      zh: '细分人群管理',
      en: 'Audience Management',
    },
    description: {
      en: 'A user group and its grouping rules (criteria, dimensions).',
      zh: '由用户分组及其规则（筛选条件、维度）组成的人群包',
    },
  },
  hooks: {
    beforeChange: [validateRuleTree],
    beforeDelete: [preventDeleteWhenReferenced],
  },
  access: audiencesAccess,
  fields: [
    {
      name: 'name',
      type: 'text',
      label: { en: 'Name', zh: '名称' },
      required: true,
      admin: {
        description: {
          en: 'Admin title (e.g. "Gold members in Shanghai").',
          zh: '显示名称（例如："上海地区的黄金会员"）',
        },
      },
    },
    {
      name: 'rules',
      type: 'json',
      label: { en: 'Audience Rules', zh: '人群规则' },
      required: true,
      admin: {
        description: {
          en: 'Rule tree composed over audience parameters.',
          zh: '基于人群参数组合而成的规则树，用于定义人群筛选条件',
        },
        components: {
          Field: '@/components/admin/AudienceRuleBuilder/client#AudienceRuleBuilder',
        },
      },
    },
    {
      name: 'description',
      type: 'textarea',
      label: { en: 'Description', zh: '描述' },
    },
    {
      name: 'activeInd',
      type: 'checkbox',
      label: { en: 'Active Indicator', zh: '启用' },
      defaultValue: true,
      admin: {
        description: {
          en: 'Inactive audiences never match.',
          zh: '标记人群包是否生效；停用的人群包不会匹配任何用户，也无法被新的投放规则引用',
        },
      },
    },
    ...slugField('name', { position: 'main' }),
  ],
  disableBulkEdit: true,
}
