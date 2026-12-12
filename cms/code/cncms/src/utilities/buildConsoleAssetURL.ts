/**
 * Builds a full URL for internally hosted static assets (block thumbnails,
 * landing images, etc.).
 * Reads the host from env var PUBLIC_CONSOLE_ASSET_HOST (e.g. "https://cdn.example.com").
 * Falls back to the relative path when the env var is unset — the assets are
 * bundled under `public/static/` (via git LFS) and served by the web server, so
 * the relative path resolves on its own without an external OSS host.
 */
export function buildConsoleAssetURL(relativePath: string): string {
  const host = process.env.PUBLIC_CONSOLE_ASSET_HOST?.replace(/\/$/, '')
  if (!host) return relativePath
  return `${host}${relativePath}`
}
