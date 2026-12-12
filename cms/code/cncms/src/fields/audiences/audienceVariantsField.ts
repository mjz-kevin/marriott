import type { ArrayField, Field } from 'payload'

import type { DbNameFn } from '@/utilities/dbName'

type AudienceVariantsOptions = {
  /** Base field name. The variants sibling will be `<name>AudVar`. */
  name: string
  /** The un-personalized ("default") field config. */
  baseField: Field
  /** Description shown above the variants list inside the drawer. */
  variantsDescription?: Record<string, string> | string
  /** Shorten the variants array table segment when the default `<name>AudVar` exceeds Postgres limits. */
  variantsDbName?: DbNameFn
}

/**
 * Wraps a Payload field with a sibling audience-overrides array. Editors edit
 * the default value in the base field as normal. Overrides go into the
 * sibling array `<name>AudVar`, each scoped to one or more audiences.
 *
 * The subgraph resolver collapses variants into a single value at request
 * time (see `src/federation/audiences/resolveDocAudiences.ts`). The variants
 * field is hidden from the federation SDL by the federation generator's
 * reserved-suffix rule (see `HIDDEN_FIELD_SUFFIX`).
 *
 * UX: the variants array renders as a single compact pill button inline with
 * the base field. Clicking opens a drawer that hosts the full array editor.
 * See `src/components/admin/AudienceVariantsField`.
 *
 * Nestable: because `baseField` is a normal Payload field, you can wrap a
 * field inside a block inside a variants array — the recursive resolver
 * walks every level.
 *
 * Returns `[baseField, variantsArray]` so callers can spread into a fields
 * array.
 */
export const audienceVariantsField = ({
  name,
  baseField,
  variantsDescription,
  variantsDbName,
}: AudienceVariantsOptions): [Field, Field] => {
  const valueField = { ...baseField, name: 'value' } as unknown as Field

  const variantsArray: ArrayField = {
    name: `${name}AudVar`,
    type: 'array',
    ...(variantsDbName ? { dbName: variantsDbName } : {}),
    labels: {
      singular: { en: 'Audience Override', zh: '人群包配置' },
      plural: { en: 'Audience Overrides', zh: '人群包配置列表' },
    },
    admin: {
      description: variantsDescription ?? {
        en: 'Each override applies to one or more audiences. Most-specific match wins at request time.',
        zh: '可绑定单个或多个人群包；页面请求时，匹配粒度最精细的规则优先生效。',
      },
      components: {
        Field: '@/components/admin/AudienceVariantsField#AudienceVariantsField',
        RowLabel: '@/components/admin/AudienceVariantRowLabel#AudienceVariantRowLabel',
      },
    },
    fields: [
      {
        name: 'audiences',
        type: 'relationship',
        label: { en: 'Audiences', zh: '人群包' },
        relationTo: 'audiences',
        hasMany: true,
        required: true,
        filterOptions: () => ({ activeInd: { equals: true } }),
        admin: {
          description: {
            en: 'Audiences this override applies to.',
            zh: '当前配置项生效对应的目标人群包，多个人群包采用“或”逻辑匹配。',
          },
        },
      },
      valueField,
    ],
  }

  return [{ ...baseField, name } as unknown as Field, variantsArray]
}

/**
 * Convenience wrapper for the common case: wrap a blocks field.
 *
 * `audienceVariantBlocksField({ name: 'sections', blocks: [...] })` is
 * equivalent to `audienceVariantsField({ name: 'sections', baseField: { name,
 * type: 'blocks', blocks } })`.
 */
export const audienceVariantBlocksField = ({
  name,
  blocks,
  label,
  labels,
  description,
  variantsDescription,
}: {
  name: string
  blocks: import('payload').Block[]
  label?: Record<string, string> | string
  labels?: { singular: Record<string, string> | string; plural: Record<string, string> | string }
  description?: Record<string, string> | string
  variantsDescription?: Record<string, string> | string
}): [Field, Field] =>
  audienceVariantsField({
    name,
    variantsDescription,
    baseField: {
      name,
      type: 'blocks',
      blocks,
      ...(label ? { label } : {}),
      ...(labels ? { labels } : {}),
      ...(description ? { admin: { description } } : {}),
    },
  })
