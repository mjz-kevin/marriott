// globalSetup: once in the main process, provision a fresh `<base-db>_test_<stamp>` DB, migrate it, drop it on teardown.
/* cspell:ignore sslmode */
import 'dotenv/config'

import { spawnSync } from 'node:child_process'
import { Client } from 'pg'
import type { TestProject } from 'vitest/node'

declare module 'vitest' {
  interface ProvidedContext {
    testDatabaseUrl: string
  }
}

// ISO-8601 now, digits only, truncated to seconds: `20260605123456`.
function timestampToSeconds(): string {
  return new Date().toISOString().replace(/\D/g, '').slice(0, 14)
}

// Parse with node-postgres' own parser so credentials/SSL/params match the runtime connection (no socket opened).
function parseConnection(connectionString: string) {
  const { host, port, user, password, database, ssl } = new Client({ connectionString })
  if (!database) {
    throw new Error('DATABASE_URL must include a database name')
  }
  return {
    database,
    adminClient: (maintenanceDb: string) =>
      new Client({ host, port, user, password, ssl, database: maintenanceDb }),
  }
}

// Swap only the database segment, leaving credentials/host/port/query params (e.g. `?sslmode=require`) untouched.
function withDatabase(connectionString: string, database: string): string {
  const url = new URL(connectionString)
  url.pathname = `/${database}`
  return url.toString()
}

export default async function setup(project: TestProject) {
  const baseUrl = process.env.DATABASE_URL
  if (!baseUrl) {
    throw new Error('DATABASE_URL must be set to provision the integration test database')
  }

  const { database: baseDb, adminClient } = parseConnection(baseUrl)
  const testDb = `${baseDb}_test_${timestampToSeconds()}`
  const testDatabaseUrl = withDatabase(baseUrl, testDb)
  console.log(`[int-db] provisioning ${testDb}`)

  // The adapter auto-creates the DB on first connect, so migrate both creates and migrates it.
  const migrate = spawnSync('pnpm', ['payload', 'migrate'], {
    stdio: 'inherit',
    env: { ...process.env, DATABASE_URL: testDatabaseUrl },
  })
  if (migrate.status !== 0) {
    await dropDatabase(adminClient, testDb)
    throw new Error(`Migrations failed (exit ${migrate.status ?? 'signal'}) for ${testDb}`)
  }

  // Hand the URL to the worker forks (via provide/inject) and the main process.
  project.provide('testDatabaseUrl', testDatabaseUrl)
  process.env.DATABASE_URL = testDatabaseUrl

  // Drop the database when the run finishes (KEEP_TEST_DB=1 to retain it).
  return async () => {
    if (process.env.KEEP_TEST_DB) {
      console.log(`[int-db] KEEP_TEST_DB set — retaining ${testDb}`)
      return
    }
    await dropDatabase(adminClient, testDb)
    console.log(`[int-db] dropped ${testDb}`)
  }
}

async function dropDatabase(
  adminClient: (maintenanceDb: string) => Client,
  testDb: string,
): Promise<void> {
  const client = adminClient('postgres')
  await client.connect()
  await client.query(`DROP DATABASE IF EXISTS "${testDb}" WITH (FORCE)`)
  await client.end()
}
