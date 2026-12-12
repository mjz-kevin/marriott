import type { CollectionConfig } from 'payload'
import { APIError } from 'payload'

import {
  invalidateRoleCacheAfterChange,
  invalidateRoleCacheAfterDelete,
} from '@/access/rbac/role-cache-invalidation'
import { slugField } from '@/fields/slug'

export const RbacRoles: CollectionConfig = {
  slug: 'rbac-roles',
  labels: {
    singular: { en: 'Rbac Role', zh: '用户角色' },
    plural: { en: 'Rbac Roles', zh: '用户角色列表' },
  },
  graphQL: {
    singularName: 'RbacRole',
    pluralName: 'RbacRoles',
  },
  admin: {
    useAsTitle: 'name',
    defaultColumns: ['name', 'slug', 'isDefault'],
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
      name: 'name',
      type: 'text',
      label: { en: 'Name', zh: '角色名称' },
      required: true,
      unique: true,
      admin: {
        description: {
          en: 'Display name of the role (e.g., "Editor", "Reviewer")',
          zh: '角色的显示名称（例如："内容专员"、"审核员"）',
        },
      },
    },
    ...slugField('name', {
      slugOverrides: {
        unique: true,
        required: true,
        admin: {
          description: 'URL-safe identifier (e.g., "editor", "reviewer")',
        },
      },
    }),
    {
      name: 'permissions',
      type: 'relationship',
      label: { en: 'Permissions', zh: '权限配置' },
      relationTo: 'rbac-permissions',
      hasMany: true,
      admin: {
        description: 'Permission keys assigned to this role',
      },
    },
    {
      name: 'isDefault',
      type: 'checkbox',
      label: { en: 'Is Default', zh: '是否默认角色' },
      defaultValue: false,
      admin: {
        description: {
          en: 'Default roles (Editor, Reviewer, Publisher) cannot be deleted',
          zh: '默认角色（"内容专员"、"审核员"）无法被删除',
        },
        readOnly: true,
      },
    },
  ],
  hooks: {
    afterChange: [invalidateRoleCacheAfterChange],
    afterDelete: [invalidateRoleCacheAfterDelete],
    beforeDelete: [
      async ({ req, id }) => {
        const role = await req.payload.findByID({
          collection: 'rbac-roles',
          id,
          req,
        })
        if (role.isDefault) {
          throw new APIError('Default roles cannot be deleted.', 403)
        }
      },
    ],
  },
  disableBulkEdit: true,
}
