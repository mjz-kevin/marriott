/**
 * Shared autosave configuration for version-enabled collections.
 *
 * Reads the autosave interval from the `AUTOSAVE_INTERVAL_MS` environment variable.
 * Defaults to 60000ms (1 minutes) if not set or invalid.
 */

const DEFAULT_AUTOSAVE_INTERVAL_MS = 60_000 // 1 minutes

function parseAutosaveInterval(): number {
  const raw = process.env.AUTOSAVE_INTERVAL_MS
  if (!raw) return DEFAULT_AUTOSAVE_INTERVAL_MS

  const parsed = Number(raw)
  if (Number.isNaN(parsed) || parsed <= 0) return DEFAULT_AUTOSAVE_INTERVAL_MS

  return Math.floor(parsed)
}

export const AUTOSAVE_INTERVAL_MS = parseAutosaveInterval()
