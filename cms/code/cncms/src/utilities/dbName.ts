type DbNameArgs = { tableName?: string }
export type DbNameFn = (args: DbNameArgs) => string

// On the version pass Payload calls our `dbName` with the already-wrapped
// `_<root>_v` tableName, then re-wraps the result with `_<result>_v`. Stripping
// the wrapper before composing lets Payload re-apply it cleanly.
const stripVersionWrap = (tableName: string | undefined): string => {
  if (!tableName) return ''
  return tableName.startsWith('_') && tableName.endsWith('_v') ? tableName.slice(1, -2) : tableName
}

/**
 * Per-parent `dbName` for a Block. Keeps the parent collection's prefix and
 * the `_blocks_` segment, shortening only the block slug. Safe under reuse:
 * each parent collection that uses the block emits its own physical table.
 *
 * Usage: `dbName: blockDbName('mkt_section')`
 */
export const blockDbName =
  (shortSlug: string): DbNameFn =>
  ({ tableName }) =>
    `${stripVersionWrap(tableName)}_blks_${shortSlug}`

/**
 * Per-parent `dbName` for an array field. Keeps the parent path and shortens
 * only the array's own segment.
 *
 * Usage: `dbName: arrayDbName('sub_sec')`
 */
export const arrayDbName =
  (shortSlug: string): DbNameFn =>
  ({ tableName }) =>
    `${stripVersionWrap(tableName)}_${shortSlug}`
