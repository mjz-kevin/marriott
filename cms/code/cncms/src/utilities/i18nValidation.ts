/**
 * Lightweight i18n helper for server-side field validation messages.
 *
 * Allows co-locating translations next to the field definition instead of
 * registering them globally in `payload.config.ts`. The validate function
 * receives `req.i18n.language` which is used to pick the right translation.
 *
 * @example
 * ```ts
 * import { i18nMessage, type I18nMessages } from '@/utilities/i18nValidation'
 *
 * const messages = {
 *   invalidUrl: { en: 'Please enter a valid URL', zh: '请输入有效的 URL' },
 * } as const satisfies I18nMessages
 *
 * validate: (value, { req }) => {
 *   // ...
 *   return i18nMessage(messages.invalidUrl, req?.i18n?.language)
 * }
 * ```
 */

/** A record mapping language codes to translated strings. */
export type I18nMessage = Record<string, string>

/** A collection of named i18n messages. */
export type I18nMessages = Record<string, I18nMessage>

/**
 * Resolve a translated validation message for the current language.
 * Falls back to `'en'` if the requested language is not available.
 */
export function i18nMessage(translations: I18nMessage, lang?: string): string {
  if (lang && lang in translations) return translations[lang]
  return translations.en ?? Object.values(translations)[0] ?? ''
}
