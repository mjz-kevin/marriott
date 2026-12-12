import type { FieldHook } from 'payload'
import { pinyin } from 'pinyin-pro'
import { customAlphabet } from 'nanoid'

const slugNanoid = customAlphabet('0123456789abcdefghijklmnopqrstuvwxyz', 6)

/**
 * Transliterates Chinese characters to pinyin and formats as a URL-safe slug.
 * Non-Chinese text passes through normally.
 */
export const formatSlug = (val: string): string => {
  const transliterated = pinyin(val, {
    toneType: 'none',
    type: 'array',
    nonZh: 'consecutive',
  }).join(' ')

  return transliterated
    .trim()
    .toLowerCase()
    .replace(/\s+/g, '-')
    .replace(/[^a-z0-9_-]+/g, '')
    .replace(/-{2,}/g, '-')
    .replace(/^-|-$/g, '')
}

/** Generates a short unique suffix for slug uniqueness (lowercase alphanumeric only). */
export const generateSlugSuffix = (): string => slugNanoid()

export const formatSlugHook =
  (fallback: string): FieldHook =>
  ({ data, operation, value }) => {
    if (operation === 'create') {
      const source = typeof value === 'string' && value ? value : data?.[fallback]
      if (source && typeof source === 'string') {
        const formatted = formatSlug(source)
        // Append suffix only if the value doesn't already have one (i.e., came from client)
        const hasSuffix = /-.{6}$/.test(formatted) && formatted.length > 7
        return hasSuffix ? formatted : `${formatted}-${generateSlugSuffix()}`
      }
    }

    if (typeof value === 'string') {
      return formatSlug(value)
    }

    return value
  }
