/**
 * Pre-built Gate 1 access configs for collection groups.
 *
 * These map permission keys from the registry to Payload access functions
 * via createCollectionAccess(). Import and spread into collection configs.
 */

import { PERMISSION_KEYS, type ContentPageCollection } from './permission-keys'
import { createCollectionAccess } from './gate1'

/**
 * Standard content page access (page-layouts, marketing-pages, etc.)
 * Supports scoped reads (own, published) and scoped writes (own-editable-draft).
 */
export function contentPageAccess(collection: ContentPageCollection) {
  const keys = PERMISSION_KEYS[collection]
  return createCollectionAccess({
    create: [keys.create],
    read: [
      keys.read,
      keys.readOwn,
      keys.readPublished,
      keys.readWorkflowInReview,
      keys.readWorkflowApproved,
    ],
    update: [
      keys.updateOwnEditableDraft,
      keys.updateEditableDraft,
      keys.updatePublished,
      keys.publish,
      keys.publishAny,
    ],
    delete: [keys.deleteOwnEditableDraft, keys.deleteEditableDraft],
  })
}

/**
 * Content page access for collections without workflow or drafts (e.g. json-pages).
 * Only uses keys whose scopes don't reference _status or workflowStatus.
 */
export function jsonPagesAccess() {
  const keys = PERMISSION_KEYS['json-pages']
  return createCollectionAccess({
    create: [keys.create],
    read: [keys.read],
    update: [keys.update],
    delete: [keys.delete],
  })
}

/** Sandbox pages — own-scoped only */
export const sandboxPageAccess = createCollectionAccess({
  create: [PERMISSION_KEYS['sandbox-pages'].create],
  read: [PERMISSION_KEYS['sandbox-pages'].readOwn],
  update: [PERMISSION_KEYS['sandbox-pages'].updateOwn],
  delete: [PERMISSION_KEYS['sandbox-pages'].deleteOwn],
})

/** Media — unscoped CRUD (no ownership tracking) */
export const mediaAccess = createCollectionAccess({
  create: [PERMISSION_KEYS.media.create],
  read: [PERMISSION_KEYS.media.read],
  update: [PERMISSION_KEYS.media.update],
  delete: [], // No delete permission defined — defaults to deny
})

/** Audiences — unscoped CRUD */
export const audiencesAccess = createCollectionAccess({
  create: [PERMISSION_KEYS.audiences.create],
  read: [PERMISSION_KEYS.audiences.read],
  update: [PERMISSION_KEYS.audiences.update],
  delete: [], // No delete permission defined — defaults to deny
})

/** Audience Parameters — unscoped CRUD */
export const audienceParametersAccess = createCollectionAccess({
  create: [PERMISSION_KEYS['audience-parameters'].create],
  read: [PERMISSION_KEYS['audience-parameters'].read],
  update: [PERMISSION_KEYS['audience-parameters'].update],
  delete: [], // No delete permission defined — defaults to deny
})

/** Users — all authenticated can read, only own-record update */
export const usersAccess = createCollectionAccess({
  create: [], // User creation via SSO/admin only
  read: [PERMISSION_KEYS.users.read],
  update: [PERMISSION_KEYS.users.updateOwnRecord],
  delete: [], // No delete
})

/** API Keys — full CRUD for Reviewer and Admin */
export const apiKeysAccess = createCollectionAccess({
  create: [PERMISSION_KEYS['api-keys'].create],
  read: [PERMISSION_KEYS['api-keys'].read],
  update: [PERMISSION_KEYS['api-keys'].update],
  delete: [PERMISSION_KEYS['api-keys'].delete],
})
