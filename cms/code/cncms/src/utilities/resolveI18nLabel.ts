/**
 * Resolves an i18n label object to a string for the given language.
 * Default language is `zh` (Chinese).
 *
 * Works in any context (admin, frontend, server) — no React or Payload dependency.
 *
 * Usage:
 * ```ts
 * resolveI18nLabel({ en: 'Submit', zh: '提交' })        // '提交'
 * resolveI18nLabel({ en: 'Submit', zh: '提交' }, 'en')  // 'Submit'
 * resolveI18nLabel('plain string')                       // 'plain string'
 * ```
 */
export type I18nLabel = Record<string, unknown> | string

export function resolveI18nLabel(label: I18nLabel, lang: string = 'zh'): string {
  if (typeof label === 'string') return label
  const value = label[lang] ?? label.zh ?? label.en ?? ''
  return typeof value === 'string' ? value : String(value ?? '')
}
