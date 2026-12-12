/**
 * Normalizes a URL value:
 * - Trims leading/trailing whitespace
 * - Percent-encodes path segments and query values per RFC 3986
 *
 * Uses the native URL constructor. Idempotent — already-encoded sequences are preserved.
 * Returns the trimmed value as-is if parsing fails.
 */
export function normalizeUrl(value: string): string {
  const trimmed = value.trim()
  try {
    return new URL(trimmed).href
  } catch {
    return trimmed
  }
}
