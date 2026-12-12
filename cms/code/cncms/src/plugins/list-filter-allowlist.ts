import type { CollectionConfig, Config, Field, Plugin } from 'payload'

import { baseIDField } from 'payload'

/**
 * Plugin that restricts which fields appear in the list view filter dropdown.
 *
 * Collections declare an allowlist via `custom.listFilterAllowlist`:
 * - Exact dot-paths: `'settings.priority'` allows only that nested field
 * - Prefix match: `'settings'` allows all fields inside the `settings` group
 *
 * Collections without `custom.listFilterAllowlist` are unaffected.
 */
/** Fields auto-injected by Payload that are always filterable (no need to allowlist) */
const ALWAYS_ALLOWED_FIELDS = new Set(['id', 'createdAt', 'updatedAt'])

export const listFilterAllowlistPlugin: Plugin = (incomingConfig: Config): Config => {
  const collections = (incomingConfig.collections ?? []).map((collection) => {
    const allowlist: string[] | undefined = (
      collection.custom as { listFilterAllowlist?: string[] } | undefined
    )?.listFilterAllowlist

    if (!allowlist || allowlist.length === 0) return collection

    const allowSet = new Set([...allowlist, ...ALWAYS_ALLOWED_FIELDS])

    // Process user-defined fields
    const fields = applyDisableListFilter(collection.fields, '', allowSet)

    // Inject stubs for fields auto-added by Payload during sanitization.
    // For _status, we add it as a field with only the admin config we need.
    // mergeBaseFields will deep-merge this with Payload's base _status field,
    // preserving the select options from the base while applying our admin override.
    for (const fieldName of getAutoInjectedFieldNames(collection)) {
      if (!allowSet.has(fieldName) && !fields.some((f) => 'name' in f && f.name === fieldName)) {
        if (fieldName === '_status') {
          fields.push({
            name: '_status',
            type: 'select',
            options: [],
            admin: { disableListFilter: true },
          })
        }
      }
    }

    return { ...collection, fields }
  })

  return { ...incomingConfig, collections }
}

/**
 * Returns field names that Payload auto-injects during sanitization
 * (excluding always-allowed ones like createdAt/updatedAt/id).
 */
function getAutoInjectedFieldNames(collection: CollectionConfig): string[] {
  const fields: string[] = []

  const versions = collection.versions
  if (versions && typeof versions === 'object' && versions.drafts) {
    fields.push('_status')
  }

  return fields
}

function isAllowed(fieldPath: string, allowSet: Set<string>): boolean {
  // Exact match
  if (allowSet.has(fieldPath)) return true

  // Prefix match: if any allowlist entry is a prefix of this path
  // e.g., allowlist has 'settings' → 'settings.priority' is allowed
  for (const allowed of allowSet) {
    if (fieldPath.startsWith(allowed + '.')) return true
  }

  return false
}

function isParentOfAllowed(fieldPath: string, allowSet: Set<string>): boolean {
  // Check if this path is a parent/prefix of any allowlist entry
  // e.g., field 'settings' is a parent if allowlist has 'settings.priority'
  for (const allowed of allowSet) {
    if (allowed.startsWith(fieldPath + '.')) return true
  }
  return false
}

function applyDisableListFilter(
  fields: Field[],
  pathPrefix: string,
  allowSet: Set<string>,
): Field[] {
  return fields.map((field): Field => {
    // Layout fields (row, collapsible, unnamed tabs) — recurse without adding to path
    if (field.type === 'row' || field.type === 'collapsible') {
      return {
        ...field,
        fields: applyDisableListFilter(field.fields, pathPrefix, allowSet),
      }
    }

    if (field.type === 'tabs') {
      return {
        ...field,
        tabs: field.tabs.map((tab) => {
          const tabPath = 'name' in tab && tab.name ? joinPath(pathPrefix, tab.name) : pathPrefix
          return {
            ...tab,
            fields: applyDisableListFilter(tab.fields, tabPath, allowSet),
          }
        }),
      }
    }

    // Fields without names (e.g., ui fields) — skip
    if (!('name' in field)) return field

    const fullPath = joinPath(pathPrefix, field.name)

    // Group fields — recurse into children
    if (field.type === 'group') {
      // If the group itself or any children are in the allowlist, recurse
      if (isAllowed(fullPath, allowSet) || isParentOfAllowed(fullPath, allowSet)) {
        return {
          ...field,
          fields: applyDisableListFilter(field.fields, fullPath, allowSet),
        }
      }
      // Otherwise disable all children
      return {
        ...field,
        fields: applyDisableListFilter(field.fields, fullPath, new Set()),
      }
    }

    // Array fields — recurse into sub-fields
    if (field.type === 'array') {
      if (isAllowed(fullPath, allowSet) || isParentOfAllowed(fullPath, allowSet)) {
        return {
          ...field,
          fields: applyDisableListFilter(field.fields, fullPath, allowSet),
        }
      }
      return {
        ...field,
        fields: injectArrayIdField(applyDisableListFilter(field.fields, fullPath, new Set())),
      }
    }

    // Blocks fields — recurse into each block's sub-fields
    if (field.type === 'blocks') {
      if (isAllowed(fullPath, allowSet) || isParentOfAllowed(fullPath, allowSet)) {
        return {
          ...field,
          blocks: field.blocks.map((block) => ({
            ...block,
            fields: applyDisableListFilter(block.fields, fullPath, allowSet),
          })),
        }
      }
      return {
        ...field,
        blocks: field.blocks.map((block) => ({
          ...block,
          fields: applyDisableListFilter(block.fields, fullPath, new Set()),
        })),
      }
    }

    // Leaf fields — check allowlist
    if (isAllowed(fullPath, allowSet)) return field

    return {
      ...field,
      admin: { ...(field as { admin?: Record<string, unknown> }).admin, disableListFilter: true },
    } as Field
  })
}

function joinPath(prefix: string, name: string): string {
  return prefix ? `${prefix}.${name}` : name
}

/**
 * Injects a proper `id` field (extending `baseIDField`) with disableListFilter
 * into an array's fields if one doesn't already exist. This takes precedence
 * over Payload's sanitization-time push of `baseIDField`, so the injected
 * field MUST carry
 * the same hooks (`beforeChange`, `beforeDuplicate`) and `defaultValue` to
 * ensure array row IDs are regenerated correctly during document duplication.
 *
 * `baseIDField` already includes `admin.hidden: true`, so we only spread in
 * `disableListFilter`.
 *
 * Only needed for arrays — block fields get `baseIDField` unconditionally via
 * `baseBlockFields` concatenation during Payload's block sanitization.
 */
function injectArrayIdField(fields: Field[]): Field[] {
  const hasId = fields.some((f) => 'name' in f && f.name === 'id')
  if (hasId) return fields
  return [
    ...fields,
    {
      ...baseIDField,
      admin: { ...baseIDField.admin, disableListFilter: true },
    } as Field,
  ]
}
