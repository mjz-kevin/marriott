import { NextResponse } from 'next/server'

/**
 * Public runtime config for the browser.
 *
 * Why: a single env-agnostic image is promoted across environments, so
 * `NEXT_PUBLIC_*` build-time inlining can't carry per-env values to the client
 * (see docs/payload_docs environment-variables). This endpoint reads the
 * `PUBLIC_*` env vars at request time and hands them to the frontend.
 *
 * Only expose values that are safe to be public. Keys are returned verbatim as
 * the raw env var names for now, so call sites are easy to grep.
 */
export const dynamic = 'force-dynamic'

const PUBLIC_ENV_KEYS = ['PUBLIC_SERVER_URL', 'PUBLIC_CONSOLE_ASSET_HOST'] as const

export async function GET() {
  const config: Record<string, string | null> = {}
  for (const key of PUBLIC_ENV_KEYS) {
    config[key] = process.env[key] ?? null
  }
  return NextResponse.json(config, { status: 200 })
}
