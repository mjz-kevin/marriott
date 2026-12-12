import type { FieldHook, TextField } from 'payload'

import { normalizeUrl } from '@/utilities/normalizeUrl'
import { i18nMessage, type I18nMessages } from '@/utilities/i18nValidation'

const normalizeUrlHook: FieldHook = ({ value }) => {
  if (typeof value !== 'string') return value
  return normalizeUrl(value)
}

const validationMessages = {
  mustBeString: { en: 'URL must be a string', zh: 'URL 必须是字符串' },
  invalid: { en: 'Please enter a valid URL', zh: '请输入有效的 URL' },
} as const satisfies I18nMessages

/**
 * Reusable URL text field with normalization and validation.
 * Used for link destinations across blocks and collections.
 *
 * - beforeValidate: trims and encodes the URL (stored encoded in DB)
 * - validate: rejects malformed URLs (must have scheme://)
 * - Admin component: displays the decoded (human-readable) value
 */
export const UrlField = (overrides?: { name?: string }): TextField => ({
  name: overrides?.name ?? 'url',
  type: 'text',
  label: { en: 'URL', zh: '链接地址' },
  hooks: {
    beforeValidate: [normalizeUrlHook],
  },
  admin: {
    description: {
      en: 'Destination URL. Must be a valid absolute URL (e.g., https://example.com).',
      zh: '目标链接地址，需为有效的绝对 URL（如 https://example.com）',
    },
    components: {
      Field: {
        path: '@/components/admin/UrlFieldComponent#UrlFieldComponent',
      },
    },
  },
  validate: (value, { req }) => {
    if (!value) return true
    if (typeof value !== 'string')
      return i18nMessage(validationMessages.mustBeString, req?.i18n?.language)
    try {
      new URL(value)
      return true
    } catch {
      return i18nMessage(validationMessages.invalid, req?.i18n?.language)
    }
  },
})
