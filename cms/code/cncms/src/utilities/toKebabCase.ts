/**
 * Convert a string into a URL-safe slug.
 *
 * - "Hello World"        : "hello-world"
 * - "Didi 2025 Campaign" : "didi-2025-campaign"
 * - "café & résumé"      : "caf-r-sum"
 * - "--leading--"        : "leading"
 */
export const toKebabCase = (value: string): string => {
  const result = value
    .toLowerCase()
    .replace(/[^a-z0-9_-]+/g, '-')
    .replace(/-+/g, '-')
    .replace(/^-|-$/g, '')

  if (!result.trim()) {
    console.error(`toKebabCase: input "${value}" produced an empty slug`)
  }

  return result
}
