'use client'

import { resolveI18nLabel, type I18nLabel } from './resolveI18nLabel'

function getBrowserLanguage(): string {
  if (typeof navigator === 'undefined') return 'zh'
  const [language] = navigator.language.split('-')
  return language || 'zh'
}

export function useBrowserI18nLabel(label: I18nLabel): string {
  return resolveI18nLabel(label, getBrowserLanguage())
}
