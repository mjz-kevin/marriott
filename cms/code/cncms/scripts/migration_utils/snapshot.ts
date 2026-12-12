/**
 * Drizzle snapshot types + load/diff helpers.
 *
 * A snapshot is the JSON drizzle writes next to each migration. It's keyed by
 * top-level entity kinds (tables/enums/...), each holding a name-keyed map.
 * This file exposes the type, the load function (with `--prev` override
 * support + version pin), and the diff primitives.
 */

import fs from 'node:fs'
import path from 'node:path'

export const SNAPSHOT_VERSION_KNOWN = '7'

export interface DrizzleSnapshot {
  version: string
  dialect: string
  tables: Record<string, unknown>
  enums?: Record<string, unknown>
  schemas?: Record<string, unknown>
  sequences?: Record<string, unknown>
  roles?: Record<string, unknown>
  policies?: Record<string, unknown>
  views?: Record<string, unknown>
  _meta?: unknown
  id?: string
  prevId?: string
}

// Top-level entity-map keys we explicitly know about. detectEntityKinds()
// expands this dynamically at runtime so a future drizzle release adding a
// new kind (e.g. extensions, triggers) still gets diffed — gracefully degrade
// instead of silently skipping.
export const KNOWN_ENTITY_KINDS = [
  'tables',
  'enums',
  'schemas',
  'sequences',
  'roles',
  'policies',
  'views',
] as const

export type EntityKind = (typeof KNOWN_ENTITY_KINDS)[number]

const SNAPSHOT_META_KEYS = new Set(['version', 'dialect', '_meta', 'id', 'prevId'])

export const EMPTY_SNAPSHOT: DrizzleSnapshot = {
  version: SNAPSHOT_VERSION_KNOWN,
  dialect: 'postgresql',
  tables: {},
  enums: {},
  schemas: {},
  sequences: {},
  roles: {},
  policies: {},
  views: {},
  _meta: { schemas: {}, tables: {}, columns: {} },
  id: '00000000-0000-0000-0000-000000000000',
  prevId: '00000000-0000-0000-0000-000000000000',
}

export function detectEntityKinds(snap: DrizzleSnapshot): string[] {
  const kinds = new Set<string>(KNOWN_ENTITY_KINDS as readonly string[])
  for (const k of Object.keys(snap)) {
    if (SNAPSHOT_META_KEYS.has(k)) continue
    const v = (snap as unknown as Record<string, unknown>)[k]
    if (v && typeof v === 'object' && !Array.isArray(v)) kinds.add(k)
  }
  return [...kinds]
}

export function loadPrevSnapshot(
  migrationDir: string,
  defaultSnap: DrizzleSnapshot,
  override?: string,
): { snap: DrizzleSnapshot; sourceFile: string | null } {
  let filePath: string | null = null
  if (override) {
    filePath = path.isAbsolute(override) ? override : path.resolve(migrationDir, override)
    if (!fs.existsSync(filePath)) throw new Error(`--prev not found: ${filePath}`)
  } else {
    if (!fs.existsSync(migrationDir)) return { snap: structuredClone(defaultSnap), sourceFile: null }
    const files = fs
      .readdirSync(migrationDir)
      .filter((f) => f.endsWith('.json') && !f.endsWith('.plan.json'))
      .sort()
      .reverse()
    if (files.length === 0) return { snap: structuredClone(defaultSnap), sourceFile: null }
    filePath = path.join(migrationDir, files[0])
  }
  const snap = JSON.parse(fs.readFileSync(filePath, 'utf-8')) as DrizzleSnapshot
  if (snap.version !== SNAPSHOT_VERSION_KNOWN) {
    throw new Error(
      `Snapshot ${filePath} has version ${snap.version}; this tool was built for ${SNAPSHOT_VERSION_KNOWN}. ` +
        `Bump SNAPSHOT_VERSION_KNOWN once you've verified the shape is still compatible.`,
    )
  }
  return { snap, sourceFile: path.basename(filePath) }
}

export interface DiffResult {
  added: string[]
  deleted: string[]
}

export function diffEntities(prev: DrizzleSnapshot, cur: DrizzleSnapshot, kind: string): DiffResult {
  const prevMap = ((prev as unknown as Record<string, unknown>)[kind] ?? {}) as Record<string, unknown>
  const curMap = ((cur as unknown as Record<string, unknown>)[kind] ?? {}) as Record<string, unknown>
  const prevKeys = new Set(Object.keys(prevMap))
  const curKeys = new Set(Object.keys(curMap))
  const added = [...curKeys].filter((k) => !prevKeys.has(k)).sort()
  const deleted = [...prevKeys].filter((k) => !curKeys.has(k)).sort()
  return { added, deleted }
}

export function diffColumns(prev: DrizzleSnapshot, cur: DrizzleSnapshot): Record<string, DiffResult> {
  const result: Record<string, DiffResult> = {}
  const prevTables = (prev.tables ?? {}) as Record<string, { columns?: Record<string, unknown> }>
  const curTables = (cur.tables ?? {}) as Record<string, { columns?: Record<string, unknown> }>
  // For every table that exists in BOTH, compare column sets.
  for (const tableKey of Object.keys(prevTables)) {
    if (!(tableKey in curTables)) continue
    const prevCols = new Set(Object.keys(prevTables[tableKey].columns ?? {}))
    const curCols = new Set(Object.keys(curTables[tableKey].columns ?? {}))
    const added = [...curCols].filter((c) => !prevCols.has(c)).sort()
    const deleted = [...prevCols].filter((c) => !curCols.has(c)).sort()
    if (added.length > 0 || deleted.length > 0) {
      result[tableKey] = { added, deleted }
    }
  }
  return result
}
