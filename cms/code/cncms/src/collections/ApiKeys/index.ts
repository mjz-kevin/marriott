import type { CollectionConfig } from 'payload'
import { apiKeysAccess } from '@/access/rbac/collection-access'
import { generateKey } from './hooks/generateKey'

export const ApiKeys: CollectionConfig = {
  slug: 'api-keys',
  graphQL: false,
  admin: {
    useAsTitle: 'name',
    defaultColumns: ['name', 'active', 'expiresAt', 'lastUsedAt', 'updatedAt'],
    group: {
      zh: '系统管理',
      en: 'System Management',
    },
    description: {
      en: 'API keys for preview draft access via the subgraph. Pass the key as previewSecret in queries to fetch draft content.',
      zh: '用于通过子图预览草稿内容的 API 密钥。在查询时将密钥作为 previewSecret 参数传入即可获取草稿内容。',
    },
  },
  labels: {
    singular: { en: 'Api Key', zh: '接口密钥' },
    plural: { en: 'Api Keys', zh: '接口密钥列表' },
  },
  hooks: {
    beforeValidate: [generateKey],
  },
  access: apiKeysAccess,
  fields: [
    {
      name: 'name',
      type: 'text',
      label: { en: 'Name', zh: '名称' },
      required: true,
      admin: {
        description: {
          en: 'Human-readable label (e.g., "Bonvoy App - Staging").',
          zh: '便于识别的名称（如"Bonvoy App - Staging"）。',
        },
      },
    },
    {
      name: 'key',
      type: 'text',
      label: { en: 'Key', zh: '密钥' },
      unique: true,
      index: true,
      admin: {
        description: {
          en: 'The API key value. Auto-generated on creation (cncms_pk_ prefix). Read-only after creation.',
          zh: '密钥值，创建时自动生成（前缀 cncms_pk_），创建后不可修改。',
        },
        readOnly: true,
        condition: (_data, siblingData) => Boolean(siblingData?.key),
      },
    },
    {
      name: 'active',
      type: 'checkbox',
      label: { en: 'Active', zh: '启用状态' },
      defaultValue: true,
      required: true,
      admin: {
        description: {
          en: 'Toggle to revoke access without deleting the record.',
          zh: '关闭后可撤销访问权限，无需删除记录。',
        },
      },
    },
    {
      name: 'expiresAt',
      type: 'date',
      label: { en: 'Expires At', zh: '过期时间' },
      admin: {
        description: {
          en: 'Optional expiration date. Leave empty for keys that never expire.',
          zh: '可选的过期日期，留空表示永不过期。',
        },
        date: { pickerAppearance: 'dayAndTime' },
      },
    },
    {
      name: 'lastUsedAt',
      type: 'date',
      label: { en: 'Last Used At', zh: '最后使用时间' },
      admin: {
        description: {
          en: 'Timestamp of last successful draft access using this key. Updated automatically.',
          zh: '最近一次使用该密钥成功访问草稿内容的时间，自动更新。',
        },
        readOnly: true,
        date: { pickerAppearance: 'dayAndTime' },
      },
    },
    {
      name: 'lastUsedInfo',
      type: 'json',
      label: { en: 'Last Used Info', zh: '最后使用信息' },
      admin: {
        description: {
          en: 'Context of last usage: { collection, slug, timestamp }. Updated automatically.',
          zh: '最近一次使用的上下文信息：{ collection, slug, timestamp }，自动更新。',
        },
        readOnly: true,
      },
    },
  ],
  disableBulkEdit: true,
}
