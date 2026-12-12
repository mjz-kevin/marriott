'use client'

import { useTranslation } from '@payloadcms/ui'

import { resolveI18nLabel, type I18nLabel } from '@/utilities/resolveI18nLabel'

/**
 * Returns the appropriate string for the current admin locale.
 * Default language is `zh` (Chinese).
 *
 * Usage:
 * ```ts
 * const label = useI18nLabel({ en: 'Submit', zh: '提交' })
 * ```
 */
export function useI18nLabel(labels: I18nLabel): string {
  const { i18n: i18nConfig } = useTranslation()
  const lang = i18nConfig?.language ?? 'zh'
  return resolveI18nLabel(labels, lang)
}
