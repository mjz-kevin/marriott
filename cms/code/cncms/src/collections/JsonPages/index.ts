import type { CollectionConfig } from 'payload'
import { commonCollectionFields } from '@/fields/commonCollectionFields'
import { slugField } from '@/fields/slug'
import { jsonPagesAccess } from '@/access/rbac/collection-access'
import { createdByField, setCreatedBy } from '@/fields/createdBy'

export const JsonPages: CollectionConfig = {
  slug: 'json-pages',
  graphQL: { singularName: 'JsonPage' },
  custom: {
    subgraph: { exposed: true },
    cache: {
      cacheInvalidation: {
        fields: ['id', 'slug'],
      },
    },
    listFilterAllowlist: ['slug', 'title', 'createdBy'],
  },
  admin: {
    useAsTitle: 'title',
    defaultColumns: ['title', 'slug', 'updatedAt'],
    group: {
      zh: '页面内容管理',
      en: 'Page Management',
    },
  },
  labels: {
    singular: { en: 'JSON Page', zh: 'JSON 页面' },
    plural: { en: 'JSON Pages', zh: 'JSON 页面列表' },
  },
  access: jsonPagesAccess(),
  fields: [
    {
      type: 'tabs',
      tabs: [
        {
          label: {
            zh: '元数据',
            en: 'Metadata',
          },
          fields: commonCollectionFields(),
        },
        {
          label: { en: 'Experience', zh: '内容配置' },
          fields: [
            {
              name: 'content',
              type: 'json',
              label: { en: 'Content', zh: '内容' },
              localized: true,
              admin: {
                description: {
                  en: 'JSON content for the page.',
                  zh: '页面的 JSON 内容',
                },
              },
            },
          ],
        },
      ],
    },
    ...slugField(),
    createdByField,
  ],
  hooks: {
    beforeChange: [setCreatedBy],
  },
  disableBulkEdit: true,
}
