// setupFiles: runs in each worker fork before its specs — points it at the per-run DB, forces in-memory cache/storage.
import 'dotenv/config'

import { inject } from 'vitest'

// Set before the Payload config loads (the db adapter reads DATABASE_URL at build time); overrides .env's dev DB.
const testDatabaseUrl = inject('testDatabaseUrl')
if (!testDatabaseUrl) {
  // Fail loudly: assigning undefined would coerce to a DB named "undefined".
  throw new Error('vitest.global-setup.ts did not provide testDatabaseUrl')
}
process.env.DATABASE_URL = testDatabaseUrl

// Force in-memory cache (no Redis) for tests
delete process.env.REDIS_URL

// Force local disk storage (no S3/OSS) for tests
delete process.env.OSS_BUCKET

// Suppress auditor plugin buffer flush errors during test teardown.
// The auditor's setInterval may fire after afterAll cleanup has deleted
// the users referenced in buffered audit-log entries, causing a
// ValidationError on the user relationship field.
process.on('unhandledRejection', (reason: unknown) => {
  if (
    reason instanceof Error &&
    reason.name === 'ValidationError' &&
    'data' in reason &&
    (reason as Record<string, unknown>).data != null &&
    ((reason as Record<string, Record<string, unknown>>).data.collection === 'audit-logs' ||
      (reason as Record<string, Record<string, unknown>>).data.collection === 'auditor-logs')
  ) {
    return
  }
  // Re-throw anything else so vitest still catches genuine unhandled rejections
  throw reason
})
