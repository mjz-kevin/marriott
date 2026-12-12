/**
 * Plan format + the three operations it drives:
 *
 *   buildPlanSkeleton  — diff prev vs cur, emit a skeleton plan listing
 *                        every (added, deleted) pair drizzle would prompt
 *                        about. Agent fills in `renames` / `drops` /
 *                        `columnRenames` from the `_pending` hints.
 *
 *   patchPrev          — mutate the prev snapshot per the plan so drizzle's
 *                        diff (run later via generateMigration) finds no
 *                        unresolved overlaps and emits SQL with no prompts.
 *
 *   validatePatched    — sanity check after patching: any (added+deleted)
 *                        overlap that remains would trigger a prompt at
 *                        SQL-generation time, hanging the tool. Listed as
 *                        errors so the agent knows what's still ambiguous.
 */

import {
  type DrizzleSnapshot,
  KNOWN_ENTITY_KINDS,
  detectEntityKinds,
  diffColumns,
  diffEntities,
} from './snapshot'

// The Plan shape is defined as a zod schema in ./plan-schema (the source of
// truth — used at load time for structural validation). We re-export the
// inferred TypeScript type here so consumers of this module get one Plan
// import and don't need to know about the schema split.
//
// Notes on what the schema specifies:
//   - renames.{tables,enums,...} = qualified-name → qualified-name maps
//     ("public.campaign_pages" → "public.camp_templates"). Optional per kind.
//   - drops.{tables,enums,...} = arrays of qualified names. Optional per kind.
//   - columnRenames = qualified-table-name → (from_col → to_col). Optional.
//     KEY USES THE POST-RENAME TABLE NAME — same name cur uses.
//   - dataMigrations[].phase = "before" | "after" (relative to drizzle's diff SQL).
//   - _pending = inventory hints written by `plan` mode; tool-managed, ignored
//     by `generate`. Removed when the plan is committed alongside the migration.
export type { Plan } from './plan-schema'
import type { Plan } from './plan-schema'

export function buildPlanSkeleton(prev: DrizzleSnapshot, cur: DrizzleSnapshot): Plan {
  const plan: Plan = {
    version: 1,
    renames: {},
    drops: {},
    columnRenames: {},
    dataMigrations: [],
    _pending: { entities: {}, columns: {}, enumValues: {} },
  }
  const kinds = new Set([...detectEntityKinds(prev), ...detectEntityKinds(cur)])
  for (const kind of kinds) {
    const { added, deleted } = diffEntities(prev, cur, kind)
    if (added.length === 0 && deleted.length === 0) continue
    plan._pending!.entities![kind] = { deleted, added }
  }
  // Column-level: flag every non-empty diff so the author can opt into
  // drops.columns when they need ordering control (e.g., when the column
  // shares an enum type with other operations). Drizzle emits pure drops
  // and pure adds fine on its own; the value here is the surface for the
  // ordering-sensitive cases.
  for (const [table, { added, deleted }] of Object.entries(diffColumns(prev, cur))) {
    if (added.length > 0 || deleted.length > 0) {
      plan._pending!.columns![table] = { deleted, added }
    }
  }
  // Enum-value-level: surfaces any enum whose value set changed without the
  // enum itself being renamed. Author moves the deletes into drops.enumValues
  // (with explicit row-mapping per value) and any swaps into renames.enumValues.
  const prevEnums = (prev.enums ?? {}) as Record<string, { values?: string[] }>
  const curEnums = (cur.enums ?? {}) as Record<string, { values?: string[] }>
  for (const enumKey of new Set([...Object.keys(prevEnums), ...Object.keys(curEnums)])) {
    const prevValues = prevEnums[enumKey]?.values ?? []
    const curValues = curEnums[enumKey]?.values ?? []
    const added = curValues.filter((v) => !prevValues.includes(v))
    const deleted = prevValues.filter((v) => !curValues.includes(v))
    if (added.length > 0 || deleted.length > 0) {
      plan._pending!.enumValues![enumKey] = { deleted, added }
    }
  }
  return plan
}

export interface PlanIssue {
  severity: 'error' | 'warning'
  location: string
  message: string
  suggestion?: string
}

/**
 * Closest match by Levenshtein distance, capped at 1/3 of the target length.
 * Used for "did you mean X?" hints when a plan refers to an entity that
 * isn't in prev/cur — almost always a typo, and the actual key is usually
 * one or two characters off.
 */
function suggestSimilar(target: string, candidates: Iterable<string>): string | undefined {
  let best: { name: string; dist: number } | undefined
  const cap = Math.max(3, Math.floor(target.length / 3))
  for (const c of candidates) {
    const d = levenshtein(target, c)
    if (d <= cap && (!best || d < best.dist)) best = { name: c, dist: d }
  }
  return best?.name
}

function levenshtein(a: string, b: string): number {
  if (a === b) return 0
  if (a.length === 0) return b.length
  if (b.length === 0) return a.length
  const prev = new Array(b.length + 1).fill(0).map((_, i) => i)
  for (let i = 1; i <= a.length; i++) {
    let last = prev[0]
    prev[0] = i
    for (let j = 1; j <= b.length; j++) {
      const cur = prev[j]
      prev[j] = a[i - 1] === b[j - 1] ? last : 1 + Math.min(last, prev[j - 1], prev[j])
      last = cur
    }
  }
  return prev[b.length]
}

export interface PatchResult {
  patched: DrizzleSnapshot
  issues: PlanIssue[]
}

export function patchPrev(prev: DrizzleSnapshot, plan: Plan, cur?: DrizzleSnapshot): PatchResult {
  const patched = structuredClone(prev)
  const issues: PlanIssue[] = []

  // Each pass below mutates `patched` (a fresh clone of prev) and pushes to
  // the shared `issues` array. Order matters — Pass 2 needs the rename map
  // Pass 1 produced; Pass 4c assumes 4b has synced the enum value set. Keep
  // the call sequence stable; don't extract callers into a loop.
  const enumNameMap = applyEnumRenames(patched, plan, cur, issues)
  rewriteColumnTypesForRenamedEnums(patched, enumNameMap)
  applyEntityRenames(patched, plan, issues)
  applyEntityDrops(patched, plan, issues)
  applyEnumValueChanges(patched, plan, cur, enumNameMap, issues)
  applyColumnDrops(patched, plan, issues)
  applyColumnRenames(patched, plan, issues)

  return { patched, issues }
}

type EnumEntity = { name?: string; schema?: string; values?: string[] }

// Renames enum entities (key + .name + .schema) AND syncs their value-set
// with cur in one step. We replace the old entry with a deep clone of cur's
// entry so drizzle's diff sees no enum-level change for the renamed key —
// emit.ts writes the ALTER TYPE RENAME and any ADD VALUE statements itself.
// Returns the bare-name map so rewriteColumnTypesForRenamedEnums can update
// the type references columns hold by name.
function applyEnumRenames(
  patched: DrizzleSnapshot,
  plan: Plan,
  cur: DrizzleSnapshot | undefined,
  issues: PlanIssue[],
): Record<string, string> {
  const enumNameMap: Record<string, string> = {}
  const enumRenames = plan.renames.enums ?? {}
  const enumsMap = (patched.enums ?? {}) as Record<string, EnumEntity>
  const curEnums = (cur?.enums ?? {}) as Record<string, EnumEntity>
  for (const [fromKey, toKey] of Object.entries(enumRenames)) {
    if (!(fromKey in enumsMap)) {
      issues.push({
        severity: 'error',
        location: `renames.enums["${fromKey}"]`,
        message: `source enum not in prev — rename will be silently dropped`,
        suggestion: suggestSimilar(fromKey, Object.keys(enumsMap)),
      })
      continue
    }
    delete enumsMap[fromKey]
    const fromUnqual = unqualifyName(fromKey)
    const toUnqual = unqualifyName(toKey)
    if (curEnums[toKey]) {
      enumsMap[toKey] = structuredClone(curEnums[toKey])
    } else {
      issues.push({
        severity: 'warning',
        location: `renames.enums["${fromKey}"] → "${toKey}"`,
        message: `target enum not in cur — falling back to patching old entry's name`,
        suggestion: suggestSimilar(toKey, Object.keys(curEnums)),
      })
      const entity = (patched.enums as unknown as Record<string, unknown>)[fromKey] as
        | EnumEntity
        | undefined
      if (entity && typeof entity === 'object') {
        if ('name' in entity) entity.name = toUnqual.name
        if ('schema' in entity) entity.schema = toUnqual.schema
        enumsMap[toKey] = entity
      }
    }
    enumNameMap[fromUnqual.name] = toUnqual.name
  }
  patched.enums = enumsMap
  return enumNameMap
}

// For columns whose `.type` is the old enum name, rewrite to the new name so
// drizzle's diff doesn't see "column type changed" and try to alter columns.
function rewriteColumnTypesForRenamedEnums(
  patched: DrizzleSnapshot,
  enumNameMap: Record<string, string>,
): void {
  if (Object.keys(enumNameMap).length === 0) return
  const tables = (patched.tables ?? {}) as Record<
    string,
    { columns?: Record<string, { type?: string }> }
  >
  for (const table of Object.values(tables)) {
    for (const col of Object.values(table.columns ?? {})) {
      if (col && typeof col === 'object' && col.type && enumNameMap[col.type]) {
        col.type = enumNameMap[col.type]
      }
    }
  }
}

// Renames the non-enum entity kinds (tables, schemas, sequences, roles,
// policies, views). FKs and indexes follow renames by OID automatically in
// Postgres, so within-pass order doesn't matter.
function applyEntityRenames(patched: DrizzleSnapshot, plan: Plan, issues: PlanIssue[]): void {
  for (const kind of KNOWN_ENTITY_KINDS) {
    if (kind === 'enums') continue // handled by applyEnumRenames
    const renames = (plan.renames as Record<string, Record<string, string> | undefined>)[kind]
    if (!renames) continue
    const map = ((patched as unknown as Record<string, unknown>)[kind] ?? {}) as Record<
      string,
      { name?: string; schema?: string }
    >
    for (const [from, to] of Object.entries(renames)) {
      if (!(from in map)) {
        issues.push({
          severity: 'error',
          location: `renames.${kind}["${from}"]`,
          message: `source ${kind.slice(0, -1)} not in prev — rename will be silently dropped`,
          suggestion: suggestSimilar(from, Object.keys(map)),
        })
        continue
      }
      const entity = map[from]
      delete map[from]
      const fromUnqual = unqualifyName(from)
      const toUnqual = unqualifyName(to)
      if (entity && typeof entity === 'object') {
        if ('name' in entity) entity.name = toUnqual.name
        // Schema convention varies per kind (tables use "" for public, enums
        // use "public"). Only touch .schema on actual cross-schema renames —
        // otherwise we'd introduce a spurious "schema changed" diff that
        // breaks drizzle's downstream zod validation.
        if (fromUnqual.schema !== toUnqual.schema && 'schema' in entity) {
          entity.schema = toUnqual.schema
        }
      }
      map[to] = entity
    }
    ;(patched as unknown as Record<string, unknown>)[kind] = map
  }
}

// Removes dropped entities from patched so drizzle's diff sees nothing to
// remove. The DROP SQL itself is emitted in emit.ts.
function applyEntityDrops(patched: DrizzleSnapshot, plan: Plan, issues: PlanIssue[]): void {
  for (const kind of KNOWN_ENTITY_KINDS) {
    const drops = (plan.drops as Record<string, string[] | undefined>)[kind]
    if (!drops || drops.length === 0) continue
    const map = ((patched as unknown as Record<string, unknown>)[kind] ?? {}) as Record<
      string,
      unknown
    >
    for (const name of drops) {
      if (!(name in map)) {
        issues.push({
          severity: 'error',
          location: `drops.${kind}[…"${name}"]`,
          message: `drop target not in prev — nothing to drop`,
          suggestion: suggestSimilar(name, Object.keys(map)),
        })
        continue
      }
      delete map[name]
    }
    ;(patched as unknown as Record<string, unknown>)[kind] = map
  }
}

// For enums NOT being renamed at the entity level: syncs the patched enum's
// value-set with cur. The actual SQL (ALTER TYPE RENAME VALUE; EMC dance) is
// emitted by emit.ts. Cur is the authoritative final state.
function applyEnumValueChanges(
  patched: DrizzleSnapshot,
  plan: Plan,
  cur: DrizzleSnapshot | undefined,
  enumNameMap: Record<string, string>,
  issues: PlanIssue[],
): void {
  const enumValueRenames = plan.renames.enumValues ?? {}
  const enumValueDrops = plan.drops.enumValues ?? {}
  const enumsWithValueChanges = new Set<string>([
    ...Object.keys(enumValueRenames),
    ...Object.keys(enumValueDrops),
  ])
  if (enumsWithValueChanges.size === 0) return
  const curEnums = (cur?.enums ?? {}) as Record<string, EnumEntity>
  for (const enumKey of enumsWithValueChanges) {
    // The entity-level rename path already cloned cur verbatim, which covers
    // value changes too. Skip here to avoid double-handling.
    if (enumKey in enumNameMap) continue
    if (!(enumKey in (patched.enums ?? {}))) {
      issues.push({
        severity: 'error',
        location: `${enumValueDrops[enumKey] ? 'drops' : 'renames'}.enumValues["${enumKey}"]`,
        message: `enum not in prev — value change will be silently dropped`,
        suggestion: suggestSimilar(enumKey, Object.keys(patched.enums ?? {})),
      })
      continue
    }
    if (curEnums[enumKey]) {
      ;(patched.enums as Record<string, unknown>)[enumKey] = structuredClone(curEnums[enumKey])
    } else {
      issues.push({
        severity: 'warning',
        location: `enumValues changes on "${enumKey}"`,
        message: `enum not in cur — falling back to mutating prev's values array; cur should be the authoritative final state`,
      })
      const entity = (patched.enums as Record<string, EnumEntity>)[enumKey]
      let values = entity.values ?? []
      const renames = enumValueRenames[enumKey] ?? {}
      values = values.map((v) => renames[v] ?? v)
      const drops = Object.keys(enumValueDrops[enumKey] ?? {})
      values = values.filter((v) => !drops.includes(v))
      entity.values = values
    }
  }
}

// Removes dropped columns from patched tables so drizzle doesn't emit its
// own DROP COLUMN — we emit ours in emit.ts so they can sequence before
// enum-value-drop EMC.
function applyColumnDrops(patched: DrizzleSnapshot, plan: Plan, issues: PlanIssue[]): void {
  const tables = (patched.tables ?? {}) as Record<string, { columns?: Record<string, unknown> }>
  for (const [tableKey, cols] of Object.entries(plan.drops.columns ?? {})) {
    const table = tables[tableKey]
    if (!table) {
      issues.push({
        severity: 'error',
        location: `drops.columns["${tableKey}"]`,
        message: `table not in patched prev — column drops will be silently dropped`,
        suggestion: suggestSimilar(tableKey, Object.keys(tables)),
      })
      continue
    }
    const colMap = (table.columns ?? {}) as Record<string, unknown>
    for (const col of cols) {
      if (!(col in colMap)) {
        issues.push({
          severity: 'error',
          location: `drops.columns["${tableKey}"][…"${col}"]`,
          message: `column not in table — drop will be silently ignored`,
          suggestion: suggestSimilar(col, Object.keys(colMap)),
        })
        continue
      }
      delete colMap[col]
    }
    table.columns = colMap
  }
}

// Column renames within surviving (or just-renamed) tables. Plan keys are
// POST-rename table names — same as cur uses — so we look them up in patched
// (which has the renamed tables under their new names).
function applyColumnRenames(patched: DrizzleSnapshot, plan: Plan, issues: PlanIssue[]): void {
  const tables = (patched.tables ?? {}) as Record<
    string,
    { columns?: Record<string, { name?: string }> }
  >
  for (const [tableKey, colMap] of Object.entries(plan.columnRenames ?? {})) {
    const table = tables[tableKey]
    if (!table) {
      issues.push({
        severity: 'error',
        location: `columnRenames["${tableKey}"]`,
        message: `table not in patched prev — column renames will be silently dropped`,
        suggestion: suggestSimilar(tableKey, Object.keys(tables)),
      })
      continue
    }
    const cols = table.columns ?? {}
    for (const [from, to] of Object.entries(colMap)) {
      if (!(from in cols)) {
        issues.push({
          severity: 'error',
          location: `columnRenames["${tableKey}"]["${from}"] → "${to}"`,
          message: `column not in table — rename will be silently dropped`,
          suggestion: suggestSimilar(from, Object.keys(cols)),
        })
        continue
      }
      const col = cols[from]
      delete cols[from]
      if (col && typeof col === 'object' && 'name' in col) col.name = to
      cols[to] = col
    }
    table.columns = cols
  }
}

export function validatePatched(patched: DrizzleSnapshot, cur: DrizzleSnapshot): string[] {
  const errors: string[] = []
  const kinds = new Set([...detectEntityKinds(patched), ...detectEntityKinds(cur)])
  for (const kind of kinds) {
    const { added, deleted } = diffEntities(patched, cur, kind)
    if (added.length > 0 && deleted.length > 0) {
      errors.push(
        `${kind}: ${added.length} added + ${deleted.length} deleted left after patching — ` +
          `drizzle will prompt for these unless resolved.\n` +
          `  added:   ${added.slice(0, 5).join(', ')}${added.length > 5 ? ` (+${added.length - 5})` : ''}\n` +
          `  deleted: ${deleted.slice(0, 5).join(', ')}${deleted.length > 5 ? ` (+${deleted.length - 5})` : ''}`,
      )
    }
  }
  for (const [table, { added, deleted }] of Object.entries(diffColumns(patched, cur))) {
    if (added.length > 0 && deleted.length > 0) {
      errors.push(
        `columns in ${table}: ${added.length} added + ${deleted.length} deleted left after patching — ` +
          `drizzle will prompt unless resolved via plan.columnRenames.\n` +
          `  added:   ${added.slice(0, 5).join(', ')}${added.length > 5 ? ` (+${added.length - 5})` : ''}\n` +
          `  deleted: ${deleted.slice(0, 5).join(', ')}${deleted.length > 5 ? ` (+${deleted.length - 5})` : ''}`,
      )
    }
  }
  return errors
}

function unqualifyName(name: string): { schema: string; name: string } {
  const dotIdx = name.indexOf('.')
  if (dotIdx === -1) return { schema: 'public', name }
  return { schema: name.slice(0, dotIdx), name: name.slice(dotIdx + 1) }
}
