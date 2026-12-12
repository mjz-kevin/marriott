/**
 * SQL emission for the parts drizzle's diff WON'T produce (because we patched
 * those out of prev), plus the Payload-shaped migration file template.
 *
 * Renames go up the top so PG sees the new names by the time the rest of the
 * diff runs. Drops go after renames. Drizzle's diff output (from
 * generateMigration(patched, cur)) handles everything else.
 */

import type { DrizzleSnapshot } from './snapshot'
import type { Plan } from './plan'

function unqualify(name: string): { schema: string; name: string } {
  const dotIdx = name.indexOf('.')
  if (dotIdx === -1) return { schema: 'public', name }
  return { schema: name.slice(0, dotIdx), name: name.slice(dotIdx + 1) }
}

export function emitRenameSql(
  plan: Plan,
  prev?: DrizzleSnapshot,
  cur?: DrizzleSnapshot,
): { up: string[]; down: string[] } {
  const up: string[] = []
  const down: string[] = []

  // Enums first — ALTER TYPE RENAME is OID-safe and column type references
  // stick to the type's identity, not its name. Also handle value-set
  // changes: we cloned cur's enum into patched_prev (see plan.ts) so
  // drizzle's diff wouldn't fire, which means new values it would have
  // emitted are now invisible — we emit them ourselves here.
  const prevEnums = (prev?.enums ?? {}) as Record<string, { values?: string[] }>
  const curEnums = (cur?.enums ?? {}) as Record<string, { values?: string[] }>
  for (const [from, to] of Object.entries(plan.renames.enums ?? {})) {
    const fromQ = unqualify(from)
    const toQ = unqualify(to)
    up.push(`ALTER TYPE "${fromQ.schema}"."${fromQ.name}" RENAME TO "${toQ.name}";`)
    down.push(`ALTER TYPE "${toQ.schema}"."${toQ.name}" RENAME TO "${fromQ.name}";`)
    const prevValues = new Set(prevEnums[from]?.values ?? [])
    const curValues = curEnums[to]?.values ?? []
    for (const v of curValues) {
      if (!prevValues.has(v)) {
        // ALTER TYPE ADD VALUE doesn't have a clean reverse — PG can't drop a
        // value once added. Leave down() as a comment so the reviewer notices.
        up.push(
          `ALTER TYPE "${toQ.schema}"."${toQ.name}" ADD VALUE IF NOT EXISTS '${v.replace(/'/g, "''")}';`,
        )
      }
    }
    // Removed values within a renamed enum need drops.enumValues to be safe.
    // (PG can't drop a value in place — see emitEnumValueDropSql for the EMC.)
    // We leave that to the plan author rather than auto-handling it from a
    // rename, since the data mapping is a decision they have to make.
    for (const v of prevEnums[from]?.values ?? []) {
      if (!curValues.includes(v)) {
        up.push(
          `-- WARNING: enum value '${v}' removed by rename of "${from}" → "${to}". ` +
            `Add an entry to drops.enumValues["${to}"] with a row mapping.`,
        )
      }
    }
  }
  // Schemas / sequences / roles / policies / views — same shape.
  for (const kind of ['schemas', 'sequences', 'roles', 'policies', 'views'] as const) {
    const renames = (plan.renames as Record<string, Record<string, string> | undefined>)[kind] ?? {}
    for (const [from, to] of Object.entries(renames)) {
      const fromQ = unqualify(from)
      const toQ = unqualify(to)
      const sqlKind =
        kind === 'schemas'
          ? 'SCHEMA'
          : kind === 'sequences'
            ? 'SEQUENCE'
            : kind === 'roles'
              ? 'ROLE'
              : kind === 'views'
                ? 'VIEW'
                : 'POLICY'
      up.push(`ALTER ${sqlKind} "${fromQ.schema}"."${fromQ.name}" RENAME TO "${toQ.name}";`)
      down.push(`ALTER ${sqlKind} "${toQ.schema}"."${toQ.name}" RENAME TO "${fromQ.name}";`)
    }
  }
  // Tables last — FKs/indexes/constraints follow renames automatically.
  for (const [from, to] of Object.entries(plan.renames.tables ?? {})) {
    const fromQ = unqualify(from)
    const toQ = unqualify(to)
    up.push(`ALTER TABLE "${fromQ.schema}"."${fromQ.name}" RENAME TO "${toQ.name}";`)
    down.push(`ALTER TABLE "${toQ.schema}"."${toQ.name}" RENAME TO "${fromQ.name}";`)
  }
  // Column renames within renamed/surviving tables. Drizzle's diff would
  // see drop+add otherwise. NOTE: table key in plan.columnRenames is the
  // POST-rename name (cur's name), which is what PG sees after the table
  // rename above has applied.
  for (const [tableKey, colMap] of Object.entries(plan.columnRenames ?? {})) {
    const tQ = unqualify(tableKey)
    for (const [from, to] of Object.entries(colMap)) {
      up.push(`ALTER TABLE "${tQ.schema}"."${tQ.name}" RENAME COLUMN "${from}" TO "${to}";`)
      down.push(`ALTER TABLE "${tQ.schema}"."${tQ.name}" RENAME COLUMN "${to}" TO "${from}";`)
    }
  }

  return { up, down: down.reverse() }
}

export function emitDropSql(plan: Plan): string[] {
  const out: string[] = []
  for (const t of plan.drops.tables ?? []) {
    const q = unqualify(t)
    out.push(`DROP TABLE IF EXISTS "${q.schema}"."${q.name}" CASCADE;`)
  }
  for (const e of plan.drops.enums ?? []) {
    const q = unqualify(e)
    out.push(`DROP TYPE IF EXISTS "${q.schema}"."${q.name}" CASCADE;`)
  }
  return out
}

// Column drops emit before enum-value-drop EMC so the EMC pass operates on
// the surviving column set only. Each column being dropped here had its
// reference removed from patched_prev in patchPrev, so drizzle's diff won't
// also emit a DROP COLUMN.
export function emitColumnDropSql(plan: Plan): { up: string[]; down: string[] } {
  const up: string[] = []
  const down: string[] = []
  for (const [tableKey, cols] of Object.entries(plan.drops.columns ?? {})) {
    const q = unqualify(tableKey)
    for (const col of cols) {
      up.push(`ALTER TABLE "${q.schema}"."${q.name}" DROP COLUMN IF EXISTS "${col}";`)
      // down() best-effort: cannot reconstruct exact column definition or
      // restore data. Caller (migration.ts) decorates with a header comment.
      down.push(
        `-- column "${col}" of "${q.schema}"."${q.name}" was dropped by up(); data is not recoverable.`,
      )
    }
  }
  return { up, down: down.reverse() }
}

// In-place value rename (PG 10+). No data migration needed — Postgres updates
// every row atomically.
export function emitEnumValueRenameSql(plan: Plan): { up: string[]; down: string[] } {
  const up: string[] = []
  const down: string[] = []
  for (const [enumKey, valueMap] of Object.entries(plan.renames.enumValues ?? {})) {
    const q = unqualify(enumKey)
    for (const [from, to] of Object.entries(valueMap)) {
      up.push(
        `ALTER TYPE "${q.schema}"."${q.name}" RENAME VALUE '${escape(from)}' TO '${escape(to)}';`,
      )
      down.push(
        `ALTER TYPE "${q.schema}"."${q.name}" RENAME VALUE '${escape(to)}' TO '${escape(from)}';`,
      )
    }
  }
  return { up, down: down.reverse() }
}

// Expand-Migrate-Contract for dropping enum values, since PG can't drop
// values in place. For each enum:
//   1. Per-column data handling: UPDATE (when mapping is a replacement) or
//      pre-flight check (when mapping is null — refuse if any row uses the
//      value being dropped).
//   2. Rename old type away, create new type with the desired value set.
//   3. Cast every referencing column to the new type via text, restoring
//      defaults. Columns being dropped in this same migration (drops.columns)
//      are excluded — we don't waste a cast on something about to disappear.
//   4. Drop the old (renamed-away) type.
export function emitEnumValueDropSql(
  plan: Plan,
  prev: DrizzleSnapshot,
  cur: DrizzleSnapshot,
): { up: string[]; down: string[] } {
  const up: string[] = []
  const down: string[] = []
  const droppedColumns = collectDroppedColumns(plan)
  const prevTables = (prev.tables ?? {}) as Record<
    string,
    {
      schema?: string
      columns?: Record<string, { type?: string; typeSchema?: string; default?: unknown }>
    }
  >

  for (const [enumKey, mapping] of Object.entries(plan.drops.enumValues ?? {})) {
    const q = unqualify(enumKey)
    const oldQuoted = `"${q.schema}"."${q.name}"`
    const stash = `"${q.schema}"."__emc_${q.name}"`

    const curValues =
      ((cur.enums ?? {}) as Record<string, { values?: string[] }>)[enumKey]?.values ?? []
    const droppedValues = Object.keys(mapping)
    const referencingColumns = findReferencingColumns(prevTables, q.name, q.schema, droppedColumns)

    // 1. Data handling per column per value being dropped.
    for (const col of referencingColumns) {
      const colRef = `"${col.tableSchema}"."${col.tableName}"."${col.columnName}"`
      const tableRef = `"${col.tableSchema}"."${col.tableName}"`
      for (const droppedValue of droppedValues) {
        const replacement = mapping[droppedValue]
        const escapedValue = escape(droppedValue)
        if (replacement === null) {
          // Pre-flight: refuse if any row has the value.
          up.push(
            `DO $$ DECLARE cnt int; BEGIN SELECT count(*) INTO cnt FROM ${tableRef} WHERE "${col.columnName}" = '${escapedValue}'; IF cnt > 0 THEN RAISE EXCEPTION 'Refusing to drop enum value ''${escapedValue}'' from ${enumKey}: % rows in ${colRef} still use it', cnt; END IF; END $$;`,
          )
        } else {
          // Consolidate: remap rows then proceed.
          up.push(
            `UPDATE ${tableRef} SET "${col.columnName}" = '${escape(replacement)}' WHERE "${col.columnName}" = '${escapedValue}';`,
          )
        }
      }
    }

    // 2. Stash old type, create new with the desired values.
    up.push(`ALTER TYPE ${oldQuoted} RENAME TO "__emc_${q.name}";`)
    up.push(
      `CREATE TYPE ${oldQuoted} AS ENUM(${curValues.map((v) => `'${escape(v)}'`).join(', ')});`,
    )

    // 3. Cast surviving columns to the new type. SET DEFAULT first goes via
    // text because Postgres won't let us change the column type while a
    // default that references the old type is still in place.
    for (const col of referencingColumns) {
      const colRef = `"${col.tableSchema}"."${col.tableName}"`
      up.push(`ALTER TABLE ${colRef} ALTER COLUMN "${col.columnName}" DROP DEFAULT;`)
      up.push(
        `ALTER TABLE ${colRef} ALTER COLUMN "${col.columnName}" TYPE ${oldQuoted} USING "${col.columnName}"::text::${oldQuoted};`,
      )
      if (col.default !== undefined && col.default !== null) {
        up.push(
          `ALTER TABLE ${colRef} ALTER COLUMN "${col.columnName}" SET DEFAULT ${formatDefault(col.default)};`,
        )
      }
    }

    // 4. Drop the stashed old type. Anything that still depended on it would
    // make this fail — that's a code-level error the caller needs to fix.
    up.push(`DROP TYPE ${stash};`)

    // down(): best-effort. Adds the dropped values back to the enum (which
    // restores schema). Rows that were remapped via UPDATE can't be reversed;
    // pre-flight (null) rows still don't exist either way.
    for (const droppedValue of droppedValues) {
      down.push(`ALTER TYPE ${oldQuoted} ADD VALUE IF NOT EXISTS '${escape(droppedValue)}';`)
    }
  }
  return { up, down: down.reverse() }
}

function escape(s: string): string {
  return s.replace(/'/g, "''")
}

function collectDroppedColumns(plan: Plan): Set<string> {
  // Returns set of "<table-key>.<column>" so lookups are O(1).
  const out = new Set<string>()
  for (const [tableKey, cols] of Object.entries(plan.drops.columns ?? {})) {
    for (const col of cols) out.add(`${tableKey}.${col}`)
  }
  return out
}

interface ReferencingColumn {
  tableKey: string
  tableSchema: string
  tableName: string
  columnName: string
  default: unknown
}

function findReferencingColumns(
  prevTables: Record<
    string,
    {
      schema?: string
      columns?: Record<string, { type?: string; typeSchema?: string; default?: unknown }>
    }
  >,
  enumName: string,
  enumSchema: string,
  droppedColumns: Set<string>,
): ReferencingColumn[] {
  const out: ReferencingColumn[] = []
  for (const [tableKey, table] of Object.entries(prevTables)) {
    // Tables in the snapshot keep their schema in two places: the key prefix
    // ("public.foo") and an optional .schema field (empty string for public).
    const tableQ = unqualify(tableKey)
    for (const [colName, col] of Object.entries(table.columns ?? {})) {
      if (col?.type !== enumName) continue
      const colTypeSchema = col.typeSchema ?? 'public'
      if (colTypeSchema !== enumSchema) continue
      if (droppedColumns.has(`${tableKey}.${colName}`)) continue
      out.push({
        tableKey,
        tableSchema: tableQ.schema,
        tableName: tableQ.name,
        columnName: colName,
        default: col.default,
      })
    }
  }
  return out
}

function formatDefault(d: unknown): string {
  // Drizzle snapshot encodes defaults as strings already SQL-escaped, e.g.
  // "'draft'" (literal) or "now()" (expression). Pass through verbatim — the
  // snapshot writer was the source for these and they round-trip correctly.
  return typeof d === 'string' ? d : String(d)
}

// Inlined from @payloadcms/drizzle/dist/utilities/getMigrationTemplate.js —
// that package is a transitive dep, copying the (trivial) template here
// avoids pulling it in directly.
const indent = (text: string) =>
  text
    .split('\n')
    .map((line) => `  ${line}`)
    .join('\n')

export function getMigrationTemplate(args: {
  downSQL: string
  imports?: string
  packageName: string
  upSQL: string
}): string {
  const { downSQL, imports, packageName, upSQL } = args
  return `import { MigrateUpArgs, MigrateDownArgs, sql } from '${packageName}'
${imports ? `${imports}\n` : ''}
export async function up({ db, payload, req }: MigrateUpArgs): Promise<void> {
${indent(upSQL)}
}

export async function down({ db, payload, req }: MigrateDownArgs): Promise<void> {
${indent(downSQL)}
}
`
}

export function formatTimestamp(d: Date): string {
  const pad = (n: number, w = 2) => n.toString().padStart(w, '0')
  return (
    `${d.getUTCFullYear()}${pad(d.getUTCMonth() + 1)}${pad(d.getUTCDate())}_` +
    `${pad(d.getUTCHours())}${pad(d.getUTCMinutes())}${pad(d.getUTCSeconds())}`
  )
}
