/**
 * Permission Key Registry — the source of truth for all permission keys.
 *
 * Keys are hardcoded and cannot be changed by admins. Admins control which
 * keys are assigned to which roles (Phase 2: permission grid UI).
 */

import type { ParsedPermissionKey, PermissionAction, PermissionScope } from './types'
import { PERMISSION_ACTIONS, PERMISSION_SCOPES } from './types'

// ---------------------------------------------------------------------------
// Content Page Collections — same pattern for each
// ---------------------------------------------------------------------------

const CONTENT_PAGE_COLLECTIONS = [
  'page-layouts',
  'marketing-pages',
  'loyalty-pages',
  'more-choices-pages',
  'camp-templates',
  'legal-pages',
] as const

type ContentPageCollection = (typeof CONTENT_PAGE_COLLECTIONS)[number]

function buildContentPageKeys(collection: ContentPageCollection) {
  return {
    create: `${collection}:create`,
    read: `${collection}:read`,
    readOwn: `${collection}:read:own`,
    readWorkflowInReview: `${collection}:read:workflow-in-review`,
    readWorkflowApproved: `${collection}:read:workflow-approved`,
    readPublished: `${collection}:read:published`,
    updateOwnEditableDraft: `${collection}:update:own-editable-draft`,
    updateEditableDraft: `${collection}:update:editable-draft`,
    updatePublished: `${collection}:update:published`,
    deleteOwnEditableDraft: `${collection}:delete:own-editable-draft`,
    deleteEditableDraft: `${collection}:delete:editable-draft`,
    submit: `${collection}:submit`,
    recall: `${collection}:recall`,
    approve: `${collection}:approve:not-submitter-and-workflow-in-review`,
    approveAny: `${collection}:approve:workflow-in-review`,
    publish: `${collection}:publish:not-submitter-and-workflow-approved`,
    publishAny: `${collection}:publish:workflow-approved`,
    unpublish: `${collection}:unpublish`,
  } as const
}

// ---------------------------------------------------------------------------
// Permission Keys by Collection
// ---------------------------------------------------------------------------

export const PERMISSION_KEYS = {
  // Content pages
  'page-layouts': buildContentPageKeys('page-layouts'),
  'marketing-pages': buildContentPageKeys('marketing-pages'),
  'loyalty-pages': buildContentPageKeys('loyalty-pages'),
  'more-choices-pages': buildContentPageKeys('more-choices-pages'),
  'camp-templates': buildContentPageKeys('camp-templates'),
  'legal-pages': buildContentPageKeys('legal-pages'),

  // JSON pages — no workflow/drafts, simple unscoped CRUD
  'json-pages': {
    create: 'json-pages:create',
    read: 'json-pages:read',
    update: 'json-pages:update',
    delete: 'json-pages:delete',
  },

  // Sandbox
  'sandbox-pages': {
    create: 'sandbox-pages:create',
    readOwn: 'sandbox-pages:read:own',
    updateOwn: 'sandbox-pages:update:own',
    deleteOwn: 'sandbox-pages:delete:own',
  },

  // Media
  media: {
    create: 'media:create',
    read: 'media:read',
    update: 'media:update',
  },

  // Audiences
  audiences: {
    create: 'audiences:create',
    read: 'audiences:read',
    update: 'audiences:update',
  },

  // Audience Parameters
  'audience-parameters': {
    create: 'audience-parameters:create',
    read: 'audience-parameters:read',
    update: 'audience-parameters:update',
  },

  // Users
  users: {
    read: 'users:read',
    updateOwnRecord: 'users:update:own-record',
  },

  // RBAC
  'rbac-permissions': {
    create: 'rbac-permissions:create',
    read: 'rbac-permissions:read',
    update: 'rbac-permissions:update',
    delete: 'rbac-permissions:delete',
  },
  'rbac-roles': {
    create: 'rbac-roles:create',
    read: 'rbac-roles:read',
    update: 'rbac-roles:update',
    delete: 'rbac-roles:delete',
  },

  // API Keys (preview access)
  'api-keys': {
    create: 'api-keys:create',
    read: 'api-keys:read',
    update: 'api-keys:update',
    delete: 'api-keys:delete',
  },

  // Audit
  'audit-logs': {
    read: 'audit-logs:read',
  },

  // Admin tools
  'component-catalog': {
    read: 'component-catalog:read',
  },
} as const

// ---------------------------------------------------------------------------
// Flat list of all permission keys
// ---------------------------------------------------------------------------

function collectValues(obj: Record<string, unknown>): string[] {
  const values: string[] = []
  for (const value of Object.values(obj)) {
    if (typeof value === 'string') {
      values.push(value)
    } else if (typeof value === 'object' && value !== null) {
      values.push(...collectValues(value as Record<string, unknown>))
    }
  }
  return values
}

/** All permission keys as a flat array */
export const ALL_PERMISSION_KEYS: string[] = collectValues(PERMISSION_KEYS)

// ---------------------------------------------------------------------------
// Parse utility
// ---------------------------------------------------------------------------

const VALID_ACTIONS = new Set<string>(PERMISSION_ACTIONS)

const VALID_SCOPES = new Set<string>(PERMISSION_SCOPES)

/**
 * Parses a permission key string into its constituent parts.
 *
 * @example
 * parsePermissionKey('page-layouts:read:own')
 * // → { collection: 'page-layouts', action: 'read', scope: 'own' }
 *
 * parsePermissionKey('media:create')
 * // → { collection: 'media', action: 'create', scope: undefined }
 */
export function parsePermissionKey(key: string): ParsedPermissionKey | null {
  const [collection, action, scope] = key.split(':')

  if (!collection || !action || !VALID_ACTIONS.has(action)) {
    return null
  }

  if (scope !== undefined) {
    if (!VALID_SCOPES.has(scope)) return null
    return {
      collection,
      action: action as PermissionAction,
      scope: scope as PermissionScope,
    }
  }

  return { collection, action: action as PermissionAction }
}

// ---------------------------------------------------------------------------
// Default Role Permission Sets
// ---------------------------------------------------------------------------

/** Editor role default permission keys */
export function getEditorPermissions(): string[] {
  const keys: string[] = []

  // Content pages
  for (const collection of CONTENT_PAGE_COLLECTIONS) {
    const ck = PERMISSION_KEYS[collection]
    keys.push(
      ck.create,
      ck.read,
      ck.readWorkflowInReview,
      ck.updateEditableDraft,
      ck.updatePublished,
      ck.submit,
      ck.recall,
    )
  }

  // Media
  keys.push(PERMISSION_KEYS.media.create, PERMISSION_KEYS.media.read, PERMISSION_KEYS.media.update)

  // Audiences
  keys.push(
    PERMISSION_KEYS.audiences.create,
    PERMISSION_KEYS.audiences.read,
    PERMISSION_KEYS.audiences.update,
  )

  // Audience Parameters (read only — create/update is admin-only)
  keys.push(PERMISSION_KEYS['audience-parameters'].read)

  // Sandbox
  keys.push(
    PERMISSION_KEYS['sandbox-pages'].create,
    PERMISSION_KEYS['sandbox-pages'].readOwn,
    PERMISSION_KEYS['sandbox-pages'].updateOwn,
    PERMISSION_KEYS['sandbox-pages'].deleteOwn,
  )

  // Users
  keys.push(PERMISSION_KEYS.users.read, PERMISSION_KEYS.users.updateOwnRecord)

  // Admin tools
  keys.push(PERMISSION_KEYS['component-catalog'].read)

  // JSON pages (no workflow — full CRUD for editors)
  const jpEditor = PERMISSION_KEYS['json-pages']
  keys.push(jpEditor.create, jpEditor.read, jpEditor.update, jpEditor.delete)

  return keys
}

/** Reviewer role default permission keys */
export function getReviewerPermissions(): string[] {
  const keys: string[] = []

  // Content pages
  for (const collection of CONTENT_PAGE_COLLECTIONS) {
    const ck = PERMISSION_KEYS[collection]
    keys.push(ck.readWorkflowInReview, ck.readWorkflowApproved, ck.readPublished, ck.approve)
  }

  // Media (read only)
  keys.push(PERMISSION_KEYS.media.read)

  // Audiences (read only)
  keys.push(PERMISSION_KEYS.audiences.read)

  // Audience Parameters (read only)
  keys.push(PERMISSION_KEYS['audience-parameters'].read)

  // Sandbox
  keys.push(
    PERMISSION_KEYS['sandbox-pages'].create,
    PERMISSION_KEYS['sandbox-pages'].readOwn,
    PERMISSION_KEYS['sandbox-pages'].updateOwn,
    PERMISSION_KEYS['sandbox-pages'].deleteOwn,
  )

  // API Keys (full CRUD for managing preview access)
  keys.push(
    PERMISSION_KEYS['api-keys'].create,
    PERMISSION_KEYS['api-keys'].read,
    PERMISSION_KEYS['api-keys'].update,
    PERMISSION_KEYS['api-keys'].delete,
  )

  // Users
  keys.push(PERMISSION_KEYS.users.read, PERMISSION_KEYS.users.updateOwnRecord)

  // JSON pages (read-only for reviewers)
  keys.push(PERMISSION_KEYS['json-pages'].read)

  return keys
}

/** Publisher role default permission keys */
export function getPublisherPermissions(): string[] {
  const keys: string[] = []

  // Content pages — publishAny (no self-guard: publishers can publish their own)
  for (const collection of CONTENT_PAGE_COLLECTIONS) {
    const ck = PERMISSION_KEYS[collection]
    keys.push(ck.readWorkflowApproved, ck.readPublished, ck.publishAny)
  }

  // Media (read only)
  keys.push(PERMISSION_KEYS.media.read)

  // Audiences (read only)
  keys.push(PERMISSION_KEYS.audiences.read)

  // Audience Parameters (read only)
  keys.push(PERMISSION_KEYS['audience-parameters'].read)

  // Sandbox
  keys.push(
    PERMISSION_KEYS['sandbox-pages'].create,
    PERMISSION_KEYS['sandbox-pages'].readOwn,
    PERMISSION_KEYS['sandbox-pages'].updateOwn,
    PERMISSION_KEYS['sandbox-pages'].deleteOwn,
  )

  // Users
  keys.push(PERMISSION_KEYS.users.read, PERMISSION_KEYS.users.updateOwnRecord)

  // JSON pages (read-only for publishers)
  keys.push(PERMISSION_KEYS['json-pages'].read)

  return keys
}

/** Viewer role default permission keys — read-only access for new SSO users */
export function getViewerPermissions(): string[] {
  const keys: string[] = []

  // Content pages (read-only — broadest unscoped read)
  for (const collection of CONTENT_PAGE_COLLECTIONS) {
    keys.push(PERMISSION_KEYS[collection].read)
  }

  // JSON pages (read-only)
  keys.push(PERMISSION_KEYS['json-pages'].read)

  // Media (read-only)
  keys.push(PERMISSION_KEYS.media.read)

  // Audiences (read-only)
  keys.push(PERMISSION_KEYS.audiences.read)

  // Audience Parameters (read-only)
  keys.push(PERMISSION_KEYS['audience-parameters'].read)

  // Users
  keys.push(PERMISSION_KEYS.users.read, PERMISSION_KEYS.users.updateOwnRecord)

  return keys
}

/** Admin-only permission keys (meaningful only if assigned to custom roles in Phase 2) */
export function getAdminOnlyPermissions(): string[] {
  return [
    PERMISSION_KEYS['rbac-permissions'].create,
    PERMISSION_KEYS['rbac-permissions'].read,
    PERMISSION_KEYS['rbac-permissions'].update,
    PERMISSION_KEYS['rbac-permissions'].delete,
    PERMISSION_KEYS['rbac-roles'].create,
    PERMISSION_KEYS['rbac-roles'].read,
    PERMISSION_KEYS['rbac-roles'].update,
    PERMISSION_KEYS['rbac-roles'].delete,
    PERMISSION_KEYS['audit-logs'].read,
  ]
}

export { CONTENT_PAGE_COLLECTIONS }
export type { ContentPageCollection }

/** All collection slugs that participate in the permission system */
export type RbacCollectionSlug = keyof typeof PERMISSION_KEYS
