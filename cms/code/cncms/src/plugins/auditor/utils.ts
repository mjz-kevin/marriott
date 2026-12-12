/**
 * Redacts sensitive fields from objects before logging to audit logs
 *
 * @param obj - The object to redact fields from
 * @param fieldsToRedact - Array of field names to redact
 * @returns A new object with sensitive fields redacted
 *
 * @example
 * ```ts
 * const data = { email: 'test@example.com', password: '123456' }
 * const redacted = redactSensitiveFields(data, ['password'])
 * Result: { email: 'test@example.com', password: '[REDACTED BY AUDITOR]' }
 * ```
 */
export function redactSensitiveFields<T extends Record<string, unknown>>(
  obj: T,
  fieldsToRedact: string[],
): T {
  if (!obj || typeof obj !== 'object') {
    return obj
  }

  const redacted = { ...obj } as Record<string, unknown>

  for (const field of fieldsToRedact) {
    if (field in redacted && typeof redacted[field] === 'string') {
      redacted[field] = '[REDACTED BY AUDITOR]'
    }
  }

  return redacted as T
}

// ---------------------------------------------------------------------------
// Relation field formatting for audit logs
// ---------------------------------------------------------------------------

/** Config for a single related collection target */
interface RelationTargetConfig {
  collection: string
  useAsTitleField: string
}

/** Config for a relationship field — may have multiple targets (polymorphic) */
export interface RelationFieldConfig {
  name: string
  configs: RelationTargetConfig[]
}

/**
 * Formats populated relationship fields in a document for human-readable audit logs.
 *
 * Transforms populated relations (objects with `id`) into compact summaries:
 * - `{ id, label }` where label is the `useAsTitle` field value from the related collection
 * - For content docs with a `slug` field, also includes `slug`
 *
 * Only transforms already-populated relations (objects). Raw IDs (numbers) are left as-is
 * to avoid extra DB queries. Only processes top-level fields to keep the audit log concise.
 */
export function formatRelations(
  doc: Record<string, unknown> | null | undefined,
  fieldConfigs: RelationFieldConfig[],
): Record<string, unknown> | null | undefined {
  if (!doc || typeof doc !== 'object') return doc

  const formatted = { ...doc }

  for (const { name, configs } of fieldConfigs) {
    const value = formatted[name]
    if (value == null) continue

    // Polymorphic relationship: { relationTo, value: number | object }
    if (isPolymorphicRelation(value)) {
      const config = configs.find((c) => c.collection === value.relationTo)
      if (config && typeof value.value === 'object' && value.value !== null) {
        formatted[name] = {
          relationTo: value.relationTo,
          value: summarizeDoc(value.value as Record<string, unknown>, config),
        }
      }
      continue
    }

    // Single relationship: number | object
    if (typeof value === 'object' && !Array.isArray(value) && 'id' in value) {
      const config = configs[0]
      if (config) {
        formatted[name] = summarizeDoc(value as Record<string, unknown>, config)
      }
      continue
    }

    // hasMany relationship: array of numbers or objects
    if (Array.isArray(value)) {
      formatted[name] = value.map((item) => {
        if (isPolymorphicRelation(item)) {
          const config = configs.find((c) => c.collection === item.relationTo)
          if (config && typeof item.value === 'object' && item.value !== null) {
            return {
              relationTo: item.relationTo,
              value: summarizeDoc(item.value as Record<string, unknown>, config),
            }
          }
          return item
        }
        if (typeof item === 'object' && item !== null && 'id' in item) {
          const config = configs[0]
          if (config) {
            return summarizeDoc(item as Record<string, unknown>, config)
          }
        }
        return item
      })
    }
  }

  return formatted
}

/**
 * Builds relation field configs for a collection by inspecting its field definitions
 * and looking up `useAsTitle` on each target collection.
 *
 * Handles "transparent" containers (tabs, rows, collapses) that don't affect
 * document structure — fields inside them are stored flat on the document.
 */
export function buildRelationFieldConfigs(
  collectionFields: unknown[],
  allCollections: { slug: string; admin?: { useAsTitle?: string } }[],
): RelationFieldConfig[] {
  const collectionMap = new Map(allCollections.map((c) => [c.slug, c]))
  const configs: RelationFieldConfig[] = []

  for (const field of extractTopLevelRelationFields(collectionFields)) {
    const targets = Array.isArray(field.relationTo) ? field.relationTo : [field.relationTo]
    const targetConfigs: RelationTargetConfig[] = targets
      .map((slug) => {
        const col = collectionMap.get(slug)
        return col ? { collection: slug, useAsTitleField: col.admin?.useAsTitle ?? 'id' } : null
      })
      .filter((c): c is RelationTargetConfig => c !== null)

    if (targetConfigs.length > 0) {
      configs.push({ name: field.name, configs: targetConfigs })
    }
  }

  return configs
}

// ---------------------------------------------------------------------------
// Internal helpers
// ---------------------------------------------------------------------------

interface RelationFieldDef {
  name: string
  relationTo: string | string[]
}

/**
 * Extracts relationship/upload fields from the top level of a field array,
 * unwrapping transparent containers (tabs, rows, collapses) that don't
 * create nesting in the document structure.
 */
function extractTopLevelRelationFields(fields: unknown[]): RelationFieldDef[] {
  const result: RelationFieldDef[] = []

  for (const field of fields) {
    if (!field || typeof field !== 'object') continue
    const f = field as Record<string, unknown>

    const type = f.type as string | undefined
    if (!type) continue

    // Relationship or upload fields at this level
    if ((type === 'relationship' || type === 'upload') && f.name && f.relationTo) {
      result.push({ name: f.name as string, relationTo: f.relationTo as string | string[] })
      continue
    }

    // Transparent containers — unwrap and recurse (fields stored flat on doc)
    if (type === 'tabs' && Array.isArray(f.tabs)) {
      for (const tab of f.tabs) {
        if (tab && typeof tab === 'object' && Array.isArray((tab as { fields?: unknown }).fields)) {
          result.push(...extractTopLevelRelationFields((tab as { fields: unknown[] }).fields))
        }
      }
      continue
    }

    if ((type === 'row' || type === 'collapsible') && Array.isArray(f.fields)) {
      result.push(...extractTopLevelRelationFields(f.fields as unknown[]))
      continue
    }
  }

  return result
}

function isPolymorphicRelation(value: unknown): value is { relationTo: string; value: unknown } {
  return (
    typeof value === 'object' &&
    value !== null &&
    'relationTo' in value &&
    'value' in value &&
    typeof (value as { relationTo: unknown }).relationTo === 'string'
  )
}

function summarizeDoc(
  doc: Record<string, unknown>,
  config: RelationTargetConfig,
): Record<string, unknown> {
  const summary: Record<string, unknown> = { id: doc.id }

  // Add the useAsTitle value as label
  const titleValue = doc[config.useAsTitleField]
  if (titleValue != null && config.useAsTitleField !== 'id') {
    summary.label = titleValue
  }

  // For content docs, include slug if available and different from the title field
  if ('slug' in doc && config.useAsTitleField !== 'slug') {
    summary.slug = doc.slug
  }

  return summary
}
