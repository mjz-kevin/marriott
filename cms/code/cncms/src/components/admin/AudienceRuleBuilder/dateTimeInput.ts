/** The native input expects wall-clock text through seconds, with no timezone suffix. */
export const formatDateTimeInput = (timestamp: number, offset: number): string =>
  new Date(timestamp + offset * 60_000).toISOString().slice(0, 19)

export const parseDateTimeInput = (value: string, offset: number): number | undefined => {
  if (!value) return undefined
  const timestamp = Date.parse(`${value}Z`) - offset * 60_000
  return Number.isNaN(timestamp) ? undefined : timestamp
}
