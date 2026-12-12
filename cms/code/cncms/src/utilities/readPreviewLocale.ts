export const readPreviewLocale = (raw: string | string[] | undefined): string | undefined => {
  const value = Array.isArray(raw) ? raw[0] : raw
  if (!value?.trim()) return undefined

  return value.trim()
}
