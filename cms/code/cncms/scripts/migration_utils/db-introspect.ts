/**
 * Introspect a live Postgres into a DrizzleSnapshot-shaped object — enough for
 * buildPlanSkeleton to diff against a committed `.json` snapshot.
 *
 * We populate only the keys buildPlanSkeleton reads (tables[*].columns names,
 * enums[*].values). Column types, indexes, FKs are deliberately omitted —
 * they're not part of entity-presence drift, and including them would force
 * the diff to also reconcile every minor schema-detail divergence between
 * `pg` and `drizzle` (e.g. enum-typed columns reported as 'USER-DEFINED').
 */

import { Pool } from 'pg'

import { type DrizzleSnapshot, EMPTY_SNAPSHOT } from './snapshot'

type IntrospectedTable = {
  name: string
  schema: string
  columns: Record<string, { name: string }>
}
type IntrospectedEnum = { name: string; schema: string; values: string[] }

export async function introspectDb(connectionString: string): Promise<DrizzleSnapshot> {
  const pool = new Pool({ connectionString })
  try {
    const tablesRes = await pool.query<{ table_schema: string; table_name: string }>(`
      SELECT table_schema, table_name
      FROM information_schema.tables
      WHERE table_type = 'BASE TABLE'
        AND table_schema NOT IN ('pg_catalog','information_schema')
      ORDER BY table_schema, table_name;
    `)
    const colsRes = await pool.query<{
      table_schema: string
      table_name: string
      column_name: string
    }>(`
      SELECT table_schema, table_name, column_name
      FROM information_schema.columns
      WHERE table_schema NOT IN ('pg_catalog','information_schema')
      ORDER BY table_schema, table_name, ordinal_position;
    `)
    const enumsRes = await pool.query<{
      schema_name: string
      type_name: string
      enum_label: string
    }>(`
      SELECT n.nspname AS schema_name, t.typname AS type_name, e.enumlabel AS enum_label
      FROM pg_type t
      JOIN pg_enum e ON e.enumtypid = t.oid
      JOIN pg_namespace n ON n.oid = t.typnamespace
      WHERE n.nspname NOT IN ('pg_catalog','information_schema')
      ORDER BY n.nspname, t.typname, e.enumsortorder;
    `)

    const tables: Record<string, IntrospectedTable> = {}
    for (const row of tablesRes.rows) {
      // Drizzle's snapshot keys the public schema under "public.<name>" with
      // table.schema == "" (not "public"). Match that convention so keys
      // diff against committed snapshots without spurious mismatches.
      const key = `${row.table_schema}.${row.table_name}`
      tables[key] = {
        name: row.table_name,
        schema: row.table_schema === 'public' ? '' : row.table_schema,
        columns: {},
      }
    }
    for (const row of colsRes.rows) {
      const key = `${row.table_schema}.${row.table_name}`
      const t = tables[key]
      if (!t) continue
      t.columns[row.column_name] = { name: row.column_name }
    }

    const enums: Record<string, IntrospectedEnum> = {}
    for (const row of enumsRes.rows) {
      const key = `${row.schema_name}.${row.type_name}`
      if (!enums[key]) {
        enums[key] = { name: row.type_name, schema: row.schema_name, values: [] }
      }
      enums[key].values.push(row.enum_label)
    }

    return {
      ...structuredClone(EMPTY_SNAPSHOT),
      tables: tables as unknown as DrizzleSnapshot['tables'],
      enums: enums as unknown as DrizzleSnapshot['enums'],
    }
  } finally {
    await pool.end()
  }
}
