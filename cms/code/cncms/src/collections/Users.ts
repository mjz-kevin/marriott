import type { CollectionConfig } from 'payload'
import { usersAccess } from '@/access/rbac/collection-access'
import { refreshTokenHook, writeSessionAfterSSOLogin } from '@/plugins/sso/marriottSSO'

export const AUTH_TOKEN_EXPIRATION_SECONDS =
  Number(process.env.AUTH_TOKEN_EXPIRATION_SECONDS) || 900

export const Users: CollectionConfig = {
  slug: 'users',
  graphQL: { singularName: 'User' },
  admin: {
    useAsTitle: 'email',
    group: {
      zh: '系统管理',
      en: 'System Management',
    },
  },
  labels: {
    singular: { en: 'User', zh: '用户' },
    plural: { en: 'Users', zh: '用户列表' },
  },
  // Using {} instead of true so oAuth2Plugin's defaultVerify detects local strategy
  // and sets a random password for SSO-created users (it checks typeof auth === 'object')
  auth: {
    depth: 1, // Populate roles in /api/users/me so RoleSwitcher can read role names
    tokenExpiration: AUTH_TOKEN_EXPIRATION_SECONDS,
    // Disable the lock mechanism when local auth is disabled — no one can attempt
    // password login, so locking is meaningless and this hides the "Force Unlock" button.
    ...(process.env.DISABLE_LOCAL_AUTH === 'true' && { maxLoginAttempts: 0 }),
  },
  access: usersAccess,
  fields: [
    // Email added by default
    {
      name: 'sessions',
      type: 'array',
      label: { en: 'Sessions', zh: '登录会话' },
      labels: {
        singular: { en: 'Session', zh: '登录会话' },
        plural: { en: 'Sessions', zh: '登录会话列表' },
      },
      admin: {
        disabled: false,
        readOnly: true,
        initCollapsed: true,
        condition: (data) => Boolean(data?.id),
        components: {
          RowLabel: '@/components/admin/SessionRowLabel#SessionRowLabel',
        },
      },
      access: {
        // Payload's base sessions access destructures `doc`, but the admin
        // form-state generator only passes `data` (no `doc`), so the base
        // owner check silently returns false in the edit view. Read from
        // `data` so the same owner-only rule works in both code paths.
        read: ({ data, req: { user } }) => user?.id === data?.id,
        update: () => false,
      },
      hooks: {
        // Rows persist in login (_order) order; surface newest-first for display.
        afterRead: [
          ({ value }) => {
            if (!Array.isArray(value)) return value
            return [...value].sort((a, b) => {
              const at = a?.createdAt ? new Date(a.createdAt).getTime() : 0
              const bt = b?.createdAt ? new Date(b.createdAt).getTime() : 0
              return bt - at
            })
          },
        ],
      },
      fields: [
        { name: 'id', type: 'text', label: { en: 'Id', zh: '会话 ID' }, required: true },
        {
          name: 'createdAt',
          type: 'date',
          label: { en: 'Created At', zh: '创建时间' },
          admin: { date: { pickerAppearance: 'dayAndTime' } },
        },
        {
          name: 'expiresAt',
          type: 'date',
          label: { en: 'Expires At', zh: '过期时间' },
          required: true,
          admin: { date: { pickerAppearance: 'dayAndTime' } },
        },
      ],
    },
    {
      name: 'eid',
      type: 'text',
      label: { en: 'Eid', zh: 'EID' },
      required: true,
      unique: true,
      index: true,
      admin: { position: 'sidebar' },
      access: {
        update: ({ req }) => Boolean((req.user as { isAdmin?: boolean } | undefined)?.isAdmin),
      },
    },
    {
      name: 'firstName',
      type: 'text',
      label: { en: 'First Name', zh: '名' },
      admin: { position: 'sidebar' },
      access: {
        update: ({ req }) => Boolean((req.user as { isAdmin?: boolean } | undefined)?.isAdmin),
      },
    },
    {
      name: 'lastName',
      type: 'text',
      label: { en: 'Last Name', zh: '姓' },
      admin: { position: 'sidebar' },
      access: {
        update: ({ req }) => Boolean((req.user as { isAdmin?: boolean } | undefined)?.isAdmin),
      },
    },
    {
      name: 'roles',
      type: 'relationship',
      label: { en: 'Roles', zh: '角色配置' },
      relationTo: 'rbac-roles',
      hasMany: true,
      validate: (value, { siblingData }) => {
        // Roles are only required for non-admin users
        if ((siblingData as { isAdmin?: boolean })?.isAdmin) return true
        if (!value || (Array.isArray(value) && value.length === 0)) {
          return 'At least one role is required for non-admin users.'
        }
        return true
      },
      admin: {
        position: 'sidebar',
        description: {
          en: 'Assigned roles. User operates under one active role at a time. Required for non-admin users.',
          zh: '分配给用户的角色列表，用户同一时间仅以一个活跃角色操作。非管理员用户必须分配角色。',
        },
        // Hide on the create-first-user page (no logged-in user, and no
        // permission to read roles in that context anyway).
        condition: (_data, _siblingData, { user }) => Boolean(user),
      },
      access: {
        update: ({ req }) => Boolean((req.user as { isAdmin?: boolean } | undefined)?.isAdmin),
      },
    },
    {
      name: 'isAdmin',
      type: 'checkbox',
      label: { en: 'Is Admin', zh: '是否管理员' },
      defaultValue: false,
      admin: {
        position: 'sidebar',
        description: {
          en: 'Admin users bypass all access control gates.',
          zh: '管理员用户将绕过所有访问控制',
        },
        // Hide on the create-first-user page; the beforeValidate hook forces
        // isAdmin=true for the very first user regardless.
        condition: (_data, _siblingData, { user }) => Boolean(user),
      },
      access: {
        update: ({ req }) => Boolean((req.user as { isAdmin?: boolean } | undefined)?.isAdmin),
      },
    },
  ],
  hooks: {
    refresh: [refreshTokenHook],
    afterLogin: [writeSessionAfterSSOLogin],
    beforeValidate: [
      async ({ data, req, operation }) => {
        // Enforce: the very first user created is always an admin, regardless
        // of what the client submits. Guards the create-first-user flow.
        if (operation !== 'create' || !data) return data
        const { totalDocs } = await req.payload.count({
          collection: 'users',
          overrideAccess: true,
          req,
        })
        if (totalDocs === 0) data.isAdmin = true
        return data
      },
    ],
  },
  disableBulkEdit: true,
}
