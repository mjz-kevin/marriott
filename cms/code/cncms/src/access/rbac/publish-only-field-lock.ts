/**
 * Publish-Only Field Lock
 *
 * Provides a field-level `access.update` function that returns `false` when
 * the user's matched permission is a "publish" key. This prevents publishers
 * from modifying content fields while still allowing them to trigger the
 * Publish action (which only changes `_status`).
 *
 * When `access.update` returns false, Payload:
 * 1. Server-side: silently discards the field value (no error)
 * 2. Admin UI: renders the field as read-only
 */

import type { Field, FieldAccess } from 'payload'

import { resolveActiveRole } from './resolve-active-role'
import { parsePermissionKey } from './permission-keys'

/**
 * Field-level access function that denies update when the user's only
 * matched permission is a publish action (not an update action).
 */
const publishOnlyFieldLock: FieldAccess = async ({ req }) => {
  const rbacCtx = req.rbac ?? (await resolveActiveRole(req))

  // Admins can always edit
  if (rbacCtx.isAdmin) return true

  // No matched permission means the collection-level access hasn't run yet
  // or denied — let Payload handle it
  if (!rbacCtx.matchedPermission) return true

  // Parse the permission that granted collection-level update access.
  // If it's a "publish" action, the user should only be able to publish,
  // not modify content fields.
  const parsed = parsePermissionKey(rbacCtx.matchedPermission)
  if (parsed && parsed.action === 'publish') {
    return false
  }

  return true
}

/**
 * System/workflow fields that should NOT be locked — publishers need these
 * to remain writable for the publish action to work.
 */
const SYSTEM_FIELD_NAMES = new Set([
  '_status',
  'workflowStatus',
  'submittedBy',
  'createdBy',
  'publicationWorkflow',
  'recallAction',
])

/**
 * Recursively injects `publishOnlyFieldLock` into all named content fields.
 * Skips system fields and preserves any existing field-level access.
 */
export function injectPublishOnlyFieldLock(fields: Field[]): Field[] {
  return fields.map((field) => {
    // Layout-only fields (row, collapsible, tabs) — recurse into children
    if (field.type === 'row' || field.type === 'collapsible') {
      return { ...field, fields: injectPublishOnlyFieldLock(field.fields) }
    }

    if (field.type === 'tabs') {
      return {
        ...field,
        tabs: field.tabs.map((tab) => ({
          ...tab,
          fields: injectPublishOnlyFieldLock(tab.fields),
        })),
      }
    }

    // Named fields
    if (!('name' in field)) return field

    // Skip system/workflow fields
    if (SYSTEM_FIELD_NAMES.has(field.name)) return field

    // Skip UI fields (no data, just visual)
    if (field.type === 'ui') return field

    // Recurse into nested fields (group, array, blocks)
    let nestedUpdates: Partial<Field> = {}
    if (field.type === 'group' || field.type === 'array') {
      nestedUpdates = { fields: injectPublishOnlyFieldLock(field.fields) } as Partial<Field>
    }
    if (field.type === 'blocks') {
      nestedUpdates = {
        blocks: field.blocks.map((block) => ({
          ...block,
          fields: injectPublishOnlyFieldLock(block.fields),
        })),
      } as Partial<Field>
    }

    // Compose with existing access.update if present
    const existingAccess = 'access' in field ? (field.access as Record<string, unknown>) : undefined
    const existingUpdate = existingAccess?.update as FieldAccess | undefined

    const composedUpdate: FieldAccess = existingUpdate
      ? async (args) => {
          const existing = await existingUpdate(args)
          if (!existing) return false
          return publishOnlyFieldLock(args)
        }
      : publishOnlyFieldLock

    return {
      ...field,
      ...nestedUpdates,
      access: {
        ...existingAccess,
        update: composedUpdate,
      },
    } as Field
  })
}
