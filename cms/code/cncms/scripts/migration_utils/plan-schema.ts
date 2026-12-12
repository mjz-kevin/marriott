/**
 * Plan JSON schema (zod).
 *
 * Catches structural mistakes the runtime diagnostics can't:
 *   - Typos in field names (`rename` vs `renames`) → silently no-op without zod
 *   - Wrong nesting (`renames: { campaign_pages: ... }` missing the `.tables` layer)
 *   - Type mismatches (`drops.tables: {...}` instead of `[...]`)
 *   - Missing required fields (`version`)
 *
 * Entity-name typos (e.g. `public.campaign_page` missing the s) are NOT
 * caught here — those need the runtime patchPrev diagnostics with
 * did-you-mean hints. Different layer, complementary coverage.
 *
 * .strict() rejects unknown keys at each layer so a misspelled field name
 * surfaces as an "unrecognized key" error instead of silently dropping the
 * entire section.
 */

import { z } from 'zod'

const StringMap = z.record(z.string(), z.string())

// Map[qualified enum name → Map[old value → new value]]
// Postgres handles this via ALTER TYPE … RENAME VALUE (PG 10+), in place.
const EnumValueRenamesSchema = z.record(z.string(), StringMap)

const RenamesSchema = z
  .object({
    tables: StringMap.optional(),
    enums: StringMap.optional(),
    schemas: StringMap.optional(),
    sequences: StringMap.optional(),
    roles: StringMap.optional(),
    policies: StringMap.optional(),
    views: StringMap.optional(),
    enumValues: EnumValueRenamesSchema.optional(),
  })
  .strict()

const StringArray = z.array(z.string())

// Map[qualified table name → array of column names to drop]
const ColumnDropsSchema = z.record(z.string(), StringArray)

// Map[qualified enum name → Map[value being dropped → replacement OR null]].
// Replacement string: every row with the value gets UPDATEd to the replacement
// before the enum is rebuilt. Must be a value the new enum still contains.
// null: pre-flight check that no row uses the value; throw if any do. Use
// when the data should already be clean and you want a loud assertion.
const EnumValueDropsSchema = z.record(z.string(), z.record(z.string(), z.string().nullable()))

const DropsSchema = z
  .object({
    tables: StringArray.optional(),
    enums: StringArray.optional(),
    schemas: StringArray.optional(),
    sequences: StringArray.optional(),
    roles: StringArray.optional(),
    policies: StringArray.optional(),
    views: StringArray.optional(),
    columns: ColumnDropsSchema.optional(),
    enumValues: EnumValueDropsSchema.optional(),
  })
  .strict()

// Map[qualified table name → Map[from column → to column]]
const ColumnRenamesSchema = z.record(z.string(), z.record(z.string(), z.string()))

const DataMigrationSchema = z
  .object({
    phase: z.enum(['before', 'after']),
    sql: z.string(),
    comment: z.string().optional(),
  })
  .strict()

// Inventory diff buckets emitted by `plan` mode and consumed (informally)
// by the agent. Tool-managed: not used during `generate`, but typed so the
// inferred Plan matches what buildPlanSkeleton writes.
const PendingBucket = z.object({
  deleted: z.array(z.string()),
  added: z.array(z.string()),
})

const PendingSchema = z
  .object({
    entities: z.record(z.string(), PendingBucket).optional(),
    columns: z.record(z.string(), PendingBucket).optional(),
    enumValues: z.record(z.string(), PendingBucket).optional(),
  })
  .strict()

export const PlanSchema = z
  .object({
    version: z.literal(1),
    _comment: z.string().optional(),
    renames: RenamesSchema,
    drops: DropsSchema,
    columnRenames: ColumnRenamesSchema.optional(),
    dataMigrations: z.array(DataMigrationSchema).optional(),
    _pending: PendingSchema.optional(),
  })
  .strict()

/** Single source of truth for the Plan shape — inferred from PlanSchema. */
export type Plan = z.infer<typeof PlanSchema>
