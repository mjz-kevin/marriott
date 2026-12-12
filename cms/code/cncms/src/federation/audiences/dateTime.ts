/** Numeric milliseconds are canonical; legacy date strings remain readable. */
export const toEpochMilliseconds = (value: unknown): number | undefined => {
  const timestamp = typeof value === 'string' ? Date.parse(value) : value
  if (typeof value === 'string' && Number.isNaN(timestamp)) {
    console.warn('[audiences] Invalid date/time string.', { value })
    return undefined
  }
  return typeof timestamp === 'number' &&
    Number.isInteger(timestamp) &&
    Math.abs(timestamp) <= 8_640_000_000_000_000
    ? timestamp
    : undefined
}
