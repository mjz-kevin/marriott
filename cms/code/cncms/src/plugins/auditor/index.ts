import type { HookTrackingOperationMap } from 'payload-auditor/dist/types/pluginOptions'
import type { CollectionConfig, Config } from 'payload'
import { auditorPlugin } from 'payload-auditor'
import type { RbacContext } from '@/access/rbac/types'
import {
  buildRelationFieldConfigs,
  formatRelations,
  redactSensitiveFields,
  type RelationFieldConfig,
} from './utils'
import type { UserAction } from './user-action'

/**
 * Infers the semantic user action from hook args when no explicit
 * `req.context.userAction` was set by a workflow endpoint/hook.
 */
export function inferUserAction(
  args: Parameters<NonNullable<HookTrackingOperationMap['afterChange']['customLogger']>>[0],
): UserAction | null {
  const { operation, req } = args

  if (operation === 'create') return 'create'

  // Autosave: admin panel sends ?autosave=true on the REST request
  if (req?.query?.autosave) return 'autosave'

  // Publish: _status transitions from non-published to published
  const data = args.data as Record<string, unknown> | undefined
  const previousDoc = args.previousDoc as Record<string, unknown> | undefined
  if (data?._status === 'published' && previousDoc?._status !== 'published') {
    return 'publish'
  }

  // Manual save by a logged-in user (not a system/cascaded update)
  if (req?.user) return 'saveDraft'

  return null
}

/**
 * Extracts common user/RBAC context fields from any Payload hook request.
 * Shared by both afterChange and afterDelete custom loggers.
 */
function extractUserContext(
  req: { user?: { eid?: string } | null; rbac?: RbacContext } | undefined | null,
) {
  const userEid = req?.user?.eid ?? null

  const rbacContext = req?.rbac
  const activeRole = rbacContext?.isAdmin ? 'admin' : (rbacContext?.activeRole?.name ?? null)
  const matchedPermission = rbacContext?.matchedPermission ?? null

  return { userEid, activeRole, matchedPermission }
}

/**
 * Resolves and caches relation field configs for a collection.
 * Shared by both afterChange and afterDelete custom loggers to format docs with human-readable relation labels.
 */
function createRelationConfigResolver() {
  const configCache = new Map<string, RelationFieldConfig[]>()

  return (args: {
    collection: { slug: string; fields: unknown[] }
    req?: { payload?: { config?: { collections?: unknown[] } } } | null
  }) => {
    const collectionSlug = args.collection.slug
    let relationConfigs = configCache.get(collectionSlug)
    if (!relationConfigs) {
      const allCollections = (args.req?.payload?.config?.collections ?? []) as {
        slug: string
        admin?: { useAsTitle?: string }
      }[]
      relationConfigs = buildRelationFieldConfigs(
        args.collection.fields as unknown[],
        allCollections,
      )
      configCache.set(collectionSlug, relationConfigs)
    }
    return relationConfigs
  }
}

const createCustomLogger = (
  fieldsToRedact: string[],
): HookTrackingOperationMap['afterChange']['customLogger'] => {
  const resolveRelationConfigs = createRelationConfigResolver()

  return (args, fields) => {
    // This is a patch to payload-auditor: https://github.com/shaadcode/payload-auditor/blob/main/src/core/log-builders/collections/hooks.ts#L41
    // Convert 'anonymous' string to null for the user relationship field
    // The payload-auditor plugin sets user to 'anonymous' when req.user doesn't exist,
    // but our user field is a relationship, not a text field, anonymous doesn't correspond to any real user record.
    const user = fields.user === 'anonymous' ? null : fields.user

    const { userEid, activeRole, matchedPermission } = extractUserContext(args.req)

    // Resolve userAction: explicit context value takes precedence over inference
    const explicitAction = args.req?.context?.userAction
    const userAction: UserAction | null =
      explicitAction !== undefined ? (explicitAction as UserAction | null) : inferUserAction(args)

    const relationConfigs = resolveRelationConfigs(args)

    return {
      ...fields,
      user,
      userEid,
      activeRole,
      matchedPermission,
      userAction,
      submittedDoc: redactSensitiveFields(args.data, fieldsToRedact),
      beforeDoc: formatRelations(
        args.previousDoc as Record<string, unknown> | null,
        relationConfigs,
      ),
      afterDoc: formatRelations(args.doc as Record<string, unknown> | null, relationConfigs),
    }
  }
}

const createDeleteCustomLogger = (): HookTrackingOperationMap['afterDelete']['customLogger'] => {
  const resolveRelationConfigs = createRelationConfigResolver()

  return (args, fields) => {
    const user = fields.user === 'anonymous' ? null : fields.user
    const { userEid, activeRole, matchedPermission } = extractUserContext(args.req)

    const relationConfigs = resolveRelationConfigs(args)

    return {
      ...fields,
      user,
      userEid,
      activeRole,
      matchedPermission,
      userAction: 'delete',
      beforeDoc: formatRelations(args.doc as Record<string, unknown> | null, relationConfigs),
    }
  }
}

const createLogResourceHooks = (fieldsToRedact: string[]): Partial<HookTrackingOperationMap> => {
  const customLogger = createCustomLogger(fieldsToRedact)
  const deleteCustomLogger = createDeleteCustomLogger()
  // Example: Basic resource tracking (create, update, delete)
  return {
    afterChange: {
      create: { enabled: true, customLogger },
      update: { enabled: true, customLogger },
    },
    afterDelete: { enabled: true, customLogger: deleteCustomLogger },
  }
}

const createLogAuthCollectionHooks = (
  fieldsToRedact: string[],
): Partial<HookTrackingOperationMap> => {
  // Auth collection tracking (includes login/logout events with userAction)
  return {
    ...createLogResourceHooks(fieldsToRedact),
    afterLogin: {
      enabled: true,
      customLogger: (args, fields) => ({
        ...fields,
        userAction: 'login' as const,
        userEid: (args as { user?: { eid?: string } }).user?.eid ?? null,
      }),
    },
    afterLogout: {
      enabled: true,
      customLogger: (args, fields) => ({
        ...fields,
        userAction: 'logout' as const,
        userEid: args.req?.user?.eid ?? null,
      }),
    },
  }
}

function addDataFieldsToCollection(defaults: CollectionConfig): Partial<CollectionConfig> {
  // Add i18n labels to the plugin's built-in fields and make 'user' optional
  const modifiedFields = defaults.fields.map((field) => {
    if (!('name' in field)) return field

    switch (field.name) {
      case 'user':
        return {
          ...field,
          label: { en: 'User', zh: '操作用户' },
          required: false,
          admin: {
            ...(('admin' in field && field.admin) || {}),
            disabled: true,
          },
        } as typeof field
      case 'operation':
        return {
          ...field,
          label: { en: 'Operation', zh: '系统操作' },
        }
      case 'onCollection':
        return {
          ...field,
          label: { en: 'Collection', zh: '所属集合' },
        }
      case 'documentId':
        return {
          ...field,
          label: { en: 'Document ID', zh: '文档 ID' },
        }
      case 'userAgent':
        return {
          ...field,
          label: { en: 'User Agent', zh: '用户代理' },
        }
      case 'hook':
        return {
          ...field,
          label: { en: 'Hook', zh: '钩子' },
        }
      case 'type':
        return {
          ...field,
          label: { en: 'Type', zh: '类型' },
        }
      case 'createdAt':
        return {
          ...field,
          label: { en: 'Created At', zh: '创建时间' },
        }
      default:
        return field
    }
  })

  return {
    ...defaults,
    slug: 'audit-logs',
    graphQL: { singularName: 'AuditLog' },
    labels: {
      singular: { en: 'Audit Log', zh: '审计日志' },
      plural: { en: 'Audit Logs', zh: '审计日志列表' },
    },
    fields: [
      ...modifiedFields,
      {
        name: 'userEid',
        type: 'text',
        index: true,
        label: { en: 'User EID', zh: '用户 EID' },
        admin: {
          readOnly: true,
          description: {
            en: 'Persisted user EID at the time of the action (survives user deletion)',
            zh: '操作发生时的用户 EID（用户删除后仍保留）',
          },
        },
      },
      {
        name: 'userAction',
        type: 'select',
        label: { en: 'User Action', zh: '用户操作' },
        options: [
          { label: { en: 'Create', zh: '创建' }, value: 'create' },
          { label: { en: 'Delete', zh: '删除' }, value: 'delete' },
          { label: { en: 'Login', zh: '登录' }, value: 'login' },
          { label: { en: 'Logout', zh: '登出' }, value: 'logout' },
          { label: { en: 'Save Draft', zh: '保存草稿' }, value: 'saveDraft' },
          { label: { en: 'Autosave', zh: '自动保存' }, value: 'autosave' },
          { label: { en: 'Submit for Review', zh: '提交审核' }, value: 'submitForReview' },
          { label: { en: 'Start Review', zh: '开始审核' }, value: 'startReview' },
          { label: { en: 'Take Over Review', zh: '接管审核' }, value: 'takeOverReview' },
          { label: { en: 'Approve', zh: '审核通过' }, value: 'approve' },
          { label: { en: 'Request Changes', zh: '审核驳回' }, value: 'requestChanges' },
          { label: { en: 'Recall', zh: '撤回' }, value: 'recall' },
          { label: { en: 'Publish', zh: '发布' }, value: 'publish' },
          { label: { en: 'Unpublish', zh: '取消发布' }, value: 'unpublish' },
        ],
        admin: {
          readOnly: true,
          description: {
            en: 'The semantic user action that triggered this audit entry',
            zh: '触发此审计记录的语义化用户操作',
          },
        },
      },
      {
        name: 'activeRole',
        type: 'text',
        label: { en: 'Active Role', zh: '当前角色' },
        admin: {
          readOnly: true,
          description: {
            en: 'The active role when this action was performed',
            zh: '执行此操作时用户的当前活跃角色',
          },
        },
      },
      {
        name: 'matchedPermission',
        type: 'text',
        label: { en: 'Matched Permission', zh: '匹配权限' },
        admin: {
          readOnly: true,
          description: {
            en: 'The permission key that granted access for this action',
            zh: '授予此次操作访问权限的权限标识',
          },
        },
      },
      {
        name: 'submittedDoc',
        type: 'json',
        label: { en: 'Submitted Doc', zh: '提交文档' },
        admin: {
          readOnly: true,
        },
      },
      {
        name: 'beforeDoc',
        type: 'json',
        label: { en: 'Before Doc', zh: '操作前文档' },
        admin: {
          readOnly: true,
        },
      },
      {
        name: 'afterDoc',
        type: 'json',
        label: { en: 'After Doc', zh: '操作后文档' },
        admin: {
          readOnly: true,
        },
      },
    ],
    admin: {
      useAsTitle: 'operation',
      defaultColumns: [
        'userAction',
        'operation',
        'onCollection',
        'userEid',
        'activeRole',
        'createdAt',
      ],
      group: {
        zh: '系统管理',
        en: 'System Management',
      },
    },
  }
}

const DEFAULT_FIELDS_TO_REDACT = ['password', 'confirm-password']

interface AuditorPluginOptions {
  /**
   * Fields to redact in the submittedDoc for create/update operations. This is
   * important for sensitive fields like passwords, phone number. The default is
   * ['password', 'confirm-password'].
   */
  fieldsToRedact?: string[]
  /**
   * These collections will be tracked using logResourceHooks to log
   * create/update/delete operations. If you need more granular control, edit
   * plugins/auditor/index.ts directly to define custom hooks for specific
   * collections.
   */
  logResourceCollections?: { slug: string; label: string }[]
}

export function auditor(options?: AuditorPluginOptions) {
  const fieldsToRedact = options?.fieldsToRedact || DEFAULT_FIELDS_TO_REDACT
  const logResourceCollections = options?.logResourceCollections || []
  const logResourceHooks = createLogResourceHooks(fieldsToRedact)
  const logAuthCollectionHooks = createLogAuthCollectionHooks(fieldsToRedact)
  const resourceCollections = logResourceCollections.map(({ slug, label }) => ({
    slug,
    label,
    hooks: logResourceHooks,
  }))

  const basePlugin = auditorPlugin({
    collection: {
      /**
       * Track collections by specifying which operations to log via hooks.
       *
       * - Use logAuthCollectionHooks for auth collections (users) - includes afterLogin/afterLogout
       * - Use logResourceHooks for regular collections - tracks create/update/delete only
       * - Define custom hooks for specific needs (see examples above)
       *
       * Hooks are Payload CMS lifecycle methods that run during operations.
       * Learn more: https://payloadcms.com/docs/hooks/collections
       * payload-auditor: https://github.com/shaadcode/payload-auditor
       *
       * To add more collections:
       * { slug: 'posts', label: 'Posts', hooks: logResourceHooks },
       * { slug: 'orders', label: 'Orders', hooks: logResourceHooks },
       */
      trackCollections: [
        { slug: 'users', label: 'Users', hooks: logAuthCollectionHooks },
        { slug: 'media', label: 'Media', hooks: logResourceHooks },
        ...resourceCollections,
      ],
      // In test, flush immediately so audit logs are written before cleanup
      // deletes the referenced users (prevents FK constraint race).
      buffer:
        process.env.NODE_ENV === 'test'
          ? { flushStrategy: 'realtime' as const }
          : { flushStrategy: 'time' as const, time: 10_000 },
      configureRootCollection: addDataFieldsToCollection,
      Accessibility: {
        // Restrict to admin users now that RBAC is implemented.
        // Non-admin users with audit-logs:read permission will be handled in Phase 2.
        customAccess: {
          read: ({ req }: { req: { user?: { isAdmin?: boolean | null } | null } }) =>
            Boolean(req.user?.isAdmin),
        },
      },
    },
    automation: {
      logCleanup: {
        olderThan: 365 * 24 * 60 * 60 * 1000, // 365 days in ms
      },
    },
  })

  // Wrap the base plugin to reorder audit-logs to the top of its admin group.
  // Plugins append collections at the end, so without this the audit-logs
  // collection appears last in the 系统管理 group.
  return async (config: Config): Promise<Config> => {
    const modified = await basePlugin(config)
    const collections = modified.collections ?? []
    const auditIdx = collections.findIndex((c) => c.slug === 'audit-logs')
    if (auditIdx < 0) return modified

    const auditCollection = collections[auditIdx]
    const group = auditCollection.admin?.group
    if (!group) return modified

    // group can be a string or an i18n object; compare by serialized value
    const groupKey = typeof group === 'string' ? group : JSON.stringify(group)

    // Find the first collection in the same group
    const firstInGroup = collections.findIndex((c) => {
      const g = c.admin?.group
      if (!g) return false
      const key = typeof g === 'string' ? g : JSON.stringify(g)
      return key === groupKey
    })
    if (firstInGroup < 0 || firstInGroup === auditIdx) return modified

    // Move audit-logs to the front of its group
    const reordered = [...collections]
    reordered.splice(auditIdx, 1)
    reordered.splice(firstInGroup, 0, auditCollection)

    return { ...modified, collections: reordered }
  }
}
