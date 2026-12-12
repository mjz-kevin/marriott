import type { CollectionConfig } from 'payload'

import { PERMISSION_ACTIONS } from '@/access/rbac/types'

export const RbacPermissions: CollectionConfig = {
  slug: 'rbac-permissions',
  labels: {
    singular: { en: 'Rbac Permission', zh: '用户权限' },
    plural: { en: 'Rbac Permissions', zh: '用户权限列表' },
  },
  graphQL: {
    singularName: 'RbacPermission',
    pluralName: 'RbacPermissions',
  },
  admin: {
    useAsTitle: 'key',
    defaultColumns: ['key', 'collection', 'action', 'scope', 'description'],
    group: {
      zh: '系统管理',
      en: 'System Management',
    },
    hidden: ({ user }) => !user?.isAdmin,
  },
  access: {
    create: ({ req }) => Boolean((req.user as { isAdmin?: boolean } | undefined)?.isAdmin),
    read: ({ req }) => Boolean(req.user),
    update: ({ req }) => Boolean((req.user as { isAdmin?: boolean } | undefined)?.isAdmin),
    delete: ({ req }) => Boolean((req.user as { isAdmin?: boolean } | undefined)?.isAdmin),
  },
  fields: [
    {
      name: 'key',
      type: 'text',
      label: { en: 'Key', zh: '权限标识' },
      required: true,
      unique: true,
      index: true,
      admin: {
        description: {
          en: 'Permission key in format: collection:action[:scope]',
          zh: '权限唯一标识，格式为：collection:action[:scope]',
        },
        readOnly: true,
      },
    },
    {
      name: 'collection',
      type: 'text',
      label: { en: 'Collection', zh: '权限集合' },
      required: true,
      index: true,
      admin: {
        description: {
          en: 'Target collection slug',
          zh: '权限关联的集合标识（slug）',
        },
        readOnly: true,
      },
    },
    {
      name: 'action',
      type: 'select',
      label: { en: 'Action', zh: '操作类型' },
      required: true,
      options: PERMISSION_ACTIONS.map((action) => ({
        label: action.charAt(0).toUpperCase() + action.slice(1),
        value: action,
      })),
      admin: {
        readOnly: true,
      },
    },
    {
      name: 'scope',
      type: 'text',
      label: { en: 'Scope', zh: '权限范围' },
      admin: {
        description: {
          en: 'Scope qualifier (own, own-editable-draft, published, etc.)',
          zh: '权限限定范围（如：own = 仅自己的内容、published = 仅已发布内容等）',
        },
        readOnly: true,
      },
    },
    {
      name: 'description',
      type: 'textarea',
      label: { en: 'Description', zh: '权限说明' },
      admin: {
        description: {
          en: 'Human-readable description of what this permission grants',
          zh: '对该权限的可读描述，说明它允许用户执行哪些操作',
        },
      },
    },
  ],
  disableBulkEdit: true,
}
