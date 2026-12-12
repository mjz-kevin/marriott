import type { MigrateDownArgs, MigrateUpArgs } from '@payloadcms/db-postgres'

import { ALL_PERMISSION_KEYS } from '@/access/rbac'
import {
  buildKeyToIdMap,
  ensureDefaultRolePermissions,
  removePermissionKeysByPrefix,
  seedPermissionKeys,
} from './helpers/rbac-seed'

const API_KEYS_PREFIX = 'api-keys:'

/**
 * Seed RBAC entries for the new api-keys collection.
 *
 * - Creates permission keys for api-keys (idempotent — skips existing).
 * - Appends new keys to the Reviewer role (full CRUD on api-keys).
 */
export async function up({ db, payload, req }: MigrateUpArgs): Promise<void> {
  const ctx = { db, payload, req }
  const apiKeyPermissions = ALL_PERMISSION_KEYS.filter((k) => k.startsWith(API_KEYS_PREFIX))
  await seedPermissionKeys(ctx, apiKeyPermissions)

  const keyToId = await buildKeyToIdMap(ctx)
  await ensureDefaultRolePermissions(ctx, keyToId)
}

export async function down({ db, payload, req }: MigrateDownArgs): Promise<void> {
  await removePermissionKeysByPrefix({ db, payload, req }, 'api-keys:%')
}
