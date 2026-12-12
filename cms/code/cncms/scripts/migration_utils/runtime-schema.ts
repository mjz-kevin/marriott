/**
 * The "cur" side of every diff in this toolchain — Payload's runtime drizzle
 * schema, sourced from a barebones `getPayload({ disableDBConnect: true })`.
 *
 * Why not import src/generated/payload-generated-schema.ts directly: that file
 * is produced by createSchemaGenerator.js which hardcodes some enum names
 * differently from how init.js builds them at runtime (e.g. `enum__locales` in
 * the file vs `_locales` at runtime). The runtime path is the truth because
 * that's what Payload writes to the DB and what `migrate:create` diffs against.
 * Sourcing from the file led us to generate a fix_drift migration that fought
 * the runtime, oscillating on every subsequent diff.
 *
 * `disableDBConnect: true` skips the connect() step which is where pushSchema
 * runs — that's the dev-mode path that prompts interactively. The schema
 * build itself (init.js) is config-driven and deterministic: no DB, no
 * prompts, no I/O.
 */

import { createRequire } from 'node:module'

import { getPayload } from 'payload'

import type { DrizzleSnapshot } from './snapshot'

const require = createRequire(import.meta.url)
const drizzleKit = require('drizzle-kit/api') as {
  generateDrizzleJson: (schema: unknown) => Promise<DrizzleSnapshot>
}

export async function loadRuntimeSchema(): Promise<DrizzleSnapshot> {
  const configModule = (await import('../../src/payload.config')) as { default: unknown }
  const config = configModule.default as Parameters<typeof getPayload>[0]['config']
  const payload = await getPayload({ config, disableDBConnect: true })
  const schema = (payload.db as { schema: unknown }).schema
  return drizzleKit.generateDrizzleJson(schema)
}
