import type { MigrateDownArgs, MigrateUpArgs } from '@payloadcms/db-postgres'

import { ALL_PERMISSION_KEYS } from '@/access/rbac'
import {
  buildKeyToIdMap,
  ensureDefaultRolePermissions,
  removePermissionKeysByPrefix,
  seedPermissionKeys,
} from './helpers/rbac-seed'

const JSON_PAGES_PREFIX = 'json-pages:'

/**
 * Seed RBAC entries for the new json-pages collection.
 *
 * - Creates permission keys for json-pages (idempotent — skips existing).
 * - Appends new keys to the three default roles (Editor, Reviewer, Publisher).
 */
export async function up({ db, payload, req }: MigrateUpArgs): Promise<void> {
  const ctx = { db, payload, req }
  const jsonPageKeys = ALL_PERMISSION_KEYS.filter((k) => k.startsWith(JSON_PAGES_PREFIX))
  await seedPermissionKeys(ctx, jsonPageKeys)

  const keyToId = await buildKeyToIdMap(ctx)
  await ensureDefaultRolePermissions(ctx, keyToId)
}

export async function down({ db, payload, req }: MigrateDownArgs): Promise<void> {
  await removePermissionKeysByPrefix({ db, payload, req }, 'json-pages:%')
}
